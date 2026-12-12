package com.team.buckshot.persistence;

import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.RecordRepository;
import com.team.buckshot.core.GameConfig;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** 将战绩保存为 UTF-8 的制表符分隔文件，支持重复调用和并发写入。 */
public final class FileRecordRepository implements RecordRepository {
    private static final String HEADER = "matchId\tfinishedAt\twinner\thumanWins\tcomputerWins";
    // JVM 内的仓库实例先按顺序进入写入区，避免重叠获取文件锁。
    private static final Object WRITE_LOCK = new Object();

    private final Path file;
    private final Path lockFile;

    public FileRecordRepository(Path file) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        this.lockFile = this.file.resolveSibling(this.file.getFileName() + ".lock");
    }

    @Override
    public List<MatchRecord> load() throws IOException {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (NoSuchFileException missingFile) {
            return List.of();
        }
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("战绩文件表头错误。");
        }

        var records = new ArrayList<MatchRecord>();
        for (int index = 1; index < lines.size(); index++) {
            records.add(parseRecord(lines.get(index), index + 1));
        }
        return List.copyOf(records);
    }

    @Override
    public void saveIfAbsent(MatchRecord record) throws IOException {
        if (!hasFinalScore(record)) {
            throw new IOException("战绩中的比分与胜者不符。");
        }
        String newRow = formatRecord(record);
        synchronized (WRITE_LOCK) {
            Files.createDirectories(file.getParent());
            // 文件锁落在独立文件上，替换正式数据文件时仍能保护读取、去重和写入。
            try (var channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var lock = channel.lock()) {
                List<MatchRecord> records = load();
                if (records.stream().anyMatch(saved -> saved.getMatchId().equals(record.getMatchId()))) {
                    return;
                }
                var lines = new ArrayList<String>();
                lines.add(HEADER);
                for (MatchRecord saved : records) {
                    lines.add(formatRecord(saved));
                }
                lines.add(newRow);
                replaceFile(lines);
            }
        }
    }

    private void replaceFile(List<String> lines) throws IOException {
        // 在同一目录写完临时文件，再原子替换。读取者只能看到完整的新旧版本。
        Path temporary = Files.createTempFile(file.getParent(), ".matches-", ".tmp");
        try {
            Files.write(temporary, lines);
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static MatchRecord parseRecord(String line, int lineNumber) throws IOException {
        String[] fields = line.split("\t", -1);
        if (fields.length != 5 || fields[0].isBlank()) {
            throw new IOException("战绩文件第 " + lineNumber + " 行格式错误。");
        }
        try {
            var record = new MatchRecord(fields[0], Instant.parse(fields[1]), PlayerId.valueOf(fields[2]),
                    Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
            if (!hasFinalScore(record)) {
                throw new IOException("战绩文件第 " + lineNumber + " 行的比分与胜者不符。");
            }
            return record;
        } catch (DateTimeParseException | IllegalArgumentException invalidField) {
            throw new IOException("战绩文件第 " + lineNumber + " 行字段无效。", invalidField);
        }
    }

    // 只接受已结束的比赛，胜方必须刚好达到获胜局数，负方不得为负数或平分。
    private static boolean hasFinalScore(MatchRecord record) {
        boolean humanWon = record.getWinner() == PlayerId.HUMAN;
        int winner = humanWon ? record.getHumanWins() : record.getComputerWins();
        int loser = humanWon ? record.getComputerWins() : record.getHumanWins();
        return winner == GameConfig.WINS_TO_MATCH && loser >= 0 && loser < winner;
    }

    private static String formatRecord(MatchRecord record) throws IOException {
        String id = record.getMatchId();
        // 比赛编号属于单个 TSV 字段，应排除会打断列或行的控制字符。
        if (id.isBlank() || id.indexOf('\t') >= 0 || id.indexOf('\r') >= 0 || id.indexOf('\n') >= 0) {
            throw new IOException("比赛编号无效。");
        }
        return String.join("\t", id, record.getFinishedAt().toString(), record.getWinner().name(),
                Integer.toString(record.getHumanWins()), Integer.toString(record.getComputerWins()));
    }
}
