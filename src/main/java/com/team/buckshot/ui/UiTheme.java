package com.team.buckshot.ui;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/** 共用配色和控件。保留 JButton 的键盘、焦点和事件处理。 */
final class UiTheme {
    static final Color INK = new Color(0x14151B);
    static final Color PANEL = new Color(0x21232C);
    static final Color TEXT = new Color(0xFFF3DE);
    static final Color MUTED = new Color(0xBEC0CE);
    static final Color ACCENT = new Color(0xFF785B);
    static final Color GOLD = new Color(0xFFCA84);

    private UiTheme() {
    }

    static JPanel row(LayoutManager layout) {
        var panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JLabel label(String text, int size, Color color) {
        var label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(color);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        return label;
    }

    static JButton button(String text, boolean primary) {
        var button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                var g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getBackground();
                if (isEnabled() && getModel().isPressed()) {
                    fill = fill.darker();
                } else if (isEnabled() && getModel().isRollover()) {
                    fill = fill.brighter();
                }
                g.setColor(isEnabled() ? fill : PANEL);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (hasFocus()) {
                    g.setColor(TEXT);
                    g.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 12, 12);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        // 默认禁用文字带有浅色背景用的浮雕阴影，在深色面板上单独绘制。
        button.setUI(new BasicButtonUI() {
            @Override
            protected void paintText(Graphics g, AbstractButton control, Rectangle bounds, String title) {
                if (control.isEnabled()) {
                    super.paintText(g, control, bounds, title);
                    return;
                }
                g.setColor(new Color(0x9B9DAD));
                g.drawString(title, bounds.x, bounds.y + g.getFontMetrics().getAscent());
            }
        });
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setBackground(primary ? ACCENT : new Color(0x343743));
        button.setForeground(primary ? INK : TEXT);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        return button;
    }
}
