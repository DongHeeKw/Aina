// Small GLB writer for the original Aina sample wardrobe. Author in mm, export Y-up metres.
import {crc32, deflateSync} from 'node:zlib'

function u32(n, big = false) {
  const b = Buffer.alloc(4)
  if (big) b.writeUInt32BE(n)
  else b.writeUInt32LE(n)
  return b
}

function weave() {
  function chunk(name, data) {
    const bytes = Buffer.concat([Buffer.from(name), data])
    return Buffer.concat([u32(data.length, true), bytes, u32(crc32(bytes), true)])
  }
  const size = 64
  const pixels = Buffer.alloc(size * (size + 1))
  for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) {
    pixels[y * (size + 1) + x + 1] = 235 + 9 * ((x + y) % 2) + ((x * 391 + y * 47 + x * y) % 12)
  }
  const header = Buffer.concat([u32(size, true), u32(size, true), Buffer.from([8, 0, 0, 0, 0])])
  return Buffer.concat([Buffer.from('89504e470d0a1a0a', 'hex'), chunk('IHDR', header),
    chunk('IDAT', deflateSync(pixels)), chunk('IEND', Buffer.alloc(0))])
}

const sub = (a,b) => a.map((x,i) => x - b[i])
const cross = ([x,y,z],[u,v,w]) => [y*w-z*v, z*u-x*w, x*v-y*u]
const normalize = a => a.map(x => x / (Math.hypot(...a) || 1))
const metres = a => a.map(x => x / 1000)
const linear = hex => hex.match(/../g).map(x => (parseInt(x,16) / 255) ** 2.2)

