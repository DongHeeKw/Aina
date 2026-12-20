package dev.aina.rendering

import android.content.Context
import android.opengl.Matrix
import android.view.Choreographer
import android.view.TextureView
import com.google.android.filament.IndirectLight
import com.google.android.filament.View
import com.google.android.filament.android.UiHelper
import com.google.android.filament.utils.Manipulator
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import dev.aina.domain.Shade
import kotlinx.coroutines.*
import kotlin.math.pow

enum class RenderState { LOADING, READY, ERROR }

/** Match the linear color space of the original studio meshes. */
internal fun clothColor(name: String, shade: Shade): FloatArray? {
    val factor = when (name) {
        "Cotton oxford", "Navy polo" -> 1f
        "Folded fabric" -> .78f
        else -> return null
    }
    return FloatArray(3) { i ->
        val channel = shade.rgb shr (16 - 8 * i) and 255
        (channel / 255f).pow(2.2f) * factor
    }
}

private fun ModelViewer.applyColor(shade: Shade) {
    val garment = requireNotNull(asset)
    val manager = engine.renderableManager
    var applied = 0
    for (entity in garment.entities) {
        val instance = manager.getInstance(entity)
        if (instance == 0) continue
        val name = garment.getName(entity) ?: continue
        val rgb = clothColor(name, shade) ?: continue
        for (slot in 0 until manager.getPrimitiveCount(instance)) {
            val material = manager.getMaterialInstanceAt(instance, slot)
            check(material.material.hasParameter("baseColorFactor"))
            material.setParameter("baseColorFactor", rgb[0], rgb[1], rgb[2], 1f)
            applied++
        }
    }
    check(applied >= 2) { "Studio fabric is missing" }
}

/** The UI thread owns the viewer. The model reader alone runs off the UI thread. */
class StudioView(context: Context) : TextureView(context), Choreographer.FrameCallback {
    var onState: (RenderState) -> Unit = {}
    private val scheduler = Choreographer.getInstance()
    private var viewer: ModelViewer? = null
    private var pending: Job? = null
    private var selected: String? = null
    private var shade: Shade? = null
    private var assetReady = false
    private var angle = 0f
    private var zoom = 1f
    private var frames = 0
    private var loading = false
    private val matrix = FloatArray(16)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        Utils.init()
        val helper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK).apply { isOpaque = false }
        val camera = Manipulator.Builder().targetPosition(0f, 0f, 0f)
            .orbitHomePosition(0f, 0.15f, 4.4f).viewport(1, 1).build(Manipulator.Mode.ORBIT)
        viewer = ModelViewer(this, uiHelper = helper, manipulator = camera).apply {
            view.blendMode = View.BlendMode.TRANSLUCENT
            renderer.clearOptions = renderer.clearOptions.apply {
                clear = true
                clearColor = floatArrayOf(0f, 0f, 0f, 0f)
            }
            val lights = engine.lightManager
            val sun = lights.getInstance(light)
            lights.setDirection(sun, .56f, -.76f, -.62f)
            lights.setIntensity(sun, 81000f)
            lights.setShadowCaster(sun, false)
            scene.indirectLight = IndirectLight.Builder()
                .irradiance(1, floatArrayOf(1f, .995f, .99f)).intensity(27000f).build(engine)
            view.ambientOcclusionOptions = view.ambientOcclusionOptions.apply { enabled = true }
        }
        load()
    }

    fun show(id: String, degrees: Float, scale: Float, color: Shade?) {
        val changed = color != shade
        shade = color
        // Restore the exact authored colors from the verified asset on reset.
        if (selected != id || (changed && color == null)) {
            selected = id
            load()
        } else if (changed && color != null && assetReady) {
            try {
                viewer?.applyColor(color)
                requestFrames()
            } catch (_: Exception) {
                assetReady = false
                onState(RenderState.ERROR)
            }
        }
        if (angle != degrees || zoom != scale) {
            angle = degrees
            zoom = scale
            requestFrames()
        }
    }

    private fun load() {
        val id = selected ?: return
        val model = viewer ?: return
        pending?.cancel()
        assetReady = false
        loading = false
        onState(RenderState.LOADING)
        pending = CoroutineScope(Dispatchers.Main).launch {
            try {
                val data = withContext(Dispatchers.IO) { context.assets.outfit(id) }
                model.loadModelGlb(data)
                checkNotNull(model.asset)
                shade?.let { model.applyColor(it) }
                model.animator?.updateBoneMatrices()
                assetReady = true
                loading = true
                requestFrames()
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                model.destroyModel()
                onState(RenderState.ERROR)
            }
        }
    }

    fun retry() = load()

    private fun requestFrames() {
        scheduler.removeFrameCallback(this)
        frames = 6
        if (viewer != null && isShown && windowVisibility == VISIBLE) scheduler.postFrameCallback(this)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (viewer != null) requestFrames()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        requestFrames()
    }

    override fun doFrame(frameTimeNanos: Long) {
        val model = viewer ?: return
        if (!isShown || windowVisibility != VISIBLE) return
        if (isAvailable && model.view.viewport.height > 0) {
            model.cameraFocalLength = 52f * zoom
            model.asset?.let { asset ->
                val transforms = model.engine.transformManager
                Matrix.setRotateM(matrix, 0, angle, 0f, 1f, 0f)
                Matrix.translateM(matrix, 0, 0f, -.8865f + (1f / zoom - 1f) * .47f, 0f)
                transforms.setTransform(transforms.getInstance(asset.root), matrix)
            }
            model.render(frameTimeNanos)
            if (loading && model.progress >= 1f) {
                loading = false
                onState(RenderState.READY)
                frames = 4
            }
            frames--
        }
        if (frames > 0 || loading) scheduler.postFrameCallback(this)
    }

    override fun onDetachedFromWindow() {
        scheduler.removeFrameCallback(this)
        assetReady = false
        pending?.cancel()
        viewer?.run {
            scene.indirectLight?.let { light ->
                scene.indirectLight = null
                engine.destroyIndirectLight(light)
            }
        }
        // ModelViewer's detach listener releases its own asset, swapchain, and engine.
        viewer = null
        super.onDetachedFromWindow()
    }
}
