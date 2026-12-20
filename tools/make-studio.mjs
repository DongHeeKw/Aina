// Original synthetic garments built from lofted profiles. All coordinates in millimetres.
import {mkdirSync, writeFileSync} from 'node:fs'
import {createHash} from 'node:crypto'
import {mannequin} from './mesh.mjs'

const {sin,cos,PI,abs} = Math
const mix = (a,b,t) => a + (b-a)*t
const step = (a,b,y) => Math.min(1, Math.max(0,(y-a)/(b-a)))
const bind = (lower,upper,a,b) => ([,y]) => [lower,upper,step(a,b,y)]

// Profiles specify successive heights, half width, half depth and optional centre offsets.
function profile(knots, warp = (p) => p) {
  return (a,y) => {
    let k = 1
    while (y > knots[k][0] && k < knots.length-1) k++
    const t = step(knots[k-1][0],knots[k][0],y)
    // Monotone Hermite splines give smooth cloth normals without overshooting the hem.
    const [rx,rz,x,z] = [1,2,3,4].map(i => {
      const value = at => knots[at][i] ?? 0
      const slope = at => (value(at+1)-value(at))/(knots[at+1][0]-knots[at][0])
      function tangent(at) {
        if (!at) return slope(0)
        if (at === knots.length-1) return slope(at-1)
        const a = slope(at-1), b = slope(at)
        return a*b <= 0 ? 0 : 2*a*b/(a+b)
      }
      const span = knots[k][0] - knots[k-1][0]
      return mix(value(k-1),value(k),t*t*(3-2*t)) +
        span*t*(1-t)*((1-t)*tangent(k-1) - t*tangent(k))
    })
    return warp([x + rx*sin(a),y,z + rz*cos(a)],a)
  }
}

