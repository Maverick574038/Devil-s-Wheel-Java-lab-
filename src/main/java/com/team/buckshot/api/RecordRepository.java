package com.team.buckshot.api;

import java.io.IOException;
import java.util.List;

/** 战绩读写的接口。对局核心通过它保存结算结果。 */
public interface RecordRepository {
    /** 按保存顺序读取已有战绩。没有战绩时返回空列表。 */
    List<MatchRecord> load() throws IOException;

    /** 按比赛编号保存一次。相同编号可安全重试。 */
    void saveIfAbsent(MatchRecord record) throws IOException;
}