export function mannequin() {
  const nodes = [], meshes = [], materials = [], accessors = [], bufferViews = [], parts = []
  const positions = [], joints = [], groups = new Map()
  let offset = 0
  function bytes(b) {
    const pos = offset
    const padding = Buffer.alloc((-b.length) & 3)
    parts.push(b, padding)
    offset += b.length + padding.length
    return bufferViews.push({buffer:0, byteOffset:pos, byteLength:b.length}) - 1
  }
  function values(data, type, componentType = 5126, bounds = false) {
    const size = {SCALAR:1, VEC2:2, VEC3:3, VEC4:4, MAT4:16}[type]
    const ctor = {5126:Float32Array, 5123:Uint16Array, 5121:Uint8Array}[componentType]
    const bufferView = bytes(Buffer.from(new ctor(data).buffer))
    if (type !== "MAT4") bufferViews[bufferView].target = type === "SCALAR" ? 34963 : 34962
    const entry = {bufferView, type, componentType, count:data.length / size}
    if (bounds) {
      entry.min = Array(size).fill(Infinity)
      entry.max = Array(size).fill(-Infinity)
      data.forEach((v,i) => {
        const j = i % size
        entry.min[j] = Math.min(entry.min[j],v)
        entry.max[j] = Math.max(entry.max[j],v)
      })
    }
    return accessors.push(entry) - 1
  }

  function joint(name, parent, position) {
    const id = nodes.length
    positions.push(position)
    nodes.push({name, translation:metres(parent == null ? position : sub(position,positions[parent]))})
    if (parent != null) (nodes[parent].children ??= []).push(id)
    joints.push(id)
    return id
  }
  const root = joint('root', null, [0,0,0])
  const hips = joint('hips', root, [0,932,0])
  const spine = joint('spine', hips, [0,1110,0])
  const chest = joint('chest', spine, [0,1330,0])
  const neck = joint('neck', chest, [0,1500,0])
  joint('head', neck, [0,1575,5])
  for (const side of [-1,1]) {
    const s = side === 1 ? '.L' : '.R'
    const arm = joint('upperArm'+s, chest, [190*side,1430,0])
    const elbow = joint('lowerArm'+s, arm, [267*side,1140,-20])
    joint('hand'+s, elbow, [287*side,893,42])
    const leg = joint('upperLeg'+s, hips, [91*side,932,0])
    const knee = joint('lowerLeg'+s, leg, [111*side,515,12])
    joint('foot'+s, knee, [129*side,103,0])
  }

  function material(name, color, fabric = true, roughness = .87) {
    const pbr = {baseColorFactor:[...linear(color),1], metallicFactor:0, roughnessFactor:roughness}
    if (fabric) pbr.baseColorTexture = {index:0}
    return materials.push({name, pbrMetallicRoughness:pbr, doubleSided:true}) - 1
  }

  // Tessellate a surface and share one draw primitive per material.
  function surface(mat, binding, cols, rows, point, flip = false) {
    if (!groups.has(mat)) groups.set(mat,{p:[],n:[],uv:[],j:[],w:[],indices:[]})
    const {p,n,uv,j,w,indices} = groups.get(mat)
    const index = p.length / 3
    const clamp = t => Math.max(0,Math.min(1,t))
    for (let r = 0; r <= rows; r++) for (let c = 0; c <= cols; c++) {
      const u = c / cols, v = r / rows
      const xyz = point(u,v)
      const du = sub(point(clamp(u+.0001),v),point(clamp(u-.0001),v))
      const dv = sub(point(u,clamp(v+.0001)),point(u,clamp(v-.0001)))
      const normal = normalize(flip ? cross(dv,du) : cross(du,dv))
      if (Math.hypot(...normal) < .99) throw Error('Degenerate ' + materials[mat].name)
      p.push(...metres(xyz))
      n.push(...normal)
      uv.push(u*4, v*3)
      const [bone, second, weight] = typeof binding === 'function' ? binding(xyz) : [binding, null, 0]
      j.push(weight === 1 ? 0 : nodes.findIndex(x => x.name === bone), weight ? nodes.findIndex(x => x.name === second) : 0, 0, 0)
      w.push(1-weight, weight, 0, 0)
      if (r && c) {
        const i = index + r*(cols+1)+c
        const a = i-cols-2, b = a+1, d = i-1
        if (flip) indices.push(a,d,b, d,i,b)
        else indices.push(a,b,d, d,b,i)
      }
    }
  }

  function finish() {
    const inverse = positions.flatMap(pos => [1,0,0,0, 0,1,0,0, 0,0,1,0, ...metres(pos).map(x=>-x),1])
    const skin = {name:'aina-rig-v1',skeleton:root,joints,inverseBindMatrices:values(inverse,'MAT4')}
    const scene = {nodes:[root]}
    for (const [material,g] of groups) {
      const name = materials[material].name
      const attributes = {
        POSITION:values(g.p,'VEC3',5126,true), NORMAL:values(g.n,'VEC3'),
        JOINTS_0:values(g.j,'VEC4',5121), WEIGHTS_0:values(g.w,'VEC4')
      }
      if (materials[material].pbrMetallicRoughness.baseColorTexture) attributes.TEXCOORD_0 = values(g.uv,'VEC2')
      if (g.p.length / 3 >= 65535 || g.j.includes(-1)) throw Error(name)
      const primitive = {attributes, material, indices:values(g.indices,'SCALAR',5123)}
      scene.nodes.push(nodes.push({name, mesh:meshes.length, skin:0}) - 1)
      meshes.push({name, primitives:[primitive]})
    }
    const images = [{bufferView:bytes(weave()),mimeType:'image/png'}]
    const gltf = {asset:{version:'2.0',generator:'Aina studio 1'}, scene:0, scenes:[scene],
      nodes, skins:[skin], meshes, materials, images, textures:[{source:0}], accessors, bufferViews,
      buffers:[{byteLength:offset}]}
    const json = Buffer.from(JSON.stringify(gltf))
    const space = Buffer.alloc((-json.length)&3,32)
    const length = json.length + space.length
    return Buffer.concat([Buffer.from('glTF'),u32(2),u32(28+length+offset),u32(length),
      Buffer.from('JSON'),json,space,u32(offset),Buffer.from('BIN\0'),...parts])
  }
  return {material, surface, finish}
}
