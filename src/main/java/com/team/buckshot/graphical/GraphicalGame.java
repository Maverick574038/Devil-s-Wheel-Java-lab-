package com.team.buckshot.graphical;

import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.RecordRepository;
import com.team.buckshot.persistence.FileRecordRepository;
import com.team.buckshot.ui.MatchResultPanel;
import com.team.buckshot.visual.BattlePanel;
import com.team.buckshot.visual.MainMenuPanel;
import com.team.buckshot.visual.RulesPanel;
import com.team.buckshot.visual.UiAssets;
import com.team.buckshot.visual.UiTheme;
import com.team.buckshot.visual.component.RoundButton;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

/** 使用组员源码 的主菜单、规则和比赛面板，负责终局、历史和页面导航。 */
public final class GraphicalGame extends JFrame {
    private final RecordedGame game;
    private final RecordRepository records;
    private final BattlePanel battle;
    private final MainMenuPanel menu;
    private final RulesPanel rules;
    private boolean saving, unsaved;

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            UiTheme.install();
            new GraphicalGame(new RecordedGame(new CoreBridge(new java.util.Random())),
                    new FileRecordRepository(Path.of("data", "matches.tsv"))).setVisible(true);
        });
    }

    GraphicalGame(RecordedGame game, RecordRepository records) {
        super("恶魔轮盘 · 战绩档案");
        this.game = game;
        this.records = records;
        battle = new BattlePanel(game);
        battle.setOnMatchEnd(stats -> {
            if (getContentPane() == battle && game.view().matchOver()) settle();
        });
        battle.setOnBackToMenu(this::backToMenu);
        rules = new RulesPanel(this::backToMenu);
        menu = new MainMenuPanel(this::start, () -> page(rules), this::exit);
        // 原面板自行定位三个按钮，独立的战绩入口放在右上角。
        var history = new RoundButton("历史战绩", RoundButton.Variant.GOLD);
        history.addActionListener(e -> history());
        menu.add(history);
        menu.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                history.setBounds(menu.getWidth() - 224, 42, 154, 46);
            }
        });
        setIconImage(UiAssets.shell(true, 64));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { exit(); }
        });
        setMinimumSize(new Dimension(1024, 720));
        setSize(1180, 780);
        setLocationRelativeTo(null);
        setContentPane(menu);
        getRootPane().registerKeyboardAction(e -> {
            if (getContentPane() == menu) exit();
            else backToMenu();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void page(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    private boolean canLeave() {
        // 原对局面板在终局动画结束后通知结算，期间不要丢弃结果。
        if (saving || (getContentPane() == battle && game.view().matchOver())) return false;
        if (unsaved && JOptionPane.showConfirmDialog(this, "本场未保存，确定放弃这条战绩？",
                "战绩未保存", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return false;
        unsaved = false;
        return true;
    }

    private void start() {
        if (!canLeave()) return;
        battle.startMatch();
        page(battle);
    }

    private void backToMenu() {
        if (!canLeave()) return;
        battle.leaveMatch();
        page(menu);
    }

    private void exit() {
        if (saving || (getContentPane() == battle && game.view().matchOver())) return;
        if (JOptionPane.showConfirmDialog(this, "确认退出游戏？", "退出游戏",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION && canLeave()) {
            battle.leaveMatch();
            dispose();
        }
    }

    private void history() {
        var dialog = new JDialog(this, "历史战绩", true);
        dialog.setContentPane(new HistoryPanel(records, dialog::dispose));
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setMinimumSize(new Dimension(790, 490));
        dialog.setSize(920, 610);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        dialog.dispose();
    }

    private void settle() {
        if (saving) return;
        saving = true;
        MatchRecord result = game.result();
        var details = game.details();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<List<MatchRecord>, Void>() {
            private boolean stored;
            @Override protected List<MatchRecord> doInBackground() throws Exception {
                records.saveIfAbsent(result);
                stored = true;
                return records.load();
            }
            @Override protected void done() {
                saving = false;
                setCursor(Cursor.getDefaultCursor());
                List<MatchRecord> all = List.of();
                boolean failed = false;
                try {
                    all = get();
                } catch (ExecutionException ex) {
                    failed = true;
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    failed = true;
                }
                unsaved = !stored;
                var panel = new MatchResultPanel(result, all, Optional.of(details),
                        GraphicalGame.this::history, "返回主菜单", GraphicalGame.this::backToMenu);
                panel.addReplay(GraphicalGame.this::start);
                if (failed) panel.showStorageError(stored ? "已保存，读取历史失败，请重试。"
                        : "本场未保存，请检查 data/matches.tsv 后重试。", GraphicalGame.this::settle);
                page(panel);
            }
        }.execute();
    }
}
