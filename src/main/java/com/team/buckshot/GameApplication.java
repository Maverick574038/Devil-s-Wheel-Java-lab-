package com.team.buckshot;

import com.team.buckshot.ai.ProbabilityAi;
import com.team.buckshot.core.GameController;
import com.team.buckshot.mechanics.AmmoMagazine;
import com.team.buckshot.persistence.FileRecordRepository;
import com.team.buckshot.ui.GameFrame;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.Random;

/** 程序入口。创建弹仓、电脑策略、战绩库和窗口，并将它们连接起来。 */
public final class GameApplication {
    private GameApplication() {
    }

    public static void main(String[] args) {
        if (!java.util.Arrays.asList(args).contains("--classic")) {
            com.team.buckshot.graphical.GraphicalGame.main(args);
            return;
        }
        // Swing 组件在事件派发线程上创建，后续按钮和定时器也在该线程上更新对局。
        SwingUtilities.invokeLater(() -> {
            // 使用启动程序时的工作目录。下一次从同一目录启动时会读取同一个战绩文件。
            var records = new FileRecordRepository(Path.of("data", "matches.tsv"));
            var game = new GameController(new AmmoMagazine(new Random()), new ProbabilityAi(), records);
            new GameFrame(game).setVisible(true);
        });
    }
}
