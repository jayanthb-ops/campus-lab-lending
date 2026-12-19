package com.campuslab.ui;

import com.campuslab.model.*;
import com.campuslab.service.AppContext;
import com.campuslab.service.EquipmentService.LabComponentItem;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Module 2 UI — Equipment Inventory & Lab Components Directory:
 * 1) "Inventory Table" mode with spacious 2-line Component cells (full names + specs/manufacturer) and inspector strip
 * 2) "Components in Lab" mode showing a lab-by-lab directory of components, stock bars, and bundled sub-component chips
 */
public class EquipmentPanel extends JPanel {
    private final AppContext context;

    private boolean labViewActive = false;
    private boolean suppressFilterEvents = false;
    private String selectedLabFilterId = null;
    private String selectedLabComponentId = null;

    private final JButton inventoryModeBtn = Theme.compactPrimaryButton("Inventory Table");
    private final JButton labComponentsModeBtn = Theme.compactSecondaryButton("Components in Lab");
    private final JButton toggleFiltersBtn = Theme.compactSecondaryButton("Filters (+)");
    private final JButton downloadPdfBtn = Theme.compactSuccessButton("Inventory PDF");
    private final CardLayout modeCardLayout = new CardLayout();
    private final JPanel modeHost = new JPanel(modeCardLayout);
    private JPanel filterBar;
    private Theme.RoundedPanel bottomCard;

    // --- Mode 1: Inventory Table ---
    private final JTextField searchField = Theme.searchField(12, "Name, ID, specs...");
    private final JComboBox<Object> labFilter = new JComboBox<>();
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final JComboBox<Object> conditionFilter = new JComboBox<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Component / Equipment", "Lab", "Stock", "Condition", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel sumItemsVal = new JLabel("0");
    private final JLabel sumUnitsVal = new JLabel("0");
    private final JLabel sumAvailVal = new JLabel("0");
    private final JLabel sumIssuesVal = new JLabel("0");

    private final JButton addBtn = Theme.compactPrimaryButton("+ Add Equipment");
    private final JButton editBtn = Theme.compactSecondaryButton("Update Info");
    private final JButton assignLabBtn = Theme.compactSecondaryButton("Assign Lab");
    private final JButton toggleMaintBtn = Theme.compactSecondaryButton("Toggle Maint.");
    private final JButton condBtn = Theme.compactSecondaryButton("Condition");
    private final JButton removeBtn = Theme.compactDangerButton("Remove");

    // --- Mode 2: Components in Lab ---
    private final JPanel labSelectorList = new Theme.ScrollablePanel();
    private final JLabel labBannerTitle = new JLabel("All Laboratories — Component Directory");
    private final JLabel labBannerMeta = new JLabel("");
    private final JTextField labComponentSearchField = Theme.searchField(12, "Filter in lab...");
    private final JPanel labComponentsContainer = new Theme.ScrollablePanel();
    private final JPanel flatPartsStrip = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
    private final JButton labAddBtn = Theme.compactPrimaryButton("+ Add to Lab");
    private final JButton labEditBtn = Theme.compactSecondaryButton("Edit Selected");
    private final JButton labMaintBtn = Theme.compactSecondaryButton("Toggle Maint.");

