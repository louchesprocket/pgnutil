/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

/**
 *
 * @author Mark Chen
 */
public class GameInfo implements Comparable<GameInfo>
{
    private final int gameNum;
    private final NormalizedRound round;
    private final TimeCtrl timeCtrl;

    public GameInfo(int gameNum, NormalizedRound round, TimeCtrl timeCtrl)
    {
        this.gameNum = gameNum;
        this.round = round;
        this.timeCtrl = timeCtrl;
    }

    public int getGameNum() { return gameNum; }
    public NormalizedRound getRound() { return round; }
    public TimeCtrl getTimeCtrl() { return timeCtrl; }

    @Override
    public boolean equals(Object other)
    {
        try
        {
            GameInfo that = (GameInfo)other;
            return getGameNum() == that.getGameNum();
        }

        catch (ClassCastException e) { return false; }
    }
    
    @Override
    public int hashCode()
    {
        return GameInfo.class.hashCode() ^ gameNum;
    }

    @Override
    public int compareTo(GameInfo that)
    {
        return getGameNum() - that.getGameNum();
    }
}
