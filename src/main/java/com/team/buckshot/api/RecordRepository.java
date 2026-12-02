package com.team.buckshot.api;

import java.io.IOException;
import java.util.List;

public interface RecordRepository {
    List<MatchRecord> load() throws IOException;

    /** Saves a completed match once per match ID. */
    void saveIfAbsent(MatchRecord record) throws IOException;
}
