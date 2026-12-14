package com.team.buckshot.graphical;

import com.team.buckshot.persistence.FileRecordRepository;
import com.team.buckshot.visual.UiTheme;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.Random;
import javax.swing.SwingUtilities;

public final class WebGame {
    private static native void ready();

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            UiTheme.install();
            var game = new GraphicalGame(new RecordedGame(new CoreBridge(new Random())),
                    new FileRecordRepository(Path.of("/files/devil-wheel/matches.tsv")));
            game.setUndecorated(true);
            game.setBounds(0, 0, 1180, 780);
            game.addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent event) {
                    System.exit(0);
                }
            });
            game.setVisible(true);
            SwingUtilities.invokeLater(WebGame::ready);
        });
    }
}
