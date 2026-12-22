/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public class OpeningProcessors
{
    public interface Processor
    {
        /**
         * 
         * @param score
         * @return true if we should continue processing this opening, false if
         *         we should skip it
         */
        public boolean processOpening(AggregateScore score);
    }

    static class MinGamesProcessor implements Processor
    {
        private final int minGames;
        
        public MinGamesProcessor(int minGames) { this.minGames = minGames; }
        
        @Override public boolean processOpening(AggregateScore opening)
        {
            return opening.getGameCount() >= minGames;
        }
    }
    
    static class MaxWinDiffProcessor implements Processor
    {
        private final double maxDiff;
        
        public MaxWinDiffProcessor(double maxDiff) { this.maxDiff = maxDiff; }
        
        @Override public boolean processOpening(AggregateScore opening)
        {
            return opening.getWhiteWinPct() - opening.getBlackWinPct() <= maxDiff;
        }
    }
    
    static class MinWinDiffProcessor implements Processor
    {
        private final double minDiff;
        
        public MinWinDiffProcessor(double minDiff) { this.minDiff = minDiff; }
        
        @Override public boolean processOpening(AggregateScore opening)
        {
            return opening.getWhiteWinPct() - opening.getBlackWinPct() >= minDiff;
        }
    }
    
    static class MinDrawProcessor implements Processor
    {
        private final double minDraw;
        
        public MinDrawProcessor(double minDraw) { this.minDraw = minDraw; }
        
        @Override public boolean processOpening(AggregateScore opening)
        {
            return opening.getDrawPct() >= minDraw;
        }
    }
    
    static class MaxDrawProcessor implements Processor
    {
        private final double maxDraw;
        
        public MaxDrawProcessor(double maxDraw) { this.maxDraw = maxDraw; }
        
        @Override public boolean processOpening(AggregateScore opening)
        {
            return opening.getDrawPct() <= maxDraw;
        }
    }

    private static final List<Processor> openingProcessors = new ArrayList<>();

    static void addOpeningProcessor(OpeningProcessors.Processor op)
    {
        openingProcessors.add(op);
    }

    public static List<Processor> getOpeningProcessors() { return openingProcessors; }
}
