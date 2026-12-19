package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Read-only interactive SQL Console for inspecting CampusLab repositories,
 * modeled after the DBMS project's web SQL console.
 */
public class SqlConsolePanel extends JPanel {
    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(INSERT|UPDATE|DELETE|DROP|ALTER|TRUNCATE|CREATE|GRANT|REVOKE|REPLACE|CALL|LOCK|UNLOCK)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ALLOWED_PREFIX = Pattern.compile(
            "^(SELECT|SHOW|DESCRIBE|DESC)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern SELECT_PATTERN = Pattern.compile(
            "^SELECT\\s+(.+?)\\s+FROM\\s+([a-zA-Z_][a-zA-Z0-9_]*)"
                    + "(?:\\s+WHERE\\s+(.+?))?"
                    + "(?:\\s+ORDER\\s+BY\\s+([a-zA-Z_][a-zA-Z0-9_]*)(?:\\s+(ASC|DESC))?)?"
                    + "(?:\\s+LIMIT\\s+(\\d+))?\\s*$",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final AppContext context;
    private final JTextArea sqlArea = new JTextArea(5, 60);
    private final JLabel statusPill = Theme.statusPill("READY", Theme.PILL_BLUE_BG, Theme.PILL_BLUE_FG);
    private final JLabel errorLabel = new JLabel();
    private final Theme.RoundedPanel errorBanner = new Theme.RoundedPanel(12, Theme.PILL_RED_BG, Theme.DANGER_DARK);
    private final DefaultTableModel resultModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable resultTable = new JTable(resultModel);

    public SqlConsolePanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        executeQueryText("SHOW TABLES");
    }

