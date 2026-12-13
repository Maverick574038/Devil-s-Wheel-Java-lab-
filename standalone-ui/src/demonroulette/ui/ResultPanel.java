package demonroulette.ui;

import demonroulette.ui.component.RoundButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.awt.image.ImageObserver;
import javax.swing.JPanel;

public final class ResultPanel extends JPanel {
   private static final int CARD_W = 660;
   private static final int CARD_H = 470;
   private final BattleStats stats;
   private final RoundButton replayButton;
   private final RoundButton menuButton;

   public ResultPanel(BattleStats var1, Runnable var2, Runnable var3) {
      this.replayButton = new RoundButton("再来一局", RoundButton.Variant.GOLD);
      this.menuButton = new RoundButton("返回主菜单", RoundButton.Variant.GHOST);
      this.stats = var1;
      this.setOpaque(false);
      this.setLayout((LayoutManager)null);
      this.replayButton.addActionListener((var1x) -> var2.run());
      this.menuButton.addActionListener((var1x) -> var3.run());
      this.add(this.replayButton);
      this.add(this.menuButton);
   }

   private Rectangle cardRect() {
      int var1 = (this.getWidth() - 660) / 2;
      int var2 = (this.getHeight() - 470) / 2;
      return new Rectangle(var1, var2, 660, 470);
   }

   public void doLayout() {
      Rectangle var1 = this.cardRect();
      int var2 = var1.y + var1.height - 86;
      this.replayButton.setBounds(var1.x + 54, var2, 232, 54);
      this.menuButton.setBounds(var1.x + 306, var2, 200, 54);
   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      int var3 = this.getWidth();
      int var4 = this.getHeight();
      var2.drawImage(UiAssets.background(var3, var4), 0, 0, (ImageObserver)null);
      boolean var5 = this.stats.win;
      Color var6 = var5 ? UiTheme.GOLD : UiTheme.BLOOD_BRIGHT;
      Rectangle var7 = this.cardRect();
      var2.setPaint(new RadialGradientPaint(new Point2D.Float((float)var7.x + (float)var7.width / 2.0F, (float)(var7.y + 96)), 240.0F, new float[]{0.0F, 1.0F}, new Color[]{UiTheme.alpha(var6, var5 ? 70 : 80), UiTheme.alpha(var6, 0)}));
      var2.fillOval(var7.x + var7.width / 2 - 240, var7.y - 144, 480, 480);
      var2.setColor(new Color(0, 0, 0, 120));
      var2.fillRoundRect(var7.x + 3, var7.y + 6, var7.width, var7.height, 20, 20);
      var2.setColor(new Color(1774614));
      var2.fillRoundRect(var7.x, var7.y, var7.width, var7.height, 20, 20);
      var2.setColor(UiTheme.alpha(var6, 170));
      var2.setStroke(new BasicStroke(1.6F));
      var2.drawRoundRect(var7.x, var7.y, var7.width, var7.height, 20, 20);
      String var8 = var5 ? "胜 利" : "失 败";
      var2.setFont(UiTheme.font(1, 58.0F));
      FontMetrics var9 = var2.getFontMetrics();
      int var10 = var7.x + (var7.width - var9.stringWidth(var8)) / 2;
      UiTheme.glowText(var2, var8, var10, var7.y + 112, var2.getFont(), var5 ? new Color(16177546) : new Color(15776178), 2);
      int var10000 = this.stats.humanScore;
      String var11 = "最终比分  " + var10000 + " : " + this.stats.aiScore + "　·　共 " + this.stats.rounds + " 小局";
      var2.setFont(UiTheme.font(0, 14.5F));
      var2.setColor(UiTheme.MUTED);
      FontMetrics var12 = var2.getFontMetrics();
      var2.drawString(var11, var7.x + (var7.width - var12.stringWidth(var11)) / 2, var7.y + 152);
      var2.setColor(UiTheme.alpha(UiTheme.LINE, 200));
      var2.fillRect(var7.x + 54, var7.y + 176, var7.width - 108, 1);
      int var13 = var7.y + 214;
      int var10005 = this.stats.shots;
      this.drawStat(var2, var7, var13, "开枪次数", var10005 + " 次", var6);
      int var10003 = var13 + 36;
      var10005 = this.stats.itemsUsed;
      this.drawStat(var2, var7, var10003, "使用道具", var10005 + " 次", var6);
      var10003 = var13 + 72;
      var10005 = this.stats.damageDealt;
      this.drawStat(var2, var7, var10003, "造成伤害", var10005 + " 点", var6);
      var10003 = var13 + 108;
      var10005 = this.stats.damageTaken;
      this.drawStat(var2, var7, var10003, "受到伤害", var10005 + " 点", var6);
      var2.setFont(UiTheme.font(0, 12.0F));
      var2.setColor(UiTheme.alpha(UiTheme.MUTED, 190));
      String var14 = var5 ? "干得漂亮，再来一局试试能不能连胜。" : "差一点就翻盘了，再试一局。";
      var2.drawString(var14, var7.x + 54, var7.y + 358);
      var2.dispose();
   }

   private void drawStat(Graphics2D var1, Rectangle var2, int var3, String var4, String var5, Color var6) {
      var1.setFont(UiTheme.font(0, 14.0F));
      var1.setColor(new Color(11970980));
      var1.drawString(var4, var2.x + 54, var3);
      var1.setFont(UiTheme.font(1, 16.0F));
      var1.setColor(var6);
      FontMetrics var7 = var1.getFontMetrics();
      var1.drawString(var5, var2.x + var2.width - 54 - var7.stringWidth(var5), var3);
   }
}
