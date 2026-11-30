import fs from 'node:fs/promises'

const base = process.env.FCST_BASE_URL || 'http://127.0.0.1:15010'
const report = {
  startedAt: new Date().toISOString(),
  dataNotice: '历史样本为 SYNTHETIC_DEMO；当前库真实观测仅 A/B 站各 1 条流量，不足以证明生产实测精度。',
  checks: [], calibrations: {}, forecasts: {}, permissions: {}
}

async function login(username, password) {
  const response = await fetch(`${base}/auth/login`, {
    method: 'POST', headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ username, password })
  })
  const body = await response.json()
  if (body.code !== 200 || !body.result?.token) throw new Error(`${username} 登录失败: ${JSON.stringify(body)}`)
  return body.result.token
}

async function call(token, path, { method = 'GET', body } = {}) {
  const response = await fetch(`${base}${path}`, {
    method,
    headers: { authorization: `Bearer ${token}`, ...(body ? { 'content-type': 'application/json' } : {}) },
    body: body ? JSON.stringify(body) : undefined
  })
  const text = await response.text()
  let data
  try { data = JSON.parse(text) } catch { data = { raw: text } }
  return { status: response.status, body: data }
}

function check(name, condition, evidence) {
  report.checks.push({ name, passed: Boolean(condition), evidence })
  if (!condition) throw new Error(`检查失败: ${name}: ${JSON.stringify(evidence)}`)
}

function summaryResponse(response) {
  return { status: response.status, code: response.body.code, message: response.body.message,
    result: response.body.result && typeof response.body.result === 'object'
      ? { ...response.body.result, rainfall: undefined, series: undefined, params: undefined, convergence: undefined } : response.body.result }
}

