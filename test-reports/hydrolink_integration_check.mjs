import fs from 'node:fs'
import { execFileSync } from 'node:child_process'

const BASE = 'http://127.0.0.1:15010'
const now = new Date()
const shift = days => new Date(now.getTime() + days * 86400000).toISOString().slice(0, 19).replace('T', ' ')
const START = shift(-2)
const END = shift(1)
const OUT = new URL('./hydrolink-api-matrix-2026-11-30-r3.json', import.meta.url)

async function request(method, path, token, payload, params) {
  const url = new URL(BASE + path)
  if (params) for (const [key, value] of Object.entries(params)) {
    for (const item of Array.isArray(value) ? value : [value]) url.searchParams.append(key, item)
  }
  const response = await fetch(url, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    body: payload === undefined ? undefined : JSON.stringify(payload)
  })
  const text = await response.text()
  let body
  try { body = JSON.parse(text) } catch { body = text }
  return { status: response.status, body }
}

const stcds = body => Array.isArray(body?.result) ? body.result.map(row => row.stcd).sort() : null
const menuPaths = body => (body?.result?.menus || []).map(menu => menu.path).filter(Boolean).sort()
function flattenLayers(nodes) {
  return (nodes || []).flatMap(node => [...(node.value == null ? [] : [node.value]), ...flattenLayers(node.children)])
}

const tokens = {}
const report = { base: BASE, generatedAt: now.toISOString(), login: {}, matrix: {}, writeChecks: {}, cacheIsolation: {} }
for (const [username, password] of [['admin', 'admin123'], ['operator', 'operator123'], ['viewer', 'viewer123']]) {
  const { status, body } = await request('POST', '/auth/login', null, { username, password })
  report.login[username] = { http: status, code: body.code }
  if (status === 200 && body.code === 200) tokens[username] = body.result.token
}

const cases = [
  ['portal', '/sysPortal/init', { systemCode: 'hydrolink' }],
  ['latestInstantRain', '/sl/stPptnR/listLatestInstantRain', {}],
  ['latestRain', '/sl/stPptnR/getLatestRain', { sttpList: ['ZZ', 'ZP', 'DD', 'ZQ', 'RR', 'ZC', 'ZD'] }],
  ['cumulativeRain', '/sl/stPptnR/getCumulativeRainByHours', { hours: '1,3,6,12,24' }],
  ['rainTop', '/sl/stPptnR/listTopRainStation', { threshold: 0, row: 20 }],
  ['rainBeyond', '/sl/stPptnR/listTopBeyondStation', { threshold: 0, row: 20 }],
  ['rainThreshold', '/sl/stPptnR/countExceedingThreshold', { threshold: 0 }],
  ['rainRecords', '/sl/stPptnR/list', { startDate: START, endDate: END }],
  ['mixedWater', '/sl/water/listLatest', { startDate: START, endDate: END }],
  ['mixedWaterName', '/sl/water/listLatest', { startDate: START, endDate: END, stnmLike: 'A' }],
  ['riverLatest', '/sl/stRiverR/listLatestWaterByStation', { startDate: START, endDate: END }],
  ['riverHistory', '/sl/stRiverR/listHistoricalData', { startDate: START, endDate: END }],
  ['rsvrLatest', '/sl/stRsvrR/listLatestWaterByStation', { startDate: START, endDate: END }],
  ['rsvrHistory', '/sl/stRsvrR/listHistoricalData', { startDate: START, endDate: END }],
  ['rsvrHistoryName', '/sl/stRsvrR/listHistoricalData', { startDate: START, endDate: END, stnm: '水库' }],
  ['riverWarning', '/stats/river/listExceedWarning', { startDate: START, endDate: END }],
  ['riverGuarantee', '/stats/river/listExceedGuarantee', { startDate: START, endDate: END }],
  ['rsvrFloodLimit', '/stats/rsvr/listExceedFloodLimit', { startDate: START, endDate: END }],
  ['rsvrCheckLevel', '/stats/rsvr/listExceedCheckLevel', { startDate: START, endDate: END }]
]
for (const [username, token] of Object.entries(tokens)) {
  report.matrix[username] = {}
  for (const [name, path, params] of cases) {
    const { status, body } = await request('GET', path, token, undefined, params)
    const item = { http: status, code: body?.code, stcds: stcds(body) }
    if (body?.code !== 200) item.message = body?.message
    if (name === 'portal') {
      const result = body.result || {}
      Object.assign(item, { menus: menuPaths(body), layers: flattenLayers(result.layerTree), systems: result.systems, baseLayers: result.baseLayers?.length, portalConfig: result.portalConfig })
      delete item.stcds
    }
    if (name === 'cumulativeRain' && Array.isArray(body?.result)) item.result = body.result
    if (name === 'rainThreshold') item.result = body?.result
    report.matrix[username][name] = item
  }
}

