/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil.eco;

import com.dotfx.pgnutil.IllegalMoveException;
import com.dotfx.pgnutil.PositionId;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Reads from standard database without computing position hashes (because hashes are stored).
 *
 */
final class StdReader extends TreeReader
{
    static class Factory implements TreeReaderFactory
    {
        @Override
        public TreeReader newInstance() { return new StdReader(); }
    }

    public static final String LINE_DELIM="|";
    public static final String MOVE_DELIM = " ";

    /**
     * Reads processed files with stored position hashes.
     *
     * @param in
     * @param topNode
     * @throws IOException
     * @throws IllegalMoveException
     */
    @Override
    void readTree(InputStream in, TreeNode topNode) throws IOException, IllegalMoveException
    {
        String line;
        String lineDelim = Pattern.quote(LINE_DELIM);
        String moveDelim = Pattern.quote(MOVE_DELIM);

        try (BufferedReader dbReader = new BufferedReader(new InputStreamReader(in)))
        {
            while ((line = dbReader.readLine()) != null)
            {
                TreeNode node = topNode;
                String parts[] = line.split(lineDelim);
                String moves[] = parts[2].split(moveDelim);
                PositionId positionId = new PositionId(parts[3]);

                for (int i = 0; i < moves.length; i++) // for each move
                {
                    if (i == moves.length - 1) node = node.addNode(moves[i], parts[0], parts[1]);
                    else node = node.addNode(moves[i], "", "");
                }

                node.setPositionId(positionId);
                positionMap.computeIfAbsent(positionId,k -> new HashSet<>()).add(node);
                if (node.getPly() > deepestPly) deepestPly = node.getPly();
            }
        }
    }
}
