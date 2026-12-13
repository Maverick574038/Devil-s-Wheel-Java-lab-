package com.team.buckshot.visual.component;

import com.team.buckshot.visual.UiModel.LogKind;
import com.team.buckshot.visual.UiModel.LogLine;
import com.team.buckshot.visual.UiTheme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import javax.swing.JPanel;

public final class LogView extends JPanel {
   private static final int LINE_HEIGHT = 20;
   private static final int HEADER_BOTTOM = 36;
   private static final int MAX_LINES = 60;
   private final Deque<LogLine> lines = new ArrayDeque<>();

   public LogView() {
      this.setOpaque(false);
      this.setPreferredSize(new Dimension(10, 156));
      this.setMinimumSize(new Dimension(10, 96));
   }

   public void append(LogLine var1) {
      if (var1 != null && var1.text() != null && !var1.text().isBlank()) {
         this.lines.addLast(var1);

         while(this.lines.size() > 60) {
            this.lines.removeFirst();
         }

         this.repaint();
      }
   }

   public void appendAll(List<LogLine> var1) {
      if (var1 != null) {
         for(LogLine var3 : var1) {
            this.append(var3);
         }

      }
   }

   public void clear() {
      this.lines.clear();
      this.repaint();
   }

   public List<LogLine> snapshot() {
      return new ArrayList<>(this.lines);
   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      int var3 = this.getWidth();
      int var4 = this.getHeight();
      UiTheme.card(var2, new Rectangle(0, 0, var3 - 1, var4 - 1), 16, new Color(1117197));
      var2.setFont(UiTheme.font(1, 12.5F));
      var2.setColor(UiTheme.MUTED);
      var2.drawString("对局记录", 22, 26);
      var2.setColor(UiTheme.alpha(UiTheme.LINE, 200));
      var2.drawLine(22, 34, var3 - 22, 34);
      byte var5 = 40;
      int var6 = var4 - 8;
      int var7 = Math.max(1, (var6 - var5) / 20);
      ArrayList<LogLine> var8 = new ArrayList<>(this.lines);
      int var9 = Math.max(0, var8.size() - var7);
      Shape var10 = var2.getClip();
      var2.setClip(16, var5 - 6, var3 - 32, Math.max(1, var6 - var5 + 6));
      int var11 = var6 - 4;

      for(int var12 = var8.size() - 1; var12 >= var9; --var12) {
         LogLine var13 = (LogLine)var8.get(var12);
         int var14 = var8.size() - 1 - var12;
         int var15 = Math.max(110, 255 - var14 * 26);
         this.drawLine(var2, var13, 22, var11, var3 - 44, var15);
         var11 -= 20;
      }

      var2.setClip(var10);
      if (var8.isEmpty()) {
         var2.setFont(UiTheme.font(0, 12.5F));
         var2.setColor(UiTheme.alpha(UiTheme.MUTED, 150));
         var2.drawString("等待第一步操作…", 22, var6 - 4);
      }

      var2.dispose();
   }

   private void drawLine(Graphics2D var1, LogLine var2, int var3, int var4, int var5, int var6) {
      Color var10000;
      switch (var2.kind()) {
         case DAMAGE -> var10000 = new Color(15884366);
         case HEAL -> var10000 = new Color(8114582);
         case ITEM -> var10000 = new Color(14202458);
         case RESULT -> var10000 = new Color(15909198);
         case SYSTEM -> var10000 = new Color(10983314);
         default -> var10000 = new Color(14142662);
      }

      Color var7 = var10000;
      this.drawMarker(var1, var2.kind(), var3, var4, var7, var6);
      var1.setFont(UiTheme.font(var2.kind() == LogKind.RESULT ? 1 : 0, 12.5F));
      var1.setColor(UiTheme.alpha(var7, var6));
      String var8 = UiTheme.ellipsize(var1, var2.text(), var5 - 18);
      var1.drawString(var8, var3 + 18, var4);
   }

   private void drawMarker(Graphics2D var1, LogKind var2, int var3, int var4, Color var5, int var6) {
      var1.setColor(UiTheme.alpha(var5, Math.min(255, var6 + 20)));
      int var7 = var4 - 4;
      switch (var2) {
         case ITEM:
            Path2D.Float var8 = new Path2D.Float();
            ((Path2D)var8).moveTo((double)(var3 + 7), (double)var7 - (double)4.5F);
            ((Path2D)var8).lineTo((double)(var3 + 11), (double)var7);
            ((Path2D)var8).lineTo((double)(var3 + 7), (double)var7 + (double)4.5F);
            ((Path2D)var8).lineTo((double)(var3 + 3), (double)var7);
            ((Path2D)var8).closePath();
            var1.fill(var8);
            break;
         case RESULT:
            var1.fillRoundRect(var3 + 3, var7 - 1, 10, 3, 3, 3);
            break;
         case SYSTEM:
            var1.setStroke(new BasicStroke(1.3F));
            var1.drawOval(var3 + 4, var7 - 3, 6, 6);
            break;
         default:
            var1.fillOval(var3 + 4, var7 - 3, 6, 6);
      }

   }
}