const future = '2099-01-01 00:00:00'
const cleanupSql = `DELETE FROM st_pptn_r WHERE stcd IN ('A', 'B') AND tm >= TIMESTAMP '2099-01-01 00:00:00' AND tm < TIMESTAMP '2099-01-02 00:00:00'; DELETE FROM st_river_r WHERE stcd IN ('A', 'B') AND tm >= TIMESTAMP '2099-01-01 00:00:00' AND tm < TIMESTAMP '2099-01-02 00:00:00';`
const psql = sql => execFileSync('docker', ['exec', 'water-platform-postgres', 'psql', '-U', 'water', '-d', 'water_demo', '-tAc', sql], {
  env: { ...process.env, PGPASSWORD: 'water_demo_local' },
  encoding: 'utf8'
}).trim()
const rain = { stcd: 'A', tm: '2099-01-01T00:00:00.000+08:00', drp: 1, intv: 1, pdr: 1, dyp: 1 }
const river = { stcd: 'A', tm: future, z: 1, q: 1 }
const write = async (name, method, path, token, payload, params) => {
  const result = await request(method, path, token, payload, params)
  report.writeChecks[name] = { http: result.status, code: result.body?.code, message: result.body?.message }
}
psql(cleanupSql)
try {
  if (tokens.admin) {
    if (tokens.operator) {
      await write('operatorWriteA', 'POST', '/sl/stPptnR', tokens.operator, rain)
      await write('operatorUpdateA', 'PUT', '/sl/stPptnR', tokens.operator, { ...rain, drp: 2 })
      await write('operatorBatchA', 'POST', '/sl/stPptnR/insertBatch', tokens.operator, [{ ...rain, tm: '2099-01-01T01:00:00.000+08:00', drp: 3 }])
      await write('operatorWriteB', 'POST', '/sl/stPptnR', tokens.operator, { ...rain, stcd: 'B' })
      await write('operatorUpdateB', 'PUT', '/sl/stPptnR', tokens.operator, { ...rain, stcd: 'B' })
      await write('operatorRiverA', 'POST', '/sl/stRiverR/batch', tokens.operator, [river])
      await write('operatorRiverB', 'POST', '/sl/stRiverR/batch', tokens.operator, [{ ...river, stcd: 'B' }])
      await write('operatorDeleteWithoutStation', 'DELETE', '/sl/stPptnR', tokens.operator, undefined, { startDate: future, endDate: future })
    }
    if (tokens.viewer) {
      await write('viewerPostRain', 'POST', '/sl/stPptnR', tokens.viewer, rain)
      await write('viewerPostBatch', 'POST', '/sl/stPptnR/insertBatch', tokens.viewer, [rain])
      await write('viewerDeleteRain', 'DELETE', '/sl/stPptnR', tokens.viewer, undefined, { stcd: 'A', startDate: future, endDate: future })
      await write('viewerUpdateRain', 'PUT', '/sl/stPptnR', tokens.viewer, rain)
      await write('viewerPostRiver', 'POST', '/sl/stRiverR/batch', tokens.viewer, [river])
    }
    await write('cleanupRainA', 'DELETE', '/sl/stPptnR', tokens.admin, undefined, { stcd: 'A', startDate: '2099-01-01 00:00:00', endDate: '2099-01-02 00:00:00' })
    await write('cleanupRainB', 'DELETE', '/sl/stPptnR', tokens.admin, undefined, { stcd: 'B', startDate: '2099-01-01 00:00:00', endDate: '2099-01-02 00:00:00' })
  }
} finally {
  report.cleanup = { sql: psql(cleanupSql) }
  report.cleanup.remaining = Number(psql(`SELECT COUNT(*) FROM st_pptn_r WHERE stcd IN ('A', 'B') AND tm >= TIMESTAMP '2099-01-01 00:00:00' AND tm < TIMESTAMP '2099-01-02 00:00:00';`) || 0)
    + Number(psql(`SELECT COUNT(*) FROM st_river_r WHERE stcd IN ('A', 'B') AND tm >= TIMESTAMP '2099-01-01 00:00:00' AND tm < TIMESTAMP '2099-01-02 00:00:00';`) || 0)
}

