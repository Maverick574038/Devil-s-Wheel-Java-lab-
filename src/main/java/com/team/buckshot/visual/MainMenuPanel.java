package com.team.buckshot.visual;

import com.team.buckshot.visual.component.RoundButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.ImageObserver;
import javax.swing.JPanel;

public final class MainMenuPanel extends JPanel {
   private static final int BUTTON_W = 300;
   private static final int BUTTON_H = 56;
   private static final int BUTTON_GAP = 16;
   private static final int BUTTON_TOP = 348;
   private final RoundButton startButton;
   private final RoundButton rulesButton;
   private final RoundButton exitButton;

   public MainMenuPanel(Runnable var1, Runnable var2, Runnable var3) {
      this.startButton = new RoundButton("开始游戏", RoundButton.Variant.GOLD);
      this.rulesButton = new RoundButton("规则说明", RoundButton.Variant.PRIMARY);
      this.exitButton = new RoundButton("退出游戏", RoundButton.Variant.GHOST);
      this.setOpaque(false);
      this.setLayout((LayoutManager)null);
      this.startButton.addActionListener((var1x) -> var1.run());
      this.rulesButton.addActionListener((var1x) -> var2.run());
      this.exitButton.addActionListener((var1x) -> var3.run());
      this.add(this.startButton);
      this.add(this.rulesButton);
      this.add(this.exitButton);
   }

   public void doLayout() {
      byte var1 = 76;
      int var2 = 348;

      for(RoundButton var6 : new RoundButton[]{this.startButton, this.rulesButton, this.exitButton}) {
         var6.setBounds(var1, var2, 300, 56);
         var2 += 72;
      }

   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      int var3 = this.getWidth();
      int var4 = this.getHeight();
      var2.drawImage(UiAssets.background(var3, var4), 0, 0, (ImageObserver)null);
      var2.setFont(UiTheme.font(1, 78.0F));
      UiTheme.glowText(var2, "恶魔轮盘", 72, 200, var2.getFont(), new Color(16050144), 3);
      var2.setFont(UiTheme.mono(19.0F));
      var2.setColor(UiTheme.alpha(UiTheme.BLOOD_BRIGHT, 220));
      this.drawSpaced(var2, "DEMON ROULETTE", 76, 244, 7.0F);
      var2.setColor(UiTheme.alpha(UiTheme.BLOOD_BRIGHT, 120));
      var2.fillRect(76, 268, 96, 3);
      var2.setColor(UiTheme.alpha(UiTheme.LINE, 200));
      var2.fillRect(180, 269, 560, 1);
      var2.setFont(UiTheme.font(0, 14.5F));
      var2.setColor(UiTheme.MUTED);
      var2.drawString("回合制策略对战 · 三局两胜 · 生命值归零即输掉小局", 76, 306);
      this.drawShellArt(var2, var3, var4);
      var2.setFont(UiTheme.font(0, 12.5F));
      var2.setColor(UiTheme.alpha(UiTheme.MUTED, 200));
      var2.drawString("Java 课程分组项目 · 图形界面与交互展示模块", 76, var4 - 46);
      var2.setFont(UiTheme.mono(11.5F));
      var2.setColor(UiTheme.alpha(UiTheme.MUTED, 130));
      var2.drawString("v1.0 · Swing / Java 2D", 76, var4 - 26);
      var2.dispose();
   }

   private void drawShellArt(Graphics2D var1, int var2, int var3) {
      int var4 = var2 - 300;
      int var5 = (int)((double)var3 * 0.4);
      var1.setPaint(new RadialGradientPaint(new Point2D.Float((float)var4, (float)var5), 300.0F, new float[]{0.0F, 1.0F}, new Color[]{UiTheme.alpha(new Color(9315356), 120), UiTheme.alpha(new Color(9315356), 0)}));
      var1.fillOval(var4 - 300, var5 - 300, 600, 600);
      AffineTransform var6 = var1.getTransform();
      var1.rotate(Math.toRadians((double)-13.0F), (double)(var2 - 330), (double)var3 * 0.42);
      var1.drawImage(UiAssets.shell(true, 260), var2 - 460, (int)((double)var3 * 0.42) - 130, (ImageObserver)null);
      var1.setTransform(var6);
      AffineTransform var7 = var1.getTransform();
      var1.rotate(Math.toRadians((double)9.0F), (double)(var2 - 190), (double)var3 * 0.72);
      var1.drawImage(UiAssets.shell(false, 120), var2 - 236, (int)((double)var3 * 0.72) - 60, (ImageObserver)null);
      var1.setTransform(var7);
      var1.setFont(UiTheme.font(0, 12.0F));
      this.drawChip(var1, var2 - 474, (int)((double)var3 * 0.42) + 168, "LIVE · 实弹", UiTheme.LIVE);
      this.drawChip(var1, var2 - 258, (int)((double)var3 * 0.72) + 76, "BLANK · 空弹", UiTheme.BLANK);
   }

   private void drawChip(Graphics2D var1, int var2, int var3, String var4, Color var5) {
      var1.setFont(UiTheme.font(0, 12.0F));
      FontMetrics var6 = var1.getFontMetrics();
      int var7 = var6.stringWidth(var4) + 20;
      byte var8 = 24;
      var1.setColor(UiTheme.alpha(var5, 34));
      var1.fillRoundRect(var2, var3, var7, var8, 12, 12);
      var1.setColor(UiTheme.alpha(var5, 150));
      var1.setStroke(new BasicStroke(1.0F));
      var1.drawRoundRect(var2, var3, var7, var8, 12, 12);
      var1.setColor(UiTheme.alpha(var5, 235));
      var1.drawString(var4, var2 + 10, var3 + 16);
   }

   private void drawSpaced(Graphics2D var1, String var2, int var3, int var4, float var5) {
      float var6 = (float)var3;

      for(int var7 = 0; var7 < var2.length(); ++var7) {
         char var8 = var2.charAt(var7);
         String var9 = String.valueOf(var8);
         var1.drawString(var9, (int)var6, var4);
         var6 += (float)var1.getFontMetrics().charWidth(var8) + var5;
      }

   }
}
