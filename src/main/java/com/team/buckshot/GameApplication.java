package com.team.buckshot;

import com.team.buckshot.ai.ProbabilityAi;
import com.team.buckshot.core.GameController;
import com.team.buckshot.mechanics.AmmoMagazine;
import com.team.buckshot.persistence.FileRecordRepository;
import com.team.buckshot.ui.GameFrame;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.Random;

public final class GameApplication {
    private GameApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var records = new FileRecordRepository(Path.of("data", "matches.tsv"));
            var game = new GameController(new AmmoMagazine(new Random()), new ProbabilityAi(), records);
            new GameFrame(game).setVisible(true);
        });
    }
}
