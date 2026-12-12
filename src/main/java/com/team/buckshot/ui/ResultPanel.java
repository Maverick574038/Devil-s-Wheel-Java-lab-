package com.team.buckshot.ui;

import com.team.buckshot.api.GameView;
import com.team.buckshot.api.PlayerId;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** 显示整场赢家和比分，并单独呈现战绩保存状态。 */
final class ResultPanel extends JPanel {
    private final JLabel winner = UiTheme.label("", 34, UiTheme.TEXT);
    private final JLabel score = UiTheme.label("", 25, UiTheme.GOLD);

    private final JLabel saveStatus = UiTheme.label("", 14, UiTheme.ACCENT);
    private final JButton retry = UiTheme.button("重试保存战绩", false);

    ResultPanel(Runnable restart, Runnable showMenu, Runnable retrySave) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        setBackground(UiTheme.INK);

        var buttons = UiTheme.row(new FlowLayout(FlowLayout.CENTER, 12, 0));
        var restartButton = UiTheme.button("再来一场", true);
        restartButton.addActionListener(event -> restart.run());
        var menuButton = UiTheme.button("返回主菜单", false);
        menuButton.addActionListener(event -> showMenu.run());
        buttons.add(restartButton);
        buttons.add(menuButton);
        retry.addActionListener(event -> retrySave.run());
        buttons.add(retry);

        var position = new GridBagConstraints();
        position.gridx = 0;
        position.gridy = 0;
        add(winner, position);
        position.gridy++;
        position.insets = new Insets(12, 0, 0, 0);
        add(score, position);
        position.gridy++;
        add(saveStatus, position);
        position.gridy++;
        position.insets = new Insets(24, 0, 0, 0);
        add(buttons, position);
    }

    void render(GameView view, boolean pendingSave) {
        boolean humanWon = view.getMatchWinner().orElseThrow() == PlayerId.HUMAN;
        winner.setText(humanWon ? "你赢得比赛" : "电脑赢得比赛");
        score.setText("你 %d : %d 电脑".formatted(view.getHumanWins(), view.getComputerWins()));
        // 比赛已经结算。有待写入的战绩时，显示重试入口。
        retry.setVisible(pendingSave);
        showSaveStatus(pendingSave ? "战绩保存失败，可以重试。" : "");
    }

    void showSaveStatus(String message) {
        saveStatus.setText(message);
        saveStatus.setVisible(!message.isEmpty());
    }
}