    public EquipmentPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_APP);
        buildUi();
        refreshData();
    }

    public void applyQuickSearch(String query) {
        String q = query != null ? query.trim() : "";
        searchField.setText(q);
        labComponentSearchField.setText(q);
        if (!q.isEmpty()) {
            if (filterBar != null && !filterBar.isVisible()) {
                setFiltersVisible(true);
            }
            Laboratory currentLab = labFilter.getSelectedItem() instanceof Laboratory l ? l : null;
            if (currentLab == null || context.equipmentService().searchAndFilter(q, null, currentLab.getId(), null, null).isEmpty()) {
                for (int i = 0; i < labFilter.getItemCount(); i++) {
                    if (labFilter.getItemAt(i) instanceof Laboratory candidate
                            && !context.equipmentService().searchAndFilter(q, null, candidate.getId(), null, null).isEmpty()) {
                        labFilter.setSelectedIndex(i);
                        selectedLabFilterId = candidate.getId();
                        break;
                    }
                }
            }
        }
        loadTableRows();
        refreshLabComponentsView();
    }

    private void buildUi() {
        // Unified Header with View Switcher
        JPanel titleRow = new JPanel(new BorderLayout(12, 0));
        titleRow.setBackground(Theme.BG_HEADER);
        titleRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        JLabel title = new JLabel("Equipment Inventory");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Theme.TEXT_MAIN);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        titleRow.add(title, BorderLayout.CENTER);

        JPanel modeSwitcher = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        modeSwitcher.setOpaque(false);
        downloadPdfBtn.setToolTipText("Download complete Equipment Inventory PDF report");
        downloadPdfBtn.addActionListener(e -> downloadInventoryPdf());
        toggleFiltersBtn.setToolTipText("Show or hide inventory filters");
        toggleFiltersBtn.addActionListener(e -> setFiltersVisible(filterBar != null && !filterBar.isVisible()));
        inventoryModeBtn.addActionListener(e -> setLabViewActive(false));
        labComponentsModeBtn.addActionListener(e -> setLabViewActive(true));
        modeSwitcher.add(toggleFiltersBtn);
        modeSwitcher.add(downloadPdfBtn);
        modeSwitcher.add(inventoryModeBtn);
        modeSwitcher.add(labComponentsModeBtn);
        titleRow.add(modeSwitcher, BorderLayout.EAST);
        add(titleRow, BorderLayout.NORTH);

        modeHost.setBackground(Theme.BG_CANVAS);
        modeHost.add(buildInventoryTableView(), "INVENTORY");
        modeHost.add(buildLabComponentsView(), "LAB_COMPONENTS");
        add(modeHost, BorderLayout.CENTER);
        setLabViewActive(false);
    }

    private JPanel buildInventoryTableView() {
        JPanel view = new JPanel(new BorderLayout(0, 0));
        view.setBackground(Theme.BG_CANVAS);

        // Collapsible Filter Bar (collapsed by default so Inventory Table stays the focus)
        filterBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filterBar.setBackground(Theme.BG_HEADER);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(6, 18, 8, 18)));
        filterBar.setVisible(false);

        searchField.setPreferredSize(new Dimension(145, 30));
        searchField.addActionListener(e -> loadTableRows());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!suppressFilterEvents) loadTableRows(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!suppressFilterEvents) loadTableRows(); }
            @Override public void changedUpdate(DocumentEvent e) { if (!suppressFilterEvents) loadTableRows(); }
        });
        Theme.styleComboBox(labFilter);
        Theme.styleComboBox(statusFilter);
        Theme.styleComboBox(conditionFilter);
        labFilter.setPreferredSize(new Dimension(130, 30));
        labFilter.setRenderer(Theme.styledComboRenderer(val -> {
            if (val instanceof Laboratory l) return l.getCode() + " — " + l.getName();
            return val != null ? val.toString() : "";
        }));
        statusFilter.setPreferredSize(new Dimension(128, 30));
        conditionFilter.setPreferredSize(new Dimension(134, 30));

        labFilter.addActionListener(e -> { if (!suppressFilterEvents) loadTableRows(); });
        statusFilter.addActionListener(e -> { if (!suppressFilterEvents) loadTableRows(); });
        conditionFilter.addActionListener(e -> { if (!suppressFilterEvents) loadTableRows(); });

        filterBar.add(Theme.fieldPair("Search:", searchField));
        filterBar.add(Theme.fieldPair("Lab:", labFilter));
        filterBar.add(Theme.fieldPair("Status:", statusFilter));
        filterBar.add(Theme.fieldPair("Condition:", conditionFilter));

        JButton resetBtn = Theme.compactSecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            suppressFilterEvents = true;
            try {
                searchField.setText("");
                if (labFilter.getItemCount() > 0) labFilter.setSelectedIndex(0);
                if (statusFilter.getItemCount() > 0) statusFilter.setSelectedIndex(0);
                if (conditionFilter.getItemCount() > 0) conditionFilter.setSelectedIndex(0);
            } finally {
                suppressFilterEvents = false;
            }
            loadTableRows();
        });
        filterBar.add(resetBtn);
        view.add(filterBar, BorderLayout.NORTH);

        // Vertically Scrollable Canvas so the Inventory Table NEVER shrinks to 30px on smaller screens
        Theme.ScrollablePanel canvas = new Theme.ScrollablePanel();
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 12, 0));
        summaryRow.setOpaque(false);
        summaryRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        summaryRow.add(inventoryMetricChip("Catalog Items", sumItemsVal, Theme.LINK_BLUE));
        summaryRow.add(inventoryMetricChip("Total Units", sumUnitsVal, Theme.TEXT_MAIN));
        summaryRow.add(inventoryMetricChip("Available", sumAvailVal, Theme.LIVE_TEAL));
        summaryRow.add(inventoryMetricChip("Maint. / Damaged", sumIssuesVal, Theme.WARNING));
        canvas.add(summaryRow);
        canvas.add(Box.createVerticalStrut(14));

        Theme.RoundedPanel tableCard = Theme.roundedCard(14, 16);
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.styleTable(table);
        table.setRowHeight(54);
        Theme.configureColumnWidths(table, 102, 212, 82, 112, 106, 122);
        Theme.lockColumnMinWidth(table, 0, 100);
        Theme.lockColumnMinWidth(table, 1, 175);
        Theme.lockColumnMinWidth(table, 2, 78);
        Theme.lockColumnMinWidth(table, 3, 106);
        Theme.lockColumnMinWidth(table, 4, 104);
        Theme.lockColumnMinWidth(table, 5, 116);
        table.getColumnModel().getColumn(0).setCellRenderer(Theme.idCellRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(Theme.twoLineCellRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(Theme.statusCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(Theme.stockCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(Theme.statusCellRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(Theme.statusCellRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncTableActionStates();
            }
        });
        JScrollPane tableScroll = Theme.wrapTableScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(680, 440));
        tableScroll.setMinimumSize(new Dimension(400, 340));
        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.setPreferredSize(new Dimension(700, 470));
        tableCard.setMinimumSize(new Dimension(400, 360));
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 640));
        canvas.add(tableCard);
        canvas.add(Box.createVerticalStrut(14));

        // Lab Faculty Actions Card (hidden for Teachers)
        bottomCard = Theme.roundedCard(12, 16);
        bottomCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 2));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.addActionListener(e -> openEquipmentDialog(null));
        editBtn.addActionListener(e -> {
            Equipment sel = getSelectedEquipment();
            if (sel != null) openEquipmentDialog(sel);
        });
        assignLabBtn.addActionListener(e -> assignSelectedToLab());
        toggleMaintBtn.addActionListener(e -> toggleMaintenance());
        condBtn.addActionListener(e -> changeCondition());
        removeBtn.addActionListener(e -> removeSelected());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(assignLabBtn);
        actions.add(toggleMaintBtn);
        actions.add(condBtn);
        actions.add(removeBtn);

        bottomCard.add(actions, BorderLayout.CENTER);
        canvas.add(bottomCard);

        view.add(Theme.pageScrollPane(canvas), BorderLayout.CENTER);
        return view;
    }

    private JPanel buildLabComponentsView() {
        JPanel canvas = new JPanel(new BorderLayout(14, 0));
        canvas.setBackground(Theme.BG_CANVAS);
        canvas.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        // Left: Laboratory Selector Directory
        Theme.RoundedPanel labSidebarCard = Theme.roundedCard(12, 12);
        labSidebarCard.setPreferredSize(new Dimension(245, 0));

        JLabel labsTitle = new JLabel("Laboratories");
        labsTitle.setFont(Theme.FONT_HEADING);
        labsTitle.setForeground(Theme.TEXT_MAIN);
        labSidebarCard.add(labsTitle, BorderLayout.NORTH);

        labSelectorList.setLayout(new BoxLayout(labSelectorList, BoxLayout.Y_AXIS));
        labSelectorList.setBackground(Theme.BG_CARD);
        JScrollPane labListScroll = Theme.optimizeScrollPane(new JScrollPane(labSelectorList), false);
        labListScroll.setBorder(null);
        labListScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        labSidebarCard.add(labListScroll, BorderLayout.CENTER);

        canvas.add(labSidebarCard, BorderLayout.WEST);

        // Right: Selected Lab Component List
        Theme.RoundedPanel directoryCard = Theme.roundedCard(14, 16);

        JPanel dirHeader = new JPanel(new BorderLayout(10, 6));
        dirHeader.setOpaque(false);

        JPanel bannerText = new JPanel(new GridLayout(2, 1, 0, 2));
        bannerText.setOpaque(false);
        labBannerTitle.setFont(Theme.FONT_TITLE);
        labBannerTitle.setForeground(Theme.TEXT_MAIN);
        labBannerMeta.setFont(Theme.FONT_SMALL);
        labBannerMeta.setForeground(Theme.TEXT_MUTED);
        bannerText.add(labBannerTitle);
        bannerText.add(labBannerMeta);
        dirHeader.add(bannerText, BorderLayout.CENTER);

        JPanel labSearchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        labSearchWrap.setOpaque(false);
        labComponentSearchField.setPreferredSize(new Dimension(150, 30));
        labComponentSearchField.addActionListener(e -> refreshLabComponentsView());
        labComponentSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshLabComponentsView(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshLabComponentsView(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshLabComponentsView(); }
        });
        JButton clearBtn = Theme.compactSecondaryButton("Clear");
        clearBtn.addActionListener(e -> {
            labComponentSearchField.setText("");
            refreshLabComponentsView();
        });
        labSearchWrap.add(labComponentSearchField);
        labSearchWrap.add(clearBtn);
        dirHeader.add(labSearchWrap, BorderLayout.EAST);
        directoryCard.add(dirHeader, BorderLayout.NORTH);

        labComponentsContainer.setLayout(new BoxLayout(labComponentsContainer, BoxLayout.Y_AXIS));
        labComponentsContainer.setBackground(Theme.BG_CARD);
        JScrollPane compScroll = Theme.optimizeScrollPane(new JScrollPane(labComponentsContainer), false);
        compScroll.setBorder(null);
        compScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        directoryCard.add(compScroll, BorderLayout.CENTER);

        JPanel labActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        labActions.setOpaque(false);
        labAddBtn.addActionListener(e -> openEquipmentDialogForLab(selectedLabFilterId));
        labEditBtn.addActionListener(e -> {
            if (selectedLabComponentId == null) {
                Theme.showError(this, "Click a component card first.");
                return;
            }
            openEquipmentDialog(context.equipmentService().getEquipmentById(selectedLabComponentId));
        });
        labMaintBtn.addActionListener(e -> {
            if (selectedLabComponentId == null) {
                Theme.showError(this, "Click a component card first.");
                return;
            }
            try {
                Equipment updated = context.equipmentService().toggleMaintenanceStatus(selectedLabComponentId);
                Theme.showInfo(this, updated.getName() + " status is now: " + updated.getStatus().getDisplayName());
            } catch (Exception ex) {
                Theme.showError(this, ex);
            }
        });
        labActions.add(labAddBtn);
        labActions.add(labEditBtn);
        labActions.add(labMaintBtn);
        directoryCard.add(labActions, BorderLayout.SOUTH);

        canvas.add(directoryCard, BorderLayout.CENTER);
        return canvas;
    }

    private void setFiltersVisible(boolean visible) {
        if (filterBar != null) {
            filterBar.setVisible(visible);
            toggleFiltersBtn.setText(visible ? "Filters (-)" : "Filters (+)");
            filterBar.revalidate();
            revalidate();
            repaint();
        }
    }

    public void setLabViewActive(boolean labView) {
        this.labViewActive = labView;
        toggleFiltersBtn.setVisible(!labView);
        if (inventoryModeBtn instanceof Theme.RoundedButton ib) {
            Theme.setButtonActive(ib, !labView);
        }
        if (labComponentsModeBtn instanceof Theme.RoundedButton lb) {
            Theme.setButtonActive(lb, labView);
        }
        modeCardLayout.show(modeHost, labView ? "LAB_COMPONENTS" : "INVENTORY");
        if (labView) {
            refreshLabComponentsView();
        }
    }

    public void refreshData() {
        User current = context.authService().getCurrentUser();
        boolean isLabFaculty = current instanceof LabFaculty;
        if (bottomCard != null) {
            bottomCard.setVisible(isLabFaculty);
        }
        addBtn.setVisible(isLabFaculty);
        editBtn.setVisible(isLabFaculty);
        assignLabBtn.setVisible(isLabFaculty);
        toggleMaintBtn.setVisible(isLabFaculty);
        condBtn.setVisible(isLabFaculty);
        removeBtn.setVisible(isLabFaculty);

        labAddBtn.setVisible(isLabFaculty);
        labEditBtn.setVisible(isLabFaculty);
        labMaintBtn.setVisible(isLabFaculty);

        populateFilterCombos();
        loadTableRows();
        refreshLabComponentsView();
    }

    private void populateFilterCombos() {
        suppressFilterEvents = true;
        try {
            Laboratory prevLab = labFilter.getSelectedItem() instanceof Laboratory l ? l : null;
            Object prevStatus = statusFilter.getSelectedItem();
            Object prevCond = conditionFilter.getSelectedItem();

            labFilter.removeAllItems();
            List<Laboratory> accessibleLabs = context.authService().getCurrentUser() != null
                    ? context.authService().getAccessibleLaboratoriesForCurrentUser()
                    : context.authService().getAllLaboratories();
            for (Laboratory l : accessibleLabs) {
                labFilter.addItem(l);
            }

            statusFilter.removeAllItems();
            statusFilter.addItem("All Statuses");
            for (EquipmentStatus s : EquipmentStatus.values()) statusFilter.addItem(s);

            conditionFilter.removeAllItems();
            conditionFilter.addItem("All Conditions");
            for (EquipmentCondition c : EquipmentCondition.values()) conditionFilter.addItem(c);

            if (prevLab != null) {
                for (int i = 0; i < labFilter.getItemCount(); i++) {
                    if (labFilter.getItemAt(i) instanceof Laboratory item && item.getId().equals(prevLab.getId())) {
                        labFilter.setSelectedIndex(i);
                        break;
                    }
                }
            }
            if (prevStatus != null) statusFilter.setSelectedItem(prevStatus);
            if (prevCond != null) conditionFilter.setSelectedItem(prevCond);
        } finally {
            suppressFilterEvents = false;
        }
    }

    private void loadTableRows() {
        String labId = labFilter.getSelectedItem() instanceof Laboratory l ? l.getId() : null;
        EquipmentStatus st = statusFilter.getSelectedItem() instanceof EquipmentStatus s ? s : null;
        EquipmentCondition cond = conditionFilter.getSelectedItem() instanceof EquipmentCondition c ? c : null;

        List<Equipment> list = labId == null
                ? List.of()
                : context.equipmentService().searchAndFilter(searchField.getText(), null, labId, st, cond);
        Map<String, String> labNames = context.authService().getAllLaboratories().stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getCode));

        String prevSelectedId = table.getSelectedRow() >= 0
                ? (String) tableModel.getValueAt(table.getSelectedRow(), 0)
                : null;

        tableModel.setRowCount(0);
        int rowToSelect = -1;
        int totalUnits = 0;
        int availUnits = 0;
        int issueCount = 0;
        for (int i = 0; i < list.size(); i++) {
            Equipment eq = list.get(i);
            totalUnits += eq.getTotalQuantity();
            availUnits += eq.getAvailableQuantity();
            if (eq.getStatus() == EquipmentStatus.UNDER_MAINTENANCE || eq.getDamagedQuantity() > 0) {
                issueCount++;
            }
            String mfg = eq.getManufacturer().isBlank() ? "" : eq.getManufacturer() + "  •  ";
            String subtitle = eq.getCategory().getDisplayName() + "  •  " + mfg + eq.getSpecificDetails();

            tableModel.addRow(new Object[]{
                    eq.getId(),
                    new Theme.TwoLineCell(eq.getName(), subtitle),
                    labNames.getOrDefault(eq.getLaboratoryId(), eq.getLaboratoryId()),
                    new Theme.StockCell(eq.getAvailableQuantity(), eq.getTotalQuantity(), eq.getDamagedQuantity()),
                    eq.getCondition().getDisplayName(),
                    eq.getStatus().getDisplayName()
            });
            if (eq.getId().equals(prevSelectedId)) {
                rowToSelect = i;
            }
        }
        sumItemsVal.setText(String.valueOf(list.size()));
        sumUnitsVal.setText(String.valueOf(totalUnits));
        sumAvailVal.setText(String.valueOf(availUnits));
        sumIssuesVal.setText(String.valueOf(issueCount));
        if (rowToSelect >= 0) {
            table.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else if (tableModel.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
        syncTableActionStates();
    }

    private void syncTableActionStates() {
        boolean hasRow = table.getSelectedRow() >= 0;
        editBtn.setEnabled(hasRow);
        assignLabBtn.setEnabled(hasRow);
        toggleMaintBtn.setEnabled(hasRow);
        condBtn.setEnabled(hasRow);
        removeBtn.setEnabled(hasRow);
    }

    private JPanel inventoryMetricChip(String label, JLabel valueLbl, Color accent) {
        Theme.RoundedPanel chip = new Theme.RoundedPanel(10, Theme.BG_CARD, Theme.BORDER_COLOR);
        chip.setLayout(new BorderLayout(8, 2));
        chip.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel t = new JLabel(label.toUpperCase());
        t.setFont(Theme.FONT_SMALL_BOLD);
        t.setForeground(Theme.TEXT_MUTED);
        valueLbl.setFont(new Font(Theme.UI_FONT_FAMILY, Font.BOLD, 20));
        valueLbl.setForeground(accent);
        chip.add(t, BorderLayout.NORTH);
        chip.add(valueLbl, BorderLayout.CENTER);
        return chip;
    }

    private void refreshLabComponentsView() {
        List<Laboratory> labs = context.authService().getCurrentUser() != null
                ? context.authService().getAccessibleLaboratoriesForCurrentUser()
                : context.authService().getAllLaboratories();
        List<Equipment> allEq = context.equipmentService().getAllEquipment();
        Map<String, Laboratory> labById = labs.stream().collect(Collectors.toMap(Laboratory::getId, l -> l));

        if (selectedLabFilterId == null || !labById.containsKey(selectedLabFilterId)) {
            selectedLabFilterId = labs.isEmpty() ? null : labs.get(0).getId();
        }

        // 1. Rebuild Left Lab Selector List (Branch / Assigned Labs only, no All Labs)
        labSelectorList.removeAll();
        for (Laboratory lab : labs) {
            List<Equipment> inLab = allEq.stream().filter(e -> lab.getId().equals(e.getLaboratoryId())).toList();
            int units = inLab.stream().mapToInt(Equipment::getTotalQuantity).sum();
            labSelectorList.add(labSelectorTile(lab.getId(), lab.getCode(), lab.getName(),
                    inLab.size() + " components • " + units + " units"));
            labSelectorList.add(Box.createVerticalStrut(8));
        }

        // 2. Update Banner & Flat Parts Checklist
        List<LabComponentItem> items = selectedLabFilterId == null
                ? List.of()
                : context.equipmentService().getLabComponentDirectory(selectedLabFilterId, labComponentSearchField.getText());
        int sumTotal = items.stream().mapToInt(i -> i.equipment().getTotalQuantity()).sum();
        int sumAvail = items.stream().mapToInt(i -> i.equipment().getAvailableQuantity()).sum();

        if (selectedLabFilterId == null) {
            labBannerTitle.setText("No Laboratories Assigned");
            labBannerMeta.setText("0 laboratories available for your account.");
        } else {
            Laboratory selLab = labById.get(selectedLabFilterId);
            String facultyNames = context.authService().getLabFacultyForLab(selectedLabFilterId).stream()
                    .map(User::getFullName)
                    .collect(Collectors.joining(", "));
            labBannerTitle.setText((selLab != null ? selLab.getCode() + " — " + selLab.getName() : selectedLabFilterId));
            labBannerMeta.setText((selLab != null ? selLab.getBuilding() + "  •  " + selLab.getCapacity() + " seats  •  " : "")
                    + items.size() + " components  •  " + sumAvail + " / " + sumTotal + " units available"
                    + (facultyNames.isBlank() ? "" : "  •  In-Charge: " + facultyNames));
        }

        flatPartsStrip.removeAll();
        List<String> chipLabels = new ArrayList<>();
        for (LabComponentItem item : items) {
            Equipment eq = item.equipment();
            chipLabels.add(eq.getName() + " (" + eq.getAvailableQuantity() + "/" + eq.getTotalQuantity() + ")");
            if (eq instanceof ApparatusKit) {
                for (String sub : item.subComponents()) {
                    if (!sub.startsWith("Setup:") && !chipLabels.contains(sub)) {
                        chipLabels.add(sub);
                    }
                }
            }
        }
        if (chipLabels.isEmpty()) {
            flatPartsStrip.add(componentChip("No matching components in this laboratory", false));
        } else {
            for (String c : chipLabels) {
                flatPartsStrip.add(componentChip(c, true));
            }
        }

        // 3. Rebuild Component Directory (Clean Lab Summary + Airy Equipment Cards)
        labComponentsContainer.removeAll();
        if (items.isEmpty()) {
            JLabel empty = new JLabel("No components match the current filter in this laboratory.");
            empty.setFont(Theme.FONT_HEADING);
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(24, 12, 24, 12));
            labComponentsContainer.add(empty);
        } else {
            for (LabComponentItem item : items) {
                labComponentsContainer.add(buildLabComponentCard(item, labById));
                labComponentsContainer.add(Box.createVerticalStrut(12));
            }
        }

        labSelectorList.revalidate();
        labSelectorList.repaint();
        flatPartsStrip.revalidate();
        flatPartsStrip.repaint();
        labComponentsContainer.revalidate();
        labComponentsContainer.repaint();
    }

    private JPanel labSelectorTile(String labId, String code, String name, String countText) {
        boolean active = (labId == null && selectedLabFilterId == null)
                || (labId != null && labId.equals(selectedLabFilterId));
        Theme.RoundedPanel tile = new Theme.RoundedPanel(10,
                active ? Theme.PILL_BLUE_BG : Theme.BG_SUBTLE,
                active ? Theme.PRIMARY : Theme.BORDER_COLOR);
        tile.setLayout(new GridLayout(3, 1, 0, 2));
        tile.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        tile.setAlignmentX(Component.LEFT_ALIGNMENT);
        tile.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel codeLbl = new JLabel(code);
        codeLbl.setFont(Theme.FONT_BOLD);
        codeLbl.setForeground(active ? Theme.PILL_BLUE_FG : Theme.LINK_BLUE);

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(Theme.FONT_SMALL_BOLD);
        nameLbl.setForeground(Theme.TEXT_MAIN);
        nameLbl.setToolTipText(name);

        JLabel cntLbl = new JLabel(countText);
        cntLbl.setFont(Theme.FONT_SMALL);
        cntLbl.setForeground(Theme.TEXT_MUTED);

        tile.add(codeLbl);
        tile.add(nameLbl);
        tile.add(cntLbl);

        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedLabFilterId = labId;
                selectedLabComponentId = null;
                refreshLabComponentsView();
            }
        });
        return tile;
    }

    private JPanel buildLabComponentCard(LabComponentItem item, Map<String, Laboratory> labById) {
        Equipment eq = item.equipment();
        boolean selected = eq.getId().equals(selectedLabComponentId);

        Theme.RoundedPanel card = new Theme.RoundedPanel(12, Theme.BG_SUBTLE,
                selected ? Theme.PRIMARY : Theme.BORDER_COLOR);
        card.setLayout(new BorderLayout(10, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedLabComponentId = eq.getId();
                refreshLabComponentsView();
            }
        });

        // Top Row: Full Component Name + Category/Lab/Status Pills + Stock Readout
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        JPanel titleGroup = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 2));
        titleGroup.setOpaque(false);
        JLabel nameLbl = new JLabel(eq.getName());
        nameLbl.setFont(Theme.FONT_TITLE);
        nameLbl.setForeground(Theme.TEXT_MAIN);
        titleGroup.add(nameLbl);
        titleGroup.add(Theme.statusPill(eq.getCategory().getDisplayName(), Theme.PILL_SLATE_BG, Theme.PILL_SLATE_FG));
        if (selectedLabFilterId == null) {
            Laboratory l = labById.get(eq.getLaboratoryId());
            titleGroup.add(Theme.statusPill(l != null ? l.getCode() : eq.getLaboratoryId(),
                    Theme.PILL_BLUE_BG, Theme.PILL_BLUE_FG));
        }
        String statusText = eq.getStatus().getDisplayName();
        titleGroup.add(Theme.statusPill(statusText, Theme.pillBgForStatus(statusText), Theme.pillFgForStatus(statusText)));
        topRow.add(titleGroup, BorderLayout.CENTER);

        // Right Stock Readout + Mini Bar
        JPanel stockBox = new JPanel(new BorderLayout(0, 4));
        stockBox.setOpaque(false);
        stockBox.setPreferredSize(new Dimension(132, 34));
        JLabel qtyLbl = new JLabel(eq.getAvailableQuantity() + " / " + eq.getTotalQuantity() + " avail", SwingConstants.RIGHT);
        qtyLbl.setFont(Theme.FONT_BOLD);
        qtyLbl.setForeground(eq.getAvailableQuantity() > 0 ? Theme.PILL_GREEN_FG : Theme.PILL_RED_FG);
        stockBox.add(qtyLbl, BorderLayout.NORTH);

        JPanel stockBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Theme.BG_INPUT);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 6, 6));
                double ratio = eq.getTotalQuantity() > 0
                        ? (double) eq.getAvailableQuantity() / eq.getTotalQuantity() : 0.0;
                int fillW = Math.max(ratio > 0 ? 6 : 0, (int) Math.round(w * ratio));
                g2.setColor(ratio >= 0.5 ? Theme.LIVE_TEAL : (ratio > 0 ? Theme.WARNING : Theme.DANGER));
                g2.fill(new RoundRectangle2D.Double(0, 0, fillW, h, 6, 6));
                g2.dispose();
            }
        };
        stockBar.setOpaque(false);
        stockBar.setPreferredSize(new Dimension(132, 7));
        stockBox.add(stockBar, BorderLayout.SOUTH);
        topRow.add(stockBox, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        // Middle: ID + Manufacturer + Description + Condition
        String meta = eq.getId()
                + (eq.getManufacturer().isBlank() ? "" : "  •  " + eq.getManufacturer())
                + "  •  Condition: " + eq.getCondition().getDisplayName()
                + (eq.getDamagedQuantity() > 0 ? "  •  Damaged: " + eq.getDamagedQuantity() : "")
                + (eq.getDescription().isBlank() ? "" : "  —  " + eq.getDescription());
        JLabel metaLbl = new JLabel(meta);
        metaLbl.setFont(Theme.FONT_BODY);
        metaLbl.setForeground(Theme.TEXT_MUTED);
        card.add(metaLbl, BorderLayout.CENTER);

        // Bottom: Sub-Components / Spec Chips
        JPanel partsRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 2));
        partsRow.setOpaque(false);
        JLabel partsLbl = new JLabel(eq instanceof ApparatusKit ? "Includes:" : "Specs:");
        partsLbl.setFont(Theme.FONT_SMALL_BOLD);
        partsLbl.setForeground(Theme.TEXT_MUTED);
        partsRow.add(partsLbl);
        for (String sub : item.subComponents()) {
            partsRow.add(componentChip(sub, true));
        }
        card.add(partsRow, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel componentChip(String text, boolean highlight) {
        return Theme.statusPill(text,
                highlight ? Theme.BG_CARD : Theme.PILL_SLATE_BG,
                highlight ? Theme.TEXT_SECONDARY : Theme.TEXT_MUTED);
    }

    private Equipment getSelectedEquipment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Please select an equipment row first.");
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        return context.equipmentService().getEquipmentById(id);
    }

    private void openEquipmentDialogForLab(String preselectedLabId) {
        openEquipmentDialog(null, preselectedLabId);
    }

    private void openEquipmentDialog(Equipment existing) {
        openEquipmentDialog(existing, null);
    }

    private void openEquipmentDialog(Equipment existing, String preselectedLabId) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "", 22);
        JComboBox<EquipmentCategory> catBox = new JComboBox<>(EquipmentCategory.values());
        if (existing != null) {
            catBox.setSelectedItem(existing.getCategory());
            catBox.setEnabled(false);
        }
        JComboBox<Laboratory> labBox = new JComboBox<>();
        for (Laboratory lab : context.authService().getAccessibleLaboratoriesForCurrentUser()) {
            labBox.addItem(lab);
            if ((existing != null && lab.getId().equals(existing.getLaboratoryId()))
                    || (existing == null && preselectedLabId != null && lab.getId().equals(preselectedLabId))) {
                labBox.setSelectedItem(lab);
            }
        }
        int minQty = existing == null ? 1 : Math.max(0, existing.getTotalQuantity() - existing.getAvailableQuantity());
        int initQty = existing != null ? Math.max(minQty, existing.getTotalQuantity()) : 5;
        JSpinner qtySpin = new JSpinner(new SpinnerNumberModel(initQty, minQty, 500, 1));
        JComboBox<EquipmentCondition> condBox = new JComboBox<>(EquipmentCondition.values());
        if (existing != null) condBox.setSelectedItem(existing.getCondition());
        JTextField mfgF = new JTextField(existing != null ? existing.getManufacturer() : "", 22);
        JTextField descF = new JTextField(existing != null ? existing.getDescription() : "", 22);

        String s1Val = "";
        String s2Val = "";
        boolean flagVal = true;
        if (existing instanceof ApparatusKit kit) {
            s1Val = kit.getApparatusSetup();
            s2Val = kit.getBundledComponents();
        } else if (existing instanceof MeasuringInstrument inst) {
            s1Val = inst.getMeasurementRange();
            flagVal = inst.isCalibrated();
        } else if (existing instanceof LabTool tool) {
            s1Val = tool.getPowerOrSpecRating();
            flagVal = tool.isSafetyGearRequired();
        }
        JTextField spec1F = new JTextField(s1Val, 22);
        JTextField spec2F = new JTextField(s2Val, 22);
        JCheckBox flagBox = new JCheckBox("Calibrated / Safety Gear Required", flagVal);

        Theme.styleTextField(nameF);
        Theme.styleTextField(mfgF);
        Theme.styleTextField(descF);
        Theme.styleTextField(spec1F);
        Theme.styleTextField(spec2F);
        Theme.styleComboBox(catBox);
        Theme.styleComboBox(labBox);
        Theme.styleComboBox(condBox);
        Theme.styleSpinner(qtySpin);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Equipment / Apparatus Name *:")); panel.add(nameF);
        panel.add(new JLabel("Category:")); panel.add(catBox);
        panel.add(new JLabel("Laboratory:")); panel.add(labBox);
        panel.add(new JLabel("Total Quantity (" + minQty + "-500):")); panel.add(qtySpin);
        panel.add(new JLabel("Condition:")); panel.add(condBox);
        panel.add(new JLabel("Manufacturer:")); panel.add(mfgF);
        panel.add(new JLabel("Description:")); panel.add(descF);
        panel.add(new JLabel("Setup / Range / Spec Rating:")); panel.add(spec1F);
        panel.add(new JLabel("Bundled Parts (comma-sep):")); panel.add(spec2F);
        panel.add(new JLabel("Check Flag:")); panel.add(flagBox);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existing == null ? "Add New Component / Equipment" : "Update Equipment " + existing.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            Laboratory selectedLab = (Laboratory) labBox.getSelectedItem();
            if (selectedLab == null) {
                Theme.showError(this, "You have no assigned laboratories to place equipment in.");
                return;
            }
            if (existing == null) {
                context.equipmentService().addEquipment(
                        nameF.getText(), (EquipmentCategory) catBox.getSelectedItem(), selectedLab.getId(),
                        (Integer) qtySpin.getValue(), (EquipmentCondition) condBox.getSelectedItem(),
                        mfgF.getText(), descF.getText(), spec1F.getText(), spec2F.getText(), flagBox.isSelected());
                Theme.showInfo(this, "Equipment added with unique ID.");
            } else {
                context.equipmentService().updateEquipment(
                        existing.getId(), nameF.getText(), selectedLab.getId(),
                        (Integer) qtySpin.getValue(), (EquipmentCondition) condBox.getSelectedItem(),
                        mfgF.getText(), descF.getText(), spec1F.getText(), spec2F.getText(), flagBox.isSelected());
                Theme.showInfo(this, "Equipment updated.");
            }
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void assignSelectedToLab() {
        Equipment sel = getSelectedEquipment();
        if (sel == null) return;
        List<Laboratory> labs = context.authService().getAccessibleLaboratoriesForCurrentUser();
        if (labs.size() <= 1) {
            Theme.showError(this, "You are currently assigned to only one laboratory (" + sel.getLaboratoryId() + ").");
            return;
        }
        Laboratory chosen = (Laboratory) JOptionPane.showInputDialog(
                this, "Select target laboratory for " + sel.getName() + ":",
                "Assign Equipment to Lab", JOptionPane.QUESTION_MESSAGE, null,
                labs.toArray(), labs.stream().filter(l -> l.getId().equals(sel.getLaboratoryId())).findFirst().orElse(null));
        if (chosen == null) return;
        try {
            context.equipmentService().assignEquipmentToLab(sel.getId(), chosen.getId());
            Theme.showInfo(this, "Equipment assigned to " + chosen.getCode() + ".");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void toggleMaintenance() {
        Equipment sel = getSelectedEquipment();
        if (sel == null) return;
        try {
            Equipment updated = context.equipmentService().toggleMaintenanceStatus(sel.getId());
            Theme.showInfo(this, updated.getId() + " status is now: " + updated.getStatus().getDisplayName());
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void changeCondition() {
        Equipment sel = getSelectedEquipment();
        if (sel == null) return;
        EquipmentCondition chosen = (EquipmentCondition) JOptionPane.showInputDialog(
                this, "Select new condition for " + sel.getName() + ":",
                "Update Condition", JOptionPane.QUESTION_MESSAGE, null,
                EquipmentCondition.values(), sel.getCondition());
        if (chosen == null) return;
        try {
            context.equipmentService().updateCondition(sel.getId(), chosen);
            Theme.showInfo(this, "Condition updated to " + chosen.getDisplayName());
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void removeSelected() {
        Equipment sel = getSelectedEquipment();
        if (sel == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove equipment " + sel.getId() + " (" + sel.getName() + ")?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            context.equipmentService().removeEquipment(sel.getId());
            Theme.showInfo(this, "Equipment removed.");
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }

    private void downloadInventoryPdf() {
        List<Equipment> allEquipment = context.equipmentService().getAllEquipment();
        java.nio.file.Path defaultDest = java.nio.file.Path.of("exports", "Campus_Inventory_Report.pdf");
        try {
            context.pdfExporter().exportInventoryReport(allEquipment, defaultDest);
        } catch (Exception ignored) {
        }
        JFileChooser chooser = new JFileChooser(new java.io.File("exports"));
        chooser.setSelectedFile(new java.io.File("Campus_Inventory_Report.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            java.nio.file.Path dest = chooser.getSelectedFile().toPath();
            context.pdfExporter().exportInventoryReport(allEquipment, dest);
            Theme.showInfo(this, "Complete Inventory PDF saved to:\n" + dest.toAbsolutePath());
        } catch (Exception ex) {
            Theme.showError(this, ex);
        }
    }
}
