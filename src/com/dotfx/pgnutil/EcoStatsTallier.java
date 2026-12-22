/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import com.dotfx.pgnutil.eco.EcoTree;
import com.dotfx.pgnutil.eco.TreeNodeSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;

/**
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public class EcoStatsTallier implements Tallier
{
    private class Iterator implements java.util.Iterator<String>
    {
        private final java.util.Iterator<TreeNodeSet> iterator;
        
        private Iterator()
        {
            List<TreeNodeSet> selectedOpenings = new ArrayList<>();
            
            nextOpening:
            for (TreeNodeSet treeNodeSet : openingsMap.keySet())
            { 
                for (OpeningProcessors.Processor processor : OpeningProcessors.getOpeningProcessors())
                    if (!processor.processOpening(openingsMap.get(treeNodeSet)))
                        continue nextOpening;

                selectedOpenings.add(treeNodeSet);
            }
            
            iterator = selectedOpenings.iterator();
        }
        
        @Override public boolean hasNext() { return iterator.hasNext(); }
        
        @Override public String next()
        {
            StringBuilder ret = new StringBuilder();
            TreeNodeSet opening = iterator.next();
            AggregateScore score = openingsMap.get(opening);
            
            if (selectors == null)
                ret.append(opening.toString()).append(CLOptions.outputDelim).
                    append(opening.getDesc()).append(CLOptions.outputDelim).
                    append(score.toString());

            else
            {
                for (EcoStatsOutputSelector selector : selectors)
                {
                    ret.append(CLOptions.outputDelim);
                    selector.appendOutput(opening, score, ret);
                }

                ret.delete(0, CLOptions.outputDelim.length());
            }

            return ret.toString();
        }
    }

    private static EcoStatsOutputSelector selectors[];
    private static EcoStatsTallier instance;
    private static boolean trackPlies = false;
    private static boolean trackDisagree = false;

    private final boolean tallyPosition;
    private final TreeMap<TreeNodeSet,AggregateScore> openingsMap;
    private final EcoTree ecoTree;
    private final boolean transpose;

    private EcoStatsTallier(EcoTree.FileType type, boolean transpose, boolean tallyPosition)
    {
        openingsMap = new TreeMap<>();
        ecoTree = type.getEcoTree();
        this.transpose = transpose;
        this.tallyPosition = tallyPosition;
    }

    public static EcoStatsTallier getInstance(EcoTree.FileType type, boolean transpose, boolean tallyPosition)
    {
        if (instance == null) instance = new EcoStatsTallier(type, transpose, tallyPosition);
        return instance;
    }
    
    @Override
    public void init(OutputSelector selectors[]) throws SelectorException
    {
        if (selectors != null && selectors.length > 0)
        {
            EcoStatsTallier.selectors = new EcoStatsOutputSelector[selectors.length];

            for (int i = 0; i < selectors.length; i++)
                EcoStatsTallier.selectors[i] = new EcoStatsOutputSelector(selectors[i], this);
        }
    }

    public void setTrackDisagree(boolean trackDisagree) { EcoStatsTallier.trackDisagree = trackDisagree; }
    public void setTrackPlies(boolean trackPlies) { EcoStatsTallier.trackPlies = trackPlies; }

    @Override
    public void tally(PgnGame game) throws IllegalMoveException
    {
        tallyPosition(game, tallyPosition ? game.getMoveList().subList(0, game.getPosMatchAtPly()) :
                game.getOpeningMoveList());
    }

    private void tallyPosition(PgnGame game, List<PgnGame.Move> moveList) throws IllegalMoveException
    {
        TreeNodeSet treeNodeSet = transpose ? ecoTree.getDeepestTranspositionSet(moveList) :
                new TreeNodeSet(ecoTree.getDeepestDefined(moveList));

        AggregateScore score = openingsMap.computeIfAbsent(treeNodeSet, k -> new AggregateScore());

        switch (game.getResult())
        {
            case WHITEWIN: score.incWhiteWin(); break;
            case BLACKWIN: score.incBlackWin(); break;
            case DRAW: score.incDraw(); break;
            default: score.incNoResult();
        }

        if (trackDisagree) score.addDisagree(game.getDisagreeCount());
        if (trackPlies) score.addOobPlies(game.getPostOpeningPlyCount());
    }

    @Override
    public java.util.Iterator<String> getOutputIterator() { return new Iterator(); }
}
