/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */
package com.dotfx.pgnutil;

import java.util.Iterator;

/**
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public interface Tallier
{
    void tally(PgnGame game) throws IllegalMoveException;
    void init(OutputSelector selectors[]) throws SelectorException;
    Iterator<String> getOutputIterator() throws SelectorException;
}
