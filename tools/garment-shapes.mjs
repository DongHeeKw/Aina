// No images, downloads or customer data. Generate isolated product silhouettes
// with different proportions, viewpoints, pixel grids and boundary noise.
import { randomSource } from './train-network.mjs'

const random = randomSource(17035)
const grid = 8

// x is signed horizontal distance from center, y runs from neck to hem.
// Class order matches GarmentPhotoModel.categories.
function silhouette(label) {
    switch (label) {
        case 0: { // Top with short or extended sleeves and a round or V neck.
            const torso = random(.46, .74)
            const sleeve = random(.29, .84)
            const neck = random(.13, .28)
            const taper = random(-.08, .10)
            const width = random(1.02, 1.62)
            return [width, (x, y) => {
                const u = Math.abs(x)
                if (y < .12 * Math.max(0, 1-u/neck) || y < .28*(u-torso)) return false
                return u < torso + taper*y || (y < sleeve && u < 1 && u > torso-.16 + .24*y)
            }]
        }
        case 1: { // Two legs, including shorts and wide cuffs.
            const shorts = random() < .36
            const split = shorts ? random(.39,.70) : random(.18,.38)
            const gap = random(.055,.30)
            const cuff = random(.61,1.08)
            return [shorts ? random(.85,1.40) : random(.35,.73), (x, y) => {
                const u = Math.abs(x)
                const leg = Math.max(0,(y-split)/(1-split))
                return u <= .94 + (cuff-.94)*leg && (y < split || u > .045+gap*leg)
            }]
        }
        case 2: { // One-piece dress with fitted waist and flared hem.
            const waist = random(.29,.49)
            const slim = random(.32,.55)
            const shoulder = random(.50,.95)
            const sleeve = random(.10,.23)
            return [random(.46,.91), (x, y) => {
                const u = Math.abs(x)
                if (y < .08 - u*.5) return false
                if (y <= sleeve) return u < shoulder && y > (u-.55)*.16
                if (y < waist) return u < slim+.25*(waist-y)
                return u < slim+(1-slim)*(y-waist)/(1-waist)
            }]
        }
        case 3: { // Single shoe, side profile.
            const heel = random(-.59,-.03)
            const toe = random(.48,.72)
            return [random(1.65,3.05), (x,y) => {
                const upper = x < heel ? .08*(Math.cos(9*x)+1) : toe*Math.min(1,(x-heel)*1.15)
                return y >= upper && x > -1+.15*(1-y) && x < 1-.38*Math.abs(y-.84)
            }]
        }
        case 4: { // Handbag with a loop handle above the body.
            const top = random(.25,.50)
            const handle = random(.34,.65)
            const taper = random(-.23,.21)
            return [random(.69,1.43), (x,y) => {
                if (y >= top) return Math.abs(x) < .92 + taper*(y-top)
                const radius = (x/handle)**2 + ((y-top)/top)**2
                return radius <= 1 && radius >= .48
            }]
        }
        default: { // Unknown objects: rectangular, elliptical, tapered or irregular.
            const kind = Math.floor(random(0,5))
            const wobble = random(4,18)
            const size = random(.15,.80)
            return [random(.35,2.8), (x,y) => {
                if (kind === 0) return true
                if (kind === 1) return x*x + (y*2-1)**2 < 1
                if (kind === 2) return Math.abs(x) < size + (1-size)*y
                if (kind === 3) return Math.abs(x) < .72 + .25*Math.sin(wobble*y)
                return Math.abs(x) < .7 || y > size
            }]
        }
    }
}

export function syntheticExample() {
    const label = Math.min(5, Math.floor(random(0,7)))
    const [aspect, inside] = silhouette(label)
    const size = Math.floor(random(18,46))
    const w = Math.round(size*Math.min(1,aspect))
    const h = Math.round(size/Math.max(1,aspect))
    const stride = w+10
    const tilt = random(-.095,.095)
    const mirror = random() < .5 ? 1 : -1
    const holes = random(0,.045)
    const points = []
    let left = stride, right = 0, top = h+10, bottom = 0
    for (let y = 0; y < h; y++) {
        for (let x = 0; x < w; x++) {
            if (!inside(mirror*((2*x+1)/w-1), (y+.5)/h) || random() < holes) continue
            const i = 5 + x + Math.round(tilt*(y-h/2))
            const j = 5 + y - Math.round(tilt*(x-w/2))
            points.push(i+j*stride)
            left = Math.min(left,i)
            right = Math.max(right,i)
            top = Math.min(top,j)
            bottom = Math.max(bottom,j)
        }
    }
    const width = right-left+1, height = bottom-top+1
    const mask = new Uint8Array(width*height)
    for (const p of points) mask[(p%stride-left) + (Math.floor(p/stride)-top)*width] = 1
    const features = new Float64Array(grid*grid+2+16)
    let filled = 0
    // Sample each cell at sixteen points, for consistent features at small scales.
    for (let y = 0; y < 32; y++) {
        for (let x = 0; x < 32; x++) {
            const index = Math.floor((y+.5)*height/32)*width + Math.floor((x+.5)*width/32)
            if (mask[index]) {
                features[(y>>2)*grid+(x>>2)] += 1/16
                filled++
            }
        }
    }
    features[64] = Math.log(width/height)*2
    features[65] = filled/512-1
    return [features, label]
}