    private void buildUi() {
        JPanel headerBar = new JPanel(new BorderLayout(12, 0));
        headerBar.setBackground(Theme.BG_HEADER);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        JLabel title = new JLabel("SQL Console");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        JLabel sub = new JLabel("Read-only SQL inspector (SELECT, SHOW TABLES, DESCRIBE) across CampusLab data stores");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        titleStack.add(title);
        titleStack.add(sub);
        headerBar.add(titleStack, BorderLayout.CENTER);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topRight.setOpaque(false);
        topRight.add(statusPill);
        JButton runBtn = Theme.compactPrimaryButton("Run Query");
        runBtn.setToolTipText("Execute SQL (Ctrl+Enter)");
        runBtn.addActionListener(e -> executeCurrentSql());
        JButton clearBtn = Theme.compactSecondaryButton("Clear");
        clearBtn.addActionListener(e -> {
            sqlArea.setText("");
            hideError();
        });
        topRight.add(runBtn);
        topRight.add(clearBtn);
        headerBar.add(topRight, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        JPanel canvas = new JPanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        // Preset Quick Queries
        Theme.RoundedPanel presetCard = Theme.roundedCard(10, 14);
        presetCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        presetCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        JLabel presetLbl = new JLabel("Quick Queries");
        presetLbl.setFont(Theme.FONT_SMALL_BOLD);
        presetLbl.setForeground(Theme.TEXT_MUTED);
        presetCard.add(presetLbl, BorderLayout.NORTH);

        JPanel presetRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        presetRow.setOpaque(false);
        addPreset(presetRow, "SHOW TABLES", "SHOW TABLES;");
        addPreset(presetRow, "Laboratories", "SELECT id, code, name, department, building, capacity FROM laboratories;");
        addPreset(presetRow, "Equipment", "SELECT id, name, category, laboratoryId, availableQuantity, totalQuantity, status FROM equipment;");
        addPreset(presetRow, "Teachers", "SELECT id, fullName, department, email, username FROM users WHERE role = 'TEACHER';");
        addPreset(presetRow, "Sessions", "SELECT id, experimentTitle, laboratoryId, subjectCode, sessionDate, status FROM sessions;");
        addPreset(presetRow, "Requests", "SELECT id, sessionId, equipmentId, requestedQuantity, status FROM requests;");
        addPreset(presetRow, "Transactions", "SELECT id, requestId, equipmentId, type, quantity, timestamp FROM transactions;");
        addPreset(presetRow, "Reports", "SELECT id, sessionId, teacherId, laboratoryId, status, locked FROM reports;");
        presetCard.add(presetRow, BorderLayout.CENTER);
        canvas.add(presetCard);
        canvas.add(Box.createVerticalStrut(12));

        // Editor Card
        Theme.RoundedPanel editorCard = Theme.roundedCard(12, 14);
        editorCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        editorCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        sqlArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        sqlArea.setBackground(Theme.BG_INPUT);
        sqlArea.setForeground(Theme.TEXT_MAIN);
        sqlArea.setCaretColor(Theme.TEXT_MAIN);
        sqlArea.setLineWrap(true);
        sqlArea.setWrapStyleWord(true);
        sqlArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        sqlArea.setText("SHOW TABLES;");

        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        sqlArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, mask), "runSql");
        sqlArea.getActionMap().put("runSql", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executeCurrentSql();
            }
        });

        JScrollPane editorScroll = Theme.optimizeScrollPane(new JScrollPane(sqlArea), true);
        editorScroll.setBorder(new Theme.RoundedBorder(Theme.INPUT_BORDER, 1f, 12, new Insets(2, 2, 2, 2)));
        editorScroll.setPreferredSize(new Dimension(680, 110));
        editorCard.add(editorScroll, BorderLayout.CENTER);
        canvas.add(editorCard);
        canvas.add(Box.createVerticalStrut(10));

        // Error Banner (hidden when valid)
        errorBanner.setLayout(new BorderLayout());
        errorBanner.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        errorBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.PILL_RED_FG);
        errorBanner.add(errorLabel, BorderLayout.CENTER);
        errorBanner.setVisible(false);
        canvas.add(errorBanner);
        canvas.add(Box.createVerticalStrut(10));

        // Result Table Card
        Theme.RoundedPanel resultCard = Theme.roundedCard(12, 14);
        resultCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel resTitle = new JLabel("Query Results");
        resTitle.setFont(Theme.FONT_HEADING);
        resTitle.setForeground(Theme.TEXT_MAIN);
        resultCard.add(resTitle, BorderLayout.NORTH);

        Theme.styleTable(resultTable);
        JScrollPane resScroll = Theme.wrapTableScrollPane(resultTable);
        resScroll.setPreferredSize(new Dimension(680, 320));
        resScroll.setMinimumSize(new Dimension(400, 200));
        resultCard.add(resScroll, BorderLayout.CENTER);
        canvas.add(resultCard);

        add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
    }

    private void addPreset(JPanel row, String label, String sql) {
        JButton btn = Theme.compactSecondaryButton(label);
        btn.addActionListener(e -> {
            sqlArea.setText(sql);
            executeCurrentSql();
        });
        row.add(btn);
    }

    public void refreshData() {
        // Keep current query or refresh results cleanly if showing tables
    }

    private void executeCurrentSql() {
        executeQueryText(sqlArea.getText());
    }

    public QueryResult executeQueryText(String rawSql) {
        long startNs = System.nanoTime();
        String trimmed = rawSql == null ? "" : rawSql.trim();
        if (trimmed.isEmpty()) {
            return fail("Please enter a SQL statement.");
        }
        String cleaned = trimmed.replaceAll(";\\s*$", "").trim();
        if (cleaned.contains(";")) {
            return fail("Only a single SQL statement is allowed per execution.");
        }
        if (!ALLOWED_PREFIX.matcher(cleaned).find() || FORBIDDEN.matcher(cleaned).find()) {
            return fail("SQL Console is read-only (SELECT, SHOW TABLES, DESCRIBE only).");
        }

        try {
            QueryResult result = runReadOnlySql(cleaned);
            long ms = Math.max(0, (System.nanoTime() - startNs) / 1_000_000L);
            hideError();
            renderResult(result, ms);
            return result;
        } catch (IllegalArgumentException ex) {
            return fail(ex.getMessage());
        }
    }

    private QueryResult fail(String message) {
        errorLabel.setText(message);
        errorBanner.setVisible(true);
        statusPill.setText("ERROR");
        statusPill.setBackground(Theme.PILL_RED_BG);
        statusPill.setForeground(Theme.PILL_RED_FG);
        statusPill.repaint();
        revalidate();
        repaint();
        return new QueryResult(List.of(), List.of(), message);
    }

    private void hideError() {
        errorBanner.setVisible(false);
    }

    private void renderResult(QueryResult result, long ms) {
        resultModel.setRowCount(0);
        resultModel.setColumnIdentifiers(result.columns().toArray());
        for (List<Object> row : result.rows()) {
            resultModel.addRow(row.toArray());
        }
        Theme.fitColumnsToContent(resultTable);
        statusPill.setText(result.rows().size() + " rows • " + ms + " ms");
        statusPill.setBackground(Theme.PILL_TEAL_BG);
        statusPill.setForeground(Theme.PILL_TEAL_FG);
        statusPill.repaint();
        revalidate();
        repaint();
    }

    public record QueryResult(List<String> columns, List<List<Object>> rows, String error) {
    }

    private QueryResult runReadOnlySql(String sql) {
        String upper = sql.toUpperCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        if (upper.equals("SHOW TABLES")) {
            List<String> cols = List.of("table_name", "row_count", "description");
            List<List<Object>> rows = List.of(
                    List.of("laboratories", context.dataStore().laboratories().count(), "Physics & Chemistry laboratory rooms"),
                    List.of("users", context.dataStore().users().count(), "Teachers and Lab Faculty accounts"),
                    List.of("equipment", context.dataStore().equipment().count(), "Apparatus kits, measuring instruments & lab tools"),
                    List.of("sessions", context.dataStore().sessions().count(), "Planned, live, and completed laboratory sessions"),
                    List.of("requests", context.dataStore().requests().count(), "Equipment lending requests & return records"),
                    List.of("transactions", context.dataStore().transactions().count(), "Immutable equipment lending audit log"),
                    List.of("reports", context.dataStore().reports().count(), "Session reports & damage entries")
            );
            return new QueryResult(cols, rows, null);
        }

        if (upper.startsWith("DESCRIBE ") || upper.startsWith("DESC ")) {
            String table = sql.trim().split("\\s+", 2)[1].trim().toLowerCase(Locale.ROOT);
            TableData td = loadTable(table);
            List<String> cols = List.of("column_name", "sample_type");
            List<List<Object>> rows = new ArrayList<>();
            for (String col : td.columns()) {
                rows.add(List.of(col, "TEXT / VALUE"));
            }
            return new QueryResult(cols, rows, null);
        }

        Matcher m = SELECT_PATTERN.matcher(sql.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException(
                    "Unsupported syntax. Use: SELECT <cols|*> FROM <table> [WHERE ...] [ORDER BY col [ASC|DESC]] [LIMIT n]");
        }

        String selectPart = m.group(1).trim();
        String tableName = m.group(2).trim().toLowerCase(Locale.ROOT);
        String wherePart = m.group(3);
        String orderCol = m.group(4);
        String orderDir = m.group(5);
        String limitStr = m.group(6);

        TableData td = loadTable(tableName);
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> row : td.rows()) {
            if (wherePart == null || matchesWhere(row, wherePart)) {
                filtered.add(row);
            }
        }

        if (orderCol != null) {
            String resolvedOrder = resolveColumn(td.columns(), orderCol);
            boolean desc = "DESC".equalsIgnoreCase(orderDir);
            filtered.sort((a, b) -> {
                int cmp = compareValues(a.get(resolvedOrder), b.get(resolvedOrder));
                return desc ? -cmp : cmp;
            });
        }

        if (limitStr != null) {
            int limit = Integer.parseInt(limitStr);
            if (filtered.size() > limit) {
                filtered = new ArrayList<>(filtered.subList(0, limit));
            }
        }

        if (selectPart.equalsIgnoreCase("COUNT(*)")) {
            return new QueryResult(List.of("count"), List.of(List.of(filtered.size())), null);
        }

        List<String> projCols;
        List<String> headerCols;
        if (selectPart.equals("*")) {
            projCols = td.columns();
            headerCols = td.columns();
        } else {
            projCols = new ArrayList<>();
            headerCols = new ArrayList<>();
            for (String rawCol : selectPart.split(",")) {
                String[] aliasSplit = rawCol.trim().split("(?i)\\s+AS\\s+");
                projCols.add(resolveColumn(td.columns(), aliasSplit[0].trim()));
                headerCols.add(aliasSplit.length > 1 ? aliasSplit[1].trim() : projCols.get(projCols.size() - 1));
            }
        }

        List<List<Object>> outRows = new ArrayList<>();
        for (Map<String, Object> row : filtered) {
            List<Object> values = new ArrayList<>(projCols.size());
            for (String c : projCols) {
                values.add(row.getOrDefault(c, ""));
            }
            outRows.add(values);
        }
        return new QueryResult(headerCols, outRows, null);
    }

    private static String resolveColumn(List<String> columns, String requested) {
        for (String col : columns) {
            if (col.equalsIgnoreCase(requested)) {
                return col;
            }
        }
        throw new IllegalArgumentException("Unknown column '" + requested + "'. Available: " + String.join(", ", columns));
    }

    private static boolean matchesWhere(Map<String, Object> row, String whereClause) {
        String[] orParts = whereClause.split("(?i)\\s+OR\\s+");
        for (String orPart : orParts) {
            String[] andParts = orPart.split("(?i)\\s+AND\\s+");
            boolean allAnd = true;
            for (String cond : andParts) {
                if (!evalCondition(row, cond.trim())) {
                    allAnd = false;
                    break;
                }
            }
            if (allAnd) return true;
        }
        return false;
    }

    private static boolean evalCondition(Map<String, Object> row, String cond) {
        Matcher m = Pattern.compile(
                "^([a-zA-Z_][a-zA-Z0-9_]*)\\s*(!=|<>|<=|>=|=|<|>|LIKE)\\s*(.+)$",
                Pattern.CASE_INSENSITIVE).matcher(cond);
        if (!m.matches()) {
            throw new IllegalArgumentException("Invalid WHERE condition: " + cond);
        }
        String col = m.group(1).trim();
        String op = m.group(2).toUpperCase(Locale.ROOT);
        String rawVal = unquote(m.group(3).trim());

        Object actualObj = null;
        boolean found = false;
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(col)) {
                actualObj = e.getValue();
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Unknown column in WHERE: " + col);
        }
        String actual = actualObj == null ? "" : actualObj.toString();

        return switch (op) {
            case "=" -> actual.equalsIgnoreCase(rawVal);
            case "!=", "<>" -> !actual.equalsIgnoreCase(rawVal);
            case "LIKE" -> {
                String regex = rawVal.toLowerCase(Locale.ROOT)
                        .replace(".", "\\.")
                        .replace("%", ".*")
                        .replace("_", ".");
                yield actual.toLowerCase(Locale.ROOT).matches(regex);
            }
            case "<" -> compareValues(actualObj, rawVal) < 0;
            case "<=" -> compareValues(actualObj, rawVal) <= 0;
            case ">" -> compareValues(actualObj, rawVal) > 0;
            case ">=" -> compareValues(actualObj, rawVal) >= 0;
            default -> false;
        };
    }

    private static String unquote(String s) {
        if ((s.startsWith("'") && s.endsWith("'")) || (s.startsWith("\"") && s.endsWith("\""))) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static int compareValues(Object a, Object b) {
        String sa = a == null ? "" : a.toString();
        String sb = b == null ? "" : b.toString();
        try {
            return Double.compare(Double.parseDouble(sa), Double.parseDouble(sb));
        } catch (NumberFormatException ignored) {
            return sa.compareToIgnoreCase(sb);
        }
    }

    private record TableData(List<String> columns, List<Map<String, Object>> rows) {
    }

    private TableData loadTable(String tableName) {
        return switch (tableName) {
            case "laboratories" -> {
                List<String> cols = List.of("id", "code", "name", "department", "building", "capacity");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (Laboratory l : context.dataStore().laboratories().findAll()) {
                    rows.add(rowMap(cols, l.getId(), l.getCode(), l.getName(), l.getDepartment(), l.getBuilding(), l.getCapacity()));
                }
                yield new TableData(cols, rows);
            }
            case "users" -> {
                List<String> cols = List.of("id", "username", "fullName", "role", "department", "email", "phone");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (User u : context.dataStore().users().findAll()) {
                    rows.add(rowMap(cols, u.getId(), u.getUsername(), u.getFullName(), u.getRole().name(), u.getDepartment(), u.getEmail(), u.getPhone()));
                }
                yield new TableData(cols, rows);
            }
            case "equipment" -> {
                List<String> cols = List.of("id", "name", "category", "laboratoryId", "availableQuantity", "totalQuantity", "damagedQuantity", "condition", "status", "manufacturer");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (Equipment e : context.dataStore().equipment().findAll()) {
                    rows.add(rowMap(cols, e.getId(), e.getName(), e.getCategory().name(), e.getLaboratoryId(),
                            e.getAvailableQuantity(), e.getTotalQuantity(), e.getDamagedQuantity(),
                            e.getCondition().name(), e.getStatus().name(), e.getManufacturer()));
                }
                yield new TableData(cols, rows);
            }
            case "sessions" -> {
                List<String> cols = List.of("id", "teacherId", "laboratoryId", "subjectCode", "subjectName", "experimentTitle", "sessionDate", "status");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (LabSession s : context.dataStore().sessions().findAll()) {
                    rows.add(rowMap(cols, s.getId(), s.getTeacherId(), s.getLaboratoryId(), s.getSubjectCode(),
                            s.getSubjectName(), s.getExperimentTitle(), s.getSessionDate(), s.getStatus().name()));
                }
                yield new TableData(cols, rows);
            }
            case "requests" -> {
                List<String> cols = List.of("id", "sessionId", "teacherId", "laboratoryId", "equipmentId", "requestedQuantity", "status");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (EquipmentRequest r : context.dataStore().requests().findAll()) {
                    rows.add(rowMap(cols, r.getId(), r.getSessionId(), r.getTeacherId(), r.getLaboratoryId(),
                            r.getEquipmentId(), r.getRequestedQuantity(), r.getStatus().name()));
                }
                yield new TableData(cols, rows);
            }
            case "transactions" -> {
                List<String> cols = List.of("id", "requestId", "sessionId", "equipmentId", "laboratoryId", "actorUserId", "type", "quantity", "timestamp", "details");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (LendingTransaction t : context.dataStore().transactions().findAll()) {
                    rows.add(rowMap(cols, t.getId(), t.getRequestId(), t.getSessionId(), t.getEquipmentId(),
                            t.getLaboratoryId(), t.getActorUserId(), t.getType().name(), t.getQuantity(), t.getTimestamp(), t.getDetails()));
                }
                yield new TableData(cols, rows);
            }
            case "reports" -> {
                List<String> cols = List.of("id", "sessionId", "teacherId", "laboratoryId", "status", "locked", "damageCount");
                List<Map<String, Object>> rows = new ArrayList<>();
                for (SessionReport r : context.dataStore().reports().findAll()) {
                    rows.add(rowMap(cols, r.getId(), r.getSessionId(), r.getTeacherId(), r.getLaboratoryId(),
                            r.getStatus().name(), r.isLocked(), r.getDamageEntries().size()));
                }
                yield new TableData(cols, rows);
            }
            default -> throw new IllegalArgumentException(
                    "Unknown table '" + tableName + "'. Available: laboratories, users, equipment, sessions, requests, transactions, reports");
        };
    }

    private static Map<String, Object> rowMap(List<String> cols, Object... vals) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < cols.size(); i++) {
            m.put(cols.get(i), i < vals.length ? vals[i] : "");
        }
        return m;
    }
}
