package com.team.buckshot.persistence;

import com.team.buckshot.api.MatchRecord;
import com.team.buckshot.api.PlayerId;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** 在独立临时目录中验证战绩格式、去重和多个仓库实例的写入行为。 */
public class FileRecordRepositoryTest {
    private static final Instant FINISHED = Instant.parse("2026-12-09T12:00:00Z");

    @Rule
    public final TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void readsSavedTsvFromNewRepositoryAndIgnoresRepeatedId() throws IOException {
        var file = temporary.getRoot().toPath().resolve("data/matches.tsv");
        var writer = new FileRecordRepository(file);
        assertTrue(writer.load().isEmpty());
        writer.saveIfAbsent(record("one"));
        writer.saveIfAbsent(new MatchRecord("one", FINISHED, PlayerId.COMPUTER, 0, 2));

        assertEquals(List.of("matchId\tfinishedAt\twinner\thumanWins\tcomputerWins",
                "one\t2026-12-09T12:00:00Z\tHUMAN\t2\t1"), Files.readAllLines(file));

        var saved = new FileRecordRepository(file).load();
        assertEquals(1, saved.size());
        assertEquals("one", saved.get(0).getMatchId());
        assertEquals(FINISHED, saved.get(0).getFinishedAt());
        assertEquals(PlayerId.HUMAN, saved.get(0).getWinner());
        assertEquals(2, saved.get(0).getHumanWins());
        assertEquals(1, saved.get(0).getComputerWins());
    }

    @Test
    public void leavesMalformedFileIntactWhenReadOrWriteFails() throws IOException {
        var file = temporary.newFile("matches.tsv").toPath();
        var repository = new FileRecordRepository(file);
        var malformed = List.of("matchId\tfinishedAt\twinner\thumanWins\tcomputerWins",
                "broken\tinvalid-instant\tHUMAN\t2\t1");
        Files.write(file, malformed);

        assertThrows(IOException.class, repository::load);
        assertThrows(IOException.class, () -> repository.saveIfAbsent(record("one")));
        assertEquals(malformed, Files.readAllLines(file));
    }

    @Test
    public void parallelRepositoryInstancesRetainBothRecords() throws Exception {
        var file = temporary.getRoot().toPath().resolve("matches.tsv");
        var pool = Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(() -> {
                new FileRecordRepository(file).saveIfAbsent(record("one"));
                return null;
            });
            var second = pool.submit(() -> {
                new FileRecordRepository(file).saveIfAbsent(record("two"));
                return null;
            });
            first.get(5, TimeUnit.SECONDS);
            second.get(5, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        var ids = new FileRecordRepository(file).load().stream()
                .map(MatchRecord::getMatchId).collect(Collectors.toSet());
        assertEquals(Set.of("one", "two"), ids);
    }

    private static MatchRecord record(String id) {
        return new MatchRecord(id, FINISHED, PlayerId.HUMAN, 2, 1);
    }
}
