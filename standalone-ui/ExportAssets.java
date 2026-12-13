import demonroulette.ui.UiAssets;
import demonroulette.engine.ItemType;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.Locale;

// 导出预览用的 PNG。界面运行时直接使用 UiAssets 绘制。
public class ExportAssets {
    static void save(String name, BufferedImage image) throws Exception {
        ImageIO.write(image, "png", new File("images", name + ".png"));
    }
    public static void main(String[] args) throws Exception {
        new File("images").mkdirs();
        save("background", UiAssets.background(960, 600));
        for (boolean active : new boolean[]{true, false}) {
            save(active ? "heart-full" : "heart-empty", UiAssets.heart(active, 96));
            save(active ? "shell-live" : "shell-blank", UiAssets.shell(active, 96));
        }
        for (ItemType item : ItemType.values()) {
            save(item.name().toLowerCase(Locale.ROOT), UiAssets.item(item, 96));
        }
    }
}
