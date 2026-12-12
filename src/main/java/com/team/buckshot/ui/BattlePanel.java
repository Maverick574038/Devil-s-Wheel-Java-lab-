package com.team.buckshot.ui;

import com.team.buckshot.api.BulletType;
import com.team.buckshot.api.GameAction;
import com.team.buckshot.api.GamePhase;
import com.team.buckshot.api.GameView;
import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.Target;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** 根据真人视角的快照更新对局显示，并将按钮点击转换为对局请求。 */
final class BattlePanel extends JPanel {
    private static final GameAction SHOOT_SELF = GameAction.shoot(Target.SELF);
    private static final GameAction SHOOT_OPPONENT = GameAction.shoot(Target.OPPONENT);

    private final JLabel round = new JLabel();
    private final JLabel turn = new JLabel();
    private final JLabel human = new JLabel();
    private final JLabel computer = new JLabel();
    private final JLabel ammo = new JLabel();
    private final JLabel knownBullet = new JLabel();
    private final JLabel computerItems = new JLabel();
    private final Map<ItemType, JButton> itemButtons = new EnumMap<>(ItemType.class);
    private final JLabel error = new JLabel();
    private final JTextArea log = new JTextArea(10, 36);
    private final JButton shootSelf = UiTheme.button("射击自己", false);
    private final JButton shootOpponent = UiTheme.button("射击对手", true);
    private final CardLayout actionLayout = new CardLayout();
    private final JPanel actionArea = UiTheme.row(actionLayout);
    private final JButton next = UiTheme.button("下一小局", true);

    BattlePanel(Consumer<GameAction> submit, Runnable nextRound) {
        super(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        setBackground(UiTheme.INK);
        round.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        round.setForeground(UiTheme.TEXT);
        for (var label : new JLabel[]{human, computer, ammo, computerItems, turn, knownBullet, error}) {
            label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            label.setForeground(UiTheme.TEXT);
        }
        turn.setForeground(UiTheme.ACCENT);
        knownBullet.setForeground(UiTheme.GOLD);
        computerItems.setForeground(UiTheme.MUTED);
        error.setForeground(UiTheme.ACCENT);

        var header = UiTheme.row(new GridLayout(0, 1, 0, 8));
        var players = UiTheme.row(new GridLayout(1, 2, 18, 0));
        players.add(human);
        players.add(computer);
        var status = UiTheme.row(new BorderLayout());
        status.add(round, BorderLayout.WEST);
        status.add(turn, BorderLayout.EAST);
        header.add(status);
        header.add(players);
        header.add(ammo);
        header.add(knownBullet);
        header.add(computerItems);
        add(header, BorderLayout.NORTH);

        log.setEditable(false);
        log.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        log.setBackground(UiTheme.PANEL);
        log.setForeground(UiTheme.TEXT);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        log.getAccessibleContext().setAccessibleName("对局记录");
        var scroll = new JScrollPane(log);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        var actions = UiTheme.row(new GridLayout(1, 0, 10, 0));
        shootSelf.addActionListener(event -> submit.accept(SHOOT_SELF));
        shootOpponent.addActionListener(event -> submit.accept(SHOOT_OPPONENT));
        next.addActionListener(event -> nextRound.run());
        actions.add(shootSelf);
        actions.add(shootOpponent);
        actionArea.add(actions, "play");
        actionArea.add(next, "next");

        var itemActions = UiTheme.row(new GridLayout(1, 0, 10, 0));
        for (ItemType type : ItemType.values()) {
            var button = UiTheme.button(itemName(type), false);
            button.addActionListener(event -> submit.accept(GameAction.useItem(type)));
            itemButtons.put(type, button);
            itemActions.add(button);
        }

        var controls = UiTheme.row(new GridLayout(0, 1, 0, 10));
        controls.add(itemActions);
        controls.add(actionArea);
        var footer = UiTheme.row(new BorderLayout(0, 10));
        footer.add(error, BorderLayout.NORTH);
        footer.add(controls, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    void render(GameView view, String errorMessage) {
        round.setText("第 " + view.getRoundNumber() + " 小局");
        boolean roundOver = view.getPhase() == GamePhase.ROUND_OVER;
        if (roundOver) {
            boolean humanWon = view.getRoundWinner().orElseThrow() == PlayerId.HUMAN;
            turn.setText(humanWon ? "你赢得本小局" : "电脑赢得本小局");
        } else {
            turn.setText(view.getCurrentPlayer() == PlayerId.HUMAN ? "轮到你行动" : "电脑正在行动");
        }
        human.setText("你   生命 %d/%d   胜局 %d%s".formatted(
                view.getHumanHp(), view.getMaxHp(), view.getHumanWins(), view.isHumanBoosted() ? "   增伤中" : ""));
        computer.setText("电脑   生命 %d/%d   胜局 %d%s".formatted(
                view.getComputerHp(), view.getMaxHp(), view.getComputerWins(), view.isComputerBoosted() ? "   增伤中" : ""));
        ammo.setText("弹仓   实弹 %d 发   空弹 %d 发".formatted(
                view.getLiveRemaining(), view.getBlankRemaining()));
        // 放大镜结果单独显示，公开日志只取快照里的公开事件。
        knownBullet.setText(view.getKnownNextBullet()
                .map(bullet -> "仅你可见 · 下一发是" + (bullet == BulletType.LIVE ? "实弹" : "空弹"))
                .orElse(""));
        knownBullet.setVisible(!knownBullet.getText().isEmpty());
        String inventory = view.getComputerItems().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> itemName(entry.getKey()) + " " + entry.getValue())
                .collect(Collectors.joining("   "));
        computerItems.setText("电脑道具   " + inventory);
        error.setText(errorMessage);
        error.setVisible(!errorMessage.isEmpty());
        log.setText(String.join("\n", view.getPublicLog()));
        log.setCaretPosition(log.getDocument().getLength());

        // 使用核心生成的动作表控制按钮状态，界面无需重复实现规则。
        shootSelf.setEnabled(view.getLegalActions().contains(SHOOT_SELF));
        shootOpponent.setEnabled(view.getLegalActions().contains(SHOOT_OPPONENT));
        for (var entry : itemButtons.entrySet()) {
            ItemType type = entry.getKey();
            JButton button = entry.getValue();
            button.setText(itemName(type) + " ×" + view.getHumanItems().get(type));
            button.setEnabled(view.getLegalActions().contains(GameAction.useItem(type)));
        }
        actionLayout.show(actionArea, roundOver ? "next" : "play");
    }

    private static String itemName(ItemType type) {
        return switch (type) {
            case MAGNIFIER -> "放大镜";
            case MEDICINE -> "药品";
            case EJECTOR -> "退弹器";
            case BOOSTER -> "增伤";
        };
    }
}
