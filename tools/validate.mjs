// Install gltf-validator as a development tool before running this optional full check.
import {readFileSync} from 'node:fs'
import validator from 'gltf-validator'
for (const n of [1,2]) {
  const name = 'demo-outfit-0' + n + '.glb'
  const data = readFileSync(new URL('../assets/studio/' + name, import.meta.url))
  const {info, issues} = await validator.validateBytes(data)
  console.log(name, info.totalTriangleCount, 'triangles', issues.numErrors, 'errors', issues.numWarnings, 'warnings')
  if (issues.numErrors || issues.numWarnings) {
    console.error(issues.messages.slice(0,5))
    process.exitCode = 1
  }
}
