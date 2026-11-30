#!/usr/bin/env python3
"""Infer entity-to-table metadata without requiring a live database."""
import argparse
import csv
import json
import re
from pathlib import Path


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--root', type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument('--out', type=Path, default=Path(__file__).resolve().parents[1] / 'test-reports')
    args = parser.parse_args()
    tables = {}
    source_paths = list((args.root / 'water-business/src/main/java').rglob('*.java')) + list((args.root / 'common-auth/src/main/java').rglob('*.java'))
    for path in sorted(source_paths):
        raw = path.read_text(encoding='utf-8-sig')
        table = re.search(r'@TableName\s*\(\s*(?:value\s*=\s*)?"([^"]+)"', raw)
        if not table:
            continue
        klass = re.search(r'\bclass\s+(\w+)', raw)
        fields = []
        body_start = raw.find('{', klass.end()) if klass else -1
        body = raw[body_start + 1:] if body_start >= 0 else raw
        for match in re.finditer(r'(?m)^\s*(?:@\w+(?:\([^)]*\))?\s*)*private\s+([\w<>?,.\[\]]+)\s+(\w+)\s*(?:=[^;]+)?;', body):
            line = raw.count('\n', 0, body_start + 1 + match.start()) + 1
            segment_start = body.rfind(';', 0, match.start()) + 1
            annotations = re.findall(r'@(\w+)(?:\(([^)]*)\))?', body[segment_start:match.end()])
            latest = {}
            for name, value in annotations:
                latest[name] = value
            column = re.search(r'\b(?:value|name)\s*=\s*"([^"]+)"', latest.get('TableField', ''))
            fields.append({
                'field': match.group(2), 'java_type': match.group(1),
                'column': column.group(1) if column else re.sub(r'(?<!^)(?=[A-Z])', '_', match.group(2)).upper(),
                'primary_key': 'TableId' in latest,
                'id_type': re.search(r'type\s*=\s*IdType\.(\w+)', latest.get('TableId', '')).group(1) if re.search(r'type\s*=\s*IdType\.(\w+)', latest.get('TableId', '')) else None,
                'annotations': sorted(latest), 'line': line
            })
        tables.setdefault(table.group(1), []).append({'entity': klass.group(1) if klass else '', 'file': path.relative_to(args.root).as_posix(), 'fields': fields})
    rows = []
    for table, entities in sorted(tables.items()):
        for entity in entities:
            for field in entity['fields']:
                rows.append({'table': table, 'entity': entity['entity'], **field, 'file': entity['file']})
    args.out.mkdir(parents=True, exist_ok=True)
    (args.out / 'database-inventory.json').write_text(json.dumps(tables, ensure_ascii=False, indent=2), encoding='utf-8')
    with (args.out / 'database-inventory.csv').open('w', encoding='utf-8-sig', newline='') as stream:
        writer = csv.DictWriter(stream, fieldnames=['table', 'entity', 'field', 'column', 'java_type', 'primary_key', 'id_type', 'annotations', 'line', 'file'])
        writer.writeheader()
        for row in rows:
            row = dict(row)
            row['annotations'] = ','.join(row['annotations'])
            writer.writerow(row)
    print(json.dumps({'tables': len(tables), 'entities': sum(map(len, tables.values())), 'fields': len(rows), 'composite_or_shared_tables': {k: len(v) for k, v in tables.items() if len(v) > 1}}, ensure_ascii=False))


if __name__ == '__main__':
    main()
