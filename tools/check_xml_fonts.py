#!/usr/bin/env python3
"""Catch the legacy typeface alias accidentally used as an XML font family."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
FONT_FAMILY = '{http://schemas.android.com/apk/res/android}fontFamily'


def main():
    failures = []
    files = sorted((ROOT / 'app/src').rglob('*.xml'))
    for path in files:
        for node in ET.parse(path).iter():
            if node.get(FONT_FAMILY) == 'sans':
                failures.append(f'{path.relative_to(ROOT)}: android:fontFamily="sans"')
            if node.tag == 'item' and node.get('name') == 'android:fontFamily':
                if (node.text or '').strip() == 'sans':
                    failures.append(f'{path.relative_to(ROOT)}: fontFamily style item uses sans')
    if failures:
        print('\n'.join(failures), file=sys.stderr)
        print('Use sans-serif for fontFamily. The legacy android:typeface="sans" enum is separate.',
              file=sys.stderr)
        return 1
    print(f'PASS: {len(files)} XML files checked; no fontFamily="sans" declarations remain.')
    print('This checks the known alias defect; it does not reproduce Android Studio Layoutlib rendering.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
