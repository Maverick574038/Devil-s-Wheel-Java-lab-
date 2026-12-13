package com.team.buckshot.visual.component;

import com.team.buckshot.visual.UiModel.ViewState;
import com.team.buckshot.visual.UiAssets;
import com.team.buckshot.visual.UiTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.ImageObserver;
import javax.swing.JPanel;

public final class AmmoBoard extends JPanel {
   private ViewState view;
   private String bannerTitle;
   private String bannerSub;
   private boolean bannerWin;

   public AmmoBoard() {
      this.setOpaque(false);
      this.setPreferredSize(new Dimension(10, 250));
   }

   public void update(ViewState var1) {
      this.view = var1;
      this.repaint();
   }

   public void showBanner(String var1, String var2, boolean var3) {
      this.bannerTitle = var1;
      this.bannerSub = var2;
      this.bannerWin = var3;
      this.repaint();
   }

   public void clearBanner() {
      this.bannerTitle = null;
      this.bannerSub = null;
      this.repaint();
   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      int var3 = this.getWidth();
      int var4 = this.getHeight();
      UiTheme.card(var2, new Rectangle(0, 0, var3 - 1, var4 - 1), 18, new Color(1314320));
      if (this.view != null) {
         this.drawAmmo(var2, var3, var4);
         this.drawShotgun(var2, (int)((double)var3 * 0.49), (int)((double)var4 * (double)0.5F));
         this.drawTurn(var2, var3, var4);
      }

      if (this.bannerTitle != null) {
         this.drawBanner(var2, var3, var4);
      }

      var2.dispose();
   }

   private void drawAmmo(Graphics2D var1, int var2, int var3) {
      var1.setFont(UiTheme.font(1, 13.0F));
      var1.setColor(UiTheme.MUTED);
      var1.drawString("剩余弹药", 32, 34);
      this.drawAmmoRow(var1, 32, 52, true, this.view.liveLeft());
      this.drawAmmoRow(var1, 32, 120, false, this.view.blankLeft());
      var1.setFont(UiTheme.font(0, 12.0F));
      var1.setColor(UiTheme.alpha(UiTheme.MUTED, 210));
      var1.drawString("枪膛内还有 " + this.view.remaining() + " 发", 32, var3 - 16);
   }

   private void drawAmmoRow(Graphics2D var1, int var2, int var3, boolean var4, int var5) {
      byte var6 = 40;
      var1.drawImage(UiAssets.shell(var4, var6), var2, var3, (ImageObserver)null);
      int var7 = var2 + var6 + 14;
      var1.setFont(UiTheme.mono(34.0F));
      var1.setColor(var4 ? UiTheme.LIVE : UiTheme.BLANK);
      String var8 = String.valueOf(var5);
      FontMetrics var9 = var1.getFontMetrics();
      var1.drawString(var8, var7, var3 + 34);
      int var10 = var7 + var9.stringWidth(var8) + 12;
      var1.setFont(UiTheme.font(1, 14.0F));
      var1.setColor(var4 ? new Color(15776178) : new Color(12833499));
      var1.drawString(var4 ? "实弹" : "空弹", var10, var3 + 18);
      var1.setFont(UiTheme.font(0, 11.5F));
      var1.setColor(UiTheme.alpha(UiTheme.MUTED, 200));
      var1.drawString(var4 ? "命中造成伤害" : "命中不造成伤害", var10, var3 + 36);
   }

