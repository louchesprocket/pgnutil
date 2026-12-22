/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

/**
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public class IllegalMoveException extends Exception
{
    public IllegalMoveException() { super(); }
    public IllegalMoveException(String s) { super(s); }
    public IllegalMoveException(Throwable t) { super(t); }
    public IllegalMoveException(String s, Throwable t) { super(s, t); }
}
