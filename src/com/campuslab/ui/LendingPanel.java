package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Module 3 UI — Equipment Lending Requests, Approval, Checkout, Return Date/Time, Verification & History.
 */
public class LendingPanel extends JPanel {
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SHORT_DT_FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm");
    private final AppContext context;

    private final DefaultTableModel reqModel = new DefaultTableModel(
            new String[]{"Req ID", "Session", "Lab", "Equipment", "Qty", "Teacher", "Status", "Out", "Returned", "Verified"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable reqTable = new JTable(reqModel);

    private final DefaultTableModel txnModel = new DefaultTableModel(
            new String[]{"Txn ID", "Timestamp", "Req ID", "Equipment", "Type", "Qty", "Actor", "Details"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable txnTable = new JTable(txnModel);

    private final JButton requestBtn = Theme.compactPrimaryButton("+ Request Equipment");
    private final JButton approveBtn = Theme.compactPrimaryButton("Approve");
    private final JButton rejectBtn = Theme.compactDangerButton("Reject");
    private final JButton checkoutBtn = Theme.compactSuccessButton("Record Checkout");
    private final JButton returnBtn = Theme.compactSecondaryButton("Record Return");
    private final JButton verifyBtn = Theme.compactPrimaryButton("Verify Return");

    public LendingPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    private void buildUi() {
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(Theme.BG_HEADER);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(14, 22, 12, 22)));
        JLabel title = new JLabel("Equipment Lending & Transaction Audit");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        headerBar.add(title, BorderLayout.CENTER);
        add(headerBar, BorderLayout.NORTH);

        JPanel canvas = new JPanel(new BorderLayout());
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JTabbedPane tabs = new JTabbedPane();
        Theme.styleTabbedPane(tabs);

        Theme.RoundedPanel reqCard = Theme.roundedCard(16, 18);
        Theme.styleTable(reqTable);
        Theme.configureColumnWidths(reqTable, 84, 78, 72, 140, 48, 120, 134, 92, 92, 92);
        Theme.lockColumnMinWidth(reqTable, 4, 46);
        Theme.lockColumnMinWidth(reqTable, 6, 122);
        reqTable.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        reqTable.getColumnModel().getColumn(1).setCellRenderer(Theme.idCellRenderer());
        reqTable.getColumnModel().getColumn(6).setCellRenderer(Theme.statusCellRenderer());
        reqTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncRequestActionStates();
            }
        });
        reqCard.add(Theme.wrapTableScrollPane(reqTable), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        btnBar.setOpaque(false);
        requestBtn.addActionListener(e -> openNewRequestDialog());
        approveBtn.addActionListener(e -> approveSelected());
        rejectBtn.addActionListener(e -> rejectSelected());
        checkoutBtn.addActionListener(e -> checkoutSelected());
        returnBtn.addActionListener(e -> recordReturnDialog());
        verifyBtn.addActionListener(e -> verifyReturnDialog());

        btnBar.add(requestBtn);
        btnBar.add(approveBtn);
        btnBar.add(rejectBtn);
        btnBar.add(checkoutBtn);
        btnBar.add(returnBtn);
        btnBar.add(verifyBtn);
        reqCard.add(btnBar, BorderLayout.SOUTH);
        tabs.addTab("Lending Requests & Lifecycle", reqCard);

        Theme.RoundedPanel txnCard = Theme.roundedCard(16, 18);
        Theme.styleTable(txnTable);
        Theme.configureColumnWidths(txnTable, 90, 128, 90, 170, 134, 52, 142, 230);
        txnTable.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        txnTable.getColumnModel().getColumn(2).setCellRenderer(Theme.idCellRenderer());
        txnTable.getColumnModel().getColumn(4).setCellRenderer(Theme.statusCellRenderer());
        txnCard.add(Theme.wrapTableScrollPane(txnTable), BorderLayout.CENTER);
        tabs.addTab("Complete Transaction History", txnCard);

        canvas.add(tabs, BorderLayout.CENTER);
        add(canvas, BorderLayout.CENTER);
    }

