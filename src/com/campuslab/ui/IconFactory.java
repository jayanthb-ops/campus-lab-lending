package com.campuslab.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp Graphics2D vector icon factory replacing pixelated text/unicode symbols
 * across navigation rail, KPI cards, and dashboard actions.
 */
public final class IconFactory {
    public enum Kind {
        OVERVIEW, SESSIONS, LIVE_ROOM, INVENTORY, LENDING, REPORTS, ANALYTICS, SQL, PROFILE,
        COLLAPSE, EXPAND, CHART_BAR, SPARK, HELP, REFRESH
    }

    private IconFactory() {
    }

    /**
     * Crisp vector brand emblem for CampusLab: rounded Cobalt-to-Teal badge
     * featuring an Erlenmeyer lab flask with a precision node/pulse accent.
     */
    public static Icon brandLogoIcon(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);

                float s = size;
                float r = Math.max(8f, s * 0.26f);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, s, s, Theme.PRIMARY_DARK));
                g2.fill(new RoundRectangle2D.Float(0, 0, s, s, r, r));

                // Subtle inner glass highlight
                g2.setColor(new Color(255, 255, 255, 58));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, s - 1.5f, s - 1.5f, r, r));

                // Flask silhouette
                Path2D flask = new Path2D.Float();
                flask.moveTo(s * 0.40f, s * 0.22f);
                flask.lineTo(s * 0.60f, s * 0.22f);
                flask.moveTo(s * 0.43f, s * 0.22f);
                flask.lineTo(s * 0.43f, s * 0.41f);
                flask.lineTo(s * 0.24f, s * 0.74f);
                flask.quadTo(s * 0.21f, s * 0.80f, s * 0.28f, s * 0.80f);
                flask.lineTo(s * 0.72f, s * 0.80f);
                flask.quadTo(s * 0.79f, s * 0.80f, s * 0.76f, s * 0.74f);
                flask.lineTo(s * 0.57f, s * 0.41f);
                flask.lineTo(s * 0.57f, s * 0.22f);

                // Subtle liquid fill inside bottom of flask
                Path2D liquid = new Path2D.Float();
                liquid.moveTo(s * 0.32f, s * 0.61f);
                liquid.lineTo(s * 0.68f, s * 0.61f);
                liquid.lineTo(s * 0.75f, s * 0.74f);
                liquid.quadTo(s * 0.77f, s * 0.79f, s * 0.71f, s * 0.79f);
                liquid.lineTo(s * 0.29f, s * 0.79f);
                liquid.quadTo(s * 0.23f, s * 0.79f, s * 0.25f, s * 0.74f);
                liquid.closePath();
                g2.setColor(new Color(255, 255, 255, 65));
                g2.fill(liquid);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(Math.max(1.5f, s / 16f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(flask);

                // Precision bubble / circuit node inside flask
                g2.fill(new Ellipse2D.Float(s * 0.44f, s * 0.66f, s * 0.11f, s * 0.11f));
                g2.fill(new Ellipse2D.Float(s * 0.55f, s * 0.54f, s * 0.08f, s * 0.08f));
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon vectorIcon(Kind kind, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(Math.max(1.5f, size / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                float s = size;
                switch (kind) {
                    case OVERVIEW -> {
                        float pad = s * 0.14f;
                        float box = (s - pad * 3) / 2f;
                        g2.draw(new RoundRectangle2D.Float(pad, pad, box, box, 3, 3));
                        g2.draw(new RoundRectangle2D.Float(pad * 2 + box, pad, box, box, 3, 3));
                        g2.draw(new RoundRectangle2D.Float(pad, pad * 2 + box, box, box, 3, 3));
                        g2.draw(new RoundRectangle2D.Float(pad * 2 + box, pad * 2 + box, box, box, 3, 3));
                    }
                    case SESSIONS -> {
                        float pad = s * 0.14f;
                        float w = s - pad * 2;
                        g2.draw(new RoundRectangle2D.Float(pad, pad + s * 0.08f, w, w - s * 0.08f, 3, 3));
                        g2.draw(new Line2D.Float(pad, pad + s * 0.30f, pad + w, pad + s * 0.30f));
                        g2.draw(new Line2D.Float(pad + w * 0.28f, pad, pad + w * 0.28f, pad + s * 0.16f));
                        g2.draw(new Line2D.Float(pad + w * 0.72f, pad, pad + w * 0.72f, pad + s * 0.16f));
                    }
                    case LIVE_ROOM -> {
                        float cx = s / 2f;
                        float cy = s / 2f;
                        g2.draw(new Arc2D.Float(s * 0.14f, s * 0.14f, s * 0.72f, s * 0.72f, 40, 280, Arc2D.OPEN));
                        g2.draw(new Ellipse2D.Float(cx - s * 0.20f, cy - s * 0.20f, s * 0.40f, s * 0.40f));
                        g2.fill(new Ellipse2D.Float(cx - s * 0.09f, cy - s * 0.09f, s * 0.18f, s * 0.18f));
                    }
                    case INVENTORY -> {
                        float cx = s / 2f;
                        float top = s * 0.14f;
                        float midY = s * 0.38f;
                        float bot = s * 0.86f;
                        float left = s * 0.18f;
                        float right = s * 0.82f;
                        Path2D hex = new Path2D.Float();
                        hex.moveTo(cx, top);
                        hex.lineTo(right, midY);
                        hex.lineTo(right, s * 0.68f);
                        hex.lineTo(cx, bot);
                        hex.lineTo(left, s * 0.68f);
                        hex.lineTo(left, midY);
                        hex.closePath();
                        g2.draw(hex);
                        g2.draw(new Line2D.Float(left, midY, cx, s * 0.54f));
                        g2.draw(new Line2D.Float(right, midY, cx, s * 0.54f));
                        g2.draw(new Line2D.Float(cx, s * 0.54f, cx, bot));
                    }
                    case LENDING -> {
                        g2.draw(new Line2D.Float(s * 0.18f, s * 0.34f, s * 0.82f, s * 0.34f));
                        g2.draw(new Line2D.Float(s * 0.66f, s * 0.20f, s * 0.82f, s * 0.34f));
                        g2.draw(new Line2D.Float(s * 0.66f, s * 0.48f, s * 0.82f, s * 0.34f));

                        g2.draw(new Line2D.Float(s * 0.82f, s * 0.68f, s * 0.18f, s * 0.68f));
                        g2.draw(new Line2D.Float(s * 0.34f, s * 0.54f, s * 0.18f, s * 0.68f));
                        g2.draw(new Line2D.Float(s * 0.34f, s * 0.82f, s * 0.18f, s * 0.68f));
                    }
                    case REPORTS -> {
                        float pad = s * 0.18f;
                        float w = s - pad * 2;
                        g2.draw(new RoundRectangle2D.Float(pad, s * 0.12f, w, s * 0.76f, 3, 3));
                        g2.draw(new Line2D.Float(pad + s * 0.12f, s * 0.34f, pad + w - s * 0.12f, s * 0.34f));
                        g2.draw(new Line2D.Float(pad + s * 0.12f, s * 0.52f, pad + w - s * 0.12f, s * 0.52f));
                        g2.draw(new Line2D.Float(pad + s * 0.12f, s * 0.70f, pad + w * 0.55f, s * 0.70f));
                    }
                    case ANALYTICS, CHART_BAR -> {
                        g2.draw(new Line2D.Float(s * 0.15f, s * 0.82f, s * 0.85f, s * 0.82f));
                        g2.draw(new RoundRectangle2D.Float(s * 0.22f, s * 0.52f, s * 0.14f, s * 0.30f, 2, 2));
                        g2.draw(new RoundRectangle2D.Float(s * 0.44f, s * 0.24f, s * 0.14f, s * 0.58f, 2, 2));
                        g2.draw(new RoundRectangle2D.Float(s * 0.66f, s * 0.38f, s * 0.14f, s * 0.44f, 2, 2));
                    }
                    case SQL -> {
                        float pad = s * 0.14f;
                        g2.draw(new RoundRectangle2D.Float(pad, pad + s * 0.04f, s - pad * 2, s - pad * 2 - s * 0.08f, 4, 4));
                        g2.draw(new Line2D.Float(s * 0.28f, s * 0.40f, s * 0.44f, s * 0.52f));
                        g2.draw(new Line2D.Float(s * 0.44f, s * 0.52f, s * 0.28f, s * 0.64f));
                        g2.draw(new Line2D.Float(s * 0.50f, s * 0.64f, s * 0.72f, s * 0.64f));
                    }
                    case PROFILE -> {
                        g2.draw(new Ellipse2D.Float(s * 0.33f, s * 0.16f, s * 0.34f, s * 0.34f));
                        g2.draw(new Arc2D.Float(s * 0.18f, s * 0.56f, s * 0.64f, s * 0.48f, 0, 180, Arc2D.OPEN));
                    }
                    case COLLAPSE -> {
                        g2.draw(new Line2D.Float(s * 0.62f, s * 0.22f, s * 0.32f, s * 0.50f));
                        g2.draw(new Line2D.Float(s * 0.32f, s * 0.50f, s * 0.62f, s * 0.78f));
                    }
                    case EXPAND -> {
                        g2.draw(new Line2D.Float(s * 0.36f, s * 0.22f, s * 0.66f, s * 0.50f));
                        g2.draw(new Line2D.Float(s * 0.66f, s * 0.50f, s * 0.36f, s * 0.78f));
                    }
                    case SPARK -> {
                        g2.draw(new Line2D.Float(s * 0.15f, s * 0.72f, s * 0.40f, s * 0.45f));
                        g2.draw(new Line2D.Float(s * 0.40f, s * 0.45f, s * 0.60f, s * 0.58f));
                        g2.draw(new Line2D.Float(s * 0.60f, s * 0.58f, s * 0.85f, s * 0.24f));
                    }
                    case HELP -> {
                        g2.draw(new Ellipse2D.Float(s * 0.14f, s * 0.14f, s * 0.72f, s * 0.72f));
                        g2.draw(new Arc2D.Float(s * 0.36f, s * 0.26f, s * 0.28f, s * 0.24f, 190, -240, Arc2D.OPEN));
                        g2.draw(new Line2D.Float(s * 0.50f, s * 0.50f, s * 0.50f, s * 0.58f));
                        g2.fill(new Ellipse2D.Float(s * 0.45f, s * 0.68f, s * 0.10f, s * 0.10f));
                    }
                    case REFRESH -> {
                        g2.draw(new Arc2D.Float(s * 0.18f, s * 0.18f, s * 0.64f, s * 0.64f, 35, 275, Arc2D.OPEN));
                        g2.draw(new Line2D.Float(s * 0.66f, s * 0.18f, s * 0.80f, s * 0.30f));
                        g2.draw(new Line2D.Float(s * 0.80f, s * 0.30f, s * 0.64f, s * 0.38f));
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
