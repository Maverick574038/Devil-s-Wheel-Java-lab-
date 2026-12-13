package com.team.buckshot.visual.component;

import com.team.buckshot.visual.UiModel.ItemType;
import com.team.buckshot.visual.UiAssets;
import com.team.buckshot.visual.UiTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.ImageObserver;
import javax.swing.JButton;

public final class ItemButton extends JButton {
   public static final int SIZE = 86;
   private final ItemType type;
   private int count;
   private boolean hovered;

   public ItemButton(ItemType var1) {
      this.type = var1;
      this.setOpaque(false);
      this.setContentAreaFilled(false);
      this.setBorderPainted(false);
      this.setFocusPainted(false);
      this.setText("");
      this.setPreferredSize(new Dimension(86, 86));
      this.setMinimumSize(new Dimension(86, 86));
      this.setMaximumSize(new Dimension(86, 86));
      this.setCursor(Cursor.getPredefinedCursor(12));
      String var10001 = var1.label();
      this.setToolTipText("<html><div style='width:210px'><b>" + var10001 + "</b><br>" + var1.description() + "</div></html>");
      this.addMouseListener(new MouseAdapter() {
         public void mouseEntered(MouseEvent var1) {
            ItemButton.this.hovered = true;
            ItemButton.this.repaint();
         }

         public void mouseExited(MouseEvent var1) {
            ItemButton.this.hovered = false;
            ItemButton.this.repaint();
         }
      });
   }

   public ItemType type() {
      return this.type;
   }

   public void setCount(int var1) {
      this.count = Math.max(0, var1);
      this.repaint();
   }

   public void setEnabled(boolean var1) {
      super.setEnabled(var1);
      if (!var1) {
         this.hovered = false;
      }

      this.repaint();
   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      int var3 = this.getWidth();
      int var4 = this.getHeight();
      boolean var5 = this.isEnabled();
      byte var6 = 12;
      var2.setColor(new Color(0, 0, 0, 90));
      var2.fillRoundRect(0, 3, var3, var4 - 3, var6, var6);
      Color var7 = var5 ? (this.hovered ? UiTheme.CARD_HI : UiTheme.CARD) : UiTheme.mix(UiTheme.CARD, UiTheme.BG, 0.5F);
      var2.setColor(var7);
      var2.fillRoundRect(0, 0, var3, var4 - 3, var6, var6);
      Color var8 = var5 ? (this.hovered ? UiTheme.GOLD : UiTheme.LINE) : new Color(2826530);
      var2.setColor(var8);
      var2.setStroke(new BasicStroke(this.hovered && var5 ? 1.6F : 1.0F));
      var2.drawRoundRect(0, 0, var3 - 1, var4 - 4, var6, var6);
      byte var9 = 36;
      var2.drawImage(UiAssets.item(this.type, var9), (var3 - var9) / 2, 12, (ImageObserver)null);
      var2.setFont(UiTheme.font(0, 11.5F));
      var2.setColor(var5 ? UiTheme.TEXT : new Color(8022887));
      FontMetrics var10 = var2.getFontMetrics();
      String var11 = this.type.label();
      var2.drawString(var11, (var3 - var10.stringWidth(var11)) / 2, var4 - 14);
      String var12 = "×" + this.count;
      var2.setFont(UiTheme.font(1, 11.0F));
      FontMetrics var13 = var2.getFontMetrics();
      int var14 = Math.max(22, var13.stringWidth(var12) + 12);
      byte var15 = 18;
      int var16 = var3 - var14 - 4;
      byte var17 = 4;
      var2.setColor(var5 ? UiTheme.BLOOD : new Color(3812396));
      var2.fillRoundRect(var16, var17, var14, var15, 9, 9);
      var2.setColor(var5 ? new Color(16771556) : new Color(9075318));
      var2.drawString(var12, var16 + (var14 - var13.stringWidth(var12)) / 2, var17 + 13);
      if (!var5) {
         var2.setColor(new Color(12, 10, 11, 90));
         var2.fillRoundRect(0, 0, var3, var4 - 3, var6, var6);
      }

      var2.dispose();
   }
}
