package com.team.buckshot.ui;

import com.team.buckshot.api.ActionResult;
import com.team.buckshot.api.GameApi;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.PlayerId;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.CardLayout;
import java.util.Objects;

final class GamePanel extends JPanel {
    private static final int COMPUTER_DELAY_MS = 450;
    private static final String MENU = "menu";
    private static final String BATTLE = "battle";
    private static final String RESULT = "result";

    private final GameApi game;
    private final CardLayout layout = new CardLayout();
    private final BattlePanel battlePanel;
    private final ResultPanel resultPanel;
    private final Timer computerTimer;

    GamePanel(GameApi game) {
        setLayout(layout);
        this.game = Objects.requireNonNull(game, "game");
        battlePanel = new BattlePanel(action -> refresh(this.game.submit(action)),
                () -> refresh(this.game.nextRound()));
        resultPanel = new ResultPanel(this::startMatch, this::showMenu);
        computerTimer = new Timer(COMPUTER_DELAY_MS, event -> stepComputer());
        computerTimer.setRepeats(false);

        add(new MenuPanel(this::startMatch), MENU);
        add(battlePanel, BATTLE);
        add(resultPanel, RESULT);
    }

    private void startMatch() {
        refresh(game.startMatch());
    }

    private void showMenu() {
        computerTimer.stop();
        layout.show(this, MENU);
    }

    private void stepComputer() {
        var view = game.getView();
        if (view.getPhase() == GamePhase.PLAYING && view.getCurrentPlayer() == PlayerId.COMPUTER) {
            refresh(game.stepComputer());
        }
    }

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
                resultPanel.render(view);
                layout.show(this, RESULT);
            }
        }

        if (view.getPhase() == GamePhase.PLAYING && view.getCurrentPlayer() == PlayerId.COMPUTER) {
            computerTimer.restart();
        }
    }

    @Override
    public void removeNotify() {
        computerTimer.stop();
        super.removeNotify();
    }
}
