# Campus Lab & Equipment Lending System (Java OOP)

A pure-Java object-oriented desktop application built with **Java Swing**, **Java Serialization file persistence**, **Java Streams & `java.time`**, and a **pure-Java PDF 1.4 exporter** (zero external dependencies).

## Architecture & OOP Highlights
- **Polymorphism & Inheritance:** `User` (`Teacher`, `LabFaculty`), `Equipment` (`ApparatusKit`, `MeasuringInstrument`, `LabTool`), implementing `Identifiable` and `Lendable`.
- **Generic Repository & Persistence:** `Repository<T, ID>` and `InMemoryFileRepository<T>` persisting domain objects to `.dat` files in `data/`.
- **Observer Pattern:** `DataStore` notifies `DataChangeListener` views whenever state changes.
- **Role & Laboratory Access Control:** `AuthService` restricts Teacher vs. Lab Faculty actions and enforces laboratory-scoped permissions (`UnauthorizedAccessException`).
- **Live Session Room Counter:** When a session is active (`LIVE`), Teachers and Lab Assistants enter a dedicated Live Session Room with a live timer, participant roster (add existing or new Teachers & Lab Assistants), and a counter-style one-item-at-a-time equipment lending & confirmation workflow.
- **Immutability & Auditability:** `LendingTransaction` audit log and `ReportLockedException` enforcing read-only approved reports.
- **Pure-Java Exporters:** `SimplePdfWriter` / `PdfReportExporter` (valid PDF 1.4 for session reports, consolidated analytics, and full equipment inventory) and `CsvReportExporter`.

## Modules Implemented
1. **My Profile & Role Access:** Teacher & Lab Faculty login, role-based dashboards, dedicated logged-in user profile management, and dynamic Teacher/Lab Assistant assignment in live sessions.
2. **Physics & Chemistry Equipment Management:** Add/update/remove apparatus kits, measuring instruments, glassware, thermal/safety gear & data loggers; assign to labs, search & filter, availability & condition tracking, and export full Inventory PDF.
3. **Equipment Lending & Live Counter:** Teacher requests with quantity & session, live room counter one-click lend & confirm, Lab Faculty approve/reject, checkout, return date/time recording, return verification, complete transaction history.
4. **Laboratory & Presentation Session Management:** Create practical experiment or presentation/colloquium sessions, launch Live Session Room, add Teachers & Lab Assistants, link equipment requests, track status, record activities, mark completed.
5. **Session Reporting:** Auto-populated session & equipment summary, observations/remarks, damage/missing item reporting, submit to Lab Faculty, approve & lock or request corrections, export individual PDF.
6. **Analytics & Overall Reports:** Total/teacher/lab/equipment/damage/pending-report stats, monthly & semester-wise breakdowns, date & teacher filtering, export consolidated PDF & CSV.

## Running & Testing
```bash
# Run tests
./test.sh

# Launch the Swing GUI application
./run.sh
```

## Demo Accounts (Password: `pass123`)
- **Teachers:** `rajeshwari` (Dr. Rajeshwari Nair - Physics), `karthik` (Prof. Karthik Subramanian - Chemistry), `ananya` (Dr. Ananya Deshmukh - Chemistry), `rohan` (Dr. Rohan Kulkarni - Physics)
- **Lab Faculty / Assistants:** `vikram` (Mr. Vikram Kulkarni - `PHY-101`, `PHY-204`), `deepika` (Ms. Deepika Menon - `CHM-201`, `CHM-302`), `siddharth` (Mr. Siddharth Rao - `PHY-101`, `CHM-201`)
