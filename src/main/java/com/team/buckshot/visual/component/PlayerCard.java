package com.team.buckshot.visual.component;

import com.team.buckshot.visual.UiModel.ItemType;
import com.team.buckshot.visual.UiModel.PlayerView;
import com.team.buckshot.visual.UiModel.Shell;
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
import java.awt.image.ImageObserver;
import java.util.Map;
import javax.swing.JPanel;

public final class PlayerCard extends JPanel {
   private final boolean opponent;
   private PlayerView view;
   private boolean active;

   public PlayerCard(boolean var1) {
      this.opponent = var1;
      this.setOpaque(false);
      this.setPreferredSize(new Dimension(10, 108));
      this.setMinimumSize(new Dimension(10, 108));
   }

   public void update(PlayerView var1, boolean var2) {
      this.view = var1;
      this.active = var2;
      this.repaint();
   }

   protected void paintComponent(Graphics var1) {
      if (this.view != null) {
         Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
         int var3 = this.getWidth();
         int var4 = this.getHeight() - 6;
         new Rectangle(0, 0, var3, var4);
         var2.setColor(new Color(0, 0, 0, 100));
         var2.fillRoundRect(2, 4, var3, var4, 16, 16);
         var2.setPaint(new GradientPaint(0.0F, 0.0F, UiTheme.CARD_HI, 0.0F, (float)var4, UiTheme.CARD));
         var2.fillRoundRect(0, 0, var3, var4, 16, 16);
         if (this.active) {
            var2.setColor(UiTheme.alpha(UiTheme.BLOOD_BRIGHT, 190));
            var2.fillRoundRect(0, 8, 4, var4 - 16, 4, 4);
            var2.setColor(UiTheme.alpha(UiTheme.BLOOD_BRIGHT, 90));
            var2.setStroke(new BasicStroke(2.0F));
            var2.drawRoundRect(1, 1, var3 - 3, var4 - 3, 16, 16);
         } else {
            var2.setColor(UiTheme.LINE);
            var2.drawRoundRect(0, 0, var3 - 1, var4 - 1, 16, 16);
         }

         byte var6 = 64;
         byte var7 = 20;
         int var8 = (var4 - var6) / 2;
         var2.setPaint(new GradientPaint((float)var7, (float)var8, UiTheme.mix(UiTheme.CARD_HI, UiTheme.BLOOD, 0.35F), (float)var7, (float)(var8 + var6), new Color(1314062)));
         var2.fillOval(var7, var8, var6, var6);
         var2.setColor(this.active ? UiTheme.BLOOD_BRIGHT : UiTheme.LINE);
         var2.setStroke(new BasicStroke(1.6F));
         var2.drawOval(var7, var8, var6, var6);
         String var9 = this.view.human() ? "你" : "敌";
         var2.setFont(UiTheme.font(1, 26.0F));
         FontMetrics var10 = var2.getFontMetrics();
         var2.setColor(this.view.human() ? new Color(16177546) : UiTheme.BLANK);
         var2.drawString(var9, var7 + (var6 - var10.stringWidth(var9)) / 2, var8 + (var6 - var10.getHeight()) / 2 + var10.getAscent());
         int var11 = var7 + var6 + 16;
         byte var12 = 40;
         var2.setFont(UiTheme.font(1, 19.0F));
         var2.setColor(UiTheme.TEXT);
         String var13 = this.view.name();
         var2.drawString(var13, var11, var12);
         int var14 = var2.getFontMetrics().stringWidth(var13);
         var2.setFont(UiTheme.font(0, 11.5F));
         String var15 = this.opponent ? "电脑" : "玩家";
         int var16 = var2.getFontMetrics().stringWidth(var15) + 18;
         int var17 = var11 + var14 + 10;
         int var18 = var12 - 16;
         var2.setColor(this.opponent ? UiTheme.alpha(UiTheme.BLANK, 36) : UiTheme.alpha(UiTheme.BLOOD, 60));
         var2.fillRoundRect(var17, var18, var16, 20, 10, 10);
         var2.setColor(this.opponent ? UiTheme.BLANK : new Color(15776178));
         var2.drawString(var15, var17 + 9, var18 + 14);
         byte var19 = 21;
         int var20 = var11;
         byte var21 = 54;

         for(int var22 = 0; var22 < this.view.maxHp(); ++var22) {
            var2.drawImage(UiAssets.heart(var22 < this.view.hp(), var19), var20 + var22 * (var19 + 4), var21, (ImageObserver)null);
         }

         var2.setFont(UiTheme.mono(13.0F));
         var2.setColor(UiTheme.MUTED);
         int var10000 = this.view.hp();
         String var37 = var10000 + " / " + this.view.maxHp();
         var2.drawString(var37, var20 + this.view.maxHp() * (var19 + 4) + 10, var21 + 16);
         int var23 = var3 - 18;
         byte var24 = 16;
         if (this.view.knownShell() != null) {
            boolean var25 = this.view.knownShell() == Shell.LIVE;
            String var41 = this.view.knownShell().label();
            String var26 = "已窥视 · " + var41;
            var23 = this.drawBadge(var2, var23, var24, var26, var25 ? UiTheme.BLOOD_BRIGHT : UiTheme.BLANK, var25 ? new Color(16767442) : new Color(1712680));
         }

         if (this.view.shotBonus() > 0) {
            this.drawBadge(var2, var23, var24, "伤害 +" + this.view.shotBonus(), UiTheme.GOLD, new Color(2366216));
         }

         byte var38 = 28;
         byte var39 = 48;
         int var27 = var3 - 20;
         Map<ItemType, Integer> var28 = this.view.items();
         if (var28.isEmpty()) {
            var2.setFont(UiTheme.font(0, 12.0F));
            var2.setColor(UiTheme.alpha(UiTheme.MUTED, 150));
            String var29 = "无道具";
            var2.drawString(var29, var3 - 20 - var2.getFontMetrics().stringWidth(var29), var39 + 22);
         } else {
            for(Map.Entry var30 : var28.entrySet()) {
               if ((Integer)var30.getValue() > 0) {
                  int var31 = var27 - var38;
                  var2.drawImage(UiAssets.item((ItemType)var30.getKey(), var38), var31, var39, (ImageObserver)null);
                  String var32 = String.valueOf(var30.getValue());
                  var2.setFont(UiTheme.mono(10.0F));
                  FontMetrics var33 = var2.getFontMetrics();
                  byte var34 = 8;
                  int var35 = var31 + var38 - 5;
                  int var36 = var39 + var38 - 5;
                  var2.setColor(new Color(9181971));
                  var2.fillOval(var35 - var34, var36 - var34, var34 * 2, var34 * 2);
                  var2.setColor(new Color(16771556));
                  var2.drawString(var32, var35 - var33.stringWidth(var32) / 2, var36 + 4);
                  var27 = var31 - 12;
               }
            }
         }

         var2.dispose();
      }
   }

   private int drawBadge(Graphics2D var1, int var2, int var3, String var4, Color var5, Color var6) {
      var1.setFont(UiTheme.font(0, 11.5F));
      FontMetrics var7 = var1.getFontMetrics();
      int var8 = var7.stringWidth(var4) + 18;
      int var9 = var2 - var8;
      var1.setColor(UiTheme.alpha(var5, 42));
      var1.fillRoundRect(var9, var3, var8, 20, 10, 10);
      var1.setColor(UiTheme.alpha(var5, 160));
      var1.setStroke(new BasicStroke(1.0F));
      var1.drawRoundRect(var9, var3, var8, 20, 10, 10);
      var1.setColor(var6);
      var1.drawString(var4, var9 + 9, var3 + 14);
      return var9 - 8;
   }
}