for (const username of ['admin', 'operator', 'admin']) {
  if (tokens[username]) {
    const { body } = await request('GET', '/sl/stPptnR/listLatestInstantRain', tokens[username])
    ;(report.cacheIsolation[username] ||= []).push(stcds(body))
  }
}
const failures = []
for (const [username, results] of Object.entries(report.matrix)) {
  for (const [name, item] of Object.entries(results)) {
    if (item.http !== 200 || item.code !== 200) failures.push(`${username}.${name}: expected HTTP/business 200, got ${item.http}/${item.code}`)
  }
}
for (const [username, token] of Object.entries(tokens)) {
  if (username !== 'admin') {
    for (const name of ['latestInstantRain', 'latestRain', 'cumulativeRain', 'rainRecords', 'mixedWater', 'riverLatest', 'riverHistory']) {
      const stations = report.matrix[username]?.[name]?.stcds
      if (Array.isArray(stations) && stations.some(stcd => stcd !== 'A')) failures.push(`${username}.${name}: ABAC leaked ${stations.join(',')}`)
    }
  }
}
for (const name of ['operatorWriteB', 'operatorUpdateB', 'operatorRiverB', 'operatorDeleteWithoutStation', 'viewerPostRain', 'viewerPostBatch', 'viewerDeleteRain', 'viewerUpdateRain', 'viewerPostRiver']) {
  const item = report.writeChecks[name]
  if (!item || item.http !== 403 || item.code !== 403) failures.push(`${name}: expected HTTP/business 403, got ${item?.http}/${item?.code}`)
}
for (const name of ['operatorWriteA', 'operatorUpdateA', 'operatorBatchA', 'operatorRiverA']) {
  const item = report.writeChecks[name]
  if (!item || item.http !== 200 || item.code !== 200) failures.push(`${name}: expected HTTP/business 200, got ${item?.http}/${item?.code}`)
}
for (const name of ['cleanupRainA', 'cleanupRainB']) {
  const item = report.writeChecks[name]
  if (!item || item.http !== 200 || item.code !== 200) failures.push(`${name}: expected HTTP/business 200, got ${item?.http}/${item?.code}`)
}
if (report.cleanup?.remaining !== 0) failures.push(`cleanup: expected no residual test rows, got ${report.cleanup?.remaining}`)
const adminCache = report.cacheIsolation.admin || []
if (adminCache.length !== 2 || JSON.stringify(adminCache[0]) !== JSON.stringify(adminCache[1])) failures.push('admin cache: repeated reads differ')
const operatorCache = report.cacheIsolation.operator?.[0]
if (!operatorCache || operatorCache.some(stcd => stcd !== 'A')) failures.push(`operator cache: ABAC scope leaked ${JSON.stringify(operatorCache)}`)
report.failures = failures
fs.writeFileSync(OUT, JSON.stringify(report, null, 2))
console.log(OUT.pathname)
if (failures.length) process.exitCode = 1
for (const [username, results] of Object.entries(report.matrix)) {
  console.log(username)
  for (const [name, item] of Object.entries(results)) console.log(' ', name, item.http, item.code, JSON.stringify(item.stcds || item.menus || item.result || ''))
}
console.log('writeChecks', JSON.stringify(report.writeChecks))
console.log('cacheIsolation', JSON.stringify(report.cacheIsolation))
