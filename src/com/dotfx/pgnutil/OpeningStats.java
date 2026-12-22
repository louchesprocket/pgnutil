/*
 * Copyright (c) 2025 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import com.dotfx.pgnutil.eco.EcoTree;
import com.dotfx.pgnutil.eco.TreeNode;
import com.dotfx.pgnutil.eco.TreeNodeSet;

public class OpeningStats extends AggregateScore
{
    private final String openingSt;
    private final MoveListId oid;
    private final TreeNode eco;
    private final TreeNode scidEco;
    private final TreeNodeSet xEcoSet;
    private final TreeNodeSet xScidEcoSet;

    OpeningStats(String openingSt, MoveListId oid, TreeNode eco, TreeNode scidEco, TreeNodeSet xEcoSet,
                 TreeNodeSet xScidEcoSet)
    {
        super();
        this.openingSt = openingSt;
        this.oid = oid;
        this.eco = eco;
        this.scidEco = scidEco;
        this.xEcoSet = xEcoSet;
        this.xScidEcoSet = xScidEcoSet;
    }

    public String getOpeningSt()
    {
        return openingSt;
    }

    public MoveListId getId()
    {
        return oid;
    }

    public TreeNode getEco(EcoTree.FileType type)
    {
        if (type == EcoTree.FileType.STD) return eco;
        if (type == EcoTree.FileType.SCIDDB) return scidEco;
        return null;
    }

    public TreeNodeSet getXEcoSet(EcoTree.FileType type)
    {
        if (type == EcoTree.FileType.STD) return xEcoSet;
        if (type == EcoTree.FileType.SCIDDB) return xScidEcoSet;
        return null;
    }
}
