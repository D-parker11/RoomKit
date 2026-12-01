# RoomKit project structure

This organization keeps the existing MVVM/Repository application in one Android module. It is a package/path refactor, not a rewrite: calculations, validation, SQL, database versions, resource names, application ID and save behavior are unchanged.

## Production source

Most code lives under `app/src/main/java/com/example/roomkit/`. Each source file's package matches its directory. Kotlin and Java remain together in the existing Android `java` source root; a second source root is unnecessary.

| Folder | Responsibility |
| --- | --- |
| `MainActivity.kt` | Application activity and navigation shell |
| `billing/` | Billing calculations, periods, invoice items, status, and account allocation rules |
| `billing/pdf/` | Invoice/receipt PDF model, generation, paper size, and printing |
| `core/files/` | Shared Android file-provider integration |
| `core/format/` | Shared currency formatting |
| `core/validation/` | Shared input normalization |
| `data/backup/` | Encrypted backup export/import and cryptography |
| `data/local/dao/` | Room database queries |
| `data/local/entity/` | Stored Room entities |
| `data/local/migration/` | Existing schema migrations and SQL guards |
| `data/local/model/` | Database relation/projection models |
| `data/preferences/` | Billing defaults model |
| `data/repository/` | Existing repositories and associated data results/validation |
| `payments/khqr/` | Reusable receiving KHQR parsing and image helpers |
| `payments/qr/` | Payment QR payload/bitmap/image helpers |
| `reminders/` | Reminder scheduling, policy, notifications and storage |
| `ui/common/` | Shared dialog, text and layout components |
| `ui/factory/` | Existing ViewModel factory |
| `ui/billing/` | Invoice screens, drafts, payment recording, adapters and ViewModels |
| `ui/property/` | Property setup, editing and overview |
| `ui/rooms/` | Room screens, adapters, ViewModels and screen state |
| `ui/tenants/` | Tenant screens, adapters and ViewModels |
| `ui/movein/`, `ui/moveout/` | Tenancy workflows and their screen state |
| `ui/meters/` | Meter reading and replacement screens |
| `ui/dashboard/` | Dashboard and shared month picker |
| `ui/payments/` | Payment activity list and screen state |
| `ui/payments/setup/` | Receiving QR setup screen and ViewModel |
| `ui/reminders/` | Reminder list screen and screen state |
| `ui/reports/` | Report screens, presentation models, formatting and charts |
| `ui/settings/`, `ui/settings/tools/` | Settings, billing defaults, backup and month tools screens |
| `ui/onboarding/`, `ui/more/` | Welcome/startup and More screens |

Repositories may still use pre-existing presentation models. This change does not introduce dependency inversion or redesign model ownership inside a file: doing that would go beyond folder organization.

## Two compatibility anchors

- `app/src/main/java/com/roomkit/data/local/AppDatabase.kt` retains package `com.roomkit.data.local`. The database class identity and existing `app/schemas/com.roomkit.data.local.AppDatabase/` schema export history remain stable.
- `app/src/main/java/com/example/roomkit/Date/Workers/InvoiceReminderWorker.kt` retains its existing qualified class name. WorkManager persists that name for already queued work. Moving its *file* to the matching directory fixes the old path mismatch while allowing existing reminders to run.

These are deliberate compatibility locations, not new patterns for future classes. New screens and helpers use the lowercase packages above. The app namespace and application ID remain `com.example.roomkit`.

## Resources, tests, and support files

| Folder | Purpose |
| --- | --- |
| `app/src/main/res/layout/` | Android screen, dialog, bottom-sheet and item layouts |
| `app/src/main/res/drawable/`, `color/`, `values/` | Shared icons, selectors, colors, styles, strings and dimensions |
| `app/src/main/res/navigation/` | Navigation graphs referencing the relocated screens |
| `app/src/test/` | JVM/Robolectric tests, aligned with their declared packages |
| `app/src/androidTest/` | Device tests |
| `app/src/testShared/` | Existing shared checks used by both test source sets |
| `app/schemas/` | Versioned Room schema history; not moved |
| `docs/` | Project guides and existing audit/evidence documents |
| `tools/` | Repeatable project/resource source checks |
| `gradle/` | Existing Gradle wrapper and dependency configuration |

Android resource folders are intentionally kept in their standard locations. Do not nest layouts under arbitrary screen folders, move generated build outputs into source, or edit generated ViewBinding/Room classes.

## Naming and future work

- Use lowercase package segments and a filename matching its main class where there is one.
- Add a screen beside its related ViewModel, adapter and UI state under the appropriate `ui` feature.
- Reuse the shared `values/styles.xml`, `colors.xml` and `dimens.xml` resources.
- Put database queries in `data/local/dao`, stored records in `entity`, and existing SQL migration helpers in `migration`.
- Put new repositories in `data/repository`; do not duplicate a repository for each screen.
- See [source-file-moves.csv](source-file-moves.csv) for every old/new source path.

Examples of corrected filenames include `InvoiceReminderPolicy.kt`, `InvoiceReminderScheduler.kt`, `OpeningInsets.kt`, `BillingDetailsSchema.kt`, `InvoiceItemsSchema.kt`, `PropertyConstraintSchema.kt`, `MoveInUiState.kt`, and the `Reminders*` screen classes. Class names and function names themselves were not renamed.

## Validation

The refactor was compared against branch commit `9e17e5688493e8d4d2f02707c68834661fd64e35`:

- 195 Kotlin/Java file bodies match the originals after excluding package/import changes and translating qualified references.
- All source paths match package declarations; project-local imports and 34 qualified Android XML class references resolve.
- Existing Gradle configuration, database version/identity, worker identity, authorities, SQL and XML resource contents are preserved except the required class references.
- The source guard still passes for 57 layouts and 1,813 view elements.

Repeat source checks:

```sh
python3 tools/check_project_structure.py
python3 tools/check_layout_dimensions.py
```

Android build and runtime tests still need to be executed on a machine with the Android SDK and Gradle distribution:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

After a successful build, run the updated app and check navigation, property/room/tenant forms, invoice issue/payment/PDF, QR import and reminders. The successful inflation test result reported before this package refactor does not validate this newer change.
