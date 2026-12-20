// Fashion-MNIST (Zalando SE, MIT). Read only the official training split.
// The APK contains weights and attribution. Neither input file is bundled.
import { createHash } from 'node:crypto'
import { readFileSync } from 'node:fs'
import { join } from 'node:path'
import { gunzipSync } from 'node:zlib'
import { exportModel, randomSource, train } from './train-network.mjs'
import { syntheticExample } from './garment-shapes.mjs'

function trainingFile(name, digest) {
    const file = readFileSync(join(process.argv[2], name))
    if (createHash('md5').update(file).digest('hex') !== digest) throw Error('Unexpected training input ' + name)
    return gunzipSync(file)
}

const images = trainingFile('train-images-idx3-ubyte.gz', '8d4fb7e6c68d591d4c3dfef9ec88bf0d')
const labels = trainingFile('train-labels-idx1-ubyte.gz', '25c81989df183df01b3e8a0aad5dffbe')
const count = labels.readUInt32BE(4)
const random = randomSource(942503)
const order = Uint32Array.from({length: count}, (_, i) => i)
// Top, bottom, dress, footwear, bag, unknown, outerwear.
const classes = [0, 1, 0, 2, 6, 3, 0, 3, 4, 3]
const side = 32
const crop = new Int16Array(side * side)
const patch = new Int16Array(side * side)

function article(index) {
    const base = 16 + index * 784
    // Small rotations, flips, changing contrast and edges lost to the backdrop.
    const tilt = random(-.105, .105)
    const flip = random() < .5 ? 1 : -1
    const threshold = random(4, 23)
    const contrast = random(.42, 1.2)
    let left = 32, top = 32, right = 0, bottom = 0
    crop.fill(-1)
    for (let y = 0; y < 28; y++) {
        for (let x = 0; x < 28; x++) {
            const intensity = images[base + y*28 + x]
            if (intensity < threshold) continue
            const u = (flip > 0 ? x : 27-x) + 2 + Math.round((y-13.5)*tilt)
            const v = y + 2 - flip*Math.round((x-13.5)*tilt)
            crop[v*side + u] = intensity * contrast
            left = Math.min(left, u)
            top = Math.min(top, v)
            right = Math.max(right, u)
            bottom = Math.max(bottom, v)
        }
    }
    if (right <= left || bottom <= top) return syntheticExample()
    const width = right-left+1, height = bottom-top+1
    const features = new Float64Array(82)
    let filled = 0
    for (let y = 0; y < side; y++) {
        const row = (top + ((2*y+1)*height >> 6))*side + left
        for (let x = 0; x < side; x++) {
            const value = crop[row + ((2*x+1)*width >> 6)]
            patch[y*side+x] = value
            if (value < 0) continue
            features[(y>>2)*8+(x>>2)] += 1/16
            filled++
        }
    }
    features[64] = Math.log(width/height)*2
    features[65] = filled/512-1
    // Interior edges help with seams and open coats. Randomly omit the channel
    // so flat, low-contrast garments can still be recognized from their outline.
    if (random() > .22) {
        for (let y = 1; y < 31; y++) for (let x = 1; x < 31; x++) {
            const i = y*side+x
            if (patch[i] < 0) continue
            const dx = Math.min(patch[i-1],patch[i+1]) < 0 ? 0 : Math.abs(patch[i-1]-patch[i+1])
            const dy = Math.min(patch[i-32],patch[i+32]) < 0 ? 0 : Math.abs(patch[i-32]-patch[i+32])
            features[66+(y>>3)*4+(x>>3)] += Math.min(64, dx+dy)/2048
        }
    }
    return [features, classes[labels[8+index]]]
}

let cursor = count, step = 0
function example() {
    if (++step % 6 === 0) return syntheticExample()
    if (cursor === count) {
        for (let i = count-1; i > 0; i--) {
            const j = Math.floor(random(0, i+1))
            const tmp = order[i]
            order[i] = order[j]
            order[j] = tmp
        }
        cursor = 0
    }
    return article(order[cursor++])
}
const weights = train({ random, example, inputs: 82, hidden: 32, classes: 7, epochs: 6, samples: count*6/5 })
exportModel(new URL('../apps/android/core/domain/src/main/kotlin/dev/aina/domain/GarmentWeights.kt', import.meta.url),
    'dev.aina.domain', 'GarmentWeights', 'tools/train-garment.mjs', weights)
