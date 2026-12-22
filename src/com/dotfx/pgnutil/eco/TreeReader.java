/*
 * Copyright (c) 2023 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil.eco;

import com.dotfx.pgnutil.IllegalMoveException;
import com.dotfx.pgnutil.PositionId;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

abstract class TreeReader
{
    final Map<PositionId,Set<TreeNode>> positionMap;
    int deepestPly;

    TreeReader() { positionMap = new HashMap<>(5000); }

    Map<PositionId,Set<TreeNode>> getPositionMap() { return positionMap; }
    int getDeepestPly() { return deepestPly; }

    abstract void readTree(InputStream in, TreeNode topNode) throws IOException, IllegalMoveException;

    /**
     * Adds position hash to maps. This is not needed with the StdReader because the input file contains hashes.
     *
     * @param node
     * @throws IllegalMoveException
     */
    void handleNewNode(TreeNode node) throws IllegalMoveException
    {
        if (node.getSpecCode().isEmpty() && node.getSpecDesc().isEmpty()) return;
        positionMap.computeIfAbsent(node.getPositionId(), k -> new HashSet<>()).add(node);
        if (node.getPly() > deepestPly) deepestPly = node.getPly();
    }
}