   private void drawShotgun(Graphics2D var1, int var2, int var3) {
      int var4 = var2 - 178;
      int var5 = var3 - 16;
      var1.setColor(UiTheme.alpha(new Color(9315356), 26));
      var1.fillOval(var2 - 210, var3 - 36, 420, 76);
      Path2D.Float var6 = new Path2D.Float();
      ((Path2D)var6).moveTo((double)var4, (double)(var5 + 30));
      ((Path2D)var6).lineTo((double)(var4 + 32), (double)(var5 + 3));
      ((Path2D)var6).lineTo((double)(var4 + 86), (double)(var5 + 1));
      ((Path2D)var6).lineTo((double)(var4 + 86), (double)(var5 + 34));
      ((Path2D)var6).lineTo((double)(var4 + 36), (double)(var5 + 44));
      ((Path2D)var6).lineTo((double)var4, (double)(var5 + 40));
      ((Path2D)var6).closePath();
      var1.setPaint(new GradientPaint((float)var4, (float)var5, new Color(6047794), (float)var4, (float)(var5 + 46), new Color(2826519)));
      var1.fill(var6);
      var1.setColor(new Color(1708813));
      var1.draw(var6);
      var1.setPaint(new GradientPaint(0.0F, (float)(var5 - 2), new Color(6514283), 0.0F, (float)(var5 + 34), new Color(2369066)));
      var1.fill(new RoundRectangle2D.Float((float)(var4 + 82), (float)(var5 - 2), 92.0F, 36.0F, 8.0F, 8.0F));
      var1.setPaint(new GradientPaint(0.0F, (float)(var5 + 6), new Color(8027781), 0.0F, (float)(var5 + 26), new Color(2763824)));
      var1.fill(new RoundRectangle2D.Float((float)(var4 + 168), (float)(var5 + 6), 158.0F, 18.0F, 8.0F, 8.0F));
      var1.setPaint(new GradientPaint(0.0F, (float)(var5 + 26), new Color(5455916), 0.0F, (float)(var5 + 44), new Color(2629140)));
      var1.fill(new RoundRectangle2D.Float((float)(var4 + 124), (float)(var5 + 26), 74.0F, 17.0F, 7.0F, 7.0F));
      var1.setColor(new Color(3816512));
      var1.setStroke(new BasicStroke(3.0F));
      var1.drawArc(var4 + 100, var5 + 32, 28, 22, 200, 160);
      var1.setColor(new Color(1381912));
      var1.fillOval(var4 + 320, var5 + 5, 16, 20);
      var1.setColor(new Color(255, 255, 255, 42));
      var1.setStroke(new BasicStroke(1.3F));
      var1.drawLine(var4 + 172, var5 + 10, var4 + 316, var5 + 10);
      var1.drawLine(var4 + 90, var5 + 3, var4 + 168, var5 + 3);
   }

   private void drawTurn(Graphics2D var1, int var2, int var3) {
      short var4 = 196;
      byte var5 = 118;
      int var6 = var2 - var4 - 26;
      byte var7 = 22;
      var1.setColor(new Color(2037529));
      var1.fillRoundRect(var6, var7, var4, var5, 14, 14);
      var1.setColor(UiTheme.LINE);
      var1.drawRoundRect(var6, var7, var4, var5, 14, 14);
      var1.setFont(UiTheme.font(0, 11.5F));
      var1.setColor(UiTheme.MUTED);
      var1.drawString("当前行动方", var6 + 18, var7 + 24);
      boolean var8 = this.view.humanTurn() && !this.view.roundOver();
      var1.setFont(UiTheme.font(1, 21.0F));
      var1.setColor(var8 ? new Color(16177546) : new Color(15776178));
      String var9 = this.view.roundOver() ? "小局结束" : (var8 ? "你的回合" : "对手回合");
      var1.drawString(var9, var6 + 18, var7 + 54);
      var1.setFont(UiTheme.font(0, 12.5F));
      var1.setColor(UiTheme.MUTED);
      var1.drawString("第 " + this.view.roundNo() + " 小局", var6 + 18, var7 + 80);
      int var10000 = this.view.humanScore();
      String var10 = var10000 + " : " + this.view.aiScore();
      var1.setFont(UiTheme.mono(20.0F));
      var1.setColor(UiTheme.TEXT);
      FontMetrics var11 = var1.getFontMetrics();
      var1.drawString(var10, var6 + var4 - 18 - var11.stringWidth(var10), var7 + 106);
      var1.setFont(UiTheme.font(0, 11.0F));
      var1.setColor(UiTheme.alpha(UiTheme.MUTED, 200));
      var1.drawString("比分", var6 + 18, var7 + 106);
   }

   private void drawBanner(Graphics2D var1, int var2, int var3) {
      var1.setColor(new Color(8, 6, 7, 200));
      var1.fillRoundRect(0, 0, var2 - 1, var3 - 1, 18, 18);
      int var4 = Math.min(560, var2 - 120);
      short var5 = 148;
      int var6 = (var2 - var4) / 2;
      int var7 = (var3 - var5) / 2;
      var1.setColor(new Color(1905943));
      var1.fillRoundRect(var6, var7, var4, var5, 16, 16);
      var1.setColor(this.bannerWin ? UiTheme.GOLD : UiTheme.BLOOD_BRIGHT);
      var1.setStroke(new BasicStroke(1.6F));
      var1.drawRoundRect(var6, var7, var4, var5, 16, 16);
      var1.setFont(UiTheme.font(1, 30.0F));
      var1.setColor(this.bannerWin ? new Color(16177546) : new Color(15776178));
      FontMetrics var8 = var1.getFontMetrics();
      var1.drawString(this.bannerTitle, var6 + (var4 - var8.stringWidth(this.bannerTitle)) / 2, var7 + 66);
      if (this.bannerSub != null) {
         var1.setFont(UiTheme.font(0, 13.5F));
         var1.setColor(UiTheme.MUTED);
         FontMetrics var9 = var1.getFontMetrics();
         var1.drawString(this.bannerSub, var6 + (var4 - var9.stringWidth(this.bannerSub)) / 2, var7 + 100);
      }

   }
}
