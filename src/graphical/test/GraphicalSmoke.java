package com.team.buckshot.graphical;

import com.team.buckshot.persistence.FileRecordRepository;
import com.team.buckshot.ui.MatchResultPanel;
import demonroulette.engine.ReferenceGameController;
import demonroulette.ui.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class GraphicalSmoke {
    private static GraphicalGame frame;
    private static RecordedGame game;
    private static Path temp;

    private static <T extends Component> T find(Component root, Class<T> type, String caption) {
        if (type.isInstance(root) && (caption == null || caption.equals(((AbstractButton)root).getText())))
            return type.cast(root);
        if (root instanceof Container group) {
            for (var child : group.getComponents()) {
                T hit = find(child, type, caption);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static void click(Component root, String text) {
        var b = find(root, AbstractButton.class, text);
        if (b == null || !b.isShowing() || !b.isEnabled()) throw new AssertionError("按钮不可用 " + text);
        b.doClick(0);
    }

    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }

    private static void await(BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 150; i++) {
            var task = new FutureTask<Boolean>(condition::getAsBoolean);
            SwingUtilities.invokeAndWait(task);
            if (task.get()) return;
            Thread.sleep(50);
        }
        throw new AssertionError("等待界面更新超时");
    }

    private static void capture(Component c, String name) {
        var image = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        c.printAll(g);
        g.dispose();
        try { ImageIO.write(image, "png", temp.resolve(name + ".png").toFile()); }
        catch (Exception e) { throw new AssertionError(e); }
    }

    private static HistoryPanel history() {
        for (Window w : frame.getOwnedWindows()) {
            if (w.isShowing() && w instanceof JDialog d && d.getContentPane() instanceof HistoryPanel p)
                return p;
        }
        return null;
    }

    private static void checkHistory(String label, int count) throws Exception {
        SwingUtilities.invokeLater(() -> click(frame, label));
        await(() -> history() != null && find(history(), AbstractButton.class, "刷新").isEnabled());
        SwingUtilities.invokeAndWait(() -> {
            var p = history();
            var table = find(p, JTable.class, null);
            check(table.getRowCount() == count);
            capture(p, "history" + count);
            click(p, "玩家胜利");
            int won = table.getRowCount();
            click(p, "电脑胜利");
            check(won + table.getRowCount() == count);
            click(p, "全部");
            click(p, "返回");
        });
    }

    public static void main(String[] args) throws Exception {
        temp = Files.createTempDirectory("result-ui-");
        System.out.println(temp);
        Path tsv = temp.resolve("matches.tsv");
        var records = new FileRecordRepository(tsv);
        try {
            SwingUtilities.invokeAndWait(() -> {
                UiTheme.install();
                game = new RecordedGame(new ReferenceGameController(42L));
                frame = new GraphicalGame(game, records);
                frame.setVisible(true);
            });
            await(() -> find(frame, AbstractButton.class, "历史战绩").getWidth() > 0);
            SwingUtilities.invokeAndWait(() -> capture(frame.getContentPane(), "menu"));
            checkHistory("历史战绩", 0);
            for (int i = 1; i <= 2; i++) {
                final int n = i;
                SwingUtilities.invokeAndWait(() -> {
                    click(frame, n == 1 ? "开始游戏" : "再来一场");
                    check(game.details().itemsUsed().isEmpty() && game.details().liveShots() == 0);
                    BattleSteps.complete((BattlePanel) frame.getContentPane(), game);
                    check(game.details().liveShots() + game.details().blankShots() > 0);
                    check(!game.details().itemsUsed().isEmpty());
                    System.out.println(game.details());
                });
                await(() -> frame.getContentPane() instanceof MatchResultPanel && frame.getContentPane().getWidth() > 0);
                var saved = records.load();
                check(saved.size() == i);
                var last = saved.get(i-1);
                check(last.getMatchId().equals(game.result().getMatchId()));
                check(last.getHumanWins() == game.view().humanScore() && last.getComputerWins() == game.view().aiScore());
                SwingUtilities.invokeAndWait(() -> capture(frame.getContentPane(), "result" + n));
                checkHistory("查看历史战绩", i);
            }
            SwingUtilities.invokeAndWait(() -> {
                click(frame, "返回主菜单");
                frame.setSize(1024, 720);
            });
            checkHistory("历史战绩", 2);
            String good = Files.readString(tsv);
            Files.writeString(tsv, "bad header");
            SwingUtilities.invokeAndWait(() -> {
                click(frame, "开始游戏");
                BattleSteps.complete((BattlePanel) frame.getContentPane(), game);
            });
            await(() -> find(frame, AbstractButton.class, "重试") != null);
            check(Files.readString(tsv).equals("bad header"));
            Files.writeString(tsv, good);
            SwingUtilities.invokeAndWait(() -> click(frame, "重试"));
            await(() -> find(frame, AbstractButton.class, "重试") == null);
            check(records.load().size() == 3);
            SwingUtilities.invokeAndWait(() -> capture(frame.getContentPane(), "small"));
            System.out.println("PASS");
        } finally {
            if (frame != null) SwingUtilities.invokeAndWait(frame::dispose);
        }
    }
}
