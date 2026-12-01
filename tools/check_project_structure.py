#!/usr/bin/env python3
"""Validate source/package alignment and Android class references (Python 3)."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
LEGACY_WORKER = 'com.example.roomkit.Date.Workers.InvoiceReminderWorker'
DATABASE = 'com.roomkit.data.local.AppDatabase'


def main():
    errors = []
    classes = set()
    count = 0
    for path in sorted((ROOT / 'app/src').glob('*/java/**/*')):
        if not path.is_file() or path.suffix not in ('.kt', '.java'):
            continue
        text = path.read_text()
        declaration = re.search(r'^package\s+([\w.]+)', text, re.M)
        if declaration is None:
            errors.append(f'Missing package: {path.relative_to(ROOT)}')
            continue
        package = declaration[1]
        actual = str(path).split('/java/', 1)[1].rsplit('/', 1)[0]
        if actual != package.replace('.', '/'):
            errors.append(f'Package/path mismatch: {path.relative_to(ROOT)}')
        if '/src/main/' in str(path):
            for name in re.findall(
                r'^(?:(?:public|internal|open|abstract|data|sealed|enum|annotation|value|inline|final|expect|actual)\s+)*'
                r'(?:class|object|interface)\s+(\w+)', text, re.M
            ):
                full_name = package + '.' + name
                if full_name in classes:
                    errors.append(f'Duplicate main declaration: {full_name}')
                classes.add(full_name)
        # The scheduled worker is the only intentionally preserved Date package.
        residual = text.replace(LEGACY_WORKER, '').replace(
            'package com.example.roomkit.Date.Workers', ''
        )
        if re.search(r'com\.(?:example\.roomkit\.Date\.|roomkit\.(?:Date\.|ui\.|data\.(?:repository|local\.(?:dao|model))\.))', residual):
            errors.append(f'Old package reference: {path.relative_to(ROOT)}')
        count += 1
    if DATABASE not in classes or LEGACY_WORKER not in classes:
        errors.append('Database or scheduled-worker compatibility identity changed')
    references = 0
    # Android resolves a leading dot against the app namespace. Preview contexts
    # use the same shorthand and must be validated too, not only full names.
    build = (ROOT / 'app/build.gradle.kts').read_text()
    namespace = re.search(r'\bnamespace\s*=\s*"([\w.]+)"', build)[1]
    for path in (ROOT / 'app/src/main').rglob('*.xml'):
        for node in ET.parse(path).iter():
            candidates = [node.tag] + [value for key, value in node.attrib.items()
                                       if key.endswith('}name') or key.endswith('}context')]
            for value in candidates:
                if value.startswith('.'):
                    value = namespace + value
                if value.startswith(('com.example.roomkit.', 'com.roomkit.')):
                    if value not in classes:
                        errors.append(f'Unknown Android XML class: {value} in {path.name}')
                    references += 1
    if errors:
        print('\n'.join(errors), file=sys.stderr)
        return 1
    print(f'PASS: {count} source files match their packages; {references} XML class references resolve.')
    print('PASS: database and persisted WorkManager worker identities preserved.')
    print('This source check does not compile the app or replace device testing.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
