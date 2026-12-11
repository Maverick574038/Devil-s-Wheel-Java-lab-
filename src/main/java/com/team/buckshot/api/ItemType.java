package com.team.buckshot.api;

/** 对局中由玩家消耗的四类道具。 */
public enum ItemType {
    /** 放大镜，私下查看队首弹药。 */
    MAGNIFIER,
    /** 药品，恢复一点生命。 */
    MEDICINE,
    /** 退弹器，公开移除队首弹药并保留行动权。 */
    EJECTOR,
    /** 增伤，下一发为实弹时增加伤害，为空弹时也消耗该效果。 */
    BOOSTER
}
