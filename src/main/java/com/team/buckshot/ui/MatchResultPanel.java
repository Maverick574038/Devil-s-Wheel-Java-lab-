package com.team.buckshot.ui;

import com.team.buckshot.api.ItemType;
import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/** 显示一场已经结算的比赛，以及截至该场的历史汇总。 */
public final class MatchResultPanel extends JPanel {
    private static final Color INK = new Color(0x2E2D23);
    private static final Color FADED_INK = new Color(0x5D5443);
    private static final Color RULE = new Color(0xA29578);
    private static final Color PAPER = new Color(0xE9DDBF);
    private static final Color LIGHT_INK = new Color(0xF5E7C7);
    private static final Color RED = new Color(0x923C30);
    private static final Color GREEN = new Color(0x365A42);
    private static final Font FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.of("Asia/Shanghai"));
    private final Background background;
    private final JPanel actions = clearPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final JLabel footer = text("", FADED_INK, 12, Font.PLAIN);
    private final JPanel metrics = clearPanel(new GridLayout(1, 3, 12, 0));

    public enum Background {
        ILLUSTRATION, JAVA_2D
    }

    /** 由对局核心提供的本场玩家统计，缺少统计时传入 Optional.empty()。 */
    public record Details(int liveShots, int blankShots, int damageToOpponent,
                          Map<ItemType, Integer> itemsUsed) {
        public Details {
            itemsUsed = Map.copyOf(itemsUsed);
        }
    }

    public MatchResultPanel(MatchRecord result, List<MatchRecord> history, Optional<Details> details,
                            Runnable onHistory, String exitText, Runnable onExit) {
        this(result, history, details, onHistory, exitText, onExit, Background.ILLUSTRATION);
    }

    public MatchResultPanel(MatchRecord result, List<MatchRecord> history, Optional<Details> details,
                            Runnable onHistory, String exitText, Runnable onExit, Background background) {
        super(new BorderLayout(0, 16));
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(details, "details");
        this.background = Objects.requireNonNull(background, "background");
        setPreferredSize(new Dimension(1160, 760));
        setMinimumSize(new Dimension(960, 710));
        setBorder(new EmptyBorder(100, 185, 20, 185) {
            @Override public Insets getBorderInsets(Component c, Insets insets) {
                int side = Math.max(22, (c.getWidth() - 800) / 2);
                int extra = Math.max(0, c.getHeight() - 800);
                insets.set(Math.max(30, Math.min(110, c.getHeight() - 645)) + extra / 2,
                        side, 16 + extra / 2, side);
                return insets;
            }
        });

        boolean won = result.getWinner() == PlayerId.HUMAN;
        long total = history.size();
        long wins = history.stream().filter(record -> record.getWinner() == PlayerId.HUMAN).count();
        if (history.stream().noneMatch(record -> record.getMatchId().equals(result.getMatchId()))) {
            total++;
            if (won) {
                wins++;
            }
        }

        JPanel paper = new PaperPanel();
        paper.setLayout(new BorderLayout(0, 14));
        paper.setBorder(new EmptyBorder(25, 32, 24, 32));
        paper.add(header(result, won), BorderLayout.NORTH);

        JPanel report = clearPanel(new BorderLayout(0, 13));
        report.add(score(result), BorderLayout.NORTH);

        metrics.add(metric("累计场次", Long.toString(total)));
        metrics.add(metric("玩家胜场", Long.toString(wins)));
        metrics.add(metric("玩家胜率", Math.round(100.0 * wins / total) + "%"));
        JPanel breakdown = clearPanel(new BorderLayout(0, 15));
        breakdown.add(section("历史汇总", metrics), BorderLayout.NORTH);
        breakdown.add(statistics(details), BorderLayout.CENTER);
        report.add(breakdown, BorderLayout.CENTER);
        paper.add(report, BorderLayout.CENTER);

        footer.setText(details.isPresent() ? "击发和道具明细仅统计本场玩家操作" : "本场未记录详细统计");
        footer.setBorder(new EmptyBorder(2, 0, 0, 0));
        paper.add(footer, BorderLayout.SOUTH);
        add(paper, BorderLayout.CENTER);

        actions.add(button("查看历史战绩", PAPER, INK, onHistory));
        actions.add(button(exitText, new Color(0x313B35), LIGHT_INK, onExit));
        add(actions, BorderLayout.SOUTH);
    }

    public void addReplay(Runnable replay) {
        actions.add(button("再来一场", RED, LIGHT_INK, replay), 1);
    }

    public void showStorageError(String message, Runnable retry) {
        metrics.removeAll();
        metrics.add(centered("历史汇总暂不可用", FADED_INK, 16, Font.BOLD));
        footer.setForeground(RED);
        footer.setText(message);
        actions.add(button("重试", RED, LIGHT_INK, retry), 0);
    }

    private static JPanel header(MatchRecord result, boolean won) {
        JPanel heading = clearPanel(new BorderLayout(12, 0));
        var title = text("终局战绩档案", INK, 34, Font.BOLD);
        String id = result.getMatchId();
        var metadata = text("编号  " + id.substring(0, Math.min(8, id.length())) + "   ·   " + TIME.format(result.getFinishedAt())
                + "（北京时间）", FADED_INK, 13, Font.PLAIN);
        metadata.setToolTipText(id);
        JPanel titles = clearPanel(new BorderLayout(0, 5));
        titles.add(title, BorderLayout.NORTH);
        titles.add(metadata, BorderLayout.SOUTH);
        heading.add(titles, BorderLayout.CENTER);
        heading.add(new ResultStamp(won), BorderLayout.EAST);
        return heading;
    }

    private static JPanel score(MatchRecord match) {
        JPanel box = new JPanel(new GridLayout(1, 3, 10, 0));
        box.setBackground(new Color(0x272D26));
        box.setBorder(new EmptyBorder(9, 14, 9, 14));
        box.add(centered("玩家", LIGHT_INK, 19, Font.BOLD));
        box.add(centered(match.getHumanWins() + " : " + match.getComputerWins(), LIGHT_INK, 44, Font.BOLD));
        box.add(centered("电脑", LIGHT_INK, 19, Font.BOLD));
        return box;
    }

    private static JPanel metric(String name, String value) {
        JPanel panel = clearPanel(new BorderLayout(0, 1));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RULE), new EmptyBorder(5, 12, 6, 12)));
        panel.add(centered(name, FADED_INK, 14, Font.PLAIN), BorderLayout.NORTH);
        panel.add(centered(value, INK, 28, Font.BOLD), BorderLayout.CENTER);
        return panel;
    }

    private static JPanel statistics(Optional<Details> details) {
        JPanel columns = clearPanel(new GridLayout(1, 2, 18, 0));
        JPanel shots = clearPanel(new GridLayout(0, 1, 0, 1));
        shots.add(detailRow("实弹击发", details.map(Details::liveShots)));
        shots.add(detailRow("空弹击发", details.map(Details::blankShots)));
        shots.add(detailRow("对电脑造成伤害", details.map(Details::damageToOpponent)));
        JPanel items = clearPanel(new GridLayout(0, 1, 0, 1));
        items.add(detailRow("放大镜", itemCount(details, ItemType.MAGNIFIER)));
        items.add(detailRow("恢复药", itemCount(details, ItemType.MEDICINE)));
        items.add(detailRow("退弹器", itemCount(details, ItemType.EJECTOR)));
        items.add(detailRow("伤害增强器", itemCount(details, ItemType.BOOSTER)));
        columns.add(section("击发统计", shots));
        columns.add(section("道具使用", items));
        return columns;
    }

    private static Optional<Integer> itemCount(Optional<Details> details, ItemType item) {
        return details.map(stats -> stats.itemsUsed().getOrDefault(item, 0));
    }

    private static JPanel detailRow(String title, Optional<Integer> count) {
        JPanel row = clearPanel(new BorderLayout());
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, RULE), new EmptyBorder(3, 3, 3, 4)));
        row.add(text(title, INK, 15, Font.PLAIN), BorderLayout.WEST);
        row.add(text(count.map(String::valueOf).orElse("—"), INK, 17, Font.BOLD), BorderLayout.EAST);
        return row;
    }

    private static JPanel section(String title, JPanel content) {
        JPanel section = clearPanel(new BorderLayout(0, 6));
        JLabel label = text(title, INK, 15, Font.BOLD);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, RULE), new EmptyBorder(0, 1, 4, 1)));
        section.add(label, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        return section;
    }

    private static JPanel clearPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel text(String value, Color color, int size, int style) {
        JLabel label = new JLabel(value);
        label.setFont(FONT.deriveFont(style, (float) size));
        label.setForeground(color);
        return label;
    }

    private static JLabel centered(String value, Color color, int size, int style) {
        JLabel label = text(value, color, size, style);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private static JButton button(String caption, Color background, Color foreground, Runnable action) {
        Objects.requireNonNull(action, "action");
        JButton button = new JButton(caption);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(FONT.deriveFont(Font.BOLD));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RULE), new EmptyBorder(8, 17, 8, 17)));
        button.addActionListener(event -> action.run());
        return button;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0) {
                return;
            }
            BufferedImage room = background == Background.ILLUSTRATION ? IllustratedRoom.IMAGE : null;
            if (room == null) {
                room = DrawnRoom.IMAGE;
            }
            paintRoom(g, width, height, room);
        } finally {
            g.dispose();
        }
    }

    private static BufferedImage loadRoomBackground() {
        try (var stream = MatchResultPanel.class.getResourceAsStream("/images/result-room.png")) {
            return stream == null ? null : ImageIO.read(stream);
        } catch (IOException exception) {
            return null;
        }
    }

    private static void paintRoom(Graphics2D g, int width, int height, BufferedImage room) {
        double scale = Math.max((double) width / room.getWidth(), (double) height / room.getHeight());
        int imageWidth = (int) Math.ceil(room.getWidth() * scale);
        int imageHeight = (int) Math.ceil(room.getHeight() * scale);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(room, (width - imageWidth) / 2, (height - imageHeight) / 2,
                imageWidth, imageHeight, null);
        g.setColor(new Color(0, 0, 0, 28));
        g.fillRect(0, 0, width, height);
    }

    private static final class IllustratedRoom {
        private static final BufferedImage IMAGE = loadRoomBackground();
    }

    private static final class DrawnRoom {
        private static final BufferedImage IMAGE = ResultRoomPainter.render();
    }

    private static final class PaperPanel extends JPanel {
        private PaperPanel() {
            super();
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                int width = getWidth();
                int height = getHeight();
                if (width <= 22 || height <= 22) {
                    return;
                }
                g.setColor(new Color(0, 0, 0, 65));
                g.fillRoundRect(9, 9, width - 9, height - 9, 10, 10);
                g.setPaint(new GradientPaint(0, 0, new Color(0xF2E8CB), width, height, new Color(0xD6C39C)));
                g.fillRoundRect(0, 0, width - 7, height - 7, 8, 8);
                Random grain = new Random(351);
                g.setColor(new Color(91, 60, 25, 21));
                for (int i = 0; i < 1800; i++) {
                    g.fillRect(5 + grain.nextInt(width - 17), 5 + grain.nextInt(height - 17), 1, 1);
                }
                g.setColor(RULE);
                g.drawRoundRect(8, 8, width - 24, height - 24, 4, 4);
                g.setColor(new Color(0x605E50));
                g.fillRoundRect(width / 2 - 66, 0, 132, 16, 10, 10);
                g.setColor(new Color(0xADA184));
                g.drawLine(width / 2 - 53, 3, width / 2 + 53, 3);
            } finally {
                g.dispose();
            }
        }
    }

    private static final class ResultStamp extends JLabel {
        private ResultStamp(boolean won) {
            super(won ? "玩家胜利" : "电脑胜利", SwingConstants.CENTER);
            setFont(FONT.deriveFont(Font.BOLD, 22f));
            setForeground(won ? GREEN : RED);
            setPreferredSize(new Dimension(144, 63));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.rotate(-0.10, getWidth() / 2.0, getHeight() / 2.0);
                g.setColor(getForeground());
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(6, 10, getWidth() - 12, getHeight() - 20, 5, 5);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(10, 14, getWidth() - 20, getHeight() - 28, 4, 4);
                super.paintComponent(g);
            } finally {
                g.dispose();
            }
        }
    }
}
