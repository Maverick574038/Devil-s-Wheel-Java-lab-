package com.team.buckshot.visual;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

/** 封面只负责展示和导航，战绩读取与对局逻辑留在 GraphicalGame。 */
public final class MainMenuPanel extends JPanel {
    private static final Color BG = new Color(0x0a0807);
    private static final Color BAR_BG = new Color(0x0d0a08);
    private static final Color IVORY = new Color(0xf5e9d3);
    private static final Color GOLD = new Color(0xc9965c);
    private static final Color LINE = new Color(0x4a3425);
    private final BufferedImage art = loadArt();

    public MainMenuPanel(Runnable start, Runnable rules, Runnable exit) {
        super(null);
        setBackground(BG);
        add(new Entry("开始游戏", start, true));
        add(new Entry("规则说明", rules, false));
        add(new Entry("退出游戏", exit, false));
    }

    public MainMenuPanel(Runnable start, Runnable rules, Runnable history, Runnable exit) {
        super(null);
        setBackground(BG);
        add(new Entry("开始游戏", start, true));
        add(new Entry("规则说明", rules, false));
        add(new Entry("历史战绩", history, false));
        add(new Entry("退出游戏", exit, false));
    }

    private static BufferedImage loadArt() {
        var url = MainMenuPanel.class.getResource("/images/visual/cover.png");
        if (url == null) return null;
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            return null; // 资源损坏时仍能用深色底打开菜单。
        }
    }

    private int footerHeight(int h) {
        return Math.max(88, Math.min(116, (int) Math.round(h * 0.135)));
    }

    @Override public void doLayout() {
        int w = getWidth(), h = getHeight();
        int count = getComponentCount();
        if (count == 0 || w <= 0 || h <= 0) return;

        int barH = footerHeight(h);
        int gap = Math.max(16, Math.min(28, w / 48));
        int btnH = Math.max(46, Math.min(54, barH - 42));
        int maxRowW = Math.min(w - 72, 980);
        int btnW = Math.max(150, Math.min(220, (maxRowW - gap * (count - 1)) / count));
        int totalW = btnW * count + gap * (count - 1);
        int startX = (w - totalW) / 2;
        int y = h - barH + (barH - btnH) / 2;

        for (int i = 0; i < count; i++) {
            getComponent(i).setBounds(startX + i * (btnW + gap), y, btnW, btnH);
        }
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int barH = footerHeight(h);
        int stageH = Math.max(1, h - barH);

        g.setColor(BG);
        g.fillRect(0, 0, w, h);

        if (art != null) {
            // 完整展示封面主视觉与标题，避免裁切或被菜单按钮遮挡。
            double ratio = Math.min(w / (double) art.getWidth(), stageH / (double) art.getHeight());
            int aw = (int) Math.round(art.getWidth() * ratio);
            int ah = (int) Math.round(art.getHeight() * ratio);
            int dx = (w - aw) / 2;
            int dy = (stageH - ah) / 2;
            g.drawImage(art, dx, dy, aw, ah, null);

            // 封面边缘柔和融入暗色背景，消除硬边割裂感。
            int edgeV = Math.max(20, ah / 14);
            g.setPaint(new GradientPaint(0, dy, new Color(10, 8, 7, 175), 0, dy + edgeV, new Color(10, 8, 7, 0)));
            g.fillRect(dx, dy, aw, edgeV);
            g.setPaint(new GradientPaint(0, dy + ah - edgeV, new Color(10, 8, 7, 0), 0, dy + ah, new Color(10, 8, 7, 235)));
            g.fillRect(dx, dy + ah - edgeV, aw, edgeV + 2);
            if (dx > 0) {
                int edgeH = Math.max(24, aw / 18);
                g.setPaint(new GradientPaint(dx, 0, BG, dx + edgeH, 0, new Color(10, 8, 7, 0)));
                g.fillRect(dx, dy, edgeH, ah);
                g.setPaint(new GradientPaint(dx + aw - edgeH, 0, new Color(10, 8, 7, 0), dx + aw, 0, BG));
                g.fillRect(dx + aw - edgeH, dy, edgeH, ah);
            }
        } else {
            g.setColor(IVORY);
            g.setFont(UiTheme.font(Font.BOLD, 68f));
            var fm = g.getFontMetrics();
            String title = "恶魔轮盘";
            g.drawString(title, (w - fm.stringWidth(title)) / 2, stageH / 2);
            g.setColor(GOLD);
            g.setFont(new Font(Font.SERIF, Font.BOLD, 18));
            var sfm = g.getFontMetrics();
            String sub = "D E M O N   R O U L E T T E";
            g.drawString(sub, (w - sfm.stringWidth(sub)) / 2, stageH / 2 + 40);
        }

        // 底部导航条
        g.setColor(BAR_BG);
        g.fillRect(0, stageH, w, barH);
        g.setPaint(new LinearGradientPaint(0, stageH, w, stageH,
                new float[]{0f, 0.15f, 0.5f, 0.85f, 1f},
                new Color[]{new Color(74, 52, 37, 0), LINE, GOLD, LINE, new Color(74, 52, 37, 0)}));
        g.fillRect(0, stageH, w, 1);

        g.dispose();
    }

    /** 保留 Swing 的焦点、空格激活和无障碍名称，仅自绘按钮外观。 */
    private static final class Entry extends JButton {
        private final boolean primary;

        Entry(String text, Runnable action, boolean primary) {
            super(text);
            this.primary = primary;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> action.run());
            getInputMap().put(KeyStroke.getKeyStroke("pressed ENTER"), "pressed");
            getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
        }

        @Override protected void paintComponent(Graphics graphics) {
            var g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight(), cy = h / 2;
            boolean active = getModel().isRollover() || isFocusOwner();
            Color fill = primary ? new Color(active ? 0xb52b1b : 0x8f1e12)
                                 : new Color(active ? 0x352116 : 0x17120e);
            g.setColor(getModel().isPressed() ? fill.darker() : fill);
            g.fillRect(0, 0, w, h);

            g.setColor(active ? IVORY : primary ? GOLD : new Color(0x75573c));
            g.drawRect(0, 0, w - 1, h - 1);
            if (active) {
                g.setColor(new Color(245, 233, 211, 140));
                g.drawRect(3, 3, w - 7, h - 7);
            }

            g.setColor(primary || active ? IVORY : GOLD);
            int iconX = 22;
            g.fillPolygon(new int[]{iconX - 4, iconX, iconX + 4, iconX},
                          new int[]{cy, cy - 5, cy, cy + 5}, 4);

            g.setFont(UiTheme.font(Font.BOLD, Math.max(15f, h * 0.35f)));
            var fm = g.getFontMetrics();
            g.setColor(IVORY);
            int textX = (w - fm.stringWidth(getText())) / 2 + 6;
            g.drawString(getText(), textX, cy + (fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}
