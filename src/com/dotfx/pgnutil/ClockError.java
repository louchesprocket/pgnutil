/*
 * Copyright (c) 2026 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

public class ClockError
{
    private final int ply;
    private final String annotatingPlayer;
    private final String missingClockOwner;

    public ClockError(int ply, String annotatingPlayer, String missingClockOwner)
    {
        this.ply = ply;
        this.annotatingPlayer = annotatingPlayer;
        this.missingClockOwner = missingClockOwner;
    }

    public int getPly() { return ply; }
    public String getAnnotatingPlayer() { return annotatingPlayer; }
    public String getMissingClockOwner() { return missingClockOwner; }
}
