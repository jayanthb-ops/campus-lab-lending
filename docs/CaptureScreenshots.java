import com.campuslab.model.User;
import com.campuslab.service.AppContext;
import com.campuslab.ui.*;
import com.campuslab.util.SeedDataLoader;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CaptureScreenshots {
    public static void main(String[] args) throws Exception {
        Path outDir = Path.of("docs", "assets", "screenshots");
        Files.createDirectories(outDir);

        Path tempData = Files.createTempDirectory("campuslab-shots-");
        AppContext ctx = new AppContext(tempData);
        SeedDataLoader.seedIfEmpty(ctx.dataStore());

        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.applyLookAndFeel();

                // 1. LoginFrame
                LoginFrame lf = new LoginFrame(ctx);
                lf.setSize(1280, 800);
                lf.addNotify();
                lf.validate();
                layoutRecursively(lf.getContentPane());
                savePng(lf.getContentPane(), outDir.resolve("ui_00_login.png"));
                lf.dispose();

                // 2. MainFrame as Physics Teacher (Dr. Rajeshwari Nair)
                User user = ctx.authService().login("rajeshwari", "pass123");
                MainFrame mf = new MainFrame(ctx, user);
                mf.setSize(1280, 800);
                mf.addNotify();
                mf.validate();
                layoutRecursively(mf.getContentPane());

                List<String[]> views = List.of(
                        new String[]{"Overview", "ui_01_overview.png"},
                        new String[]{"Sessions", "ui_02_sessions.png"},
                        new String[]{"Live Room", "ui_03_liveroom.png"},
                        new String[]{"Inventory", "ui_04_inventory.png"},
                        new String[]{"Lending", "ui_05_lending.png"},
                        new String[]{"Reports", "ui_06_reports.png"},
                        new String[]{"SQL Console", "ui_07_sql_console.png"},
                        new String[]{"Analytics", "ui_08_analytics.png"},
                        new String[]{"My Profile", "ui_09_profile.png"}
                );

                for (String[] pair : views) {
                    JButton btn = findButtonByText(mf.getContentPane(), pair[0]);
                    if (btn != null) {
                        btn.doClick();
                    }
                    if ("SQL Console".equals(pair[0])) {
                        JButton labPreset = findButtonByText(mf.getContentPane(), "Laboratories");
                        if (labPreset != null) {
                            labPreset.doClick();
                        }
                    }
                    mf.validate();
                    layoutRecursively(mf.getContentPane());
                    savePng(mf.getContentPane(), outDir.resolve(pair[1]));
                }
                mf.dispose();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        System.out.println("Captured all UI screenshots to: " + outDir.toAbsolutePath());
        System.exit(0);
    }

    private static void savePng(Component comp, Path dest) throws Exception {
        BufferedImage img = new BufferedImage(
                Math.max(1, comp.getWidth()),
                Math.max(1, comp.getHeight()),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        comp.paint(g2);
        g2.dispose();
        ImageIO.write(img, "png", dest.toFile());
    }

    private static void layoutRecursively(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container sub) {
                layoutRecursively(sub);
            }
        }
    }

    private static JButton findButtonByText(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton b && text.equals(b.getText())) {
                return b;
            }
            if (c instanceof Container sub) {
                JButton found = findButtonByText(sub, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static <T> T findComponent(Container root, Class<T> type) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) {
                return type.cast(c);
            }
            if (c instanceof Container sub) {
                T found = findComponent(sub, type);
                if (found != null) return found;
            }
        }
        return null;
    }
}
