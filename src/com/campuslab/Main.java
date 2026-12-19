package com.campuslab;

import com.campuslab.service.AppContext;
import com.campuslab.ui.LoginFrame;
import com.campuslab.ui.Theme;
import com.campuslab.util.SeedDataLoader;

import javax.swing.*;
import java.nio.file.Path;

/**
 * Entry point for the Campus Lab & Equipment Lending System desktop application.
 */
public class Main {
    static {
        // Enable hardware/LCD subpixel font antialiasing before AWT/Swing initializes
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        System.setProperty("sun.java2d.xrender", "true");
    }

    public static void main(String[] args) {
        Path dataDir = Path.of("data");
        AppContext context = new AppContext(dataDir);
        SeedDataLoader.seedIfEmpty(context.dataStore());
        try {
            context.pdfExporter().exportInventoryReport(
                    context.equipmentService().getAllEquipment(),
                    Path.of("exports", "Campus_Inventory_Report.pdf"));
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            Theme.applyLookAndFeel();
            new LoginFrame(context).setVisible(true);
        });
    }
}
