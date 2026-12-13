package com.team.buckshot.visual;

import com.team.buckshot.visual.UiModel.ActionResult;
import com.team.buckshot.visual.UiModel.GameApi;
import com.team.buckshot.visual.UiModel.ItemType;
import com.team.buckshot.visual.UiModel.LogLine;
import com.team.buckshot.visual.UiModel.Shell;
import com.team.buckshot.api.Target;
import com.team.buckshot.visual.UiModel.ViewState;
import com.team.buckshot.visual.component.AmmoBoard;
import com.team.buckshot.visual.component.ItemButton;
import com.team.buckshot.visual.component.LogView;
import com.team.buckshot.visual.component.PlayerCard;
import com.team.buckshot.visual.component.RoundButton;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.util.EnumMap;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public final class BattlePanel extends JPanel {
   private final GameApi game;
   private final PlayerCard aiCard = new PlayerCard(true);
   private final PlayerCard humanCard = new PlayerCard(false);
   private final AmmoBoard board = new AmmoBoard();
   private final LogView logView = new LogView();
   private final RoundButton fireSelf;
   private final RoundButton fireOther;
   private final RoundButton nextRoundButton;
   private final RoundButton backToMenu;
   private final EnumMap<ItemType, ItemButton> itemButtons;
   private final JLabel hint;
   private final Timer aiTimer;
   private boolean busy;
   private boolean autoPilot;
   private Consumer<BattleStats> onMatchEnd;
   private Runnable onBackToMenu;
   private BattleStats stats;

   public BattlePanel(GameApi var1) {
      this.fireSelf = new RoundButton("对自己开枪", RoundButton.Variant.BLOOD);
      this.fireOther = new RoundButton("对对手开枪", RoundButton.Variant.PRIMARY);
      this.nextRoundButton = new RoundButton("继续下一局", RoundButton.Variant.GOLD);
      this.backToMenu = new RoundButton("返回主菜单", RoundButton.Variant.GHOST);
      this.itemButtons = new EnumMap<>(ItemType.class);
      this.hint = new JLabel(" ", 0);
      this.autoPilot = true;
      this.onMatchEnd = (var0) -> {
      };
      this.onBackToMenu = () -> {
      };
      this.stats = new BattleStats();
      this.game = var1;
      this.setOpaque(false);
      this.setLayout(new BorderLayout(0, 12));
      this.setBorder(new EmptyBorder(16, 22, 14, 22));
      this.buildUi();
      this.wireEvents();
      this.aiTimer = new Timer(880, (var1x) -> this.aiTick());
      this.aiTimer.setInitialDelay(700);
      this.aiTimer.setRepeats(true);
   }

   private void buildUi() {
      JPanel var1 = new JPanel(new BorderLayout(12, 0));
      var1.setOpaque(false);
      this.aiCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
      var1.add(this.aiCard, "Center");
      this.backToMenu.setPreferredSize(new Dimension(132, 42));
      this.backToMenu.setMaximumSize(new Dimension(132, 42));
      JPanel var2 = new JPanel(new BorderLayout());
      var2.setOpaque(false);
      var2.setBorder(new EmptyBorder(0, 0, 0, 0));
      var2.add(this.backToMenu, "North");
      var1.add(var2, "East");
      JPanel var3 = new JPanel(new BorderLayout(0, 10));
      var3.setOpaque(false);
      var3.add(this.board, "Center");
      var3.add(this.logView, "South");
      JPanel var4 = new JPanel(new BorderLayout(0, 10));
      var4.setOpaque(false);
      this.humanCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
      var4.add(this.humanCard, "North");
      JPanel var5 = new JPanel(new BorderLayout(16, 6));
      var5.setOpaque(false);
      JPanel var6 = new JPanel();
      var6.setOpaque(false);
      var6.setLayout(new BoxLayout(var6, 0));
      this.fireSelf.setPreferredSize(new Dimension(184, 54));
      this.fireOther.setPreferredSize(new Dimension(184, 54));
      this.nextRoundButton.setPreferredSize(new Dimension(210, 54));
      this.nextRoundButton.setVisible(false);
      var6.add(this.fireSelf);
      var6.add(Box.createHorizontalStrut(14));
      var6.add(this.fireOther);
      var6.add(Box.createHorizontalStrut(14));
      var6.add(this.nextRoundButton);
      var6.add(Box.createHorizontalGlue());
      JPanel var7 = new JPanel();
      var7.setOpaque(false);
      var7.setLayout(new BoxLayout(var7, 0));

      for(ItemType var11 : ItemType.values()) {
         ItemButton var12 = new ItemButton(var11);
         this.itemButtons.put(var11, var12);
         var7.add(var12);
         var7.add(Box.createHorizontalStrut(8));
      }

      var5.add(var6, "Center");
      var5.add(var7, "East");
      this.hint.setForeground(UiTheme.MUTED);
      this.hint.setFont(UiTheme.font(0, 12.5F));
      this.hint.setBorder(new EmptyBorder(6, 2, 0, 2));
      var5.add(this.hint, "South");
      var4.add(var5, "Center");
      this.add(var1, "North");
      this.add(var3, "Center");
      this.add(var4, "South");
   }

   private void wireEvents() {
      this.fireSelf.addActionListener((var1) -> this.playerFire(Target.SELF));
      this.fireOther.addActionListener((var1) -> this.playerFire(Target.OPPONENT));
      this.nextRoundButton.addActionListener((var1) -> this.continueRound());
      this.backToMenu.addActionListener((var1) -> this.onBackToMenu.run());

      for(ItemButton var2 : this.itemButtons.values()) {
         var2.addActionListener((var2x) -> this.playerUseItem(var2.type()));
      }

      this.bindShortcuts();
   }

   private void bindShortcuts() {
      InputMap var1 = this.getInputMap(2);
      var1.put(KeyStroke.getKeyStroke(65, 0), "fireSelf");
      var1.put(KeyStroke.getKeyStroke(68, 0), "fireOther");
      var1.put(KeyStroke.getKeyStroke(49, 0), "item1");
      var1.put(KeyStroke.getKeyStroke(50, 0), "item2");
      var1.put(KeyStroke.getKeyStroke(51, 0), "item3");
      var1.put(KeyStroke.getKeyStroke(52, 0), "item4");
      this.getActionMap().put("fireSelf", this.action(() -> this.playerFire(Target.SELF)));
      this.getActionMap().put("fireOther", this.action(() -> this.playerFire(Target.OPPONENT)));
      this.getActionMap().put("item1", this.action(() -> this.playerUseItem(ItemType.values()[0])));
      this.getActionMap().put("item2", this.action(() -> this.playerUseItem(ItemType.values()[1])));
      this.getActionMap().put("item3", this.action(() -> this.playerUseItem(ItemType.values()[2])));
      this.getActionMap().put("item4", this.action(() -> this.playerUseItem(ItemType.values()[3])));
   }

   private AbstractAction action(final Runnable var1) {
      return new AbstractAction() {
         public void actionPerformed(ActionEvent var1x) {
            var1.run();
         }
      };
   }

   public void setOnMatchEnd(Consumer<BattleStats> var1) {
      this.onMatchEnd = var1 == null ? (var0) -> {
      } : var1;
   }

   public void setOnBackToMenu(Runnable var1) {
      this.onBackToMenu = var1 == null ? () -> {
      } : var1;
   }

   public void startMatch() {
      this.aiTimer.stop();
      this.busy = false;
      this.stats = new BattleStats();
      this.board.clearBanner();
      this.logView.clear();
      this.nextRoundButton.setVisible(false);
      this.game.startMatch();
      ViewState var1 = this.game.view();
      this.logView.append(LogLine.system("新对局开始：三局两胜，双方生命值 " + var1.human().maxHp()));
      LogView var10000 = this.logView;
      int var10001 = var1.liveLeft();
      var10000.append(LogLine.system("第 1 小局 · 装填实弹 " + var10001 + " 发，空弹 " + var1.blankLeft() + " 发（顺序已打乱）"));
      this.logView.append(LogLine.info("你的回合：可以对自己或对手开枪，也可以先用道具"));
      this.refresh();
   }

   public void playerFire(Target var1) {
      if (this.canHumanAct()) {
         this.busy = true;
         ActionResult var2 = this.game.fire(var1);
         this.afterHumanAction(var2);
      }
   }

   public void playerUseItem(ItemType var1) {
      if (this.canHumanAct() && this.game.isItemUsable(var1)) {
         this.busy = true;
         ActionResult var2 = this.game.useItem(var1);
         if (var2 != null && var2.taken()) {
            ++this.stats.itemsUsed;
         }

         this.afterHumanAction(var2);
      }
   }

   public void continueRound() {
      if (!this.busy) {
         ActionResult var1 = this.game.nextRound();
         if (var1 != null) {
            this.board.clearBanner();
            this.nextRoundButton.setVisible(false);
            this.logView.appendAll(var1.lines());
            this.refresh();
            // 偶数小局由电脑先手，必须启动计时器。
            if (!this.game.view().humanTurn()) this.startAiLoop();
         }
      }
   }

   public void leaveMatch() {
      this.aiTimer.stop();
      this.busy = false;
   }

   void setAutoPilot(boolean var1) {
      this.autoPilot = var1;
   }

   void stepAiOnce() {
      if (this.busy && !this.autoPilot) {
         this.busy = false;
      }

      this.aiTick();
   }

   boolean isBusy() {
      return this.busy;
   }

   private boolean canHumanAct() {
      ViewState var1 = this.game.view();
      return !this.busy && var1.humanTurn() && !var1.roundOver() && !var1.matchOver();
   }

   private void afterHumanAction(ActionResult var1) {
      this.apply(var1);
      if (var1 != null && var1.taken()) {
         if (var1.matchEnded()) {
            this.finishMatch();
         } else if (var1.roundEnded()) {
            this.showRoundBanner(var1);
            this.busy = false;
            this.refresh();
         } else {
            if (this.game.view().humanTurn()) {
               this.busy = false;
               this.refresh();
            } else {
               this.startAiLoop();
            }

         }
      } else {
         this.busy = false;
         this.refresh();
      }
   }

   private void startAiLoop() {
      this.busy = true;
      this.refresh();
      if (this.autoPilot) {
         this.aiTimer.restart();
      }
   }

   private void aiTick() {
      if (!this.game.view().humanTurn() && !this.game.view().roundOver()) {
         ActionResult var1 = this.game.aiStep();
         if (var1 != null) {
            this.apply(var1);
         }

         if (this.game.view().matchOver()) {
            this.stopAi();
            this.finishMatch();
            return;
         }

         if (this.game.view().roundOver()) {
            this.stopAi();
            this.showRoundBanner(var1);
            return;
         }

         if (!this.game.view().humanTurn()) {
            if (this.autoPilot) {
               this.aiTimer.restart();
            }

            return;
         }
      }

      this.stopAi();
   }

   private void stopAi() {
      this.aiTimer.stop();
      this.busy = false;
      this.refresh();
   }

   private void apply(ActionResult var1) {
      if (var1 != null) {
         this.logView.appendAll(var1.lines());
         this.track(var1);
         this.refresh();
      }
   }

   private void track(ActionResult var1) {
      if (var1 != null && var1.fired() != null) {
         ViewState var2 = this.game.view();
         boolean var3 = var1.actorHuman() && var1.target() == Target.SELF || !var1.actorHuman() && var1.target() == Target.OPPONENT;
         if (var1.actorHuman()) {
            ++this.stats.shots;
         }

         if (var1.fired() == Shell.LIVE) {
            if (var3) {
               BattleStats var4 = this.stats;
               var4.damageTaken += var1.damage();
            } else {
               BattleStats var5 = this.stats;
               var5.damageDealt += var1.damage();
            }
         }

         this.stats.humanScore = var2.humanScore();
         this.stats.aiScore = var2.aiScore();
      }
   }

   private void showRoundBanner(ActionResult var1) {
      boolean var2 = var1 != null && var1.humanWonRound();
      ViewState var3 = this.game.view();
      this.board.showBanner(var2 ? "本小局胜出" : "本小局失败", "当前比分 " + var3.humanScore() + " : " + var3.aiScore() + " · 点击“继续下一局”", var2);
      this.nextRoundButton.setVisible(true);
      this.nextRoundButton.setEnabled(true);
      this.refresh();
   }

   private void finishMatch() {
      this.aiTimer.stop();
      ViewState var1 = this.game.view();
      this.stats.humanScore = var1.humanScore();
      this.stats.aiScore = var1.aiScore();
      this.stats.rounds = var1.roundNo();
      this.stats.win = var1.matchWinnerHuman();
      this.busy = true;
      this.refresh();
      if (!this.autoPilot) {
         this.onMatchEnd.accept(this.stats);
      } else {
         Timer var2 = new Timer(900, (var1x) -> this.onMatchEnd.accept(this.stats));
         var2.setRepeats(false);
         var2.start();
      }
   }

   private void refresh() {
      ViewState var1 = this.game.view();
      this.aiCard.update(var1.ai(), !var1.humanTurn() && !var1.roundOver());
      this.humanCard.update(var1.human(), var1.humanTurn() && !var1.roundOver());
      this.board.update(var1);
      boolean var2 = var1.humanTurn() && !this.busy && !var1.roundOver() && !var1.matchOver();
      this.fireSelf.setEnabled(var2);
      this.fireOther.setEnabled(var2);

      for(ItemButton var4 : this.itemButtons.values()) {
         int var5 = (Integer)var1.human().items().getOrDefault(var4.type(), 0);
         var4.setCount(var5);
         var4.setEnabled(var2 && this.game.isItemUsable(var4.type()));
      }

      if (var1.roundOver() && !var1.matchOver()) {
         this.nextRoundButton.setVisible(true);
         this.nextRoundButton.setEnabled(!this.busy);
      }

      this.hint.setText(this.hintFor(var1, var2));
      this.revalidate();
      this.repaint();
   }

   private String hintFor(ViewState var1, boolean var2) {
      if (var1.matchOver()) {
         return "整场比赛结束";
      } else if (var1.roundOver()) {
         return "本小局结束 — 点击“继续下一局”开始新的一局";
      } else if (!var1.humanTurn()) {
         return "对手正在行动…";
      } else if (this.busy) {
         return "结算中…";
      } else {
         return !var2 ? "等待操作" : "你的回合：A 对自己开枪 · D 对对手开枪 · 1-4 使用道具 · 也可以直接点按钮";
      }
   }
}
