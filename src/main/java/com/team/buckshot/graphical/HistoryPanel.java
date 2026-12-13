package com.team.buckshot.graphical;

import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.RecordRepository;
import com.team.buckshot.visual.UiTheme;
import com.team.buckshot.visual.component.RoundButton;
import java.awt.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** 只读历史列表。汇总使用全部已保存的比赛，筛选只改变下方明细。 */
final class HistoryPanel extends JPanel {
    private static final DateTimeFormatter TIME = DateTimeFormatter
            .ofPattern("yyyy-MM-dd   HH:mm:ss").withZone(ZoneId.of("Asia/Shanghai"));
    private final RecordRepository records;
    private final JLabel summary = label("", UiTheme.GOLD, 16);
    private final JLabel status = label("", UiTheme.MUTED, 14);
    private final RoundButton refresh = new RoundButton("刷新", RoundButton.Variant.GHOST);
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"比赛时间（北京）", "比赛结果", "玩家  :  电脑", "档案编号"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private List<MatchRecord> all = List.of();
    private PlayerId filter;
    private boolean loaded;

    HistoryPanel(RecordRepository records, Runnable close) {
        super(new BorderLayout(0, 20));
        this.records = records;
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(30, 36, 26, 36));
        var heading = line();
        heading.add(label("历史战绩", UiTheme.TEXT, 29), BorderLayout.WEST);
        heading.add(summary, BorderLayout.EAST);
        var controls = line();
        var filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        var group = new ButtonGroup();
        addFilter(filters, group, "全部", null);
        addFilter(filters, group, "玩家胜利", PlayerId.HUMAN);
        addFilter(filters, group, "电脑胜利", PlayerId.COMPUTER);
        controls.add(filters, BorderLayout.WEST);
        refresh.setPreferredSize(new Dimension(106, 40));
        refresh.addActionListener(e -> load());
        controls.add(refresh, BorderLayout.EAST);
        var top = line();
        top.add(heading, BorderLayout.NORTH);
        top.add(controls, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(table(), BorderLayout.CENTER);
        var bottom = line();
        bottom.add(status, BorderLayout.WEST);
        var back = new RoundButton("返回", RoundButton.Variant.GOLD);
        back.setPreferredSize(new Dimension(130, 44));
        back.addActionListener(e -> close.run());
        bottom.add(back, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        load();
    }

    private void load() {
        loaded = false;
        refresh.setEnabled(false);
        rows.setRowCount(0);
        summary.setText("");
        status.setText("正在读取战绩…");
        new SwingWorker<List<MatchRecord>, Void>() {
            @Override protected List<MatchRecord> doInBackground() throws Exception {
                return records.load().stream()
                        .sorted(Comparator.comparing(MatchRecord::getFinishedAt).reversed()).toList();
            }
            @Override protected void done() {
                refresh.setEnabled(true);
                try {
                    all = get();
                    loaded = true;
                    long wins = all.stream().filter(m -> m.getWinner() == PlayerId.HUMAN).count();
                    String rate = all.isEmpty() ? "—" : Math.round(100.0 * wins / all.size()) + "%";
                    summary.setText("累计  " + all.size() + " 场      玩家获胜  " + wins + " 场      胜率  " + rate);
                    updateRows();
                } catch (ExecutionException ex) {
                    status.setText("读取失败，请检查 data/matches.tsv 后刷新。");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("读取中断，请刷新。");
                }
            }
        }.execute();
    }

    private void updateRows() {
        if (!loaded) return;
        rows.setRowCount(0);
        for (var match : all) {
            if (filter != null && filter != match.getWinner()) continue;
            String id = match.getMatchId();
            rows.addRow(new Object[]{TIME.format(match.getFinishedAt()),
                    match.getWinner() == PlayerId.HUMAN ? "玩家胜利" : "电脑胜利",
                    match.getHumanWins() + "  :  " + match.getComputerWins(),
                    id.substring(0, Math.min(8, id.length()))});
        }
        status.setText(all.isEmpty() ? "暂无战绩，完成整场比赛后会自动保存。"
                : "共 " + rows.getRowCount() + " 场    ·    按时间从新到旧排列");
    }

    private void addFilter(JPanel panel, ButtonGroup group, String title, PlayerId id) {
        var button = new JToggleButton(title);
        button.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI() {
            @Override protected void paintButtonPressed(Graphics g, AbstractButton b) {
                g.setColor(UiTheme.GOLD);
                g.fillRect(0, 0, b.getWidth(), b.getHeight());
            }
        });
        button.setFont(UiTheme.font(Font.BOLD, 15));
        button.setPreferredSize(new Dimension(102, 40));
        button.setBackground(UiTheme.CARD);
        button.setForeground(UiTheme.TEXT);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addItemListener(e -> button.setForeground(button.isSelected() ? UiTheme.BG : UiTheme.TEXT));
        button.addActionListener(e -> { filter = id; updateRows(); });
        group.add(button);
        button.setSelected(id == null);
        panel.add(button);
    }

    private JScrollPane table() {
        var table = new JTable(rows);
        table.setBackground(UiTheme.BG);
        table.setFont(UiTheme.font(Font.PLAIN, 15));
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getColumnModel().getColumn(0).setPreferredWidth(165);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        var header = new DefaultTableCellRenderer();
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setBackground(UiTheme.CARD_HI);
        header.setForeground(UiTheme.GOLD);
        table.getTableHeader().setFont(UiTheme.font(Font.BOLD, 15));
        table.getTableHeader().setDefaultRenderer(header);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                      boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setHorizontalAlignment(CENTER);
                setBackground(row % 2 == 0 ? UiTheme.CARD : UiTheme.BG_SOFT);
                setForeground(col != 1 ? UiTheme.TEXT :
                        "玩家胜利".equals(value) ? UiTheme.OK : UiTheme.BLOOD_BRIGHT);
                return this;
            }
        });
        var scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UiTheme.BG_SOFT);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        return scroll;
    }

    private static JPanel line() {
        var panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel label(String value, Color color, float size) {
        var label = new JLabel(value);
        label.setFont(UiTheme.font(Font.BOLD, size));
        label.setForeground(color);
        return label;
    }
}
