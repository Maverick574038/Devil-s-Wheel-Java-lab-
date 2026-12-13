package demonroulette;

import demonroulette.ui.MainFrame;
import demonroulette.ui.UiTheme;
import javax.swing.SwingUtilities;

public final class Main {
   private Main() {
   }

   public static void main(String[] var0) {
      System.setProperty("awt.useSystemAAFontSettings", "on");
      System.setProperty("swing.aatext", "true");
      SwingUtilities.invokeLater(() -> {
         UiTheme.install();
         (new MainFrame()).setVisible(true);
      });
   }
}
