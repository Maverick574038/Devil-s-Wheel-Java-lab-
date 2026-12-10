package com.team.buckshot.ui;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.PlayerId;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.CardLayout;
import java.io.IOException;
import java.util.Objects;

/** 菜单、对局和结算的协调层，将按钮事件交给 GameApi，再按阶段更新画面。 */
final class GamePanel extends JPanel {
    private static final int COMPUTER_DELAY_MS = 450;
    private static final String MENU = "menu";
    private static final String BATTLE = "battle";
    private static final String RESULT = "result";

    private final GameApi game;
    private final CardLayout layout = new CardLayout();
    private final MenuPanel menuPanel;
    private final BattlePanel battlePanel;
    private final ResultPanel resultPanel;
    private final Timer computerTimer;

    GamePanel(GameApi game) {
        setLayout(layout);
        this.game = Objects.requireNonNull(game, "game");
        battlePanel = new BattlePanel(action -> refresh(this.game.submit(action)),
                () -> refresh(this.game.nextRound()));
        menuPanel = new MenuPanel(this::startMatch, this::showHistory, this::retryFromMenu);
        resultPanel = new ResultPanel(this::startMatch, this::showMenu, this::retryFromResult);
        computerTimer = new Timer(COMPUTER_DELAY_MS, event -> stepComputer());
        // 一次定时只执行一个电脑动作。是否继续行动由刷新后的快照决定。
        computerTimer.setRepeats(false);

        add(menuPanel, MENU);
        add(battlePanel, BATTLE);
        add(resultPanel, RESULT);
    }

    private void startMatch() {
        refresh(game.startMatch());
    }

    private void showMenu() {
        computerTimer.stop();
        menuPanel.setSavePending(game.hasPendingSave());
        layout.show(this, MENU);
    }

    private void showHistory() {
        try {
            var history = game.loadHistory();
            if (history.isEmpty()) {
                JOptionPane.showMessageDialog(this, "暂无已保存的战绩。", "战绩", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            var details = new JTextArea(12, 52);
            details.setEditable(false);
            var rows = new StringBuilder();
            // 仓库按保存顺序返回，界面从最新一条开始显示。
            for (int index = history.size() - 1; index >= 0; index--) {
                var record = history.get(index);
                String winner = record.getWinner() == PlayerId.HUMAN ? "真人" : "电脑";
                rows.append("%s  %s获胜  %d : %d%n".formatted(
                        record.getFinishedAt(), winner, record.getHumanWins(), record.getComputerWins()));
            }
            details.setText(rows.toString());
            details.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(details), "战绩", JOptionPane.PLAIN_MESSAGE);
        } catch (IOException failure) {
            JOptionPane.showMessageDialog(this, "无法读取战绩。请检查战绩文件。", "读取失败",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void retryFromMenu() {
        var result = game.retrySave();
        menuPanel.setSavePending(game.hasPendingSave());
        JOptionPane.showMessageDialog(this, result.getMessage(), "保存战绩",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void retryFromResult() {
        var result = game.retrySave();
        resultPanel.render(game.getView(), game.hasPendingSave());
        resultPanel.showSaveStatus(result.getMessage());
    }

    private void stepComputer() {
        var view = game.getView();
        // 定时回调触发时再检查状态，旧回调不能推进已经结束的回合。
        if (view.getPhase() == GamePhase.PLAYING && view.getCurrentPlayer() == PlayerId.COMPUTER) {
            refresh(game.stepComputer());
        }
    }

    // 每次操作后重新读取核心的最新快照，再切换画面并安排下一次电脑动作。
    private void refresh(ActionResult actionResult) {
        var view = game.getView();
        computerTimer.stop();

        switch (view.getPhase()) {
            case READY -> showMenu();
            case PLAYING, ROUND_OVER -> {
                battlePanel.render(view, actionResult.isSuccess() ? "" : actionResult.getMessage());
                layout.show(this, BATTLE);
            }
            case MATCH_OVER -> {
                resultPanel.render(view, game.hasPendingSave());
                layout.show(this, RESULT);
            }
        }

        if (view.getPhase() == GamePhase.PLAYING && view.getCurrentPlayer() == PlayerId.COMPUTER) {
            computerTimer.restart();
        }
    }

    // 窗口关闭或面板移除时取消定时动作。
    @Override
    public void removeNotify() {
        computerTimer.stop();
        super.removeNotify();
    }
}
