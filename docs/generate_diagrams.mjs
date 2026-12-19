import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const assetsDir = path.join(__dirname, 'assets');
fs.mkdirSync(assetsDir, { recursive: true });

// ---------------------------------------------------------------------------
// 1. Layered System Architecture Diagram (1600 x 980)
// ---------------------------------------------------------------------------
const archHtml = `<!DOCTYPE html>
<html>
<head><meta charset="utf-8" />
<style>
  body { margin: 0; background: #ffffff; font-family: "Inter", "DejaVu Sans", Arial, sans-serif; }
  svg { display: block; }
</style>
</head>
<body>
<svg xmlns="http://www.w3.org/2000/svg" width="1600" height="980" viewBox="0 0 1600 980">
  <rect width="1600" height="980" fill="#ffffff"/>
  <defs>
    <marker id="arrow" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L0,6 L9,3 z" fill="#334155"/>
    </marker>
    <marker id="arrowBlue" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L0,6 L9,3 z" fill="#1d4ed8"/>
    </marker>
    <marker id="arrowTeal" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L0,6 L9,3 z" fill="#0f766e"/>
    </marker>
    <style>
      .title { font-size: 26px; font-weight: 700; fill: #0f172a; text-anchor: middle; }
      .sub { font-size: 14px; fill: #475569; text-anchor: middle; }
      .layer-ui { fill: #eff6ff; stroke: #1d4ed8; stroke-width: 2.2; rx: 14; }
      .layer-srv { fill: #f0fdf4; stroke: #15803d; stroke-width: 2.2; rx: 14; }
      .layer-db { fill: #fefce8; stroke: #b45309; stroke-width: 2.2; rx: 14; }
      .layer-exp { fill: #faf5ff; stroke: #7e22ce; stroke-width: 2.2; rx: 14; }
      .ltitle { font-size: 17px; font-weight: 700; fill: #0f172a; }
      .box { fill: #ffffff; stroke: #94a3b8; stroke-width: 1.5; rx: 10; }
      .btitle { font-size: 13.5px; font-weight: 700; fill: #0f172a; text-anchor: middle; }
      .bsub { font-size: 11.5px; fill: #475569; text-anchor: middle; }
      .conn { stroke: #334155; stroke-width: 2; fill: none; marker-end: url(#arrow); }
      .obs { stroke: #0f766e; stroke-width: 2; stroke-dasharray: 6,4; fill: none; marker-end: url(#arrowTeal); }
      .clbl { font-size: 12px; font-weight: 700; fill: #0f766e; }
    </style>
  </defs>

  <text x="800" y="42" class="title">Campus Lab &amp; Equipment Lending System — 3-Layer OOP Architecture</text>
  <text x="800" y="68" class="sub">Presentation (Java Swing UI) • Business Logic (Services, Access Control &amp; Exporters) • Persistence (Serialized Repositories + Observer Sync)</text>

  <!-- LAYER 1: FRONTEND -->
  <rect x="60" y="95" width="1480" height="240" class="layer-ui"/>
  <text x="86" y="128" class="ltitle">1. Presentation Layer (com.campuslab.ui)</text>

  <rect x="86" y="148" width="215" height="78" class="box"/>
  <text x="193" y="177" class="btitle">LoginFrame</text>
  <text x="193" y="198" class="bsub">Role Gate (Teacher / Lab Faculty)</text>
  <text x="193" y="214" class="bsub">Demo Account Switcher</text>

  <rect x="320" y="148" width="235" height="78" class="box"/>
  <text x="437" y="177" class="btitle">MainFrame &amp; Theme</text>
  <text x="437" y="198" class="bsub">Centered Search • Top-Right Profile</text>
  <text x="437" y="214" class="bsub">Collapsible Rail • Rounded Dark UI</text>

  <rect x="574" y="148" width="230" height="78" class="box"/>
  <text x="689" y="177" class="btitle">Dashboard &amp; Charts</text>
  <text x="689" y="198" class="bsub">DashboardHomePanel • KPIs</text>
  <text x="689" y="214" class="bsub">InteractiveChartsPanel</text>

  <rect x="823" y="148" width="230" height="78" class="box"/>
  <text x="938" y="177" class="btitle">Sessions &amp; Live Room</text>
  <text x="938" y="198" class="bsub">SessionPanel • LiveSessionRoomPanel</text>
  <text x="938" y="214" class="bsub">Branch Presets (SessionDialogs)</text>

  <rect x="1072" y="148" width="225" height="78" class="box"/>
  <text x="1184" y="177" class="btitle">Operations Panels</text>
  <text x="1184" y="198" class="bsub">EquipmentPanel • LendingPanel</text>
  <text x="1184" y="214" class="bsub">SessionReportPanel</text>

  <rect x="1315" y="148" width="205" height="78" class="box"/>
  <text x="1417" y="177" class="btitle">Insights &amp; Profile</text>
  <text x="1417" y="198" class="bsub">AnalyticsPanel • SqlConsolePanel</text>
  <text x="1417" y="214" class="bsub">ProfilePanel (Sign Out)</text>

  <rect x="86" y="242" width="1434" height="72" class="box"/>
  <text x="803" y="271" class="btitle">AppContext (Composition Root) + DataChangeListener Observer Callback (MainFrame.onDataChanged)</text>
  <text x="803" y="294" class="bsub">All Swing panels read/write exclusively through service APIs and refresh reactively on Swing EDT when DataStore notifies listeners.</text>

  <!-- LAYER 2: SERVICES & EXPORTERS -->
  <rect x="60" y="385" width="1100" height="250" class="layer-srv"/>
  <text x="86" y="418" class="ltitle">2. Business &amp; Service Layer (com.campuslab.service &amp; com.campuslab.exception)</text>

  <rect x="86" y="440" width="195" height="84" class="box"/>
  <text x="183" y="470" class="btitle">AuthService</text>
  <text x="183" y="491" class="bsub">Role &amp; Branch Scoping</text>
  <text x="183" y="508" class="bsub">Physics vs Chemistry Labs</text>

  <rect x="297" y="440" width="195" height="84" class="box"/>
  <text x="394" y="470" class="btitle">EquipmentService</text>
  <text x="394" y="491" class="bsub">CRUD, Lab Reassignment</text>
  <text x="394" y="508" class="bsub">Live Search &amp; Sub-parts</text>

  <rect x="508" y="440" width="195" height="84" class="box"/>
  <text x="605" y="470" class="btitle">SessionService</text>
  <text x="605" y="491" class="bsub">Branch Isolation Check</text>
  <text x="605" y="508" class="bsub">Live Room &amp; Direct End</text>

  <rect x="719" y="440" width="205" height="84" class="box"/>
  <text x="821" y="470" class="btitle">LendingService</text>
  <text x="821" y="491" class="bsub">Counter Lend &amp; Return</text>
  <text x="821" y="508" class="bsub">Audit Trail Generation</text>

  <rect x="940" y="440" width="195" height="84" class="box"/>
  <text x="1037" y="470" class="btitle">Report &amp; Analytics</text>
  <text x="1037" y="491" class="bsub">Direct Report Locking</text>
  <text x="1037" y="508" class="bsub">Java Streams Aggregation</text>

  <rect x="86" y="542" width="1049" height="72" class="box"/>
  <text x="610" y="570" class="btitle">Domain Models (com.campuslab.model) &amp; Exception Guardrails (LabSystemException Hierarchy)</text>
  <text x="610" y="592" class="bsub">User (Teacher / LabFaculty) • Equipment (ApparatusKit / MeasuringInstrument / LabTool) • Laboratory • LabSession • EquipmentRequest • SessionReport</text>

  <!-- EXPORTERS -->
  <rect x="1190" y="385" width="350" height="250" class="layer-exp"/>
  <text x="1216" y="418" class="ltitle">Export Engine (com.campuslab.export)</text>

  <rect x="1216" y="440" width="298" height="84" class="box"/>
  <text x="1365" y="470" class="btitle">SimplePdfWriter &amp; PdfReportExporter</text>
  <text x="1365" y="491" class="bsub">Pure-Java PDF 1.4 Generator (No Deps)</text>
  <text x="1365" y="508" class="bsub">Session, Inventory, Analytics, Architecture</text>

  <rect x="1216" y="542" width="298" height="72" class="box"/>
  <text x="1365" y="570" class="btitle">CsvReportExporter</text>
  <text x="1365" y="592" class="bsub">Consolidated Analytics CSV Export</text>

  <!-- LAYER 3: PERSISTENCE -->
  <rect x="60" y="690" width="1480" height="235" class="layer-db"/>
  <text x="86" y="723" class="ltitle">3. Data &amp; Persistence Layer (com.campuslab.repository &amp; com.campuslab.util)</text>

  <rect x="86" y="742" width="440" height="74" class="box"/>
  <text x="306" y="770" class="btitle">DataStore &amp; Repository&lt;T, String&gt;</text>
  <text x="306" y="792" class="bsub">InMemoryFileRepository&lt;T&gt; (Thread-safe LinkedHashMap + Disk Sync)</text>

  <rect x="546" y="742" width="460" height="74" class="box"/>
  <text x="776" y="770" class="btitle">SeedDataLoader &amp; IdGenerator</text>
  <text x="776" y="792" class="bsub">5 Physics Labs (PHY-1..5) + 5 Chemistry Labs (CHM-1..5) + Branch Users</text>

  <rect x="1026" y="742" width="494" height="74" class="box"/>
  <text x="1273" y="770" class="btitle">Read-Only SQL Query Engine (SqlConsolePanel)</text>
  <text x="1273" y="792" class="bsub">SELECT, WHERE, ORDER BY, LIMIT, SHOW TABLES, DESCRIBE over Repositories</text>

  <rect x="86" y="832" width="1434" height="72" class="box"/>
  <text x="803" y="861" class="btitle">Serialized Persistence Stores (data/*.dat)</text>
  <text x="803" y="883" class="bsub">users.dat  •  laboratories.dat  •  equipment.dat  •  sessions.dat  •  requests.dat  •  transactions.dat  •  reports.dat</text>

  <!-- ARROWS -->
  <line x1="610" y1="335" x2="610" y2="385" class="conn"/>
  <line x1="1365" y1="335" x2="1365" y2="385" class="conn"/>
  <line x1="610" y1="635" x2="610" y2="690" class="conn"/>
  <line x1="1365" y1="635" x2="1365" y2="690" class="conn"/>
  <path d="M 60 778 L 28 778 L 28 278 L 86 278" class="obs"/>
  <text x="36" y="365" class="clbl">Observer: notifyChanged()</text>
</svg>
</body>
</html>`;

