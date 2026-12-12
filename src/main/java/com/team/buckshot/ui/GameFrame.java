package com.team.buckshot.ui;

import com.team.buckshot.api.GameApi;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** 顶层窗口，负责窗口大小和关闭行为，画面切换交给 GamePanel。 */
public final class GameFrame extends JFrame {
    public GameFrame(GameApi game) {
        super("恶魔轮盘");
        setContentPane(new GamePanel(game));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        // 菜单退出和窗口关闭走同一路径，防止误丢尚未写入的战绩。
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (game.hasPendingSave() && JOptionPane.showConfirmDialog(GameFrame.this,
                        "还有未保存的战绩，退出后将丢失。确定退出吗？", "退出游戏",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                dispose();
            }
        });
        pack();
        setMinimumSize(new Dimension(600, 460));
        setLocationRelativeTo(null);
    }
}
