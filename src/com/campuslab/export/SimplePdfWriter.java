package com.campuslab.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java PDF 1.4 document builder using standard Type1 Helvetica fonts.
 * Computes exact byte offsets for the xref table with zero external dependencies.
 */
public class SimplePdfWriter {
    private static final int PAGE_WIDTH = 595;  // A4 width in points
    private static final int PAGE_HEIGHT = 842; // A4 height in points
    private static final int MARGIN_LEFT = 48;
    private static final int MARGIN_TOP = 54;
    private static final int MARGIN_BOTTOM = 48;
    private static final int MAX_CHARS_PER_LINE = 86;

    private record LineEntry(String text, int fontSize, boolean bold, boolean divider) {
    }

    private final List<LineEntry> entries = new ArrayList<>();
    private final String documentTitle;

    public SimplePdfWriter(String documentTitle) {
        this.documentTitle = sanitize(documentTitle);
    }

    public void addTitle(String text) {
        entries.add(new LineEntry(sanitize(text), 16, true, false));
    }

    public void addHeading(String text) {
        entries.add(new LineEntry("", 8, false, false));
        entries.add(new LineEntry(sanitize(text), 12, true, false));
        entries.add(new LineEntry("", 4, false, true));
    }

    public void addParagraph(String text) {
        if (text == null || text.isBlank()) {
            entries.add(new LineEntry("", 10, false, false));
            return;
        }
        String[] rawLines = text.split("\\R");
        for (String raw : rawLines) {
            for (String wrapped : wrapLine(sanitize(raw), MAX_CHARS_PER_LINE)) {
                entries.add(new LineEntry(wrapped, 10, false, false));
            }
        }
    }

    public void addKeyValue(String key, String value) {
        String combined = sanitize(key) + ": " + sanitize(value == null ? "-" : value);
        for (String wrapped : wrapLine(combined, MAX_CHARS_PER_LINE)) {
            entries.add(new LineEntry(wrapped, 10, false, false));
        }
    }

    public void addBlankLine() {
        entries.add(new LineEntry("", 8, false, false));
    }

    public void writeTo(Path destination) throws IOException {
        if (destination.getParent() != null) {
            Files.createDirectories(destination.getParent());
        }
        List<List<LineEntry>> pages = paginate();
        byte[] pdfBytes = buildPdfBytes(pages);
        Files.write(destination, pdfBytes);
    }

    private List<List<LineEntry>> paginate() {
        List<List<LineEntry>> pages = new ArrayList<>();
        List<LineEntry> current = new ArrayList<>();
        int y = PAGE_HEIGHT - MARGIN_TOP;

        for (LineEntry entry : entries) {
            int step = entry.divider ? 8 : (entry.fontSize + 5);
            if (y - step < MARGIN_BOTTOM && !current.isEmpty()) {
                pages.add(current);
                current = new ArrayList<>();
                y = PAGE_HEIGHT - MARGIN_TOP;
            }
            current.add(entry);
            y -= step;
        }
        if (current.isEmpty()) {
            current.add(new LineEntry("(Empty Report)", 10, false, false));
        }
        pages.add(current);
        return pages;
    }

    private byte[] buildPdfBytes(List<List<LineEntry>> pages) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(out, "%PDF-1.4\n");

        // Object 1: Catalog, Object 2: Pages, Object 3: Font Regular, Object 4: Font Bold
        int pageCount = pages.size();
        int firstPageObjId = 5;

