package com.team.buckshot.core;

import com.team.buckshot.api.BulletType;

/** Magazine contract required for a match with the magnifier enabled. */
public interface PeekableMagazine extends Magazine {
    BulletType peekNext();
}