    public void refreshData() {
        User current = context.authService().getCurrentUser();
        boolean isTeacher = current instanceof Teacher;
        boolean isFaculty = current instanceof LabFaculty;

        requestBtn.setVisible(isTeacher);
        approveBtn.setVisible(isFaculty);
        rejectBtn.setVisible(isFaculty);
        checkoutBtn.setVisible(isFaculty);
        returnBtn.setVisible(isTeacher || isFaculty);
        verifyBtn.setVisible(isFaculty);

        if (current == null) return;

        Map<String, String> labMap = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode));
        Map<String, String> eqMap = context.equipmentService().getAllEquipment().stream()
                .collect(Collectors.toMap(Equipment::getId, Equipment::getName));
        Map<String, String> userMap = context.authService().getAllUsers().stream()
                .collect(Collectors.toMap(User::getId, User::getFullName));

        reqModel.setRowCount(0);
        for (EquipmentRequest r : context.lendingService().getRequestsForCurrentUser()) {
            String ver = r.getReturnedCondition() != null
                    ? r.getReturnedCondition() + (r.getDamagedOrMissingCount() > 0 ? " (Dmg: " + r.getDamagedOrMissingCount() + ")" : "")
                    : "-";
            reqModel.addRow(new Object[]{
                    r.getId(),
                    r.getSessionId(),
                    labMap.getOrDefault(r.getLaboratoryId(), r.getLaboratoryId()),
                    eqMap.getOrDefault(r.getEquipmentId(), r.getEquipmentId()),
                    r.getRequestedQuantity(),
                    userMap.getOrDefault(r.getTeacherId(), r.getTeacherId()),
                    r.getStatus().getDisplayName(),
                    r.getCheckedOutAt() != null ? r.getCheckedOutAt().format(SHORT_DT_FMT) : "-",
                    r.getReturnedAt() != null ? r.getReturnedAt().format(SHORT_DT_FMT) : "-",
                    ver
            });
        }

        txnModel.setRowCount(0);
        for (LendingTransaction tx : context.lendingService().getTransactionHistoryForCurrentUser()) {
            txnModel.addRow(new Object[]{
                    tx.getId(),
                    tx.getTimestamp().format(DT_FMT),
                    tx.getRequestId(),
                    eqMap.getOrDefault(tx.getEquipmentId(), tx.getEquipmentId()),
                    tx.getType().getDisplayName(),
                    tx.getQuantity(),
                    userMap.getOrDefault(tx.getActorUserId(), tx.getActorUserId()),
                    tx.getDetails()
            });
        }
        syncRequestActionStates();
    }

    private void syncRequestActionStates() {
        int row = reqTable.getSelectedRow();
        EquipmentRequest sel = null;
        if (row >= 0) {
            String id = (String) reqModel.getValueAt(row, 0);
            try {
                sel = context.lendingService().getRequestById(id);
            } catch (Exception ignored) {
            }
        }
        RequestStatus st = sel != null ? sel.getStatus() : null;
        approveBtn.setEnabled(st == RequestStatus.PENDING);
        rejectBtn.setEnabled(st == RequestStatus.PENDING);
        checkoutBtn.setEnabled(st == RequestStatus.APPROVED);
        returnBtn.setEnabled(st == RequestStatus.CHECKED_OUT);
        verifyBtn.setEnabled(st == RequestStatus.RETURNED);
    }

    private EquipmentRequest getSelectedRequest() {
        int row = reqTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Please select a lending request row first.");
            return null;
        }
        return context.lendingService().getRequestById((String) reqModel.getValueAt(row, 0));
    }

    private void openNewRequestDialog() {
        List<LabSession> mySessions = context.sessionService().getSessionsForCurrentUser().stream()
                .filter(s -> s.getStatus() != SessionStatus.CANCELLED && s.getStatus() != SessionStatus.COMPLETED)
                .toList();
        if (mySessions.isEmpty()) {
            Theme.showError(this, "Create or open an active/planned Laboratory Session first.");
            return;
        }
        JComboBox<LabSession> sessionBox = new JComboBox<>(mySessions.toArray(new LabSession[0]));
        Theme.styleComboBox(sessionBox);
        JComboBox<Equipment> eqBox = new JComboBox<>();
        Theme.styleComboBox(eqBox);
        JSpinner qtySpin = new JSpinner(new SpinnerNumberModel(1, 1, 200, 1));
        Theme.styleSpinner(qtySpin);
        JTextField notesF = new JTextField(18);
        Theme.styleTextField(notesF);

        Runnable syncQtyBounds = () -> {
            Equipment selEq = (Equipment) eqBox.getSelectedItem();
            if (selEq != null) {
                int maxAvail = Math.max(1, selEq.getAvailableQuantity());
                SpinnerNumberModel sm = (SpinnerNumberModel) qtySpin.getModel();
                sm.setMaximum(maxAvail);
                if ((Integer) qtySpin.getValue() > maxAvail) {
                    qtySpin.setValue(maxAvail);
                }
            }
        };

        Runnable refreshEq = () -> {
            eqBox.removeAllItems();
            LabSession s = (LabSession) sessionBox.getSelectedItem();
            if (s != null) {
                for (Equipment eq : context.equipmentService().searchAndFilter(null, null, s.getLaboratoryId(), null, null)) {
                    eqBox.addItem(eq);
                }
            }
            syncQtyBounds.run();
        };
        sessionBox.addActionListener(e -> refreshEq.run());
        eqBox.addActionListener(e -> syncQtyBounds.run());
        refreshEq.run();

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Intended Session:")); panel.add(sessionBox);
        panel.add(new JLabel("Equipment (Same Lab):")); panel.add(eqBox);
        panel.add(new JLabel("Required Quantity:")); panel.add(qtySpin);
        panel.add(new JLabel("Notes:")); panel.add(notesF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Request Equipment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            LabSession ses = (LabSession) sessionBox.getSelectedItem();
            Equipment eq = (Equipment) eqBox.getSelectedItem();
            if (eq == null) {
                Theme.showError(this, "No equipment available in this session's laboratory.");
                return;
            }
            EquipmentRequest created = context.lendingService().requestEquipment(
                    ses.getId(), eq.getId(), (Integer) qtySpin.getValue(), notesF.getText());
            Theme.showInfo(this, "Submitted request " + created.getId() + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void approveSelected() {
        EquipmentRequest r = getSelectedRequest();
        if (r == null) return;
        String remarks = JOptionPane.showInputDialog(this, "Approval remarks (optional):", "Approved");
        if (remarks == null) return;
        try {
            context.lendingService().approveRequest(r.getId(), remarks);
            Theme.showInfo(this, "Request " + r.getId() + " approved.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void rejectSelected() {
        EquipmentRequest r = getSelectedRequest();
        if (r == null) return;
        String remarks = JOptionPane.showInputDialog(this, "Rejection reason:");
        if (remarks == null) return;
        try {
            context.lendingService().rejectRequest(r.getId(), remarks);
            Theme.showInfo(this, "Request " + r.getId() + " rejected.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void checkoutSelected() {
        EquipmentRequest r = getSelectedRequest();
        if (r == null) return;
        try {
            context.lendingService().recordCheckout(r.getId());
            Theme.showInfo(this, "Checkout recorded for " + r.getId() + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void recordReturnDialog() {
        EquipmentRequest r = getSelectedRequest();
        if (r == null) return;
        JTextField dtF = new JTextField(LocalDateTime.now().format(DT_FMT), 18);
        JTextField notesF = new JTextField(18);
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Return Date & Time (yyyy-MM-dd HH:mm):")); panel.add(dtF);
        panel.add(new JLabel("Return Notes:")); panel.add(notesF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Record Return — " + r.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            LocalDateTime dt;
            try {
                dt = LocalDateTime.parse(dtF.getText().trim(), DT_FMT);
            } catch (java.time.format.DateTimeParseException dtEx) {
                Theme.showError(this, "Invalid return date/time format. Use yyyy-MM-dd HH:mm (e.g. 2026-12-18 14:30).");
                return;
            }
            context.lendingService().recordReturn(r.getId(), dt, notesF.getText());
            Theme.showInfo(this, "Return date/time recorded for " + r.getId() + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void verifyReturnDialog() {
        EquipmentRequest r = getSelectedRequest();
        if (r == null) return;
        JComboBox<EquipmentCondition> condBox = new JComboBox<>(EquipmentCondition.values());
        Theme.styleComboBox(condBox);
        condBox.setSelectedItem(EquipmentCondition.GOOD);
        JSpinner dmgSpin = new JSpinner(new SpinnerNumberModel(0, 0, r.getRequestedQuantity(), 1));
        Theme.styleSpinner(dmgSpin);
        JTextField notesF = new JTextField(18);
        Theme.styleTextField(notesF);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Returned Condition:")); panel.add(condBox);
        panel.add(new JLabel("Damaged / Missing Units (0-" + r.getRequestedQuantity() + "):")); panel.add(dmgSpin);
        panel.add(new JLabel("Verification Notes:")); panel.add(notesF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Verify Returned Equipment — " + r.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            context.lendingService().verifyReturnedEquipment(
                    r.getId(), (EquipmentCondition) condBox.getSelectedItem(),
                    (Integer) dmgSpin.getValue(), notesF.getText());
            Theme.showInfo(this, "Returned equipment verified and inventory updated.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }
}