// ---------------------------------------------------------------------------
// 2. UML Class Hierarchy & Domain Relationships Diagram (1680 x 1060)
// ---------------------------------------------------------------------------
const umlHtml = `<!DOCTYPE html>
<html>
<head><meta charset="utf-8" />
<style>
  body { margin: 0; background: #ffffff; font-family: "Inter", "DejaVu Sans", Arial, sans-serif; }
  svg { display: block; }
</style>
</head>
<body>
<svg xmlns="http://www.w3.org/2000/svg" width="1680" height="1060" viewBox="0 0 1680 1060">
  <rect width="1680" height="1060" fill="#ffffff"/>
  <defs>
    <marker id="inh" markerWidth="14" markerHeight="14" refX="13" refY="7" orient="auto" markerUnits="userSpaceOnUse">
      <polygon points="0,1 13,7 0,13" fill="#ffffff" stroke="#1d4ed8" stroke-width="2"/>
    </marker>
    <marker id="impl" markerWidth="14" markerHeight="14" refX="13" refY="7" orient="auto" markerUnits="userSpaceOnUse">
      <polygon points="0,1 13,7 0,13" fill="#ffffff" stroke="#0f766e" stroke-width="2"/>
    </marker>
    <marker id="assoc" markerWidth="10" markerHeight="10" refX="9" refY="5" orient="auto" markerUnits="userSpaceOnUse">
      <path d="M0,1 L9,5 L0,9" fill="none" stroke="#475569" stroke-width="1.8"/>
    </marker>
    <style>
      .title { font-size: 25px; font-weight: 700; fill: #0f172a; text-anchor: middle; }
      .sub { font-size: 13.5px; fill: #475569; text-anchor: middle; }
      .iface { fill: #ecfdf5; stroke: #0f766e; stroke-width: 2; }
      .abs { fill: #eff6ff; stroke: #1d4ed8; stroke-width: 2; }
      .cls { fill: #f8fafc; stroke: #334155; stroke-width: 1.8; }
      .hdr-if { fill: #d1fae5; }
      .hdr-ab { fill: #dbeafe; }
      .hdr-cl { fill: #e2e8f0; }
      .cname { font-size: 13.5px; font-weight: 700; fill: #0f172a; text-anchor: middle; }
      .cstereo { font-size: 11px; font-style: italic; fill: #0f766e; text-anchor: middle; }
      .cstereo-ab { font-size: 11px; font-style: italic; fill: #1d4ed8; text-anchor: middle; }
      .cattr { font-size: 11.2px; fill: #1e293b; font-family: "DejaVu Sans Mono", monospace; }
      .line-inh { stroke: #1d4ed8; stroke-width: 2; fill: none; marker-end: url(#inh); }
      .line-impl { stroke: #0f766e; stroke-width: 1.8; stroke-dasharray: 6,4; fill: none; marker-end: url(#impl); }
      .line-assoc { stroke: #475569; stroke-width: 1.6; fill: none; marker-end: url(#assoc); }
      .rlbl { font-size: 11.5px; font-weight: 700; fill: #b91c1c; }
    </style>
  </defs>

  <text x="840" y="40" class="title">UML Class Diagram — Campus Lab &amp; Equipment Lending System</text>
  <text x="840" y="64" class="sub">Interfaces (Identifiable, Lendable) • Polymorphic Inheritance (User, Equipment) • Branch-Scoped Domain Entities</text>

  <!-- INTERFACES -->
  <rect x="330" y="90" width="230" height="78" rx="6" class="iface"/>
  <rect x="330" y="90" width="230" height="40" rx="6" class="hdr-if"/>
  <text x="445" y="106" class="cstereo">&lt;&lt;interface&gt;&gt;</text>
  <text x="445" y="123" class="cname">Identifiable</text>
  <text x="342" y="152" class="cattr">+ getId(): String</text>

  <rect x="1080" y="90" width="280" height="106" rx="6" class="iface"/>
  <rect x="1080" y="90" width="280" height="40" rx="6" class="hdr-if"/>
  <text x="1220" y="106" class="cstereo">&lt;&lt;interface&gt;&gt;</text>
  <text x="1220" y="123" class="cname">Lendable</text>
  <text x="1092" y="150" class="cattr">+ isAvailableForQuantity(q): boolean</text>
  <text x="1092" y="167" class="cattr">+ allocate(q): void</text>
  <text x="1092" y="184" class="cattr">+ release(q, damaged): void</text>

  <!-- ABSTRACT USER -->
  <rect x="140" y="235" width="330" height="148" rx="6" class="abs"/>
  <rect x="140" y="235" width="330" height="42" rx="6" class="hdr-ab"/>
  <text x="305" y="252" class="cstereo-ab">&lt;&lt;abstract&gt;&gt;</text>
  <text x="305" y="269" class="cname">User</text>
  <text x="152" y="296" class="cattr">- id, username, passwordHash</text>
  <text x="152" y="313" class="cattr">- fullName, email, department, phone</text>
  <text x="152" y="330" class="cattr">- role: Role</text>
  <line x1="140" y1="342" x2="470" y2="342" stroke="#93c5fd" stroke-width="1"/>
  <text x="152" y="360" class="cattr">+ verifyPassword(raw): boolean</text>
  <text x="152" y="376" class="cattr">+ getDashboardTitle(): String {abstract}</text>

  <!-- TEACHER & LABFACULTY -->
  <rect x="50" y="450" width="240" height="122" rx="6" class="cls"/>
  <rect x="50" y="450" width="240" height="30" rx="6" class="hdr-cl"/>
  <text x="170" y="470" class="cname">Teacher</text>
  <text x="62" y="500" class="cattr">- employeeCode: String</text>
  <text x="62" y="517" class="cattr">- subjects: List&lt;String&gt;</text>
  <line x1="50" y1="528" x2="290" y2="528" stroke="#cbd5e1" stroke-width="1"/>
  <text x="62" y="546" class="cattr">+ getDashboardTitle()</text>
  <text x="62" y="562" class="cattr">+ getSubjects()</text>

  <rect x="315" y="450" width="250" height="122" rx="6" class="cls"/>
  <rect x="315" y="450" width="250" height="30" rx="6" class="hdr-cl"/>
  <text x="440" y="470" class="cname">LabFaculty</text>
  <text x="327" y="500" class="cattr">- designation: String</text>
  <text x="327" y="517" class="cattr">- assignedLabIds: Set&lt;String&gt;</text>
  <line x1="315" y1="528" x2="565" y2="528" stroke="#cbd5e1" stroke-width="1"/>
  <text x="327" y="546" class="cattr">+ canManageLab(labId): boolean</text>
  <text x="327" y="562" class="cattr">+ assignLab(labId): void</text>

  <!-- LABORATORY -->
  <rect x="615" y="235" width="255" height="148" rx="6" class="cls"/>
  <rect x="615" y="235" width="255" height="30" rx="6" class="hdr-cl"/>
  <text x="742" y="255" class="cname">Laboratory</text>
  <text x="627" y="285" class="cattr">- id, code (PHY-1..5 / CHM-1..5)</text>
  <text x="627" y="302" class="cattr">- name (Lab 1..Lab 5)</text>
  <text x="627" y="319" class="cattr">- department: Physics | Chemistry</text>
  <text x="627" y="336" class="cattr">- building, capacity</text>
  <line x1="615" y1="348" x2="870" y2="348" stroke="#cbd5e1" stroke-width="1"/>
  <text x="627" y="368" class="cattr">+ getDepartment(): String</text>

  <!-- ABSTRACT EQUIPMENT -->
  <rect x="1030" y="235" width="380" height="162" rx="6" class="abs"/>
  <rect x="1030" y="235" width="380" height="42" rx="6" class="hdr-ab"/>
  <text x="1220" y="252" class="cstereo-ab">&lt;&lt;abstract&gt;&gt;</text>
  <text x="1220" y="269" class="cname">Equipment</text>
  <text x="1042" y="296" class="cattr">- id, name, category, laboratoryId</text>
  <text x="1042" y="313" class="cattr">- totalQty, availableQty, damagedQty</text>
  <text x="1042" y="330" class="cattr">- condition, status, manufacturer</text>
  <line x1="1030" y1="342" x2="1410" y2="342" stroke="#93c5fd" stroke-width="1"/>
  <text x="1042" y="360" class="cattr">+ allocate(q) / release(q, dmg)</text>
  <text x="1042" y="377" class="cattr">+ getSpecificDetails(): String {abstract}</text>

  <!-- EQUIPMENT SUBCLASSES -->
  <rect x="920" y="455" width="220" height="106" rx="6" class="cls"/>
  <rect x="920" y="455" width="220" height="30" rx="6" class="hdr-cl"/>
  <text x="1030" y="475" class="cname">ApparatusKit</text>
  <text x="932" y="505" class="cattr">- apparatusSetup: String</text>
  <text x="932" y="522" class="cattr">- bundledComponents: String</text>
  <text x="932" y="544" class="cattr">+ getSpecificDetails()</text>

  <rect x="1160" y="455" width="235" height="106" rx="6" class="cls"/>
  <rect x="1160" y="455" width="235" height="30" rx="6" class="hdr-cl"/>
  <text x="1277" y="475" class="cname">MeasuringInstrument</text>
  <text x="1172" y="505" class="cattr">- measurementRange: String</text>
  <text x="1172" y="522" class="cattr">- calibrated: boolean</text>
  <text x="1172" y="544" class="cattr">+ getSpecificDetails()</text>

  <rect x="1415" y="455" width="225" height="106" rx="6" class="cls"/>
  <rect x="1415" y="455" width="225" height="30" rx="6" class="hdr-cl"/>
  <text x="1527" y="475" class="cname">LabTool</text>
  <text x="1427" y="505" class="cattr">- powerOrSpecRating: String</text>
  <text x="1427" y="522" class="cattr">- safetyGearRequired: boolean</text>
  <text x="1427" y="544" class="cattr">+ getSpecificDetails()</text>

  <!-- WORKFLOW ENTITIES (BOTTOM ROW) -->
  <rect x="50" y="690" width="350" height="175" rx="6" class="cls"/>
  <rect x="50" y="690" width="350" height="30" rx="6" class="hdr-cl"/>
  <text x="225" y="710" class="cname">LabSession</text>
  <text x="62" y="740" class="cattr">- id, teacherId, laboratoryId</text>
  <text x="62" y="757" class="cattr">- subjectCode, subjectName, experimentTitle</text>
  <text x="62" y="774" class="cattr">- sessionDate, startTime, endTime, liveStartedAt</text>
  <text x="62" y="791" class="cattr">- status: SessionStatus (PLANNED|ACTIVE|COMPLETED)</text>
  <text x="62" y="808" class="cattr">- participantTeacherIds, assignedAssistantIds</text>
  <line x1="50" y1="820" x2="400" y2="820" stroke="#cbd5e1" stroke-width="1"/>
  <text x="62" y="842" class="cattr">+ startLiveSession() / linkRequest(id)</text>

  <rect x="445" y="690" width="365" height="175" rx="6" class="cls"/>
  <rect x="445" y="690" width="365" height="30" rx="6" class="hdr-cl"/>
  <text x="627" y="710" class="cname">EquipmentRequest</text>
  <text x="457" y="740" class="cattr">- id, sessionId, teacherId, laboratoryId</text>
  <text x="457" y="757" class="cattr">- equipmentId, requestedQuantity</text>
  <text x="457" y="774" class="cattr">- status: RequestStatus</text>
  <text x="457" y="791" class="cattr">- checkedOutAt, returnedAt, verifiedAt</text>
  <text x="457" y="808" class="cattr">- returnedCondition, damagedOrMissingCount</text>
  <line x1="445" y1="820" x2="810" y2="820" stroke="#cbd5e1" stroke-width="1"/>
  <text x="457" y="842" class="cattr">+ markCheckedOut() / markReturned() / markVerified()</text>

  <rect x="855" y="690" width="360" height="175" rx="6" class="cls"/>
  <rect x="855" y="690" width="360" height="30" rx="6" class="hdr-cl"/>
  <text x="1035" y="710" class="cname">LendingTransaction</text>
  <text x="867" y="740" class="cattr">- id, requestId, sessionId, equipmentId</text>
  <text x="867" y="757" class="cattr">- laboratoryId, actorUserId</text>
  <text x="867" y="774" class="cattr">- type: TransactionType</text>
  <text x="867" y="791" class="cattr">- quantity: int</text>
  <text x="867" y="808" class="cattr">- timestamp: LocalDateTime</text>
  <text x="867" y="825" class="cattr">- details: String (Immutable Audit Log)</text>

  <rect x="1260" y="690" width="380" height="175" rx="6" class="cls"/>
  <rect x="1260" y="690" width="380" height="30" rx="6" class="hdr-cl"/>
  <text x="1450" y="710" class="cname">SessionReport &amp; DamageEntry</text>
  <text x="1272" y="740" class="cattr">- id, sessionId, teacherId, laboratoryId</text>
  <text x="1272" y="757" class="cattr">- autoSessionSummary, autoEquipmentSummary</text>
  <text x="1272" y="774" class="cattr">- status: ReportStatus (DRAFT | APPROVED_LOCKED)</text>
  <text x="1272" y="791" class="cattr">- locked: boolean (enforces ReportLockedException)</text>
  <text x="1272" y="808" class="cattr">- damageEntries: List&lt;DamageEntry&gt;</text>
  <text x="1272" y="842" class="cattr">+ addDamageEntry(entry): void</text>

  <!-- ARROWS -->
  <!-- User/Laboratory/Equipment implement Identifiable -->
  <path d="M 305 235 L 305 198 L 400 198 L 400 168" class="line-impl"/>
  <path d="M 742 235 L 742 198 L 490 198 L 490 168" class="line-impl"/>
  <path d="M 1130 235 L 1130 210 L 535 210 L 535 168" class="line-impl"/>
  <!-- Equipment implements Lendable -->
  <line x1="1220" y1="235" x2="1220" y2="196" class="line-impl"/>

  <!-- User subclasses -->
  <path d="M 170 450 L 170 415 L 280 415 L 280 383" class="line-inh"/>
  <path d="M 440 450 L 440 415 L 330 415 L 330 383" class="line-inh"/>

  <!-- Equipment subclasses -->
  <path d="M 1030 455 L 1030 425 L 1180 425 L 1180 397" class="line-inh"/>
  <path d="M 1277 455 L 1277 397" class="line-inh"/>
  <path d="M 1527 455 L 1527 425 L 1260 425 L 1260 397" class="line-inh"/>

  <!-- Domain associations -->
  <line x1="400" y1="770" x2="445" y2="770" class="line-assoc"/>
  <text x="415" y="758" class="rlbl">1..*</text>
  <line x1="810" y1="770" x2="855" y2="770" class="line-assoc"/>
  <text x="822" y="758" class="rlbl">1..*</text>
  <path d="M 225 865 L 225 925 L 1450 925 L 1450 865" class="line-assoc"/>
  <text x="830" y="914" class="rlbl">LabSession (1) ──▶ SessionReport (0..1)</text>
  <path d="M 627 690 L 627 615 L 892 615 L 892 414 L 1090 414 L 1090 397" class="line-assoc"/>
  <text x="720" y="605" class="rlbl">references Equipment</text>
</svg>
</body>
</html>`;

const archHtmlPath = path.join(assetsDir, 'architecture_diagram.html');
const umlHtmlPath = path.join(assetsDir, 'uml_class_diagram.html');
const archPngPath = path.join(assetsDir, 'architecture_diagram.png');
const umlPngPath = path.join(assetsDir, 'uml_class_diagram.png');

fs.writeFileSync(archHtmlPath, archHtml);
fs.writeFileSync(umlHtmlPath, umlHtml);

execFileSync('chromium', [
  '--headless',
  '--disable-gpu',
  '--no-sandbox',
  '--window-size=1600,980',
  `--screenshot=${archPngPath}`,
  `file://${archHtmlPath}`,
]);

execFileSync('chromium', [
  '--headless',
  '--disable-gpu',
  '--no-sandbox',
  '--window-size=1680,1060',
  `--screenshot=${umlPngPath}`,
  `file://${umlHtmlPath}`,
]);

console.log('Generated diagrams:', archPngPath, umlPngPath);
