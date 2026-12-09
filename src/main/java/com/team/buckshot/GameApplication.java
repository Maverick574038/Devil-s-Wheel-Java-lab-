package com.team.buckshot;

import com.team.buckshot.ai.ProbabilityAi;
import com.team.buckshot.core.GameController;
import com.team.buckshot.mechanics.AmmoMagazine;
import com.team.buckshot.ui.GameFrame;

import javax.swing.SwingUtilities;
import java.util.Random;

public final class GameApplication {
    private GameApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var game = new GameController(new AmmoMagazine(new Random()), new ProbabilityAi());
            new GameFrame(game).setVisible(true);
        });
    }
}
