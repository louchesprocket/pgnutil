/*
 * Copyright (c) 2023 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import com.dotfx.pgnutil.eco.TreeNodeSet;

import java.util.*;

public class EcoStatsOutputSelector
{
    public interface OutputHandler
    {
        default void configTallier(EcoStatsTallier os) {}
        void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb);
    }

    private static final class BlackWinPctOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(Formats.PERCENT.format(os.getBlackWinPct()));
        }
    }

    private static final class BlackWinsOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(os.getBlackWins());
        }
    }

    private static final class CountOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(os.getGameCount());
        }
    }

    private static final class DiffOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(os.getWhiteWins() - os.getBlackWins());
        }
    }

    private static final class DiffPctOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(Formats.PERCENT.format(os.getWhiteWinPct() - os.getBlackWinPct()));
        }
    }

    private static final class DrawPctOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(Formats.PERCENT.format(os.getDrawPct()));
        }
    }

    private static final class DrawsOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(os.getDraws());
        }
    }

    private static final class WhiteWinPctOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(Formats.PERCENT.format(os.getWhiteWinPct()));
        }
    }

    private static final class WhiteWinsOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(os.getWhiteWins());
        }
    }

    private static final class DisagreeOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(Formats.PERCENT.format(os.getDisagreePct()));
        }

        @Override
        public void configTallier(EcoStatsTallier tallier)
        {
            tallier.setTrackDisagree(true);
            tallier.setTrackPlies(true);
        }
    }

    private static final class AvgPliesOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(Formats.DECIMAL.format(os.getAvgOobPlies()));
        }

        @Override
        public void configTallier(EcoStatsTallier tallier) { tallier.setTrackPlies(true); }
    }

    private static final class EcoOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(opening.getCode());
        }
    }

    private static final class EcoDescOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(opening.getDesc());
        }
    }

    private static final class EcoMovesOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
        {
            sb.append(opening.getMoveString());
        }
    }

    public enum Value
    {
        BWINPCT(OutputSelector.Value.BWINPCT, new BlackWinPctOutputHandler()),
        BWINS(OutputSelector.Value.BWINS, new BlackWinsOutputHandler()),
        COUNT(OutputSelector.Value.COUNT, new CountOutputHandler()), // also applies to player results
        DIFF(OutputSelector.Value.DIFF, new DiffOutputHandler()),
        DIFFPCT(OutputSelector.Value.DIFFPCT, new DiffPctOutputHandler()),
        DRAWPCT(OutputSelector.Value.DRAWPCT, new DrawPctOutputHandler()),
        DRAWS(OutputSelector.Value.DRAWS, new DrawsOutputHandler()), // also applies to player results
        WWINPCT(OutputSelector.Value.WWINPCT, new WhiteWinPctOutputHandler()),
        WWINS(OutputSelector.Value.WWINS, new WhiteWinsOutputHandler()),
        DISAGREEPCT(OutputSelector.Value.DISAGREEPCT, new DisagreeOutputHandler()),
        AVGPLIES(OutputSelector.Value.AVGPLIES, new AvgPliesOutputHandler()),

        ECO(OutputSelector.Value.ECO, new EcoOutputHandler()),
        ECODESC(OutputSelector.Value.ECODESC, new EcoDescOutputHandler()),
        ECOMOVES(OutputSelector.Value.ECOMOVES, new EcoMovesOutputHandler());

        private static final Map<OutputSelector.Value,Value> sigMap = new HashMap<>();
        private final OutputSelector.Value signifier;
        private final OutputHandler outputHandler;

        static { for (Value v : Value.values()) sigMap.put(v.signifier, v); }

        Value(OutputSelector.Value signifier, OutputHandler outputHandler)
        {
            this.signifier = signifier;
            this.outputHandler = outputHandler;
        }

        @Override public String toString() { return signifier.toString(); }

        public static Value get(OutputSelector.Value signifier)
        {
            if (signifier == null) return null;
            return sigMap.get(signifier);
        }

        public void configTallier(EcoStatsTallier os) { outputHandler.configTallier(os); }
        public OutputHandler getOutputHandler() { return outputHandler; }
    }

    private final Value value;
    private final OutputHandler handler;

    public EcoStatsOutputSelector(OutputSelector selector, EcoStatsTallier tallier) throws SelectorException
    {
        value = Value.get(selector.getValue());

        if (value == null)
            throw new SelectorException("output selector '" + selector + "' is invalid in this context");

        value.configTallier(tallier);
        handler = value.getOutputHandler();
    }

    public Value getValue() { return value; }

    public void appendOutput(TreeNodeSet opening, AggregateScore os, StringBuilder sb)
    {
        handler.appendOutput(opening, os, sb);
    }
}
