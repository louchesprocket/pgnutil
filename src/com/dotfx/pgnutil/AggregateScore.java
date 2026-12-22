/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

/**
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public class AggregateScore
{
    private int whiteWins;
    private int blackWins;
    private int draws;
    private int noResult;
    private long totalOobPlies;
    private long totalDisagree;

    AggregateScore() {}

    public void incWhiteWin() { whiteWins++; }
    public void incBlackWin() { blackWins++; }
    public void incDraw() { draws++; }
    public void incNoResult() { noResult++; }
    public void addOobPlies(int plies) { totalOobPlies += plies; }
    public void addDisagree(int plies) { totalDisagree += plies; }
    public int getWhiteWins() { return whiteWins; }
    public int getBlackWins() { return blackWins; }
    public int getDraws() { return draws; }
    public int getNoResults() { return noResult; }
    public long getTotalOobPlies() { return totalOobPlies; }
    public long getTotalDisagree() { return totalDisagree; }
    public int getGameCount() { return whiteWins + blackWins + draws; }
    public double getWhiteWinPct()
    {
        return (double)whiteWins / (whiteWins + blackWins + draws);
    }
    public double getBlackWinPct() { return (double)blackWins / (whiteWins + blackWins + draws); }
    public double getDrawPct()
    {
        return (double)draws / (whiteWins + blackWins + draws);
    }

    public double getDisagreePct()
    {
        // subtract the last move of every game from the denominator, since we don't know if it was disagreed
        long denominator = totalOobPlies - (whiteWins + blackWins + draws + noResult);
        return denominator < 1 ? 0 : (double)totalDisagree / denominator;
    }

    public double getAvgOobPlies()
    {
        long denominator = whiteWins + blackWins + draws + noResult;
        return denominator < 1 ? 0 : (double)totalOobPlies / denominator;
    }

    @Override
    public String toString()
    {
        double whiteWinPct = getWhiteWinPct();
        double blackWinPct = getBlackWinPct();

        return "games: " + getGameCount() + CLOptions.outputDelim +
            "white: " + Formats.PERCENT.format(whiteWinPct) + CLOptions.outputDelim +
            "black: " + Formats.PERCENT.format(blackWinPct) + CLOptions.outputDelim +
            "diff: " + Formats.PERCENT.format(whiteWinPct - blackWinPct) + CLOptions.outputDelim +
            "draw: " + Formats.PERCENT.format(getDrawPct());
    }
}
