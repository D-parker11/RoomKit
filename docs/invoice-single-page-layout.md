# One-page invoices and receipts

The PDF generator uses the same complete layout for A4 and A5. It measures every
section before drawing, including the QR, all payment entries, discount reason
and final notes. It then scales the composition uniformly only if it would cross
the footer area. Short documents keep their existing size. The footer stays at
the paper edge and always reads `1 / 1`.

There are no section page breaks and no section height limit. Payment entries
after the first three remain included in an additional history section before
the notes. Text is not truncated or removed to meet the page limit. Very long
histories necessarily produce smaller print. QR dimensions are scaled uniformly
with their white margin, without changing the encoded payload.

This layout is shared by exported files used for opening, sharing and printing.
Existing downloaded PDFs keep their original pages; export a new PDF after
installing the updated application.

## Checks

Native canvas tests cover the reported two-payment receipt, an invoice with QR,
long payment histories, long discount text, both paper sizes, content bounds and
decoding the QR from the rendered page at the print adapter's 216 dpi.

```bash
./gradlew :app:testDebugUnitTest --tests '*InvoicePdfSinglePageTest'
```

The device test checks the actual Android PDF writer and reader for exactly one
physical page at the requested A4/A5 dimensions. Run with a connected emulator or
test phone:

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.roomkit.billing.pdf.InvoicePdfPaginationTest
```

The four canvas tests were executed successfully in an isolated JVM harness using
the production renderer, models and paper sizes, Robolectric 4.14.1 native graphics
and Android SDK 30. Preferences, Room types and the KHQR import wrapper were
substituted only in that harness; storage and banking parsing were outside its
scope. A4/A5 raster previews were visually reviewed. The full Gradle app build and
device PDF writer/reader test were not executed in that environment.
