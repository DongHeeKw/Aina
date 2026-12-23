package dev.aina.app

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dev.aina.data.openWardrobe
import dev.aina.data.readCatalog
import dev.aina.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AinaApplication : Application() {
    val wardrobe: Wardrobe by lazy { openWardrobe(this) }
    val catalog by lazy { readCatalog(assets) }
}

class MainActivity : ComponentActivity() {
    private val studio by viewModels<StudioModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) receive(intent)
        setContent { Studio(studio) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
            val subject = intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)?.toString()
            if (studio.panel != Panel.EDITOR) {
                studio.review(text, subject)
                return
            }
            val share = shoppingShare(text, subject)
            val link = share?.url ?: normalize(text)
            if (link == null) {
                Toast.makeText(this, R.string.invalid, Toast.LENGTH_LONG).show()
            } else if (link != studio.suggestedLink) {
                studio.incomingLink = listOfNotNull(share?.title, link, share?.sizeTable)
                    .filter(String::isNotBlank).joinToString("\n")
            }
        }
    }
}

enum class Panel { WARDROBE, LINK, REVIEW, EDITOR }

class StudioModel(app: Application, private val state: SavedStateHandle) : AndroidViewModel(app) {
    private val services = app as AinaApplication
    private val catalog = services.catalog
    private val wardrobe = services.wardrobe
    val shirts = catalog.shirts
    val saved = wardrobe.savedVariants.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val pieces = wardrobe.pieces.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    var inStudio by mutableStateOf(state.get<Boolean>("inStudio") ?: false)
        private set
    fun showStudio(show: Boolean) {
        inStudio = show
        state["inStudio"] = show
    }
    var draft by mutableStateOf<Piece?>(null)
        private set
    var suggestedLink by mutableStateOf("")
        private set
    var sharedProduct by mutableStateOf<ShoppingShare?>(null)
        private set
    var incomingLink by mutableStateOf<String?>(null)
    var saving by mutableStateOf(false)
        private set
    var look by mutableStateOf(catalog.restoreLook(state["chosen"]) ?: Look(shirts.first()))
        private set
    val selected get() = look.shirt
    var panel by mutableStateOf(state.get<Panel>("panel")?.takeUnless { it == Panel.EDITOR })
        private set
    var item by mutableStateOf(find(state["item"]) ?: selected)
        private set
    var message by mutableIntStateOf(0)
        private set
    var failed by mutableStateOf(false)

    init {
        viewModelScope.launch {
            val previous = wardrobe.savedVariants.first().firstOrNull()
            if (!state.contains("chosen")) select(catalog.restoreLook(previous) ?: look)
        }
    }

    private fun find(id: String?) = shirts.find { it.variant == id }

    fun restoreLook(key: String) = catalog.restoreLook(key)

    fun select(choice: Look) {
        look = choice
        state["chosen"] = choice.key
    }

    fun open(next: Panel?, shirt: Shirt = selected) {
        incomingLink = null
        if (next != Panel.EDITOR) {
            draft = null
            suggestedLink = ""
            sharedProduct = null
        }
        panel = next
        state["panel"] = next
        item = shirt
        state["item"] = shirt.variant
        message = 0
    }

    fun review(text: String?, subject: String? = null) {
        when (val result = catalog.review(text)) {
            is Import.Review -> open(Panel.REVIEW, result.shirt)
            Import.Invalid -> { open(Panel.LINK); message = R.string.invalid }
            Import.Unsupported -> {
                val share = shoppingShare(text, subject)
                edit(link = share?.url ?: normalize(text).orEmpty())
                sharedProduct = share
            }
        }
    }

    fun edit(piece: Piece? = null, link: String = "") {
        draft = piece
        sharedProduct = null
        suggestedLink = link
        open(Panel.EDITOR)
    }

    fun store(piece: Piece) {
        if (saving) return
        saving = true
        change {
            try {
                wardrobe.put(piece)
                if (panel == Panel.EDITOR) open(Panel.WARDROBE)
            } finally {
                saving = false
            }
        }
    }

    fun removePiece(id: String) = change {
        wardrobe.deletePiece(id)
        open(Panel.WARDROBE)
    }

    fun preview(shirt: Shirt, shade: Shade? = null) {
        select(Look(shirt, shade))
        showStudio(true)
        open(null)
    }

    private fun change(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                failed = true
            }
        }
    }

    fun save(shirt: Shirt, shade: Shade? = null) = change { wardrobe.save(shirt, shade) }
    fun remove(key: String) = change { wardrobe.remove(key) }
    fun clear() = change { wardrobe.clear() }
}
