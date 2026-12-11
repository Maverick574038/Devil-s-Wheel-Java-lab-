package com.team.buckshot.core;

import com.team.buckshot.api.BulletType;

/** 控制器使用的基础弹仓接口。新弹仓从空状态开始，由控制器在开局时装填。 */
public interface Magazine {
    /** 生成并装入一批新的弹药。 */
    void loadRandom();

    /** 移除队首弹药并返回其类型。调用前须确认弹仓有弹药。 */
    BulletType removeNext();

    int getLiveCount();

    int getBlankCount();

    boolean isEmpty();
}
