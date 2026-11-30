#!/usr/bin/env python3
"""Generate endpoint details and machine-readable audit evidence from existing reports."""
import json
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REPORTS = ROOT / "test-reports"


def load(name, default):
    path = REPORTS / name
    return json.loads(path.read_text(encoding="utf-8")) if path.exists() else default


def compact_params(params):
    values = []
    for param in params:
        required = param.get("required")
        suffix = "必填" if required is True else "选填" if required is False else "绑定"
        if param.get("default") is not None:
            suffix += ",默认=" + param["default"]
        values.append(f"{param['name']}:{param['type']}({param['in']},{suffix})")
    return "<br>".join(values) or "-"


def cell(value):
    return str(value).replace("|", "\\|").replace("\n", " ")


def main():
    endpoints = load("endpoint-inventory.json", [])
    anonymous = load("http-anonymous-results.json", [])
    anonymous_map = {(item["http_method"], item["path"], item["class"], item["method"]): item for item in anonymous}
    integration_paths = {"/ss/notify/tag/list", "/ss/notify/tag/save", "/ss/notify/tag/update", "/ss/notify/tag/delete"}
    reproduced_paths = {
        "/sl/stRiverR/listLatestWaterByStation": "H2 集成复现 SQL 注入；匿名 424",
        "/sysUser/clearField": "Mockito 复现字段名注入；未走 HTTP",
        "/sysUser/updateById": "Mockito 复现关联重复写入；未走 HTTP",
        "/sysUser/info": "Mockito 复现当前用户不存在时 NPE；未走 HTTP",
        "/gridset/upload": "Mockito 复现目录穿越；未走 HTTP",
    }
    http_total = sum(1 for item in endpoints if item["kind"] == "http")
    scheduled_total = sum(1 for item in endpoints if item["kind"] == "scheduled")
    lines = [
        "# 全量接口逐项明细",
        "",
        "本文件由 `scripts/build_audit_report.py` 根据源码清单和实际执行证据生成。HTTP 接口共 " + str(http_total) + " 个，定时任务 " + str(scheduled_total) + " 个。",
        "",
        "状态口径：`匿名 424` 只证明请求被认证过滤器拦截，不代表业务接口测试通过；`H2 集成通过` 表示 MockMvc→Controller→Service→真实 MyBatis→H2 链路执行且数据库状态断言通过；`复现` 表示测试成功证实缺陷存在，不表示缺陷已修复。",
        "",
        "| # | 方法 | 路径 | 功能 | 参数 | 返回 | 直接调用链 | 授权 | 源码 | 实测状态 |",
        "|---:|---|---|---|---|---|---|---|---|---|",
    ]
    status_counts = Counter()
    index = 0
    for entry in endpoints:
        if entry["kind"] != "http":
            continue
        index += 1
        actual = anonymous_map.get((entry["http_method"], entry["path"], entry["class"], entry["method"]))
        if entry["path"] in integration_paths:
            status = "H2 集成通过（CRUD/异常，含缺陷复现）；匿名 424"
        elif entry["path"] in reproduced_paths:
            status = reproduced_paths[entry["path"]]
        elif actual and "Inner" in entry["security"]:
            status = f"匿名 HTTP {actual['status']}（@Inner 放行业务）；非正常业务验证"
        elif actual:
            status = f"匿名 HTTP {actual['status']}；业务未执行"
        else:
            status = "未执行"
        status_counts[status] += 1
        if "Inner" in entry["security"]:
            auth = "@Inner + from:Y（切面仅信任请求头）"
        elif entry["security"]:
            auth = ", ".join("@" + item for item in entry["security"]) + "；并受全局认证约束"
        else:
            auth = "全局认证；未见方法级 RBAC 注解"
        source = f"[{entry['file']}:{entry['line']}](../{entry['file']}#L{entry['line']})"
        lines.append("| " + " | ".join(map(cell, [
            index, entry["http_method"], entry["path"], entry.get("description") or entry["method"],
            compact_params(entry["params"]), entry["return_type"], "<br>".join(entry["calls"]) or "-",
            auth, source, status,
        ])) + " |")
    lines.extend(["", "## 定时任务", "", "| # | 类 | 方法 | 调度表达式 | 源码 | 状态 |", "|---:|---|---|---|---|---|"])
    scheduled = [entry for entry in endpoints if entry["kind"] == "scheduled"]
    for index, entry in enumerate(scheduled, 1):
        source = f"[{entry['file']}:{entry['line']}](../{entry['file']}#L{entry['line']})"
        lines.append("| " + " | ".join(map(cell, [index, entry["class"], entry["method"], entry["path"], source, "未执行：默认关闭且依赖数据库/外部服务"])) + " |")
    (REPORTS / "endpoint-details.md").write_text("\n".join(lines) + "\n", encoding="utf-8")

    modules = ("common-auth", "water-business")
    suites = []
    for module in modules:
        for path in sorted((ROOT / module / "target/surefire-reports").glob("TEST-*.xml")):
            try:
                root = ET.parse(path).getroot()
            except ET.ParseError:
                continue
            properties = {item.get("name"): item.get("value") for item in root.findall("./properties/property")}
            basedir = properties.get("basedir")
            if basedir and Path(basedir).resolve() != (ROOT / module).resolve():
                continue
            cases = []
            for case in root.findall("testcase"):
                failure = case.find("failure")
                error = case.find("error")
                skipped = case.find("skipped")
                detail = failure.text if failure is not None else error.text if error is not None else skipped.text if skipped is not None else ""
                cases.append({
                    "name": case.get("name"),
                    "status": "failed" if failure is not None else "error" if error is not None else "skipped" if skipped is not None else "passed",
                    "detail": (detail or "")[:4000],
                })
            suites.append({
                "module": module, "class": root.get("name"), "tests": int(root.get("tests", len(cases))),
                "failures": int(root.get("failures", 0)), "errors": int(root.get("errors", 0)),
                "skipped": int(root.get("skipped", 0)), "time_seconds": float(root.get("time", 0)), "cases": cases,
            })
    summary = {
        "inventory": {"total": len(endpoints), "http": http_total, "scheduled": scheduled_total, "entry_classes": len({e["class"] for e in endpoints})},
        "anonymous_http": {"total": len(anonymous), "status_counts": dict(Counter(str(item["status"]) for item in anonymous))},
        "endpoint_status_counts": dict(status_counts),
        "junit_suites": suites,
        "junit_totals": {key: sum(suite[key] for suite in suites) for key in ("tests", "failures", "errors", "skipped")},
        "junit_by_module": {
            module: {key: sum(suite[key] for suite in suites if suite["module"] == module) for key in ("tests", "failures", "errors", "skipped")}
            for module in modules
        },
    }
    (REPORTS / "audit-summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps({"endpoint_details": "test-reports/endpoint-details.md", "junit_totals": summary["junit_totals"]}, ensure_ascii=False))


if __name__ == "__main__":
    main()
