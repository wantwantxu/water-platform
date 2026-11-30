import fs from 'node:fs'

const BASE = 'http://127.0.0.1:15010'
const WS_BASE = process.env.HYDROLINK_WS_BASE || 'ws://127.0.0.1:15010'
const OUT = new URL(process.env.HYDROLINK_WS_REPORT || './hydrolink-websocket-2026-11-30.json', import.meta.url)
const report = { generatedAt: new Date().toISOString(), accounts: {}, rejected: {} }

async function login(username, password) {
  const response = await fetch(`${BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  })
  const body = await response.json()
  if (response.status !== 200 || body.code !== 200) throw new Error(`${username} login failed: ${body.code}`)
  return body.result.token
}

function collect(token) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(`${WS_BASE}/websocket/1?token=${encodeURIComponent(token || '')}`)
    const messages = []
    const timer = setTimeout(() => {
      ws.close()
      reject(new Error('timed out waiting for rain, water and reservoir messages'))
    }, 15000)
    ws.onopen = () => ws.send('ping')
    ws.onmessage = event => {
      const message = JSON.parse(event.data)
      messages.push(message)
      if (messages.some(item => item.ping === true) && new Set(messages.filter(item => item.type).map(item => item.type)).size === 3) {
        clearTimeout(timer)
        ws.close()
        resolve(messages)
      }
    }
    ws.onerror = () => {
      clearTimeout(timer)
      reject(new Error('WebSocket connection failed'))
    }
  })
}

async function rejected(name, token) {
  const result = await new Promise(resolve => {
    const ws = new WebSocket(`${WS_BASE}/websocket/1${token == null ? '' : `?token=${encodeURIComponent(token)}`}`)
    const timer = setTimeout(() => resolve({ connected: true, error: 'timeout' }), 5000)
    ws.onclose = event => {
      clearTimeout(timer)
      resolve({ connected: false, code: event.code, reason: event.reason })
    }
    ws.onmessage = () => {
      clearTimeout(timer)
      ws.close()
      resolve({ connected: true, error: 'unexpected data' })
    }
    ws.onerror = () => {}
  })
  report.rejected[name] = result
}

for (const [username, password] of [['admin', 'admin123'], ['operator', 'operator123'], ['viewer', 'viewer123']]) {
  const token = await login(username, password)
  const messages = await collect(token)
  report.accounts[username] = { heartbeat: messages.some(item => item.ping === true), messages: {} }
  for (const message of messages.filter(item => item.type)) {
    report.accounts[username].messages[message.type] = {
      count: Array.isArray(message.data) ? message.data.length : null,
      stcds: Array.isArray(message.data) ? message.data.map(row => row.stcd).sort() : null
    }
  }
}
await rejected('missingToken', null)
await rejected('invalidToken', 'invalid-token')
const failures = []
for (const username of ['admin', 'operator', 'viewer']) {
  const account = report.accounts[username]
  if (!account?.heartbeat) failures.push(`${username}: missing heartbeat`)
  for (const type of ['rbjointrain', 'water', 'reservoir']) {
    const message = account?.messages[type]
    if (!message) failures.push(`${username}.${type}: missing message`)
    if (username === 'admin' && !(message?.count >= 1)) failures.push(`${username}.${type}: missing data`)
    if (username !== 'admin' && message?.stcds?.some(stcd => stcd !== 'A')) failures.push(`${username}.${type}: ABAC leaked ${message.stcds.join(',')}`)
  }
}
for (const name of ['missingToken', 'invalidToken']) {
  const result = report.rejected[name]
  if (!result || result.connected !== false || result.code !== 1008) failures.push(`${name}: expected policy rejection close 1008, got ${JSON.stringify(result)}`)
}
report.failures = failures
fs.writeFileSync(OUT, JSON.stringify(report, null, 2))
console.log(OUT.pathname)
console.log(JSON.stringify(report, null, 2))
if (failures.length) process.exitCode = 1
