/*
 * Copyright (c) 2023 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.util.HashMap;
import java.util.Map;

public class PlayerResultsOutputSelector
{
    interface OutputHandler
    {
        void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb);
    }

    private static final class PlayerOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(player);
        }
    }

    private static final class WinsOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(score.getWins());
        }
    }

    private static final class LossesOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(score.getLosses());
        }
    }

    private static final class DrawsOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(score.getDraws());
        }
    }

    private static final class NoResultsOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(score.getNoResults());
        }
    }

    private static final class CountOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(score.getGameCount());
        }
    }

    private static final class WinPctOutputHandler implements OutputHandler
    {
        @Override
        public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
        {
            sb.append(Formats.PERCENT.format(score.getWinPct()));
        }
    }

    public enum Value
    {
        PLAYER(OutputSelector.Value.PLAYER, new PlayerOutputHandler()),
        WINS(OutputSelector.Value.WINS, new WinsOutputHandler()),
        LOSSES(OutputSelector.Value.LOSSES, new LossesOutputHandler()),
        DRAWS(OutputSelector.Value.DRAWS, new DrawsOutputHandler()),
        NORESULTS(OutputSelector.Value.NORESULTS, new NoResultsOutputHandler()),
        COUNT(OutputSelector.Value.COUNT, new CountOutputHandler()),
        WINPCT(OutputSelector.Value.WINPCT, new WinPctOutputHandler());

        private static final Map<OutputSelector.Value, Value> sigMap = new HashMap<>();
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

        public OutputHandler getOutputHandler() { return outputHandler; }
    }

    private final PlayerResultsOutputSelector.Value value;
    private final PlayerResultsOutputSelector.OutputHandler handler;

    public PlayerResultsOutputSelector(OutputSelector selector) throws SelectorException
    {
        value = Value.get(selector.getValue());

        if (value == null)
            throw new SelectorException("output selector '" + selector + "' is invalid in this context");

        handler = value.getOutputHandler();
    }

    public Value getValue() { return value; }

    public void appendOutput(String player, PlayerResultsTallier.Score score, StringBuilder sb)
    {
        handler.appendOutput(player, score, sb);
    }
}