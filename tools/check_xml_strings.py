#!/usr/bin/env python3
"""Find hardcoded user-facing XML text without flagging preview/config values."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
ANDROID = 'http://schemas.android.com/apk/res/android'
APP = 'http://schemas.android.com/apk/res-auto'
TEXT_ATTRIBUTES = {
    'text', 'hint', 'contentDescription', 'title', 'summary', 'summaryOn',
    'summaryOff', 'dialogTitle', 'dialogMessage', 'positiveButtonText',
    'negativeButtonText', 'textOn', 'textOff', 'tooltipText', 'prompt', 'label',
    'accessibilityPaneTitle', 'stateDescription', 'suffixText', 'prefixText',
    'helperText', 'errorContentDescription', 'errorText', 'placeholderText',
    'endIconContentDescription', 'startIconContentDescription',
    'counterOverflowDescription', 'counterContentDescription', 'character',
}


def is_literal(value):
    return bool(value.strip()) and not value.startswith(('@', '?'))


def main():
    failures = []
    paths = sorted((ROOT / 'app/src').rglob('*.xml'))
    for path in paths:
        for node in ET.parse(path).iter():
            for attribute, value in node.attrib.items():
                if not attribute.startswith(('{'+ANDROID+'}', '{'+APP+'}')):
                    continue
                name = attribute.rsplit('}', 1)[-1]
                if name in TEXT_ATTRIBUTES and is_literal(value):
                    failures.append(f'{path.relative_to(ROOT)}: {name}={value!r}')
            # A text-valued item inside a style is a user-facing value too.
            # Actual string/plural/array contents already belong in values XML.
            if node.tag == 'style':
                for item in node:
                    if item.get('name', '').split(':')[-1] in TEXT_ATTRIBUTES:
                        if is_literal(item.text or ''):
                            failures.append(f'{path.relative_to(ROOT)}: style {item.get("name")}')
    if failures:
        print('\n'.join(failures), file=sys.stderr)
        return 1
    print(f'PASS: {len(paths)} XML files checked; no hardcoded runtime UI text found.')
    print('Preview tools attributes, identifiers, fonts, dimensions and configuration values are excluded.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
