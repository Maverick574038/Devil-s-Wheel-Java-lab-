package com.team.buckshot.visual;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public final class UiTheme {
   public static final Color BG = new Color(789003);
   public static final Color BG_SOFT = new Color(1511442);
   public static final Color CARD = new Color(1905943);
   public static final Color CARD_HI = new Color(2563102);
   public static final Color LINE = new Color(4008750);
   public static final Color TEXT = new Color(15722209);
   public static final Color MUTED = new Color(10259335);
   public static final Color BLOOD = new Color(10624792);
   public static final Color BLOOD_BRIGHT = new Color(14828858);
   public static final Color LIVE = new Color(14502708);
   public static final Color BLANK = new Color(9676724);
   public static final Color GOLD = new Color(13214247);
   public static final Color OK = new Color(5941368);
   private static final Map<Long, Font> FONTS = new HashMap<>();
   private static String family;

   private UiTheme() {
   }

   public static synchronized Font font(int var0, float var1) {
      long var2 = (long)var0 * 10000L + (long)Math.round(var1 * 10.0F);
      return (Font)FONTS.computeIfAbsent(var2, (var2x) -> (new Font(family(), var0, 1)).deriveFont(var1));
   }

   private static synchronized String family() {
      if (family != null) {
         return family;
      } else {
         List<String> var0 = Arrays.asList("Microsoft YaHei UI", "Microsoft YaHei", "微软雅黑", "PingFang SC", "Noto Sans CJK SC", "Source Han Sans SC", "SimHei", "黑体", "Dialog");

         try {
            List var1 = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());

            for(String var3 : var0) {
               if (var1.contains(var3)) {
                  family = var3;
                  return family;
               }
            }
         } catch (Throwable var4) {
         }

         family = "Dialog";
         return family;
      }
   }

   public static Font mono(float var0) {
      return (new Font("Consolas", 0, 1)).deriveFont(var0);
   }

   public static Color alpha(Color var0, int var1) {
      return new Color(var0.getRed(), var0.getGreen(), var0.getBlue(), var1);
   }

   public static Color mix(Color var0, Color var1, float var2) {
      float var3 = Math.max(0.0F, Math.min(1.0F, var2));
      return new Color(Math.round((float)var0.getRed() + (float)(var1.getRed() - var0.getRed()) * var3), Math.round((float)var0.getGreen() + (float)(var1.getGreen() - var0.getGreen()) * var3), Math.round((float)var0.getBlue() + (float)(var1.getBlue() - var0.getBlue()) * var3));
   }

   public static Graphics2D prepare(Graphics2D var0) {
      var0.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var0.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      var0.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      var0.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      return var0;
   }

   public static void fillRound(Graphics2D var0, Rectangle var1, int var2, Paint var3) {
      var0.setPaint(var3);
      var0.fillRoundRect(var1.x, var1.y, var1.width, var1.height, var2, var2);
   }

   public static void fillRound(Graphics2D var0, int var1, int var2, int var3, int var4, int var5, Color var6) {
      var0.setColor(var6);
      var0.fillRoundRect(var1, var2, var3, var4, var5, var5);
   }

   public static void strokeRound(Graphics2D var0, Rectangle var1, int var2, Color var3) {
      var0.setColor(var3);
      var0.drawRoundRect(var1.x, var1.y, var1.width, var1.height, var2, var2);
   }

   public static void card(Graphics2D var0, Rectangle var1, int var2, Color var3) {
      var0.setColor(new Color(0, 0, 0, 90));
      var0.fillRoundRect(var1.x + 2, var1.y + 4, var1.width, var1.height, var2, var2);
      fillRound(var0, var1, var2, var3);
      strokeRound(var0, var1, var2, LINE);
   }

   public static void glowText(Graphics2D var0, String var1, int var2, int var3, Font var4, Color var5, int var6) {
      var0.setFont(var4);
      if (var6 > 0) {
         var0.setColor(alpha(var5, 30));

         for(int var7 = 1; var7 <= var6; ++var7) {
            var0.drawString(var1, var2 - var7, var3);
            var0.drawString(var1, var2 + var7, var3);
            var0.drawString(var1, var2, var3 - var7);
            var0.drawString(var1, var2, var3 + var7);
         }
      }

      var0.setColor(var5);
      var0.drawString(var1, var2, var3);
   }

   public static String ellipsize(Graphics2D var0, String var1, int var2) {
      if (var1 == null) {
         return "";
      } else if (var0.getFontMetrics().stringWidth(var1) <= var2) {
         return var1;
      } else {
         String var3 = "…";
         int var4 = var0.getFontMetrics().stringWidth(var3);

         int var5;
         for(var5 = var1.length(); var5 > 0 && var0.getFontMetrics().stringWidth(var1.substring(0, var5)) + var4 > var2; --var5) {
         }

         String var10000 = var1.substring(0, var5);
         return var10000 + var3;
      }
   }

   public static void install() {
      UIManager.put("Panel.background", BG);
      UIManager.put("Label.foreground", TEXT);
      UIManager.put("ToolTip.background", new Color(2826017));
      UIManager.put("ToolTip.foreground", TEXT);
      UIManager.put("ToolTip.font", font(0, 12.5F));
      UIManager.put("ToolTip.border", new EmptyBorder(8, 10, 8, 10));
      UIManager.put("ScrollPane.background", BG);
      UIManager.put("Viewport.background", BG);
      UIManager.put("ScrollBar.thumb", CARD_HI);
      UIManager.put("ScrollBar.track", BG_SOFT);
      UIManager.put("ScrollBar.width", 10);
      UIManager.put("ScrollBar.background", BG_SOFT);
   }
}
