#!/usr/bin/env python3
"""Build a reproducible inventory of HTTP, WebSocket and scheduled Java entry points."""
import argparse
import csv
import json
import re
from pathlib import Path

MAPPING = re.compile(r"@(Get|Post|Put|Delete|Patch|Request|Message)Mapping\b")
SCHEDULE = re.compile(r"@(Scheduled|XxlJob)\b")
METHOD = re.compile(r"(?m)^\s*(?:public|protected|private)\s+(?:static\s+|final\s+|synchronized\s+)*[\w<>?,.\[\] ]+\s+(\w+)\s*\(")
BLOCK_END = re.compile(r"(?m)^[ \t]*}[ \t]*;?[ \t]*(?:\r?\n|$)")


def mask(text):
    pattern = re.compile(r'/\*.*?\*/|//[^\n]*|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'', re.S)
    def replace(match):
        value = match.group()
        if value.startswith('/*'):
            return ''.join('\n' if ch == '\n' else ' ' for ch in value)
        if value.startswith('//'):
            return ' ' * len(value)
        return ''.join(' ' for ch in value)
    return pattern.sub(replace, text)


def matching(text, start, opening='(', closing=')'):
    depth = 0
    for i in range(start, len(text)):
        if text[i] == opening:
            depth += 1
        elif text[i] == closing:
            depth -= 1
            if depth == 0:
                return i
    raise ValueError('Unbalanced source')


def annotation_paths(block):
    annotation = MAPPING.search(block)
    if not annotation:
        return []
    tail = block[annotation.end():]
    opening_match = re.match(r'\s*\(', tail)
    if not opening_match:
        return ['']
    opening = annotation.end() + opening_match.end() - 1
    try:
        end = matching(block, opening)
    except ValueError:
        return []
    args = block[opening + 1:end]
    preferred = re.search(r'\b(?:value|path)\s*=\s*(\[[^]]*\]|"(?:\\.|[^"\\])*")', args, re.S)
    values = preferred.group(1) if preferred else args
    paths = re.findall(r'"((?:\\.|[^"\\])*)"', values)
    return paths or ['']


def split_params(raw):
    parts, start, depth = [], 0, 0
    for i, ch in enumerate(raw):
        if ch in '(<[':
            depth += 1
        elif ch in ')>]':
            depth -= 1
        elif ch == ',' and depth == 0:
            parts.append(raw[start:i].strip())
            start = i + 1
    if raw[start:].strip():
        parts.append(raw[start:].strip())
    result = []
    for part in parts:
        clean = re.sub(r'^\s*(?:@\w+(?:\([^)]*\))?\s*)+', '', part).strip()
        tokens = clean.rsplit(None, 1)
        if len(tokens) != 2:
            continue
        ptype, name = tokens
        kind = 'query' if '@RequestParam' in part else 'path' if '@PathVariable' in part else 'body' if '@RequestBody' in part else 'other'
        if kind == 'other':
            required = None
        else:
            required = not bool(re.search(r'@RequestParam\([^)]*required\s*=\s*false', part, re.S))
        default = re.search(r'@RequestParam\([^)]*defaultValue\s*=\s*"([^"]*)"', part, re.S)
        if default:
            required = False
        result.append({'name': name, 'type': ptype, 'in': kind, 'required': required, 'default': default.group(1) if default else None})
    return result


def parse_file(path, root):
    raw = path.read_text(encoding='utf-8-sig')
    clean = mask(raw)
    package = re.search(r'\bpackage\s+([\w.]+)\s*;', clean)
    klass = re.search(r'\b(class|interface|enum)\s+(\w+)', clean)
    if not klass:
        return []
    class_name = klass.group(2)
    brace = clean.find('{', klass.end())
    if brace < 0:
        return []
    try:
        body_end = matching(clean, brace, '{', '}')
    except ValueError as error:
        raise ValueError(f'{path}: {error}') from error
    body = clean[brace + 1:body_end]
    header = clean[:brace]
    bases = annotation_paths(raw[:brace])
    entries = []
    for match in METHOD.finditer(body):
        opening = body.find('(', match.end() - 1)
        closing = matching(body, opening)
        before = clean[:brace + 1 + match.start()]
        blocks = list(BLOCK_END.finditer(before))
        boundary = max(before.rfind(';'), blocks[-1].end() if blocks else 0)
        annotations = raw[boundary + 1:brace + 1 + match.start()]
        if not MAPPING.search(annotations) and not SCHEDULE.search(annotations):
            continue
        prefix = body[max(0, match.start() - 300):match.start()]
        signature_start = max(prefix.rfind('\n'), prefix.rfind(';'), prefix.rfind('}')) + 1
        signature = raw[brace + 1 + signature_start:brace + 2 + closing]
        return_type = re.search(r'([\w<>?,.\[\] ]+)\s+' + re.escape(match.group(1)) + r'\s*\(', signature)
        ret = return_type.group(1).strip().split()[-1] if return_type else ''
        line = raw.count('\n', 0, brace + 1 + match.start()) + 1
        rel = path.relative_to(root).as_posix()
        if SCHEDULE.search(annotations):
            cron = re.search(r'@Scheduled\s*\(([^)]*)\)', annotations, re.S)
            entries.append({'kind': 'scheduled', 'class': class_name, 'method': match.group(1), 'path': cron.group(1).strip() if cron else '', 'line': line, 'file': rel})
            continue
        paths = annotation_paths(annotations) if MAPPING.search(annotations) else ['']
        mapping = MAPPING.search(annotations)
        annotation_name = mapping.group(1) if mapping else 'Request'
        method_block = re.search(r'\b(?:method|requestMethod)\s*=\s*(?:RequestMethod\.)?(\w+)', annotations)
        http_methods = re.findall(r'RequestMethod\.(\w+)', annotations)
        if annotation_name != 'Request' and not http_methods:
            http_methods = [annotation_name.upper()]
        if method_block:
            http_methods = [method_block.group(1).upper()]
        if not http_methods:
            http_methods = ['ANY']
        method_body_start = body.find('{', closing)
        calls = []
        if method_body_start >= 0:
            try:
                method_body_end = matching(body, method_body_start, '{', '}')
                method_body = body[method_body_start:method_body_end]
                fields = {name: ftype.strip() for ftype, name in re.findall(r'\bprivate\s+(?:final\s+)?([\w<>?,.\[\] ]+)\s+(\w+)\s*[;=]', body)}
                invoked = []
                for receiver, called in re.findall(r'\b(\w+)\s*\.\s*(\w+)\s*\(', method_body):
                    target = fields.get(receiver)
                    if target and target != 'CommonResult':
                        invoked.append(target + '.' + called)
                    elif receiver[:1].isupper() and receiver not in ('CommonResult', 'System'):
                        invoked.append(receiver + '.' + called)
                calls = sorted(set(invoked))
            except ValueError:
                pass
        security = sorted(set(re.findall(r'@(PreAuthorize|Secured|RolesAllowed|DataScope|Permission|SaCheckPermission|Inner)\b', annotations)))
        description_match = re.search(r'@ApiOperation\s*\(\s*(?:value\s*=\s*)?"((?:\\.|[^"\\])*)"', annotations, re.S)
        description = description_match.group(1) if description_match else ''
        for base in bases or ['']:
            for child in paths:
                for verb in http_methods:
                    entries.append({'kind': 'websocket' if annotation_name == 'Message' else 'http', 'class': class_name, 'package': package.group(1) if package else '', 'method': match.group(1), 'http_method': verb, 'path': '/' + (base.rstrip('/') + '/' + child.lstrip('/')).strip('/'), 'params': split_params(raw[brace + 2 + opening:brace + 1 + closing]), 'return_type': ret, 'line': line, 'file': rel, 'calls': calls, 'security': security, 'description': description, 'test_status': 'not-executed'})
    return entries


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--root', type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument('--out', type=Path, default=Path(__file__).resolve().parents[1] / 'test-reports')
    args = parser.parse_args()
    roots = [args.root / 'water-business/src/main/java', args.root / 'common-auth/src/main/java']
    entries = []
    for source_root in roots:
        for path in sorted(source_root.rglob('*.java')):
            entries.extend(parse_file(path, args.root))
    args.out.mkdir(parents=True, exist_ok=True)
    (args.out / 'endpoint-inventory.json').write_text(json.dumps(entries, ensure_ascii=False, indent=2), encoding='utf-8')
    fields = ['kind', 'http_method', 'path', 'class', 'method', 'description', 'params', 'return_type', 'calls', 'security', 'line', 'file', 'test_status']
    with (args.out / 'endpoint-inventory.csv').open('w', encoding='utf-8-sig', newline='') as stream:
        writer = csv.DictWriter(stream, fieldnames=fields)
        writer.writeheader()
        for entry in entries:
            row = dict(entry)
            for key in ('params', 'calls', 'security'):
                row[key] = json.dumps(row.get(key, []), ensure_ascii=False)
            writer.writerow({key: row.get(key, '') for key in fields})
    counts = {}
    for entry in entries:
        counts[entry['kind']] = counts.get(entry['kind'], 0) + 1
    print(json.dumps({'total': len(entries), 'counts': counts, 'controllers_or_entry_classes': len({e['class'] for e in entries})}, ensure_ascii=False))


if __name__ == '__main__':
    main()
