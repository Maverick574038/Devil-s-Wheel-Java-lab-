package com.team.buckshot.persistence;

import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import com.team.buckshot.api.RecordRepository;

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

public final class FileRecordRepository implements RecordRepository {
    private static final String HEADER = "matchId\tfinishedAt\twinner\thumanWins\tcomputerWins";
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
        String newRow = formatRecord(record);
        synchronized (WRITE_LOCK) {
            Files.createDirectories(file.getParent());
            // Lock a separate file so the lock remains valid when the data file is replaced.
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
            return new MatchRecord(fields[0], Instant.parse(fields[1]), PlayerId.valueOf(fields[2]),
                    Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
        } catch (DateTimeParseException | IllegalArgumentException invalidField) {
            throw new IOException("战绩文件第 " + lineNumber + " 行字段无效。", invalidField);
        }
    }

    private static String formatRecord(MatchRecord record) throws IOException {
        String id = record.getMatchId();
        if (id.isBlank() || id.indexOf('\t') >= 0 || id.indexOf('\r') >= 0 || id.indexOf('\n') >= 0) {
            throw new IOException("比赛编号无效。");
        }
        return String.join("\t", id, record.getFinishedAt().toString(), record.getWinner().name(),
                Integer.toString(record.getHumanWins()), Integer.toString(record.getComputerWins()));
    }
}
