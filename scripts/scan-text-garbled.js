const fs = require('fs')
const path = require('path')

const rootDir = path.resolve(__dirname, '..')
const excludedDirs = new Set(['.git', 'node_modules', 'dist', 'target'])
const maxFindingsPerFile = Number(process.env.MAX_FINDINGS_PER_FILE || 20)

const textExtensions = new Set([
  '.bat',
  '.cjs',
  '.css',
  '.csv',
  '.html',
  '.java',
  '.js',
  '.json',
  '.less',
  '.md',
  '.mjs',
  '.properties',
  '.ps1',
  '.scss',
  '.sql',
  '.ts',
  '.tsx',
  '.txt',
  '.vue',
  '.xml',
  '.yaml',
  '.yml',
])

const garbledPatterns = [
  { name: 'replacement-character', regex: new RegExp('\\uFFFD', 'g') },
  { name: 'gbk-replacement', regex: new RegExp('\\u951F', 'g') },
  { name: 'latin1-mojibake', regex: new RegExp('(?:\\u00C3.|\\u00C2.|\\u00E2\\u20AC.|\\u00E2\\u20AC\\u2122|\\u00E2\\u20AC\\u0153|\\u00E2\\u20AC\\uFFFD|\\u00E2\\u20AC\\u00A6|\\u00EF\\u00BF\\u00BD)', 'g') },
  { name: 'cjk-mojibake', regex: new RegExp('(?:\\u9225|\\u9286|\\u4E63|\\u95BA|\\u95B8|\\u95C2|\\u7ECB|\\u7F01|\\u9428|\\u9422|\\u935A|\\u9366|\\u6D60|\\u59AB|\\u6960|\\u6D94|\\u8FA9\\u721C)', 'g') },
  { name: 'question-mark-run', regex: /\?{3,}/g },
]

function shouldScanFile(filePath) {
  const ext = path.extname(filePath).toLowerCase()
  if (textExtensions.has(ext)) return true
  const base = path.basename(filePath).toLowerCase()
  return ['readme', 'license', 'dockerfile'].includes(base)
}

function walk(dir, files = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (entry.isDirectory()) {
      if (!excludedDirs.has(entry.name)) {
        walk(path.join(dir, entry.name), files)
      }
      continue
    }

    if (entry.isFile()) {
      const filePath = path.join(dir, entry.name)
      if (shouldScanFile(filePath)) {
        files.push(filePath)
      }
    }
  }
  return files
}

function lineColumnFromIndex(text, index) {
  const prefix = text.slice(0, index)
  const lines = prefix.split(/\r\n|\n|\r/)
  return {
    line: lines.length,
    column: lines[lines.length - 1].length + 1,
  }
}

function excerptLine(text, lineNumber) {
  const lines = text.split(/\r\n|\n|\r/)
  return (lines[lineNumber - 1] || '').trim().slice(0, 160)
}

function scanFile(filePath) {
  const buffer = fs.readFileSync(filePath)
  if (buffer.includes(0)) return []

  const text = buffer.toString('utf8')
  const findings = []

  for (const pattern of garbledPatterns) {
    pattern.regex.lastIndex = 0
    let match
    while ((match = pattern.regex.exec(text)) !== null) {
      const location = lineColumnFromIndex(text, match.index)
      findings.push({
        type: pattern.name,
        token: match[0],
        line: location.line,
        column: location.column,
        excerpt: excerptLine(text, location.line),
      })

      if (findings.length >= maxFindingsPerFile) {
        return findings
      }
    }
  }

  return findings.sort((a, b) => a.line - b.line || a.column - b.column)
}

const files = walk(rootDir).sort()
const results = []

for (const file of files) {
  const findings = scanFile(file)
  if (findings.length > 0) {
    results.push({
      file: path.relative(rootDir, file).replace(/\\/g, '/'),
      findings,
    })
  }
}

const totalFindings = results.reduce((sum, result) => sum + result.findings.length, 0)

console.log(`Text garbled scan: ${results.length > 0 ? 'failed' : 'passed'}`)
console.log(`Root: ${rootDir}`)
console.log(`Summary: ${files.length} files scanned, ${results.length} files with findings, ${totalFindings} findings`)
console.log('Excluded directories: node_modules, dist, target, .git')

if (results.length > 0) {
  console.log('Files requiring manual review:')
  for (const result of results) {
    console.log(`- ${result.file} (${result.findings.length}${result.findings.length === maxFindingsPerFile ? '+' : ''} findings)`)
    for (const finding of result.findings) {
      console.log(
        `  line ${finding.line}, col ${finding.column}: ${finding.type} "${finding.token}" :: ${finding.excerpt}`
      )
    }
  }
  console.log('Next: verify each listed item in the real UI or rendered document, then fix source text or record it in the QA audit.')
  process.exit(1)
}
