package com.team.buckshot.ui;

import com.team.buckshot.api.GameApi;

import javax.swing.JFrame;
import java.awt.Dimension;

/** 顶层窗口，负责窗口大小和关闭行为，画面切换交给 GamePanel。 */
public final class GameFrame extends JFrame {
    public GameFrame(GameApi game) {
        super("恶魔轮盘");
        setContentPane(new GamePanel(game));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(new Dimension(600, 460));
        setLocationRelativeTo(null);
    }
}
