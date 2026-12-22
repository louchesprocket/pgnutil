/*
 * Copyright (c) 2024 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.util.Arrays;
import java.util.List;

/**
 * This class is for loose sorting and comparison of positions (piece positions and side-to-move only).
 */
public class LooseBoard extends Board<LooseBoard>
{
    public LooseBoard(boolean initialPosition) { super(initialPosition); }
    public LooseBoard(Board<?> board) { super(board); }

    public final LooseBoard looseGoTo(List<String> moveList) throws IllegalMoveException
    {
        for (String moveSt : moveList) move(moveSt);
        return this;
    }

    @Override
    public int compareTo(LooseBoard that)
    {
        int plyDiff = (getPly() & 1) - (that.getPly() & 1);
        if (plyDiff != 0) return plyDiff;

        return Arrays.compare(position, that.position);
    }

    @Override
    public final boolean equals(Object other) { return positionEquals((LooseBoard)other); }

    @Override
    public final int hashCode()
    {
        return LooseBoard.class.hashCode() ^ Arrays.hashCode(getPosition()) ^ Integer.hashCode(getPly() & 1);
    }
}
