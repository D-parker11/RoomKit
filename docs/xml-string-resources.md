# Shared XML string resources

Audited all 169 tracked Android source XML files at branch base `d9af6eedcd8417ff35c18ff1acec22d3271abd69`.

## Changes

- Replaced 282 hardcoded runtime text attributes in 28 XML files with `@string/...` references.
- Added 163 unique string values to the existing `app/src/main/res/values/strings.xml`. Matching existing values and repeated occurrences were reused for the other 119 substitutions.
- Covered layout text, form hints, helper text, currency prefixes/suffixes, accessibility/icon descriptions, bottom-navigation titles and navigation destination labels.
- Preserved existing resource entries. No new value duplicates an existing decoded value or another new value.
- Quoted new resource values retain whitespace such as the currency prefix. Original Android escape sequences are preserved.
- Fixed currency/unit/format symbols and sample numeric values are marked non-translatable where newly introduced.

No text wording, view IDs, layout hierarchy, dimensions, styles, navigation destinations or Kotlin/Java logic was changed. Preview-only `tools:` sample text and non-UI configuration values remain in their intended XML locations. Existing string, plural and array definitions are already resources and were not re-extracted.

## Verification

Static checks passed for all XML files, resource names and string references. An attribute-by-attribute comparison confirmed the 282 substitutions resolve to the original text, with unchanged whitespace and escape sequences. Existing strings and all Kotlin/Java files were preserved. The existing package/class-reference and layout-dimension checks also pass.

Run the reusable checks from the project root:

```sh
python3 tools/check_xml_strings.py
python3 tools/check_project_structure.py
python3 tools/check_layout_dimensions.py
```

The XML string checker covers known runtime text attributes and text-valued style items. It deliberately ignores design-preview text, font names, identifiers, dimensions and configuration values. It does not audit hardcoded strings in Kotlin/Java or supply additional language translations.

Android resource linking, build and runtime rendering remain separate checks:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

These Android commands were not executed in the editing environment. Inspect the updated app, including form hints, currency prefixes, menus and navigation titles, after building on the Android development machine.
