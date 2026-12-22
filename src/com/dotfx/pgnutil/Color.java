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
public enum Color
{
    WHITE("w"),
    BLACK("b");
    
    private final String signifier;

    private Color(String signifier) { this.signifier = signifier; }
    @Override public String toString() { return signifier; }
}
