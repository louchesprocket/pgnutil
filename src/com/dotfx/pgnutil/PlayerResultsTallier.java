/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

/**
 *
 * @author Mark Chen
 */
public class PlayerResultsTallier implements Tallier
{
    public static class Score
    {
        private int wins;
        private int losses;
        private int draws;
        private int noResults;

        public Score() {}

        public void incWins() { wins++; }
        public void incLosses() { losses++; }
        public void incDraws() { draws++; }
        public void incNoResults() { noResults++; }
        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public int getDraws() { return draws; }
        public int getNoResults() { return noResults; }
        public int getGameCount()
        {
            return wins + losses + draws + noResults;
        }
        public double getWinPct()
        {
            return ((double)wins + ((double)draws) / 2) / getGameCount();
        }

        @Override
        public String toString()
        {
            return String.format("+%d=%d-%d", wins, draws, losses);
        }
    }
    
    private class ResultsIterator implements Iterator<String>
    {
        private final Iterator<String> iterator;
        
        private ResultsIterator(Map<String,Score> resultsMap)
        {
            iterator = resultsMap.keySet().iterator();
        }
        
        @Override public boolean hasNext() { return iterator.hasNext(); }
        
        @Override public String next()
        {
            StringBuilder ret = new StringBuilder();
            String player = iterator.next();
            Score score = resultsMap.get(player);
            
            if (selectors == null)
                ret.append(player).append(CLOptions.outputDelim).
                    append(score.toString()).append(CLOptions.outputDelim).
                    append("games: ").append(score.getGameCount()).
                    append(CLOptions.outputDelim).append("win: " ).
                    append(Formats.PERCENT.format(score.getWinPct()));

            else
            {
                for (PlayerResultsOutputSelector selector : selectors)
                {
                    ret.append(CLOptions.outputDelim);
                    selector.appendOutput(player, score, ret);
                }

                ret.delete(0, CLOptions.outputDelim.length());
            }

            return ret.toString();
        }
    }

    private static PlayerResultsTallier instance;
    private static PlayerResultsOutputSelector selectors[];

    private final Map<String,Score> resultsMap;
    
    private PlayerResultsTallier()
    {
        resultsMap = new TreeMap<>();
    }

    public static PlayerResultsTallier getInstance()
    {
        if (instance == null) instance = new PlayerResultsTallier();
        return instance;
    }

    @Override
    public void init(OutputSelector selectors[]) throws SelectorException
    {
        if (selectors != null && selectors.length > 0)
        {
            this.selectors = new PlayerResultsOutputSelector[selectors.length];

            for (int i = 0; i < selectors.length; i++)
                this.selectors[i] = new PlayerResultsOutputSelector(selectors[i]);
        }
    }
    
    @Override
    public void tally(PgnGame game)
    {
        String white = game.getWhite();
        String black = game.getBlack();
        Score whiteScore = resultsMap.get(white);
        Score blackScore = resultsMap.get(black);
        
        if (whiteScore == null)
        {
            whiteScore = new Score();
            resultsMap.put(white, whiteScore);
        }
        
        if (blackScore == null)
        {
            blackScore = new Score();
            resultsMap.put(black, blackScore);
        }
        
        switch (game.getResult())
        {
            case WHITEWIN:
                whiteScore.incWins();
                blackScore.incLosses();
                break;
                
            case BLACKWIN:
                whiteScore.incLosses();
                blackScore.incWins();
                break;
                
            case DRAW:
                whiteScore.incDraws();
                blackScore.incDraws();
                break;
                
            default:
                whiteScore.incNoResults();
                blackScore.incNoResults();
        }
    }

    @Override
    public Iterator<String> getOutputIterator()
    {
        return new ResultsIterator(resultsMap);
    }
}
