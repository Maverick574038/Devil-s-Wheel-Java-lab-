package com.team.buckshot.visual.component;

import com.team.buckshot.visual.UiTheme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class RoundButton extends JButton {
   private final Variant variant;
   private boolean hovered;
   private boolean pressed;

   public RoundButton(String var1, Variant var2) {
      super(var1);
      this.variant = var2;
      this.setOpaque(false);
      this.setContentAreaFilled(false);
      this.setBorderPainted(false);
      this.setFocusPainted(false);
      this.setRolloverEnabled(true);
      this.setCursor(Cursor.getPredefinedCursor(12));
      this.setFont(UiTheme.font(1, 15.5F));
      this.setForeground(UiTheme.TEXT);
      this.addMouseListener(new MouseAdapter() {
         public void mouseEntered(MouseEvent var1) {
            RoundButton.this.hovered = true;
            RoundButton.this.repaint();
         }

         public void mouseExited(MouseEvent var1) {
            RoundButton.this.hovered = false;
            RoundButton.this.pressed = false;
            RoundButton.this.repaint();
         }

         public void mousePressed(MouseEvent var1) {
            RoundButton.this.pressed = true;
            RoundButton.this.repaint();
         }

         public void mouseReleased(MouseEvent var1) {
            RoundButton.this.pressed = false;
            RoundButton.this.repaint();
         }
      });
   }

   public void setEnabled(boolean var1) {
      super.setEnabled(var1);
      if (!var1) {
         this.hovered = false;
         this.pressed = false;
      }

      this.repaint();
   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      int var3 = this.getWidth();
      int var4 = this.getHeight();
      boolean var5 = this.isEnabled();
      Color var6;
      Color var7;
      Color var8;
      Color var9;
      switch (this.variant.ordinal()) {
         case 1:
            var6 = new Color(11741215);
            var7 = new Color(7738382);
            var8 = new Color(15884366);
            var9 = new Color(16774127);
            break;
         case 2:
            var6 = new Color(1708563);
            var7 = new Color(1182990);
            var8 = UiTheme.LINE;
            var9 = UiTheme.MUTED;
            break;
         case 3:
            var6 = new Color(4864024);
            var7 = new Color(2760460);
            var8 = UiTheme.GOLD;
            var9 = new Color(16771504);
            break;
         default:
            var6 = new Color(2891040);
            var7 = new Color(1840149);
            var8 = new Color(9321267);
            var9 = UiTheme.TEXT;
      }

      if (!var5) {
         var6 = UiTheme.mix(var6, UiTheme.CARD, 0.65F);
         var7 = UiTheme.mix(var7, UiTheme.CARD, 0.65F);
         var8 = UiTheme.mix(var8, UiTheme.CARD, 0.7F);
         var9 = this.uiDisabled();
      } else if (this.pressed) {
         var6 = UiTheme.mix(var6, Color.BLACK, 0.28F);
         var7 = UiTheme.mix(var7, Color.BLACK, 0.28F);
      } else if (this.hovered) {
         var6 = UiTheme.mix(var6, Color.WHITE, 0.1F);
         var7 = UiTheme.mix(var7, Color.WHITE, 0.05F);
         var8 = UiTheme.mix(var8, Color.WHITE, 0.18F);
      }

      byte var10 = 12;
      var2.setColor(new Color(0, 0, 0, 90));
      var2.fillRoundRect(0, 3, var3, var4 - 2, var10, var10);
      var2.setPaint(new GradientPaint(0.0F, 0.0F, var6, 0.0F, (float)var4, var7));
      var2.fillRoundRect(0, 0, var3, var4 - 2, var10, var10);
      var2.setColor(new Color(255, 255, 255, var5 ? 26 : 10));
      var2.drawRoundRect(1, 1, var3 - 3, var4 - 4, var10, var10);
      var2.setColor(var8);
      var2.drawRoundRect(0, 0, var3 - 1, var4 - 2, var10, var10);
      Font var11 = this.getFont();
      var2.setFont(var11);
      var2.setColor(var9);
      FontMetrics var12 = var2.getFontMetrics();
      String var13 = this.getText() == null ? "" : this.getText();
      int var14 = (var3 - var12.stringWidth(var13)) / 2;
      int var15 = (var4 - 2 - var12.getHeight()) / 2 + var12.getAscent();
      var2.drawString(var13, var14, var15);
      var2.dispose();
   }

   private Color uiDisabled() {
      return new Color(7233371);
   }

   public static enum Variant {
      PRIMARY,
      BLOOD,
      GHOST,
      GOLD;
   }
}
