package com.team.buckshot.ui;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.PlayerId;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** 菜单、对局和结算的协调层，将按钮事件交给 GameApi，再按阶段更新画面。 */
final class GamePanel extends JPanel {
    private static final int COMPUTER_DELAY_MS = 450;
    private static final String MENU = "menu";
    private static final String BATTLE = "battle";
    private static final String RESULT = "result";
    private static final String INFO = "info";
    private static final DateTimeFormatter LOCAL_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
    private static final String RULES = """
            三局两胜
            双方每小局各有 3 点生命。第 1、3 小局你先手，第 2 小局电脑先手。
            一方生命归零时小局结束。先赢两小局的一方获胜。

            行动与装填
            实弹扣 1 点生命，空弹不扣生命。向自己打出空弹可继续行动，其他射击交换行动方。
            每次装填 2～8 发，至少各有一发实弹和空弹。用完后自动重装，保留当前行动权。

            道具
            每小局每种道具各一件。使用后继续行动，重装不会补充道具。
            放大镜　仅自己看到下一发，移除该发后提示消失。
            药品　　恢复 1 点生命，满血时无法使用。
            退弹器　移除并公开下一发，保留增伤效果。
            增伤　　下一次射击的实弹伤害为 2 点。打出空弹也会消耗增伤。
            """;
    private final JLabel infoTitle = UiTheme.label("", 26, UiTheme.TEXT);
    private final JTextArea details = new JTextArea();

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
        menuPanel = new MenuPanel(this::startMatch, () -> showInfo("游戏规则", RULES),
                this::showHistory, this::retryFromMenu, this::exitGame);
        resultPanel = new ResultPanel(this::startMatch, this::showMenu, this::retryFromResult);
        computerTimer = new Timer(COMPUTER_DELAY_MS, event -> stepComputer());
        // 一次定时只执行一个电脑动作。是否继续行动由刷新后的快照决定。
        computerTimer.setRepeats(false);

        add(menuPanel, MENU);
        add(battlePanel, BATTLE);
        add(resultPanel, RESULT);
        add(createInfoPanel(), INFO);
    }

    // 规则与战绩共用一个可滚动页面，返回时不会触发开局。
    private JPanel createInfoPanel() {
        var page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.INK);
        page.setBorder(BorderFactory.createEmptyBorder(28, 38, 28, 38));
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        details.setForeground(UiTheme.TEXT);
        details.setBackground(UiTheme.PANEL);
        details.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        var scroll = new JScrollPane(details);
        scroll.setBorder(null);
        var back = UiTheme.button("返回主菜单", false);
        back.addActionListener(event -> showMenu());
        page.add(infoTitle, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(back, BorderLayout.SOUTH);
        return page;
    }

    private void showInfo(String title, String text) {
        infoTitle.setText(title);
        details.setText(text);
        details.setCaretPosition(0);
        layout.show(this, INFO);
    }

    private void exitGame() {
        var window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
        }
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
                showInfo("历史战绩", "暂无已保存的战绩。");
                return;
            }

            var rows = new StringBuilder();
            // 仓库按保存顺序返回，界面从最新一条开始显示。
            for (int index = history.size() - 1; index >= 0; index--) {
                var record = history.get(index);
                String winner = record.getWinner() == PlayerId.HUMAN ? "真人" : "电脑";
                rows.append("%s    %s获胜    你 %d : %d 电脑%n".formatted(
                        LOCAL_TIME.format(record.getFinishedAt()), winner, record.getHumanWins(), record.getComputerWins()));
            }
            showInfo("历史战绩", rows.toString());
        } catch (IOException failure) {
            showInfo("读取失败", "无法读取战绩，请检查 data/matches.tsv。\n" + failure.getMessage());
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
