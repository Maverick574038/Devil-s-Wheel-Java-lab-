package com.team.buckshot.core;

import com.team.buckshot.api.BulletType;

/** The operations the controller needs from an initially empty ammunition magazine. */
public interface Magazine {
    void loadRandom();

    BulletType removeNext();

    int getLiveCount();

    int getBlankCount();

    boolean isEmpty();
}