const admin = await login('admin', 'admin123')
try {
  const scenarioRequest = {
    stcd: 'XAJ_DEMO', scenarioName: '全链路验收模拟降雨', startTime: '2026-12-01 00:00',
    hours: 72, seed: 20261130, totalRainfall: 135, peakRainfall: 18
  }
  const scenario = await call(admin, '/fcst/single/scenarios/generate', { method: 'POST', body: scenarioRequest })
  check('模拟雨量入库', scenario.body.code === 200 && scenario.body.result.rainfall.length === 72
    && Math.abs(scenario.body.result.rainfall.reduce((a, b) => a + b, 0) - 135) < 0.01, summaryResponse(scenario))
  report.scenario = { id: scenario.body.result.id, startTime: scenario.body.result.startTime, hours: scenario.body.result.hours,
    totalRainfall: scenario.body.result.rainfall.reduce((a, b) => a + b, 0) }
  const replay = await call(admin, `/fcst/single/scenarios/${scenario.body.result.id}`)
  check('模拟雨量从数据库读取', replay.body.code === 200
    && JSON.stringify(replay.body.result.rainfall) === JSON.stringify(scenario.body.result.rainfall), summaryResponse(replay))
  const duplicate = await call(admin, '/fcst/single/scenarios/generate', { method: 'POST', body: scenarioRequest })
  check('模拟雨量确定性', JSON.stringify(duplicate.body.result.rainfall) === JSON.stringify(scenario.body.result.rainfall),
    { firstId: scenario.body.result.id, secondId: duplicate.body.result.id })

  for (const boundary of [
    { name: '1 小时', hours: 1, totalRainfall: 1.8 },
    { name: '720 小时', hours: 720, totalRainfall: 720 },
    { name: '无雨情景', hours: 72, totalRainfall: 0 }
  ]) {
    const result = await call(admin, '/fcst/single/scenarios/generate', { method: 'POST', body: {
      ...scenarioRequest, scenarioName: boundary.name, hours: boundary.hours, totalRainfall: boundary.totalRainfall, peakRainfall: undefined
    } })
    const rain = result.body.result?.rainfall || []
    check(`模拟雨量边界-${boundary.name}`, result.body.code === 200 && rain.length === boundary.hours
      && Math.abs(rain.reduce((a, b) => a + b, 0) - boundary.totalRainfall) < 0.01
      && (boundary.totalRainfall !== 0 || rain.every((value) => value === 0)), summaryResponse(result))
  }
  for (const invalid of [
    { name: '时长 0', hours: 0 }, { name: '时长 721', hours: 721 },
    { name: '峰值 0', peakRainfall: 0 }, { name: '负总雨量', totalRainfall: -1 }
  ]) {
    const result = await call(admin, '/fcst/single/scenarios/generate', { method: 'POST', body: { ...scenarioRequest, ...invalid } })
    check(`非法雨量参数拒绝-${invalid.name}`, result.body.code !== 200, summaryResponse(result))
  }
  const scenarioList = await call(admin, '/fcst/single/scenarios?stcd=XAJ_DEMO&limit=100')
  check('情景列表回读', scenarioList.body.code === 200 && Array.isArray(scenarioList.body.result)
    && scenarioList.body.result.some((item) => item.id === scenario.body.result.id), summaryResponse(scenarioList))

  const common = {
    calibrationStart: '2025-01-01 00:00', calibrationEnd: '2025-01-31 00:00',
    validationStart: '2025-02-01 00:00', validationEnd: '2025-03-02 00:00',
    populationSize: 40, generations: 40, seed: 20261130
  }
  const models = [
    { model: 'xaj', stcd: 'XAJ_DEMO' },
    { model: 'api', stcd: 'API_DEMO' },
    { model: 'updown', stcd: 'DOWN_DEMO', upstreamStcd: 'UP_DEMO' },
    { model: 'muskingum', stcd: 'MUS_DOWN_DEMO', upstreamStcd: 'MUS_UP_DEMO' }
  ]
  for (const config of models) {
    const { model, stcd, upstreamStcd } = config
    const scenarioStcd = upstreamStcd || stcd
    const result = await call(admin, '/fcst/single/calibrate', {
      method: 'POST', body: { ...common, modelKey: model, stcd, upstreamStcd, area: 1000 }
    })
    check(`${model} 历史率定`, result.body.code === 200 && result.body.result.status === 'SUCCESS'
      && result.body.result.dataSource === 'SYNTHETIC_DEMO', summaryResponse(result))
    const calibration = result.body.result
    report.calibrations[model] = calibration
    check(`${model} 率定与独立检验指标`, Number.isFinite(calibration.metrics.calibration.nse)
      && calibration.metrics.calibration.nse > 0.95 && calibration.metrics.validation.nse > 0.9
      && Number.isFinite(calibration.metrics.validation.kge), calibration.metrics)
    const upstreamScenario = await call(admin, '/fcst/single/scenarios/generate', {
      method: 'POST', body: { ...scenarioRequest, stcd: scenarioStcd, scenarioName: `${model} 全链路雨量` }
    })
    check(`${model} 预报雨量入库`, upstreamScenario.body.code === 200, summaryResponse(upstreamScenario))
    report[`${model}ScenarioId`] = upstreamScenario.body.result.id
    const forecast = await call(admin, '/fcst/single/run', {
      method: 'POST', body: { modelKey: model, stcd, upstreamStcd, scenarioId: upstreamScenario.body.result.id,
        area: 1000, baseFlow: 80, warnQ: 180, guarQ: 300, calibrationId: calibration.id,
        params: Object.fromEntries(calibration.params.map((p) => [p.name, p.value])) }
    })
    check(`${model} 数据库雨量预报`, forecast.body.code === 200 && forecast.body.result.series.length === 72
      && forecast.body.result.summary.peakQ > 0
      && (upstreamStcd ? forecast.body.result.routing != null : forecast.body.result.modelKey === model), summaryResponse(forecast))
    const run = forecast.body.result
    report.forecasts[model] = { runId: run.runId, summary: run.summary, routing: run.routing }
    const persisted = await call(admin, `/fcst/single/runs/${run.runId}`)
    check(`${model} 运行记录回读`, persisted.body.code === 200 && persisted.body.result.status === 'SUCCESS'
      && persisted.body.result.result.series.length === 72 && persisted.body.result.request.scenarioId === run.scenarioId,
    { status: persisted.status, code: persisted.body.code, persistedId: persisted.body.result?.id })
    const modelRuns = await call(admin, `/fcst/single/runs?stcd=${stcd}&modelKey=${model}&limit=10`)
    check(`${model} 按站点模型查询运行`, modelRuns.body.code === 200
      && modelRuns.body.result.records.some((item) => item.id === run.runId && item.modelKey === model), summaryResponse(modelRuns))
    const calibrationDetail = await call(admin, `/fcst/single/calibrations/${calibration.id}`)
    check(`${model} 率定记录回读`, calibrationDetail.body.code === 200
      && calibrationDetail.body.result.params.length === calibration.params.length, summaryResponse(calibrationDetail))
  }

  const mismatchCalibration = report.calibrations.api
  const invalidCases = [
    { name: '非法马斯京根参数', body: { modelKey: 'muskingum', stcd: 'MUS_DOWN_DEMO', upstreamStcd: 'MUS_UP_DEMO',
      scenarioId: report.muskingumScenarioId, params: { K: 2, X: 0.9 } } },
    { name: '雨量情景站点不匹配', body: { modelKey: 'api', stcd: 'API_DEMO', scenarioId: report.scenario.id } },
    { name: '率定模型不匹配', body: { modelKey: 'xaj', stcd: 'XAJ_DEMO', scenarioId: report.scenario.id, calibrationId: mismatchCalibration.id } },
    { name: '上下游率定站点不匹配', body: { modelKey: 'muskingum', stcd: 'MUS_DOWN_DEMO', upstreamStcd: 'MUS_UP_DEMO',
      scenarioId: report.muskingumScenarioId, calibrationId: report.calibrations.updown.id } },
    { name: '上下游缺少率定关系', body: { modelKey: 'updown', stcd: 'MUS_DOWN_DEMO', upstreamStcd: 'UP_DEMO',
      scenarioId: report.updownScenarioId } }
  ]
  for (const invalid of invalidCases) {
    const result = await call(admin, '/fcst/single/run', { method: 'POST', body: invalid.body })
    check(`异常请求拒绝-${invalid.name}`, result.body.code !== 200, summaryResponse(result))
  }
  const failedRuns = await call(admin, `/fcst/single/runs?stcd=XAJ_DEMO&modelKey=xaj&limit=10`)
  check('失败运行记录落库', failedRuns.body.code === 200
    && failedRuns.body.result.records.some((item) => item.status === 'FAILED' && item.errorMessage), summaryResponse(failedRuns))

  const noHistory = await call(admin, '/fcst/single/calibrate', {
    method: 'POST', body: { ...common, modelKey: 'xaj', stcd: 'B', populationSize: 4, generations: 1 }
  })
  check('非演示站无历史拒绝', noHistory.body.code !== 200, summaryResponse(noHistory))

  for (const [username, password, allowedStcd, deniedStcd] of [
    ['operator', 'operator123', 'A', 'B'], ['viewer', 'viewer123', 'A', 'B']
  ]) {
    const token = await login(username, password)
    const allowed = await call(token, '/fcst/single/scenarios/generate', {
      method: 'POST', body: { stcd: allowedStcd, hours: 24, seed: 1 }
    })
    check(`${username} ABAC 授权站允许`, allowed.body.code === 200, summaryResponse(allowed))
    const allowedRead = await call(token, `/fcst/single/scenarios/${allowed.body.result.id}`)
    check(`${username} ABAC 授权站读取`, allowedRead.body.code === 200, summaryResponse(allowedRead))
    const denied = await call(token, '/fcst/single/scenarios/generate', {
      method: 'POST', body: { stcd: deniedStcd, hours: 24, seed: 1 }
    })
    check(`${username} ABAC 越权站拒绝`, denied.body.code !== 200, summaryResponse(denied))
    report.permissions[username] = { allowedStcd, allowedCode: allowed.body.code, deniedStcd, deniedCode: denied.body.code }
  }
  report.status = 'passed'
} catch (error) {
  report.status = 'failed'
  report.error = error.message
  process.exitCode = 1
} finally {
  report.finishedAt = new Date().toISOString()
  report.passedChecks = report.checks.filter((item) => item.passed).length
  report.failedChecks = report.checks.filter((item) => !item.passed).length
  await fs.writeFile('test-reports/forecast-workflow-smoke-2026-11-30.json', JSON.stringify(report, null, 2))
  console.log(JSON.stringify({ status: report.status, passed: report.passedChecks, failed: report.failedChecks, error: report.error }, null, 2))
}
