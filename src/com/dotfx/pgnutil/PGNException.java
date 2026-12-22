/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

/**
 *
 * @author Mark Chen
 */
public class PGNException extends Exception
{
    public PGNException(String msg) { super(msg); }
    public PGNException(Throwable t) { super(t); }
    public PGNException(String msg, Throwable t) { super(msg, t); }
}
