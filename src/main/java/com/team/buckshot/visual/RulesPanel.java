package com.team.buckshot.visual;

import com.team.buckshot.visual.component.RoundButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.ImageObserver;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

public final class RulesPanel extends JPanel {
   private final RoundButton backButton;

   public RulesPanel(Runnable var1) {
      this.backButton = new RoundButton("返回主菜单", RoundButton.Variant.GHOST);
      this.setOpaque(false);
      this.setLayout(new BorderLayout(0, 16));
      this.setBorder(new EmptyBorder(24, 44, 26, 44));
      this.backButton.setPreferredSize(new Dimension(150, 44));
      this.backButton.addActionListener((var1x) -> var1.run());
      JPanel var2 = new JPanel(new BorderLayout());
      var2.setOpaque(false);
      JLabel var3 = new JLabel("规则说明");
      var3.setFont(UiTheme.font(1, 30.0F));
      var3.setForeground(UiTheme.TEXT);
      JLabel var4 = new JLabel("读懂这四条，就能直接开局");
      var4.setFont(UiTheme.font(0, 13.0F));
      var4.setForeground(UiTheme.MUTED);
      JPanel var5 = new JPanel();
      var5.setOpaque(false);
      var5.setLayout(new BoxLayout(var5, 1));
      var5.add(var3);
      var5.add(Box.createVerticalStrut(4));
      var5.add(var4);
      var2.add(var5, "West");
      var2.add(this.backButton, "East");
      this.add(var2, "North");
      JPanel var6 = new JPanel();
      var6.setOpaque(false);
      var6.setLayout(new BoxLayout(var6, 1));
      var6.setBorder(new EmptyBorder(6, 4, 24, 18));
      var6.add(this.section("一、对局目标", "双方各有 <b>3</b> 点生命值。实弹命中扣 1 点，生命值归零者输掉当前小局；整场采用 <b>三局两胜</b>，每小局结束后双方生命值、道具与已知信息全部重置。"));
      var6.add(this.section("二、弹药与装填", "每次装填会生成一个包含实弹与空弹的序列并<b>打乱顺序</b>，同时公开两类弹药的数量。每次开枪消耗序列最前面的一发，剩余数量实时更新。弹药耗尽而小局尚未结束时自动重新装填，<b>行动方不因装填而改变</b>。"));
      var6.add(this.section("三、开枪与回合", "轮到你时可以对自己或对手开枪。<b>实弹</b>造成 1 点伤害，<b>空弹</b>不造成伤害。关键规则：<b>用空弹打自己时保留行动权</b>，可以继续行动；其余射击结束后切换行动方。因此空弹打自己既安全又可能连动，是核心策略。"));
      var6.add(this.section("四、道具", "每小局开局发放四种道具各一件，每件使用一次：<br>· <b>放大镜</b>：查看当前这发弹药的类型；<br>· <b>回复药</b>：恢复 1 点生命值，不超过上限；<br>· <b>退弹器</b>：弹出当前这发弹药，不造成伤害，也不结束回合；<br>· <b>伤害增强器</b>：下一次射击的实弹伤害 +1，遇到空弹也消耗效果。<br>放大镜得到的信息，在这发弹药被射出或弹出后立即失效。"));
      var6.add(this.section("五、胜负与比分", "生命值归零即输掉本小局，对方得 1 分；先拿到 <b>2</b> 分的一方赢下整场。最多进行 3 小局，比分会在看板与结算页同时显示。"));
      var6.add(this.section("六、操作与快捷键", "鼠标：点击“对自己开枪 / 对对手开枪”，或点击下方道具按钮。<br>键盘：<b>A</b> 对自己开枪，<b>D</b> 对对手开枪，<b>1-4</b> 使用对应道具，<b>Esc</b> 返回主菜单。<br>不满足条件的按钮会自动置灰，鼠标悬停可看到道具说明。"));
      JScrollPane var7 = new JScrollPane(var6);
      var7.setOpaque(false);
      var7.getViewport().setOpaque(false);
      var7.setBorder(BorderFactory.createEmptyBorder());
      var7.setHorizontalScrollBarPolicy(31);
      var7.getVerticalScrollBar().setUnitIncrement(20);
      var7.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
      this.add(var7, "Center");
   }

   private JPanel section(String var1, String var2) {
      JPanel var3 = new JPanel();
      var3.setOpaque(false);
      var3.setLayout(new BoxLayout(var3, 1));
      var3.setBorder(new EmptyBorder(0, 0, 18, 0));
      JLabel var4 = new JLabel(var1);
      var4.setFont(UiTheme.font(1, 16.5F));
      var4.setForeground(new Color(15911294));
      var4.setAlignmentX(0.0F);
      var3.add(var4);
      var3.add(Box.createVerticalStrut(6));
      JLabel var5 = new JLabel("<html><div style='width: 900px'>" + var2 + "</div></html>");
      var5.setFont(UiTheme.font(0, 13.5F));
      var5.setForeground(new Color(13155254));
      var5.setAlignmentX(0.0F);
      var3.add(var5);
      return var3;
   }

   protected void paintComponent(Graphics var1) {
      Graphics2D var2 = UiTheme.prepare((Graphics2D)var1.create());
      var2.drawImage(UiAssets.background(this.getWidth(), this.getHeight()), 0, 0, (ImageObserver)null);
      var2.setColor(new Color(0, 0, 0, 60));
      var2.fillRect(0, 0, this.getWidth(), this.getHeight());
      var2.dispose();
   }
}
