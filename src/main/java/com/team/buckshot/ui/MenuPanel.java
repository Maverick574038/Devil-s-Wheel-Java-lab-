package com.team.buckshot.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;

/** 主菜单只发出导航请求。对局状态和文件读取由外层面板协调。 */
final class MenuPanel extends JPanel {
    private final JButton retry = UiTheme.button("重试保存战绩", false);

    MenuPanel(Runnable startMatch, Runnable showRules, Runnable showHistory, Runnable retrySave, Runnable exit) {
        super(new GridBagLayout());
        setBackground(UiTheme.INK);
        setPreferredSize(new Dimension(820, 590));
        var start = UiTheme.button("开始比赛", true);
        var rules = UiTheme.button("游戏规则", false);
        var history = UiTheme.button("查看战绩", false);
        var quit = UiTheme.button("退出游戏", false);
        start.addActionListener(event -> startMatch.run());
        rules.addActionListener(event -> showRules.run());
        history.addActionListener(event -> showHistory.run());
        retry.addActionListener(event -> retrySave.run());
        quit.addActionListener(event -> exit.run());
        setSavePending(false);

        var buttons = UiTheme.row(new GridLayout(0, 1, 0, 10));
        buttons.add(start);
        buttons.add(rules);
        buttons.add(history);
        buttons.add(quit);

        var pos = new GridBagConstraints();
        pos.gridx = 0;
        pos.fill = GridBagConstraints.HORIZONTAL;
        pos.insets = new Insets(0, 0, 6, 0);
        var title = UiTheme.label("恶魔轮盘", 48, UiTheme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 34, 0, 34));
        add(title, pos);
        pos.insets = new Insets(0, 0, 30, 0);
        add(UiTheme.label("单人对战电脑  ·  三局两胜", 15, UiTheme.GOLD), pos);
        pos.insets = new Insets(0, 0, 10, 0);
        add(buttons, pos);
        add(retry, pos);
    }

    void setSavePending(boolean pending) {
        retry.setVisible(pending);
    }

    // 圆环与刻度跟随窗口缩放，中心留给标题与操作区。
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int radius = Math.max(1, Math.min(getWidth(), getHeight()) / 2 - 24);
        g.translate(getWidth() / 2, getHeight() / 2);
        g.setPaint(new RadialGradientPaint(0, -radius / 2, radius * 1.3f,
                new float[]{0, 1}, new Color[]{new Color(0x602D30), UiTheme.INK}));
        g.fillRect(-getWidth(), -getHeight(), getWidth() * 2, getHeight() * 2);
        g.setColor(new Color(0x78423A));
        g.drawOval(-radius, -radius, 2 * radius, 2 * radius);
        g.setStroke(new BasicStroke(2f));
        for (int tick = 0; tick < 72; tick++) {
            boolean major = tick % 6 == 0;
            g.setColor(major ? UiTheme.ACCENT : new Color(0x75413C));
            g.drawLine(0, radius - 8, 0, radius - (major ? 23 : 13));
            g.rotate(Math.PI / 36);
        }
        g.dispose();
    }
}
