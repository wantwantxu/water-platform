import fs from 'node:fs'
import path from 'node:path'
import { createHash } from 'node:crypto'
import { spawnSync } from 'node:child_process'

const root = path.resolve(path.dirname(new URL(import.meta.url).pathname.replace(/^\/(?:[A-Za-z]:)/, '$1')), '..')
const casesPath = process.argv[2] ? path.resolve(process.argv[2]) : path.join(root, 'test-reports', 'functional-action-cases.json')
const outputPath = process.argv[3] ? path.resolve(process.argv[3]) : path.join(root, 'test-reports', 'functional-action-results.json')
const baseUrl = process.env.WATER_BASE_URL || 'http://127.0.0.1:15010'
const username = process.env.WATER_USERNAME || 'admin'
const password = process.env.WATER_PASSWORD || 'admin123'
const requestTimeoutMs = Number(process.env.WATER_REQUEST_TIMEOUT_MS || 30000)
const dbContainer = process.env.WATER_DB_CONTAINER || 'water-platform-postgres'
const cases = JSON.parse(fs.readFileSync(casesPath, 'utf8'))

function psql(sql) {
  const result = spawnSync('docker', ['exec', dbContainer, 'psql', '-U', 'water', '-d', 'water_demo', '-At', '-v', 'ON_ERROR_STOP=1', '-c', sql], { encoding: 'utf8' })
  return { ok: result.status === 0, output: (result.stdout || '').trim(), error: (result.stderr || '').trim() }
}

async function login(loginUsername = username, loginPassword = password) {
  const response = await fetch(`${baseUrl}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: loginUsername, password: loginPassword })
  })
  const payload = await response.json()
  if (!response.ok || payload.code !== 200 || !payload.result?.token) {
    throw new Error(`Login failed: HTTP ${response.status}, body=${JSON.stringify(payload)}`)
  }
  return payload.result.token
}

function resolveTokens(value, replacements) {
  if (typeof value === 'string') {
    return Object.entries(replacements).reduce((text, [key, replacement]) => text.replaceAll(`{${key}}`, replacement), value)
  }
  if (Array.isArray(value)) return value.map(item => resolveTokens(item, replacements))
  if (value && typeof value === 'object') {
    return Object.fromEntries(Object.entries(value).map(([key, item]) => [key, resolveTokens(item, replacements)]))
  }
  return value
}

async function execute(testCase, token) {
  const url = new URL(`${baseUrl}${testCase.path}`)
  for (const [key, value] of Object.entries(testCase.query || {})) {
    if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, String(value))
  }
  const headers = { Authorization: `Bearer ${token}`, ...(testCase.headers || {}) }
  let body
  if (testCase.filePath) {
    const form = new FormData()
    form.append(testCase.fileField || 'file', new Blob([fs.readFileSync(testCase.filePath)]), path.basename(testCase.filePath))
    for (const [key, value] of Object.entries(testCase.formFields || {})) form.append(key, String(value))
    body = form
  } else if (testCase.body !== undefined) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(testCase.body)
  }
  const startedAt = new Date().toISOString()
  const response = await fetch(url, { method: testCase.method || 'GET', headers, body, signal: AbortSignal.timeout(requestTimeoutMs) })
  const contentType = response.headers.get('content-type') || ''
  const record = {
    id: testCase.id,
    page: testCase.page,
    action: testCase.action,
    classification: testCase.classification || '功能验证',
    method: testCase.method || 'GET',
    path: testCase.path,
    query: testCase.query || {},
    requestBody: testCase.body,
    filePath: testCase.filePath,
    formFields: testCase.formFields,
    startedAt,
    status: response.status,
    responseUrl: response.url,
    contentType,
    contentDisposition: response.headers.get('content-disposition') || ''
  }
  if (testCase.binary || !contentType.includes('json')) {
    const bytes = Buffer.from(await response.arrayBuffer())
    record.binaryBytes = bytes.length
    record.signatureHex = bytes.subarray(0, 8).toString('hex')
    record.sha256 = createHash('sha256').update(bytes).digest('hex')
    record.body = undefined
  } else {
    const text = await response.text()
    record.body = text
    try { record.businessCode = JSON.parse(text).code } catch {}
  }
  record.finishedAt = new Date().toISOString()
  return record
}

function verify(testCase, record) {
  const failures = []
  const expected = testCase.expect || {}
  if (expected.status !== undefined && record.status !== expected.status) failures.push(`HTTP ${record.status} != ${expected.status}`)
  if (expected.business !== undefined && record.businessCode !== expected.business) failures.push(`business ${record.businessCode} != ${expected.business}`)
  if (expected.minBytes !== undefined && (record.binaryBytes || 0) < expected.minBytes) failures.push(`bytes ${record.binaryBytes || 0} < ${expected.minBytes}`)
  if (expected.contentType && !record.contentType.includes(expected.contentType)) failures.push(`content-type ${record.contentType} missing ${expected.contentType}`)
  if (expected.signatureHex && record.signatureHex !== expected.signatureHex) failures.push(`signature ${record.signatureHex} != ${expected.signatureHex}`)
  for (const value of testCase.responseContains || []) {
    if (!record.body?.includes(value)) failures.push(`response missing ${value}`)
  }
  for (const value of testCase.responseNotContains || []) {
    if (record.body?.includes(value)) failures.push(`response unexpectedly contains ${value}`)
  }
  if (testCase.verifySql) {
    const result = psql(testCase.verifySql)
    record.databaseCheck = result
    if (!result.ok) failures.push(`database check failed: ${result.error}`)
    for (const value of testCase.verifyContains || []) {
      if (!result.output.includes(value)) failures.push(`database output missing ${value}`)
    }
  }
  if (testCase.verifyLookupIdsSql && testCase.bodyFromLookup) {
    const ids = record.lookupId.map(id => `'${id.replaceAll("'", "''")}'`).join(',')
    const result = psql(testCase.verifyLookupIdsSql.replaceAll('{lookupIds}', ids))
    record.lookupIdsDatabaseCheck = result
    if (!result.ok) failures.push(`lookup ids database check failed: ${result.error}`)
    for (const value of testCase.verifyContains || []) {
      if (!result.output.includes(value)) failures.push(`lookup ids database output missing ${value}`)
    }
  }
  record.failures = failures
  record.result = failures.length ? 'fail' : (testCase.blocked ? 'blocked' : 'pass')
  return record
}

