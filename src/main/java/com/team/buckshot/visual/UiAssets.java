package com.team.buckshot.visual;

import com.team.buckshot.visual.UiModel.ItemType;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class UiAssets {
   private static final Map<String, BufferedImage> CACHE = new HashMap<>();

   private UiAssets() {
   }

   public static synchronized BufferedImage background(int var0, int var1) {
      String var2 = "bg:" + var0 + "x" + var1;
      BufferedImage var3 = (BufferedImage)CACHE.get(var2);
      if (var3 != null) {
         return var3;
      } else {
         BufferedImage var4 = new BufferedImage(var0, var1, 1);
         Graphics2D var5 = var4.createGraphics();
         UiTheme.prepare(var5);
         var5.setPaint(new GradientPaint(0.0F, 0.0F, new Color(1445905), 0.0F, (float)var1, new Color(460038)));
         var5.fillRect(0, 0, var0, var1);
         var5.setPaint(new RadialGradientPaint(new Point2D.Float((float)var0 * 0.5F, (float)(-var1) * 0.18F), (float)Math.max(var0, var1) * 0.75F, new float[]{0.0F, 1.0F}, new Color[]{UiTheme.alpha(new Color(9315356), 110), UiTheme.alpha(new Color(9315356), 0)}));
         var5.fillRect(0, 0, var0, var1);
         var5.setPaint(new RadialGradientPaint(new Point2D.Float((float)var0 * 0.5F, (float)var1 * 0.42F), (float)Math.max(var0, var1) * 0.78F, new float[]{0.0F, 0.55F, 1.0F}, new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 0), new Color(0, 0, 0, 205)}));
         var5.fillRect(0, 0, var0, var1);
         Random var6 = new Random(1592598564L);
         var5.setStroke(new BasicStroke(1.0F));

         for(int var7 = 0; var7 < 70; ++var7) {
            int var8 = var6.nextInt(var0);
            int var9 = var6.nextInt(var1);
            int var10 = 40 + var6.nextInt(240);
            double var11 = Math.toRadians((double)-24.0F + var6.nextDouble() * (double)12.0F);
            int var13 = var8 + (int)(Math.cos(var11) * (double)var10);
            int var14 = var9 + (int)(Math.sin(var11) * (double)var10);
            var5.setColor(new Color(255, 255, 255, 6 + var6.nextInt(8)));
            var5.drawLine(var8, var9, var13, var14);
         }

         for(int var15 = 0; var15 < 320; ++var15) {
            int var16 = var6.nextInt(var0);
            int var17 = var6.nextInt(var1);
            int var18 = 1 + var6.nextInt(2);
            var5.setColor(new Color(255, 240, 235, 8 + var6.nextInt(16)));
            var5.fillOval(var16, var17, var18, var18);
         }

         var5.setPaint(new GradientPaint(0.0F, (float)var1 * 0.72F, new Color(0, 0, 0, 0), 0.0F, (float)var1, new Color(0, 0, 0, 170)));
         var5.fillRect(0, 0, var0, var1);
         var5.dispose();
         CACHE.put(var2, var4);
         return var4;
      }
   }

   public static synchronized BufferedImage shell(boolean var0, int var1) {
      String var2 = "shell:" + var0 + ":" + var1;
      BufferedImage var3 = (BufferedImage)CACHE.get(var2);
      if (var3 != null) {
         return var3;
      } else {
         BufferedImage var4 = new BufferedImage(var1, var1, 2);
         Graphics2D var5 = var4.createGraphics();
         UiTheme.prepare(var5);
         var5.scale((double)var1 / (double)64.0F, (double)var1 / (double)64.0F);
         var5.setColor(new Color(0, 0, 0, 70));
         var5.fillOval(16, 52, 32, 10);
         var5.setPaint(new GradientPaint(18.0F, 40.0F, new Color(14725994), 18.0F, 60.0F, new Color(7622687)));
         var5.fillRoundRect(18, 40, 28, 18, 5, 5);
         var5.setColor(new Color(4863250));
         var5.drawLine(20, 49, 44, 49);
         Color var6 = var0 ? new Color(14833727) : new Color(9676724);
         Color var7 = var0 ? new Color(9181971) : new Color(4609119);
         var5.setPaint(new GradientPaint(18.0F, 8.0F, var6, 18.0F, 43.0F, var7));
         var5.fillRoundRect(18, 8, 28, 36, 7, 7);
         var5.setColor(var0 ? new Color(8002066) : new Color(3884880));
         var5.fillRoundRect(18, 8, 28, 9, 7, 7);
         var5.setColor(new Color(255, 255, 255, 62));
         var5.fillRoundRect(21, 13, 5, 26, 4, 4);
         var5.setColor(new Color(0, 0, 0, 40));

         for(int var8 = 0; var8 < 5; ++var8) {
            var5.drawLine(22 + var8 * 5, 9, 22 + var8 * 5, 15);
         }

         var5.dispose();
         CACHE.put(var2, var4);
         return var4;
      }
   }

   public static synchronized BufferedImage heart(boolean var0, int var1) {
      String var2 = "heart:" + var0 + ":" + var1;
      BufferedImage var3 = (BufferedImage)CACHE.get(var2);
      if (var3 != null) {
         return var3;
      } else {
         BufferedImage var4 = new BufferedImage(var1, var1, 2);
         Graphics2D var5 = var4.createGraphics();
         UiTheme.prepare(var5);
         var5.scale((double)var1 / (double)32.0F, (double)var1 / (double)32.0F);
         Path2D.Float var6 = new Path2D.Float();
         ((Path2D)var6).moveTo((double)16.0F, (double)28.0F);
         ((Path2D)var6).curveTo((double)2.0F, (double)18.0F, (double)3.0F, (double)6.0F, (double)10.0F, (double)4.0F);
         ((Path2D)var6).curveTo((double)13.0F, (double)3.0F, (double)16.0F, (double)6.0F, (double)16.0F, (double)10.0F);
         ((Path2D)var6).curveTo((double)16.0F, (double)6.0F, (double)19.0F, (double)3.0F, (double)22.0F, (double)4.0F);
         ((Path2D)var6).curveTo((double)29.0F, (double)6.0F, (double)30.0F, (double)18.0F, (double)16.0F, (double)28.0F);
         ((Path2D)var6).closePath();
         if (var0) {
            var5.setPaint(new LinearGradientPaint(new Point(8, 4), new Point(24, 28), new float[]{0.0F, 1.0F}, new Color[]{new Color(15884366), new Color(9181971)}));
            var5.fill(var6);
            var5.setColor(new Color(255, 220, 210, 90));
            var5.fillOval(8, 8, 5, 4);
         } else {
            var5.setColor(new Color(2760224));
            var5.fill(var6);
            var5.setColor(new Color(4863032));
            var5.setStroke(new BasicStroke(1.6F));
            var5.draw(var6);
         }

         var5.dispose();
         CACHE.put(var2, var4);
         return var4;
      }
   }

   public static synchronized BufferedImage item(ItemType var0, int var1) {
      String var10000 = String.valueOf(var0);
      String var2 = "item:" + var10000 + ":" + var1;
      BufferedImage var3 = (BufferedImage)CACHE.get(var2);
      if (var3 != null) {
         return var3;
      } else {
         BufferedImage var4 = new BufferedImage(var1, var1, 2);
         Graphics2D var5 = var4.createGraphics();
         UiTheme.prepare(var5);
         var5.scale((double)var1 / (double)64.0F, (double)var1 / (double)64.0F);
         switch (var0) {
            case MAGNIFIER -> drawMagnifier(var5);
            case PILL -> drawPill(var5);
            case EJECTOR -> drawEjector(var5);
            case ENHANCER -> drawEnhancer(var5);
         }

         var5.dispose();
         CACHE.put(var2, var4);
         return var4;
      }
   }

   private static void drawMagnifier(Graphics2D var0) {
      var0.setStroke(new BasicStroke(9.0F, 1, 1));
      var0.setColor(new Color(9071164));
      var0.draw(new Line2D.Float(43.0F, 43.0F, 56.0F, 56.0F));
      var0.setColor(new Color(12169122));
      var0.fill(new Ellipse2D.Float(8.0F, 8.0F, 38.0F, 38.0F));
      var0.setColor(new Color(2042675));
      var0.fill(new Ellipse2D.Float(13.0F, 13.0F, 28.0F, 28.0F));
      var0.setColor(new Color(111, 168, 192, 120));
      var0.fill(new Ellipse2D.Float(13.0F, 13.0F, 28.0F, 28.0F));
      var0.setColor(new Color(255, 255, 255, 110));
      var0.setStroke(new BasicStroke(3.0F, 1, 1));
      var0.draw(new Line2D.Float(19.0F, 18.0F, 24.0F, 14.0F));
   }

   private static void drawPill(Graphics2D var0) {
      Area var1 = new Area(new RoundRectangle2D.Float(9.0F, 23.0F, 46.0F, 20.0F, 20.0F, 20.0F));
      var0.setColor(new Color(15327960));
      var0.fill(var1);
      Area var2 = new Area(new Rectangle2D.Float(32.0F, 23.0F, 23.0F, 20.0F));
      var2.intersect(var1);
      var0.setPaint(new LinearGradientPaint(new Point(32, 24), new Point(52, 42), new float[]{0.0F, 1.0F}, new Color[]{new Color(14833727), new Color(9181971)}));
      var0.fill(var2);
      var0.setColor(new Color(5523007));
      var0.setStroke(new BasicStroke(2.0F));
      var0.draw(var1);
      var0.setColor(new Color(255, 255, 255, 90));
      var0.setStroke(new BasicStroke(2.5F, 1, 1));
      var0.draw(new Line2D.Float(15.0F, 29.0F, 25.0F, 29.0F));
   }

   private static void drawEjector(Graphics2D var0) {
      var0.setPaint(new GradientPaint(20.0F, 34.0F, new Color(14833727), 20.0F, 56.0F, new Color(9181971)));
      var0.fillRoundRect(20, 34, 24, 24, 6, 6);
      var0.setColor(new Color(14725994));
      var0.fillRoundRect(20, 52, 24, 8, 4, 4);
      var0.setColor(new Color(15327960));
      var0.setStroke(new BasicStroke(7.0F, 1, 1));
      var0.draw(new Line2D.Float(32.0F, 30.0F, 32.0F, 8.0F));
      Path2D.Float var1 = new Path2D.Float();
      ((Path2D)var1).moveTo((double)32.0F, (double)2.0F);
      ((Path2D)var1).lineTo((double)42.0F, (double)16.0F);
      ((Path2D)var1).lineTo((double)22.0F, (double)16.0F);
      ((Path2D)var1).closePath();
      var0.fill(var1);
   }

   private static void drawEnhancer(Graphics2D var0) {
      Path2D.Float var1 = new Path2D.Float();
      ((Path2D)var1).moveTo((double)32.0F, (double)4.0F);
      ((Path2D)var1).curveTo((double)45.0F, (double)20.0F, (double)53.0F, (double)27.0F, (double)48.0F, (double)41.0F);
      ((Path2D)var1).curveTo((double)43.0F, (double)55.0F, (double)20.0F, (double)57.0F, (double)15.0F, (double)42.0F);
      ((Path2D)var1).curveTo((double)11.0F, (double)30.0F, (double)23.0F, (double)25.0F, (double)26.0F, (double)13.0F);
      ((Path2D)var1).curveTo((double)29.0F, (double)24.0F, (double)32.0F, (double)27.0F, (double)32.0F, (double)4.0F);
      ((Path2D)var1).closePath();
      var0.setPaint(new LinearGradientPaint(new Point(32, 4), new Point(32, 56), new float[]{0.0F, 0.55F, 1.0F}, new Color[]{new Color(15904826), new Color(14833727), new Color(9181971)}));
      var0.fill(var1);
      Path2D.Float var2 = new Path2D.Float();
      ((Path2D)var2).moveTo((double)32.0F, (double)26.0F);
      ((Path2D)var2).curveTo((double)38.0F, (double)34.0F, (double)40.0F, (double)38.0F, (double)37.0F, (double)45.0F);
      ((Path2D)var2).curveTo((double)34.0F, (double)51.0F, (double)25.0F, (double)51.0F, (double)23.0F, (double)45.0F);
      ((Path2D)var2).curveTo((double)21.0F, (double)39.0F, (double)27.0F, (double)36.0F, (double)29.0F, (double)30.0F);
      ((Path2D)var2).curveTo((double)30.0F, (double)34.0F, (double)32.0F, (double)35.0F, (double)32.0F, (double)26.0F);
      ((Path2D)var2).closePath();
      var0.setColor(new Color(16770984));
      var0.fill(var2);
   }

   public static void withAlpha(Graphics2D var0, float var1, Runnable var2) {
      Composite var3 = var0.getComposite();
      var0.setComposite(AlphaComposite.getInstance(3, var1));
      var2.run();
      var0.setComposite(var3);
   }

   public static BufferedImage blank(int var0, int var1) {
      return new BufferedImage(Math.max(1, var0), Math.max(1, var1), 2);
   }
}