function outfit(navy) {
  const {material,surface,finish} = mannequin()
  function loft(mat,bone,knots,warp,cols=40,rows=knots.length*2) {
    const f = profile(knots,warp)
    surface(mat,bone,cols,rows,(u,v) => {
      const i = v*(knots.length-1), k = Math.min(knots.length-2,Math.floor(i))
      return f((u-.5)*2*PI,mix(knots[k][0],knots[k+1][0],i-k))
    })
    return f
  }
  function oval(mat,bone,x,y,z,w,h,d,tilt=0) {
    surface(mat,bone,16,10,(u,v) => {
      const a = u*2*PI, b = (v-.5)*(PI-.006)
      return [x+w*cos(b)*sin(a)+tilt*sin(b),y+h*sin(b),z+d*cos(b)*cos(a)]
    })
  }
  const graphite = material('Graphite','393A3D',false,.69)
  const pants = material('Pleated trousers','46464a')
  const crease = material('Hem','35353b')
  const rubber = material('Rubber sole','c1bcaf',false)
  const leather = material('Sneaker','faf7ec',false,.62)
  const trim = material('Laces','ffffff')
  const fabric = material(navy?'Navy polo':'Cotton oxford',navy?'263957':'fff7e2')
  const edge = material('Folded fabric',navy?'1d2d4a':'eee1c8')
  const piping = material('Topstitch',navy?'ded8c3':'c9bca5')
  const buttons = material('Buttons',navy?'b5aa93':'957858',false,.42)

  loft(graphite,'head',[[1556,4,6,0,47],[1560,26,35,0,45],[1572,44,63,0,25],
    [1595,61,83,0,10],[1625,72,95,0,3],[1663,78,100,0,0],[1698,77,98,0,-4],
    [1724,71,89,0,-6],[1745,59,75,0,-7],[1761,41,52,0,-8],[1770,22,29,0,-8],[1773,.4,.5,0,-8]],undefined,56)
  loft(graphite,'neck',[[1440,83,76],[1500,59,58],[1558,49,51,0,-12],[1610,52,54,0,-14]])
  loft(graphite,'chest',[[1240,155,90],[1410,188,106],[1480,107,86],[1500,63,60]])

  for (const s of [-1,1]) {
    const side = s===1 ? '.L' : '.R'
    const leg = bind('lowerLeg'+side,'upperLeg'+side,455,585)
    const foot = 'foot'+side, hand = 'hand'+side
    const set = s*29
    const trouser = ([x,y,z],a) => {
      const w = sin(a*9+.004*y+s)*2.1 + cos(6*a-.002*y)*1.9 + sin(3*a+y*.035)*1.4
      const fold = 6*sin(y*.062+sin(a*2)*1.1+s)*step(270,125,y) +
        3.6*sin(y*.046-a*2)*step(142,10,abs(y-495))
      const pleat = 6.5*Math.exp(-65*(sin(a)-.08)**2)
      return [x+s*(fold+w)*sin(a),y+2*cos(3*a),z+(fold+w+pleat)*cos(a)+set*step(970,160,y)]
    }
    const shape = [[89,82,85,132,3],[96,85,87,132,4],[126,84,89,132,4],
      [148,87,86,132,5],[182,83,88,132,4],[253,85,89,129,0],[405,86,90,120,-1],
      [486,89,92,115,5],[545,91,100,110,6],[706,96,110,101,1],[817,99,108,94,0],
      [896,94,99,85,-2],[955,90,93,82,-4],[1007,88,90,79,0]]
    const trouserSurface = loft(pants,leg,shape.map(([y,rx,rz,x,z])=>[y,rx,rz,s*x,z]),
      (p,a) => trouser(p,s*a),48,62)
    surface(crease,leg,48,2,(u,v)=>{
      const a = 2*PI*u
      const [x,y,z] = trouserSurface(a,97+2*v)
      return [x+sin(a),y,z+cos(a)]
    })
    const shoe = ([x,y,z],a) => {
      const toe = z-37
      return [x+s*(132+toe*.13), y, z+set]
    }
    loft(rubber,foot,[[3,44,121,0,41],[6,58,134,0,42],[11,61,138,0,43],
      [29,60,137,0,43],[34,60,135,0,43],[37,56,132,0,43]],shoe)
    loft(leather,foot,[[34,59,134,0,42],[48,57,132,0,42],[61,54,121,0,35],
      [70,52,107,0,24],[89,51,80,0,2],[110,50,66,0,-5],[140,44,62,0,-7]],shoe)
    for(let i=0;i<4;i++) oval(trim,foot,s*(141-1.7*i),66+i*6,120+set-i*14,33,3,5)
    // Loose sleeves, articulated glove palms, four tapered fingers and a thumb.
    const arm = bind('lowerArm'+side,'upperArm'+side,1070,1200)
    const mirrored = knots => knots.map(([y,w,d,x,z])=>[y,w,d,s*x,z])
    loft(graphite,arm,mirrored([[849,25,34,279,51],[920,27,34,285,37],
      [1040,41,47,281,4],[1125,47,51,270,-13],[1240,51,54,253,-11],[1370,57,61,221,0]]))
    loft(graphite,hand,mirrored([[783,12,19,275,61],[803,19,35,280,60],
      [832,24,43,284,59],[852,24,39,284,55],[893,25,33,282,45]]))
    for(let i=0;i<4;i++){
      const y = [783,774,769,776][i], z = 32+i*17
      loft(graphite,hand,mirrored([[y-30,2,2,258,z+7],[y-26,7,7,261,z+6],
        [y-8,8,9,272,z+4],[y+20,9,10,279,z],[822,10,10,285,z]]),undefined,14)
    }
    oval(graphite,hand,266*s,828,95,13,42,14,12*s)
    const sleeve = mirrored([[958,48,54,286,26],[990,55,60,285,19],[1012,52,57,284,15],
      [1040,62,63,281,10],[1074,59,66,278,1],[1098,66,70,277,-8],[1123,62,64,274,-13],
      [1160,65,72,268,-14],[1210,68,80,254,-10],[1288,72,86,241,-5],[1360,75,93,226,0],
      [1400,74,91,217,0],[1434,66,78,207,0],[1459,50,57,193,0],[1477,25,38,176,0],[1482,8,11,164,0]])
    loft(fabric,arm,navy?sleeve.slice(8):sleeve,([x,y,z],a)=>{
      const rumple = 2*sin(y*.035+3*a)+sin(a*9)+4*cos(.065*y+2*sin(2*a))*step(1300,1070,y)
      return [x+rumple*sin(a),y+3.3*cos(a*2+s),z+rumple*cos(a)]
    },36,navy?22:49)
    const cuff = navy ? [[1190,68,80,259,-11],[1194,71,83,259,-11],[1222,72,85,253,-10],[1226,70,83,252,-10]]
      : [[943,50,53,285,31],[948,55,57,285,29],[987,59,65,285,18],[994,58,65,285,18],[998,53,61,285,17]]
    loft(edge,arm,mirrored(cuff))
    if(navy) loft(piping,arm,mirrored([[1199,72,85,258,-11],[1204,72,85,257,-11]]))
  }
  const trunk = bind('spine','chest',1140,1350)
  const bottom = navy ? 960 : 893
  const shirt = loft(fabric,trunk,[[bottom,217,150,0,-3],[bottom+10,216,149,0,-3],
    [1010,209,143],[1080,198,133],[1180,190,135],[1270,199,140],[1360,210,144],
    [1410,219,128],[1455,206,106],[1481,171,89],[1506,93,73],[1512,62,60]],
  ([x,y,z],a) => {
    const f = step(1460,990,y)
    const drape = (4.5*sin(a*10+.003*y)+1.9*cos(a*17+.005*y)+3*sin(7*a-.002*y))*(.4+f)
      + 4*cos(.04*y+4*sin(2*a))*step(120,0,abs(y-1070))
    return [x+drape*sin(a), y+step(998,bottom,y)*(19*sin(a)**2-5*cos(a*3)), z+drape*cos(a)]
  },72,54)
  function patch(mat,left,right,low,high,depth) {
    surface(mat,trunk,12,24,(u,v) => {
      const a = mix(left,right,u)
      const [x,y,z] = shirt(a,mix(low,high,v))
      return [x,y,z+depth+sin(PI*u)]
    })
  }
  patch(edge,-.078,.078,navy?1320:bottom,1480,3)
  for (const side of [-1,1]) patch(piping,.078*side-.003,.078*side+.003,navy?1320:bottom,1480,5)
  if(!navy) {
    patch(edge,.206,.747,1222,1345,6)
    patch(fabric,.217,.735,1224,1345,8)
    patch(edge,.2,.757,1335,1349,10)
  }
  for(let y=1410;y>=(navy?1320:bottom+28);y-=79) {
    oval(buttons,'chest',0,y,shirt(0,y)[2]+7,6.6,6.6,3)
  }
  loft(edge,'chest',[[1462,100,95],[1476,105,99],[1515,78,78],[1531,70,69],[1535,58,55]])
  for (const s of [-1,1]) {
    function collar(u,v) {
      const x = mix(mix(70,125,u),mix(6,85,u),v)
      const y = mix(mix(1397,1460,u),mix(1479,1528,u),v)
      const z = mix(mix(145,91,u),mix(113,35,u),v)+9*sin(u*PI)
      return [x*s,y,z]
    }
    surface(fabric,'chest',14,12,collar,s<0)
    if(navy) surface(piping,'chest',14,2,(u,v) => {
      const [x,y,z] = collar(u,.08+.065*v)
      return [x,y,z+1]
    },s<0)
  }
  return finish()
}

const dir = new URL('../assets/studio/', import.meta.url)
mkdirSync(dir,{recursive:true})
const manifest = {schemaVersion:1, rigVersion:'aina-rig-v1', pipelineVersion:1,
  kind:'APPROXIMATE_3D', licenseRef:'demo-owned', sourceRevision:1, inferredGeometry:true}
for (const n of [1,2]) {
  const name = 'demo-outfit-0' + n
  const bytes = outfit(n===2)
  manifest[name] = {sourceId:'demo-top-00'+n, byteLength:bytes.length,
    sha256:createHash('sha256').update(bytes).digest('hex')}
  writeFileSync(new URL(name+'.glb',dir),bytes)
}
writeFileSync(new URL('manifest.json',dir),JSON.stringify(manifest,null,2)+'\n')