const token = await login()
const sessionTokens = new Map([[`${username}\u0000${password}`, token]])
const results = []
for (const testCase of cases) {
  if (testCase.skipReason) {
    results.push({ id: testCase.id, page: testCase.page, action: testCase.action, classification: testCase.classification || '无后端接口', result: 'skip', reason: testCase.skipReason })
    continue
  }
  let record
  let replacements = {}
  const caseUsername = testCase.username || username
  const casePassword = testCase.password || password
  const tokenKey = `${caseUsername}\u0000${casePassword}`
  try {
    if (!sessionTokens.has(tokenKey)) sessionTokens.set(tokenKey, await login(caseUsername, casePassword))
    const caseToken = sessionTokens.get(tokenKey)
    if (testCase.lookupSql) {
      const lookup = psql(testCase.lookupSql)
      if (!lookup.ok || !lookup.output) throw new Error(`lookup failed: ${lookup.error || lookup.output}`)
      replacements.id = testCase.bodyFromLookup
        ? lookup.output.split(/\r?\n/).map(item => item.trim()).filter(Boolean)
        : lookup.output.split(/\r?\n/)[0].trim()
    }
    const resolvedCase = resolveTokens(testCase, replacements)
    if (testCase.bodyFromLookup) resolvedCase.body = replacements.id
    record = await execute(resolvedCase, caseToken)
    record.username = caseUsername
    if (testCase.lookupSql) record.lookupId = replacements.id
    if (testCase.login) {
      const importedToken = await login(testCase.login.username, testCase.login.password)
      record.importedLogin = { username: testCase.login.username, tokenReceived: Boolean(importedToken) }
    }
    verify(resolvedCase, record)
  } catch (error) {
    record = { ...(record || {}), id: testCase.id, page: testCase.page, action: testCase.action, username: caseUsername, classification: testCase.classification || '功能验证', result: 'fail', failures: [error.stack || String(error)] }
  }
  for (const cleanupSql of testCase.cleanupSql || []) {
    const sql = resolveTokens(cleanupSql, replacements)
    const cleanup = psql(sql)
    record.cleanup = [...(record.cleanup || []), { sql, ...cleanup }]
    if (!cleanup.ok) {
      record.failures = [...(record.failures || []), `cleanup failed: ${cleanup.error}`]
      record.result = 'fail'
    }
  }
  results.push(record)
  console.log(`${record.result.toUpperCase()} ${record.id} ${record.page} ${record.action}${record.failures?.length ? ` :: ${record.failures.join(' | ')}` : ''}`)
}

const summary = results.reduce((acc, item) => {
  acc[item.result] = (acc[item.result] || 0) + 1
  return acc
}, {})
const classifications = results.reduce((acc, item) => {
  acc[item.classification] = (acc[item.classification] || 0) + 1
  return acc
}, {})
fs.writeFileSync(outputPath, JSON.stringify({ generatedAt: new Date().toISOString(), baseUrl, username, summary, classifications, results }, null, 2))
console.log(JSON.stringify({ outputPath, summary, classifications }, null, 2))
if (summary.fail) process.exit(1)
