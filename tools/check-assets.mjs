import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import {createHash} from 'node:crypto'

const read = path => readFileSync(new URL('../' + path, import.meta.url))
const catalog = JSON.parse(read('contracts/fixtures/catalog-demo.json'))
const manifest = JSON.parse(read('assets/studio/manifest.json'))
for (const {variants} of catalog.products) {
  const {assetId} = variants[0]
  const glb = read('assets/studio/' + assetId + '.glb')
  assert.equal(manifest[assetId].sha256, createHash('sha256').update(glb).digest('hex'))
  assert.equal(manifest[assetId].byteLength, glb.length)
  const scene = JSON.parse(glb.subarray(20, 20 + glb.readUInt32LE(12)))
  assert.equal(scene.skins[0].joints.length, 18)
  assert.ok(scene.meshes.every(m => m.primitives[0].attributes.WEIGHTS_0 !== undefined))
  assert.ok([...scene.buffers, ...scene.images].every(item => !item.uri))
  console.log(assetId, glb.length)
}
