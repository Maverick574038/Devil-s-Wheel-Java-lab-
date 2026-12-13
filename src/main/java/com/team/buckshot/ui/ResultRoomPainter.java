package com.team.buckshot.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/** 用几何图形、渐变和固定种子的颗粒绘制结算页暗室。 */
final class ResultRoomPainter {
    private static final int WIDTH = 1160;
    private static final int HEIGHT = 760;

    private ResultRoomPainter() {
    }

    static BufferedImage render() {
        BufferedImage room = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = room.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintWall(g);
            paintDesk(g);
            paintCabinet(g, 22, 148, 133, 5);
            paintCabinet(g, 1006, 182, 130, 4);
            paintLamp(g);
            paintLens(g);
            paintTokens(g, 1065, 574, 6);
            paintTokens(g, 1019, 603, 3);
            paintGrain(g);
            g.setPaint(new RadialGradientPaint(580, 290, 720,
                    new float[]{0f, 0.62f, 1f},
                    new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 10), new Color(0, 0, 0, 123)}));
            g.fillRect(0, 0, WIDTH, HEIGHT);
        } finally {
            g.dispose();
        }
        return room;
    }

    private static void paintWall(Graphics2D g) {
        g.setPaint(new RadialGradientPaint(580, 35, 690,
                new float[]{0f, 0.45f, 1f},
                new Color[]{color(0x6E5838), color(0x33362E), color(0x141916)}));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        for (int y = 115; y < 555; y += 67) {
            g.setColor(new Color(12, 16, 14, 80));
            g.drawLine(0, y, WIDTH, y);
            g.setColor(new Color(176, 160, 119, 31));
            g.drawLine(0, y + 1, WIDTH, y + 1);
            for (int x = (y / 67 % 2) * 86; x < WIDTH; x += 174) {
                g.drawLine(x, y, x, y + 67);
            }
        }

        Path2D pipe = new Path2D.Double();
        pipe.moveTo(97, -12);
        pipe.lineTo(97, 77);
        pipe.quadTo(97, 97, 119, 97);
        pipe.lineTo(1042, 97);
        pipe.quadTo(1064, 97, 1064, 119);
        pipe.lineTo(1064, 383);
        stroke(g, pipe, 23, 0x181D18);
        stroke(g, pipe, 14, 0x4F4835);
        stroke(g, pipe, 4, 0x807052);
        for (int x : new int[]{220, 327, 833, 942}) {
            rounded(g, x, 83, 12, 27, 3, 0x756246);
            rounded(g, x + 2, 85, 5, 23, 3, 0xA48B5D);
        }
    }

    private static void paintDesk(Graphics2D g) {
        Path2D felt = polygon(155, 446, 1005, 446, 1160, 703, 1160, 719, 0, 719, 0, 703);
        g.setPaint(new GradientPaint(0, 445, color(0x3A5140), 0, 710, color(0x1E382F)));
        g.fill(felt);
        stroke(g, felt, 2, 0x9D9155);
        g.setColor(new Color(178, 170, 118, 100));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(155, 505, 23, 700);
        g.drawLine(1005, 505, 1137, 700);
        g.drawLine(24, 700, 1136, 700);

        g.setPaint(new GradientPaint(0, 716, color(0x896644), 0, 760, color(0x34291F)));
        g.fillRect(0, 716, WIDTH, 44);
        rect(g, 0, 716, WIDTH, 4, 0xBA9360);
        Random wood = new Random(582);
        for (int i = 0; i < 80; i++) {
            int y = 723 + wood.nextInt(37);
            int x = wood.nextInt(WIDTH);
            g.setColor(new Color(23, 17, 12, 20 + wood.nextInt(72)));
            g.drawLine(x, y, x + 42 + wood.nextInt(220), y);
        }
    }

    private static void paintCabinet(Graphics2D g, int x, int y, int width, int drawers) {
        int height = 34 + drawers * 56;
        rounded(g, x + 7, y + 9, width, height, 8, 0x1B221B);
        g.setPaint(new GradientPaint(x, y, color(0x6B624D), x + width, y, color(0x363C32)));
        g.fillRoundRect(x, y, width, height, 7, 7);
        rect(g, x + 6, y + 10, width - 12, 1, 0xA49573);
        for (int row = 0; row < drawers; row++) {
            int front = y + 20 + row * 56;
            g.setPaint(new GradientPaint(x, front, color(0x736A51), x + width, front + 49, color(0x373B31)));
            g.fillRoundRect(x + 8, front, width - 16, 48, 4, 4);
            g.setColor(color(0x232820));
            g.drawRoundRect(x + 8, front, width - 16, 48, 4, 4);
            int middle = x + width / 2;
            rounded(g, middle - 23, front + 8, 46, 13, 3, 0x413A2D);
            rect(g, middle - 17, front + 10, 34, 8, 0x9D8866);
            rounded(g, middle - 26, front + 30, 52, 6, 5, 0x252620);
            rounded(g, middle - 23, front + 28, 46, 4, 5, 0xA08756);
            for (int screw : new int[]{x + 16, x + width - 16}) {
                oval(g, screw - 2, front + 7, 4, 4, 0xA3936E);
            }
        }
    }

    private static void paintLamp(Graphics2D g) {
        Path2D beam = polygon(453, 62, 707, 62, 950, 554, 210, 554);
        g.setPaint(new GradientPaint(0, 63, new Color(255, 207, 126, 59),
                0, 554, new Color(255, 179, 76, 0)));
        g.fill(beam);
        rounded(g, 560, -16, 40, 39, 8, 0x282A23);
        rounded(g, 399, 19, 362, 52, 28, 0x2D2D24);
        rounded(g, 407, 26, 346, 43, 24, 0x887048);
        g.setPaint(new GradientPaint(0, 37, color(0xBD8445), 0, 65, color(0xF8CD82)));
        g.fillRoundRect(416, 38, 328, 25, 20, 20);
        rounded(g, 430, 46, 300, 9, 7, 0xFFE6A5);
        for (int x : new int[]{436, 490, 546, 614, 670, 724}) {
            g.setColor(color(0x514430));
            g.setStroke(new BasicStroke(3));
            g.drawLine(x, 36, x, 61);
        }
        oval(g, 414, 44, 5, 5, 0xB09C6A);
        oval(g, 741, 44, 5, 5, 0xB09C6A);
    }

    private static void paintLens(Graphics2D g) {
        Graphics2D lens = (Graphics2D) g.create();
        try {
            lens.translate(94, 609);
            lens.rotate(0.72);
            rounded(lens, -10, 27, 20, 68, 7, 0x372A20);
            rounded(lens, -7, 32, 14, 56, 6, 0x896749);
            rounded(lens, -11, 29, 22, 14, 3, 0xA69060);
            oval(lens, -38, -33, 76, 68, 0x3C392B);
            oval(lens, -36, -34, 72, 65, 0xAC9159);
            lens.setPaint(new GradientPaint(-30, -26, color(0x779082), 22, 25, color(0x304F43)));
            lens.fillOval(-29, -27, 58, 51);
            lens.setColor(new Color(234, 229, 172, 130));
            lens.drawArc(-24, -21, 46, 40, 43, 115);
        } finally {
            lens.dispose();
        }
    }

    private static void paintTokens(Graphics2D g, int x, int y, int count) {
        oval(g, x - 27, y - 5, 58, 22, 0x14221B);
        for (int i = 0; i < count; i++) {
            int top = y - i * 4;
            oval(g, x - 24, top, 48, 14, 0x543D27);
            oval(g, x - 24, top - 3, 48, 14, 0xB1965D);
            oval(g, x - 19, top - 2, 38, 11, 0x8C7146);
        }
    }

    private static void paintGrain(Graphics2D g) {
        Random grain = new Random(214);
        Color light = new Color(238, 208, 151, 24);
        Color dark = new Color(13, 12, 10, 42);
        for (int i = 0; i < 16500; i++) {
            g.setColor((i & 1) == 0 ? light : dark);
            g.fillRect(grain.nextInt(WIDTH), grain.nextInt(HEIGHT), 1, 1);
        }
    }

    private static Path2D polygon(int... points) {
        Path2D shape = new Path2D.Double();
        shape.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            shape.lineTo(points[i], points[i + 1]);
        }
        shape.closePath();
        return shape;
    }

    private static void stroke(Graphics2D g, Path2D shape, float width, int rgb) {
        g.setColor(color(rgb));
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    private static void rect(Graphics2D g, int x, int y, int width, int height, int rgb) {
        g.setColor(color(rgb));
        g.fillRect(x, y, width, height);
    }

    private static void rounded(Graphics2D g, int x, int y, int width, int height, int arc, int rgb) {
        g.setColor(color(rgb));
        g.fillRoundRect(x, y, width, height, arc, arc);
    }

    private static void oval(Graphics2D g, int x, int y, int width, int height, int rgb) {
        g.setColor(color(rgb));
        g.fillOval(x, y, width, height);
    }

    private static Color color(int rgb) {
        return new Color(rgb);
    }
}