        // Obj 1: Catalog
        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // Obj 2: Pages
        offsets.add(out.size());
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            int pageObjId = firstPageObjId + i * 2;
            kids.append(pageObjId).append(" 0 R ");
        }
        writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + pageCount + " >>\nendobj\n");

        // Obj 3: Helvetica Regular
        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        // Obj 4: Helvetica Bold
        offsets.add(out.size());
        writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        // Page + Content stream pairs
        for (int i = 0; i < pageCount; i++) {
            int pageObjId = firstPageObjId + i * 2;
            int contentObjId = pageObjId + 1;
            String streamContent = buildPageStream(pages.get(i), i + 1, pageCount);
            byte[] streamBytes = streamContent.getBytes(StandardCharsets.ISO_8859_1);

            offsets.add(out.size());
            writeAscii(out, pageObjId + " 0 obj\n"
                    + "<< /Type /Page /Parent 2 0 R "
                    + "/MediaBox [0 0 " + PAGE_WIDTH + " " + PAGE_HEIGHT + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> "
                    + "/Contents " + contentObjId + " 0 R >>\n"
                    + "endobj\n");

            offsets.add(out.size());
            writeAscii(out, contentObjId + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
            out.write(streamBytes);
            writeAscii(out, "\nendstream\nendobj\n");
        }

        int xrefOffset = out.size();
        int totalObjs = offsets.size() + 1;
        writeAscii(out, "xref\n0 " + totalObjs + "\n");
        writeAscii(out, "0000000000 65535 f \n");
        for (int off : offsets) {
            writeAscii(out, String.format("%010d 00000 n \n", off));
        }
        writeAscii(out, "trailer\n<< /Size " + totalObjs + " /Root 1 0 R >>\n");
        writeAscii(out, "startxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private String buildPageStream(List<LineEntry> lines, int pageNum, int totalPages) {
        StringBuilder sb = new StringBuilder();
        int y = PAGE_HEIGHT - MARGIN_TOP;
        for (LineEntry line : lines) {
            if (line.divider) {
                int lineY = y + 2;
                sb.append("0.75 0.78 0.82 RG 0.7 w ")
                        .append(MARGIN_LEFT).append(" ").append(lineY).append(" m ")
                        .append(PAGE_WIDTH - MARGIN_LEFT).append(" ").append(lineY).append(" l S\n");
                y -= 8;
                continue;
            }
            if (!line.text.isEmpty()) {
                String fontRef = line.bold ? "/F2" : "/F1";
                sb.append("BT ")
                        .append(fontRef).append(" ").append(line.fontSize).append(" Tf ")
                        .append("0.1 0.12 0.16 rg ")
                        .append(MARGIN_LEFT).append(" ").append(y).append(" Td ")
                        .append("(").append(escapePdfText(line.text)).append(") Tj ET\n");
            }
            y -= (line.fontSize + 5);
        }

        // Footer
        String footer = documentTitle + "  |  Page " + pageNum + " of " + totalPages;
        sb.append("BT /F1 8 Tf 0.45 0.48 0.54 rg ")
                .append(MARGIN_LEFT).append(" 24 Td (")
                .append(escapePdfText(footer))
                .append(") Tj ET\n");
        return sb.toString();
    }

    private static List<String> wrapLine(String text, int maxLen) {
        List<String> result = new ArrayList<>();
        if (text.length() <= maxLen) {
            result.add(text);
            return result;
        }
        String remaining = text;
        while (remaining.length() > maxLen) {
            int split = remaining.lastIndexOf(' ', maxLen);
            if (split <= 0) {
                split = maxLen;
            }
            result.add(remaining.substring(0, split).trim());
            remaining = remaining.substring(split).trim();
        }
        if (!remaining.isEmpty()) {
            result.add(remaining);
        }
        return result;
    }

    private static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        String normalized = input
                .replace('\u2014', '-')
                .replace('\u2013', '-')
                .replace('\u2018', '\'')
                .replace('\u2019', '\'')
                .replace('\u201C', '"')
                .replace('\u201D', '"')
                .replace('\t', ' ');
        StringBuilder sb = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (c >= 32 && c <= 126) {
                sb.append(c);
            } else if (c == '\n' || c == '\r') {
                sb.append(c);
            } else {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    private static String escapePdfText(String s) {
        return s.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
