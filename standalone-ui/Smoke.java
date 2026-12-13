import demonroulette.ui.*;
import demonroulette.engine.ReferenceGameController;
import javax.swing.*;
import java.awt.image.BufferedImage;

// 在 Swing 事件线程上验证四个界面可以创建并绘制。
public class Smoke {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            UiTheme.install();
            Runnable noop = () -> {};
            BattlePanel battle = new BattlePanel(new ReferenceGameController());
            battle.startMatch();
            for (JPanel panel : new JPanel[]{new MainMenuPanel(noop, noop, noop),
                    new RulesPanel(noop), battle, new ResultPanel(new BattleStats(), noop, noop)}) {
                panel.setSize(1100, 720);
                panel.doLayout();
                var g = new BufferedImage(1100, 720, BufferedImage.TYPE_INT_RGB).createGraphics();
                try { panel.printAll(g); } finally { g.dispose(); }
                System.out.println(panel.getClass().getSimpleName());
            }
        });
        System.exit(0);
    }
}
