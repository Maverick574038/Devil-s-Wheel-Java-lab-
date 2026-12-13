package com.team.buckshot.visual;

import com.team.buckshot.api.Target;
import java.util.List;
import java.util.Map;

/** 美化面板需要的只读数据。界面不直接访问弹仓或电脑的私有信息。 */
public final class UiModel {
    private UiModel() {}
    public enum ItemType {
        MAGNIFIER("放大镜", "查看当前一发，结果显示在个人状态栏。"),
        PILL("回复药", "恢复一点生命，满血时不可用。"),
        EJECTOR("退弹器", "移除当前一发，保留行动权。"),
        ENHANCER("伤害增强器", "下一次射击伤害增加一点，空弹也消耗效果。");
        private final String label, description;
        ItemType(String label, String description) {
            this.label = label;
            this.description = description;
        }
        public String label() { return label; }
        public String description() { return description; }
    }
    public enum Shell {
        LIVE, BLANK;
        public String label() { return this == LIVE ? "实弹" : "空弹"; }
    }
    public enum LogKind { INFO, SYSTEM, DAMAGE, HEAL, ITEM, RESULT }
    public record LogLine(LogKind kind, String text) {
        public static LogLine system(String text) { return new LogLine(LogKind.SYSTEM, text); }
        public static LogLine info(String text) { return new LogLine(LogKind.INFO, text); }
    }
    public record PlayerView(String name, boolean human, int hp, int maxHp,
                             Map<ItemType,Integer> items, Shell knownShell, int shotBonus) {}
    public record ViewState(PlayerView human, PlayerView ai, int liveLeft, int blankLeft,
                            boolean humanTurn, int roundNo, int humanScore, int aiScore,
                            boolean roundOver, boolean matchOver, boolean matchWinnerHuman) {
        public int remaining() { return liveLeft + blankLeft; }
    }
    public record ActionResult(List<LogLine> lines, boolean taken, boolean roundEnded,
            boolean matchEnded, boolean humanWonRound, boolean actorHuman,
            Shell fired, Target target, int damage) {}
    public interface GameApi {
        void startMatch();
        ViewState view();
        ActionResult nextRound();
        ActionResult aiStep();
        ActionResult fire(Target target);
        ActionResult useItem(ItemType item);
        boolean isItemUsable(ItemType item);
    }
}
