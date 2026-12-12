package com.team.buckshot.ui;

import com.team.buckshot.ai.ProbabilityAi;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.core.GameController;
import com.team.buckshot.mechanics.AmmoMagazine;
import com.team.buckshot.persistence.FileRecordRepository;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** M4 集成测试。使用真实 Swing 按钮、电脑定时器、弹仓和本地文件完成整场对局。 */
public class GameFlowTest {
    @Rule
    public final TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void menuPagesReturnWithoutStartingMatch() throws Exception {
        var game = createGame(temporary.getRoot().toPath().resolve("matches.tsv"));
        onSwingThread(() -> {
            var panel = new GamePanel(game);
            assertTrue(findButton(panel, "退出游戏").isEnabled());
            click(panel, "游戏规则");
            assertNotNull(findVisible(panel, JTextArea.class, area -> area.getText().contains("三局两胜")));
            click(panel, "返回主菜单");
            click(panel, "查看战绩");
            assertNotNull(findVisible(panel, JTextArea.class, area -> area.getText().contains("暂无")));
            click(panel, "返回主菜单");
            assertEquals(GamePhase.READY, game.getView().getPhase());
            assertTrue(findButton(panel, "开始比赛").isEnabled());
            return null;
        });
    }

    @Test
    public void finishesMatchFromMenuAndReadsHistoryWithNewGame() throws Exception {
        Path file = temporary.getRoot().toPath().resolve("data/matches.tsv");
        GameApi game = createGame(file);
        assertTrue(game.loadHistory().isEmpty());

        // 面板可以在无窗口环境测试。按钮和电脑定时器仍运行在 Swing 事件派发线程。
        GamePanel panel = onSwingThread(() -> new GamePanel(game));
        onSwingThread(() -> {
            click(panel, "开始比赛");
            click(panel, "放大镜 ×1");
            assertTrue(game.getView().getKnownNextBullet().isPresent());
            assertFalse(findButton(panel, "放大镜 ×0").isEnabled());
            return null;
        });
        playUntilResult(game, panel);

        var result = onSwingThread(game::getView);
        assertEquals(GamePhase.MATCH_OVER, result.getPhase());
        assertFalse(onSwingThread(game::hasPendingSave));
        String expectedScore = "你 %d : %d 电脑".formatted(result.getHumanWins(), result.getComputerWins());
        assertNotNull(onSwingThread(() ->
                findVisible(panel, JLabel.class, label -> expectedScore.equals(label.getText()))));

        // 重新创建控制器和文件仓库，模拟下一次启动。胜负状态从 READY 开始，历史从磁盘读取。
        GameApi reopened = createGame(file);
        assertEquals(GamePhase.READY, reopened.getView().getPhase());
        var history = reopened.loadHistory();
        assertEquals(1, history.size());
        var saved = history.get(0);
        assertEquals(result.getMatchWinner().orElseThrow(), saved.getWinner());
        assertEquals(result.getHumanWins(), saved.getHumanWins());
        assertEquals(result.getComputerWins(), saved.getComputerWins());

        onSwingThread(() -> {
            var menu = new GamePanel(reopened);
            click(menu, "查看战绩");
            assertNotNull(findVisible(menu, JTextArea.class, area -> area.getText().contains(expectedScore)));
            click(menu, "返回主菜单");
            click(menu, "开始比赛");
            assertEquals(1, reopened.getView().getRoundNumber());
            assertEquals(0, reopened.getView().getHumanWins());
            assertEquals(0, reopened.getView().getComputerWins());
            return null;
        });
    }

    private static GameApi createGame(Path file) {
        // 固定随机种子方便重现。仍使用程序入口所用的真实弹仓、电脑策略和战绩库。
        return new GameController(new AmmoMagazine(new Random(417)), new ProbabilityAi(),
                new FileRecordRepository(file));
    }

    private static void playUntilResult(GameApi game, GamePanel panel) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(45);
        while (System.nanoTime() < deadline) {
            boolean finished = onSwingThread(() -> {
                var view = game.getView();
                if (view.getPhase() == GamePhase.MATCH_OVER) {
                    return true;
                }
                if (view.getPhase() == GamePhase.ROUND_OVER) {
                    click(panel, "下一小局");
                } else if (view.getCurrentPlayer() == PlayerId.HUMAN) {
                    click(panel, "射击对手");
                }
                return false;
            });
            if (finished) {
                return;
            }
            // 在测试线程等待，给 Swing 事件线程处理电脑的下一步动作。
            Thread.sleep(25);
        }
        fail("在时限内未进入整场结算。");
    }

    private static <T> T onSwingThread(Callable<T> action) throws Exception {
        var task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static void click(Container panel, String text) {
        JButton button = findButton(panel, text);
        assertTrue("按钮不可用：" + text, button.isEnabled());
        button.doClick(0);
    }

    private static JButton findButton(Container panel, String text) {
        JButton button = findVisible(panel, JButton.class, candidate -> text.equals(candidate.getText()));
        assertNotNull("当前画面缺少按钮：" + text, button);
        return button;
    }

    // CardLayout 中多个画面共存，只检查当前可见的画面。
    private static <T extends Component> T findVisible(Container panel, Class<T> type, Predicate<T> matches) {
        for (Component child : panel.getComponents()) {
            if (!child.isVisible()) {
                continue;
            }
            if (type.isInstance(child) && matches.test(type.cast(child))) {
                return type.cast(child);
            }
            if (child instanceof Container nested) {
                T found = findVisible(nested, type, matches);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
