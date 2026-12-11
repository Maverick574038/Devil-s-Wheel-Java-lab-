package com.team.buckshot.core;

import com.team.buckshot.api.BulletType;

/** 支持放大镜的弹仓接口，可在保留原弹序的情况下查看队首。 */
public interface PeekableMagazine extends Magazine {
    /** 查看队首弹药，数量和顺序保持原样。 */
    BulletType peekNext();
}
