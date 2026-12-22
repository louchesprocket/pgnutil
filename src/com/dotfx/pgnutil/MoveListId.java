/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

/**
 * Represents a unique list of moves (implies unique position). Truncates hashes to 64 bits for convenience in
 * external handling.
 *
 * @author Mark Chen
 */
public final class MoveListId extends UniqueId128
{
    public MoveListId(byte[] b) { super(b); }
    public MoveListId(long value) { super(value); }
    public MoveListId(String s) { this(s.getBytes()); }
    
    public static MoveListId fromHexString(String s)
    {
        return new MoveListId(NumberUtils.hexToLong(s));
    }
    
    @Override
    public int hashCode() { return MoveListId.class.hashCode() ^ Long.hashCode(getLsb()); }

    @Override
    public String toString() { return NumberUtils.longToHex(getLsb(), false); }

    @Override
    public boolean equals(Object other) { return getLsb() == ((UniqueId128)other).getLsb(); }

    @Override
    public int compareTo(UniqueId128 other)
    {
        long diff0 = getLsb() - other.getLsb();
        if (diff0 > 0) return 1;
        if (diff0 < 0) return -1;
        return 0;
    }
}
