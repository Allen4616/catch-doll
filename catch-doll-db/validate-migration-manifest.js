const fs = require('fs')
const path = require('path')
const crypto = require('crypto')

const baseDir = __dirname
const manifestPath = path.join(baseDir, 'migration-manifest.json')
const jsonMode = process.argv.includes('--json')
const manifest = JSON.parse(fs.readFileSync(manifestPath, 'utf8'))
const failures = []
const rows = []

if (!Array.isArray(manifest.scripts) || manifest.scripts.length === 0) {
  failures.push('migration-manifest.json must contain at least one script')
}

const seenOrders = new Set()
const seenFiles = new Set()

for (const [index, script] of manifest.scripts.entries()) {
  const label = script.file || `script at index ${index}`
  const row = {
    order: script.order,
    file: script.file || '(missing file name)',
    type: script.type || '-',
    expectedChecksum: script.sha256 || '(missing checksum)',
    actualChecksum: '-',
    status: 'ok',
  }

  if (script.order !== index + 1) {
    failures.push(`${label} has non-contiguous order ${script.order}; expected ${index + 1}`)
    row.status = 'invalid-order'
  }

  if (!script.file || path.basename(script.file) !== script.file || !script.file.endsWith('.sql')) {
    failures.push(`Invalid script file name: ${script.file}`)
    row.status = 'invalid-file'
  }

  if (seenOrders.has(script.order)) {
    failures.push(`Duplicate migration order: ${script.order}`)
    row.status = 'duplicate-order'
  }

  if (seenFiles.has(script.file)) {
    failures.push(`Duplicate migration file: ${script.file}`)
    row.status = 'duplicate-file'
  }

  seenOrders.add(script.order)
  seenFiles.add(script.file)

  const scriptPath = path.join(baseDir, script.file)
  if (!fs.existsSync(scriptPath)) {
    failures.push(`Migration script missing: ${script.file}`)
    row.status = 'missing-file'
  } else {
    const actualHash = crypto
      .createHash('sha256')
      .update(fs.readFileSync(scriptPath))
      .digest('hex')
      .toUpperCase()

    row.actualChecksum = actualHash

    if (actualHash !== script.sha256) {
      failures.push(`Hash mismatch for ${script.file}: expected ${script.sha256}, got ${actualHash}`)
      row.status = 'checksum-mismatch'
    }
  }

  rows.push(row)
}

const sqlFiles = fs.readdirSync(baseDir).filter((file) => file.endsWith('.sql')).sort()
const unmanagedFiles = sqlFiles.filter((file) => !seenFiles.has(file))

if (unmanagedFiles.length > 0) {
  failures.push(`SQL files missing from migration-manifest.json: ${unmanagedFiles.join(', ')}`)
}

const status = failures.length > 0 ? 'failed' : 'passed'
const nextActions = {
  pm: failures.length > 0
    ? '迁移门禁未通过，需先修复脚本清单、顺序或 checksum 后再进入集成测试。'
    : '迁移门禁通过，可进入后端测试和预发库演练。',
  developer: failures.length > 0
    ? '查看 Failed 列表，修复缺失文件、重复顺序、未登记 SQL 或 checksum 不一致。'
    : '新增 SQL 时继续追加 manifest，不修改已发布脚本内容。',
  qa: '复现命令：node catch-doll-db/validate-migration-manifest.js；机器输出：node catch-doll-db/validate-migration-manifest.js --json。'
}

const payload = {
  status,
  manifest: path.relative(process.cwd(), manifestPath),
  summary: {
    checked: rows.length,
    failed: failures.length,
    unmanaged: unmanagedFiles.length,
  },
  scripts: rows,
  unmanagedFiles,
  failures,
  nextActions,
}

if (jsonMode) {
  console.log(JSON.stringify(payload, null, 2))
} else {
  console.log(`Migration check: ${status}`)
  console.log(`Manifest: ${payload.manifest}`)
  console.log(`Summary: ${rows.length} checked, ${failures.length} failed, ${unmanagedFiles.length} unmanaged`)
  console.log(`PM summary: ${nextActions.pm}`)
  console.log(`Developer action: ${nextActions.developer}`)
  console.log(`QA command: ${nextActions.qa}`)
  console.log('Script order:')
  for (const row of rows) {
    const expected = row.expectedChecksum.length > 16 ? `${row.expectedChecksum.slice(0, 12)}...` : row.expectedChecksum
    const actual = row.actualChecksum.length > 16 ? `${row.actualChecksum.slice(0, 12)}...` : row.actualChecksum
    console.log(
      `- ${String(row.order).padStart(2, '0')} ${row.file} [${row.type}] status=${row.status} checksum expected=${expected} actual=${actual}`
    )
  }

  console.log(`Missing/unmanaged SQL files: ${unmanagedFiles.length > 0 ? unmanagedFiles.join(', ') : 'none'}`)
}

if (failures.length > 0) {
  if (!jsonMode) {
    console.error('Failed:')
    for (const failure of failures) {
      console.error(`- ${failure}`)
    }
    console.error('Next: fix missing files/order/checksum, or update migration-manifest.json only after confirming script changes are intentional.')
  }
  process.exit(1)
}
