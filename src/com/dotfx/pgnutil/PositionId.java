/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

/**
 * Represents a unique board position (not necessarily a unique move list).
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public final class PositionId extends UniqueId128
{
    public PositionId(byte[] b) { super(b); }
    public PositionId(String s) { super(s); }

    @Override
    public int hashCode()
    {
        return PositionId.class.hashCode() ^ Long.hashCode(getMsb() ^ getLsb());
    }
}
