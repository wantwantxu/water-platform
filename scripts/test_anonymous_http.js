const fs = require('fs');
const path = require('path');

const base = process.argv[2] || 'http://127.0.0.1:15010';
const root = path.resolve(__dirname, '..');
const inventory = JSON.parse(fs.readFileSync(path.join(root, 'test-reports/endpoint-inventory.json'), 'utf8'))
  .filter(entry => entry.kind === 'http');

function concretePath(entry) {
  let url = entry.path.replace(/\{[^}]+\}/g, '1');
  const params = new URLSearchParams();
  for (const param of entry.params || []) {
    if (param.in === 'path') continue;
    if (param.in === 'query' && param.required) {
      const type = param.type.toLowerCase();
      params.set(param.name, type.includes('int') || type.includes('long') || type.includes('double') || type.includes('float') ? '1' : type.includes('boolean') ? 'true' : 'audit');
    }
  }
  const query = params.toString();
  return query ? `${url}?${query}` : url;
}

async function request(entry) {
  const started = Date.now();
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 10000);
  try {
    const response = await fetch(base + concretePath(entry), {
      method: entry.http_method === 'ANY' ? 'GET' : entry.http_method,
      headers: (entry.security || []).includes('Inner') ? { from: 'Y' } : {},
      redirect: 'manual',
      signal: controller.signal
    });
    const text = await response.text();
    let body;
    try { body = JSON.parse(text); } catch { body = text; }
    return { ...entry, request_path: concretePath(entry), request_headers: (entry.security || []).includes('Inner') ? { from: 'Y' } : {}, status: response.status, response_code: body && typeof body === 'object' ? body.code : null, message: body && typeof body === 'object' ? body.message : String(body).slice(0, 120), elapsed_ms: Date.now() - started, body_sample: text.slice(0, 300) };
  } catch (error) {
    return { ...entry, request_path: concretePath(entry), request_headers: (entry.security || []).includes('Inner') ? { from: 'Y' } : {}, status: 0, error: String(error), elapsed_ms: Date.now() - started };
  } finally {
    clearTimeout(timer);
  }
}

(async () => {
  const results = new Array(inventory.length);
  let cursor = 0;
  async function worker() {
    while (cursor < inventory.length) {
      const index = cursor++;
      results[index] = await request(inventory[index]);
    }
  }
  await Promise.all(Array.from({ length: 8 }, worker));
  fs.writeFileSync(path.join(root, 'test-reports/http-anonymous-results.json'), JSON.stringify(results, null, 2));
  const summary = { total: results.length, status_counts: {}, non_424: [] };
  for (const result of results) {
    summary.status_counts[result.status] = (summary.status_counts[result.status] || 0) + 1;
    if (result.status !== 424) summary.non_424.push({ method: result.http_method, path: result.path, status: result.status, response_code: result.response_code, message: result.message, error: result.error });
  }
  fs.writeFileSync(path.join(root, 'test-reports/http-anonymous-summary.json'), JSON.stringify(summary, null, 2));
  console.log(JSON.stringify(summary, null, 2));
})().catch(error => { console.error(error); process.exit(1); });
