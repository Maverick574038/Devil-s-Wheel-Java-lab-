package com.team.buckshot.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** 主菜单，提供开赛、查看战绩和重试保存的入口。 */
final class MenuPanel extends JPanel {
    private final JButton retry = new JButton("重试保存战绩");

    MenuPanel(Runnable startMatch, Runnable showHistory, Runnable retrySave) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        setPreferredSize(new Dimension(720, 520));

        var title = new JLabel("恶魔轮盘", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 40f));
        var mode = new JLabel("单人对战电脑  ·  三局两胜", SwingConstants.CENTER);
        var start = new JButton("开始比赛");
        start.addActionListener(event -> startMatch.run());
        var history = new JButton("查看战绩");
        history.addActionListener(event -> showHistory.run());
        retry.addActionListener(event -> retrySave.run());
        setSavePending(false);

        var buttons = new JPanel();
        buttons.add(start);
        buttons.add(history);
        buttons.add(retry);

        var position = new GridBagConstraints();
        position.gridx = 0;
        position.gridy = 0;
        add(title, position);
        position.gridy++;
        position.insets = new Insets(12, 0, 28, 0);
        add(mode, position);
        position.gridy++;
        position.insets = new Insets(0, 0, 0, 0);
        add(buttons, position);
    }

    // 返回主菜单时由外层面板同步，未保存的战绩可以在这里继续重试。
    void setSavePending(boolean pending) {
        retry.setVisible(pending);
    }
}
