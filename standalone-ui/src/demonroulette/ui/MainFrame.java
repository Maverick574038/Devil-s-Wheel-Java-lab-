package demonroulette.ui;

import demonroulette.engine.GameApi;
import demonroulette.engine.ReferenceGameController;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;

public final class MainFrame extends JFrame {
   private static final String MENU = "menu";
   private static final String RULES = "rules";
   private static final String BATTLE = "battle";
   private static final String RESULT = "result";
   private final CardLayout cards = new CardLayout();
   private final JPanel root;
   private final GameApi game;
   private final BattlePanel battle;
   private ResultPanel resultPanel;
   private String current;

   public MainFrame() {
      super("恶魔轮盘 · Demon Roulette");
      this.root = new JPanel(this.cards);
      this.game = new ReferenceGameController();
      this.current = "menu";
      this.setDefaultCloseOperation(3);
      this.setMinimumSize(new Dimension(1024, 720));
      this.setSize(1180, 780);
      this.setLocationRelativeTo((Component)null);
      this.setBackground(UiTheme.BG);
      this.battle = new BattlePanel(this.game);
      this.battle.setOnMatchEnd(this::showResult);
      this.battle.setOnBackToMenu(this::backToMenu);
      this.root.setBackground(UiTheme.BG);
      this.root.add(new MainMenuPanel(this::startGame, this::showRules, this::confirmExit), "menu");
      this.root.add(new RulesPanel(this::backToMenu), "rules");
      this.root.add(this.battle, "battle");
      this.setContentPane(this.root);

      try {
         this.setIconImage(UiAssets.shell(true, 64));
      } catch (Exception var2) {
      }

      this.bindEscape();
      this.show("menu");
   }

   private void startGame() {
      this.battle.startMatch();
      this.show("battle");
   }

   private void showRules() {
      this.show("rules");
   }

   private void backToMenu() {
      this.battle.leaveMatch();
      this.show("menu");
   }

   private void showResult(BattleStats var1) {
      if (this.resultPanel != null) {
         this.root.remove(this.resultPanel);
      }

      this.resultPanel = new ResultPanel(var1, this::startGame, this::backToMenu);
      this.root.add(this.resultPanel, "result");
      this.show("result");
   }

   private void show(String var1) {
      this.current = var1;
      this.cards.show(this.root, var1);
      this.root.revalidate();
      this.root.repaint();
   }

   private void confirmExit() {
      int var1 = JOptionPane.showConfirmDialog(this, "确定要退出游戏吗？", "退出", 0);
      if (var1 == 0) {
         this.dispose();
         System.exit(0);
      }

   }

   private void bindEscape() {
      JRootPane var1 = this.getRootPane();
      var1.getInputMap(2).put(KeyStroke.getKeyStroke(27, 0), "escape");
      var1.getActionMap().put("escape", new AbstractAction() {
         public void actionPerformed(ActionEvent var1) {
            switch (MainFrame.this.current) {
               case "battle":
                  int var4 = JOptionPane.showConfirmDialog(MainFrame.this, "结束本场对局并返回主菜单？", "返回主菜单", 0);
                  if (var4 == 0) {
                     MainFrame.this.backToMenu();
                  }
                  break;
               case "rules":
               case "result":
                  MainFrame.this.backToMenu();
            }

         }
      });
   }
}
