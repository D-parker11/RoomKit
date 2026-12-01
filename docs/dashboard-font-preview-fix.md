# Font family correction for the Dashboard preview

The supplied Android Studio rendering exception fails in ResourceHelper.getFont,
Typeface_Delegate.createFromDisk and Font_Builder_Delegate.createBuffer with a null
assetStream while inflating a TextView. The screenshot also shows the text views
that specify `fontFamily="sans"` as placeholders, while other text still renders.

The project used `android:fontFamily="sans"` in 68 layout attributes and one shared
text-appearance style. These 69 declarations now use the system family
`sans-serif`. This corrects a font-family declaration; the `sans` value of the
older `android:typeface` enum is a different attribute and is not changed.

Affected resources: Dashboard, Billing, Property overview, billing invoice rows,
modern Dashboard attention rows and the shared Body.Muted text appearance.
Dashboard accounts for 21 of the corrected declarations. Medium/bold settings,
text sizes, colors, spacing, view IDs and business logic are unchanged.

Android's Typeface implementation identifies its default family as `sans-serif`:
https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-31/+/refs/heads/main/android/graphics/Typeface.java

Run the repeatable source check:

```sh
python3 tools/check_xml_fonts.py
```

The XML/font, XML string, layout-dimension and package-reference checks pass.
Android compilation and Studio Layoutlib rendering have not been verified in the
editing environment. After pulling, sync/build the project and reopen the
Dashboard preview using API 35 and Theme.RoomKit. Runtime/Robolectric tests do
not replace validation in Android Studio's Layoutlib preview renderer.
