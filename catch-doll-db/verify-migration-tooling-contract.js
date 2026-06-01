const { execFileSync } = require('child_process')
const path = require('path')

const dbRoot = __dirname
const validator = path.join(dbRoot, 'validate-migration-manifest.js')

const textOutput = execFileSync(process.execPath, [validator], { cwd: dbRoot, encoding: 'utf8' })
const jsonOutput = execFileSync(process.execPath, [validator, '--json'], { cwd: dbRoot, encoding: 'utf8' })
const readme = require('fs').readFileSync(path.join(dbRoot, 'README.md'), 'utf8')

let payload
try {
  payload = JSON.parse(jsonOutput)
} catch (error) {
  console.error(`FAIL --json output is valid JSON: ${error.message}`)
  process.exit(1)
}

const checks = [
  {
    name: 'validator exposes PM/developer/QA summaries',
    pass: ['PM summary:', 'Developer action:', 'QA command:'].every((token) => textOutput.includes(token))
  },
  {
    name: 'validator supports machine readable JSON output',
    pass: payload.status === 'passed' &&
      Array.isArray(payload.scripts) &&
      Array.isArray(payload.failures) &&
      Array.isArray(payload.unmanagedFiles) &&
      payload.summary?.checked === payload.scripts.length
  },
  {
    name: 'JSON output includes checksums and next actions',
    pass: payload.scripts.every((script) => script.file && script.expectedChecksum && script.actualChecksum && script.status) &&
      payload.nextActions?.pm &&
      payload.nextActions?.developer &&
      payload.nextActions?.qa
  },
  {
    name: 'README documents repeatable migration gate and limits',
    pass: [
      '迁移工具化门禁',
      'PM 看结论',
      '开发看失败脚本',
      '测试看复现命令',
      '当前不直接连接生产库执行迁移'
    ].every((token) => readme.includes(token))
  }
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  for (const failure of failures) {
    console.error(`FAIL ${failure.name}`)
  }
  process.exit(1)
}

console.log(`Validated ${checks.length} migration tooling contract checks.`)
