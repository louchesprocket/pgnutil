/*
 * Copyright (c) 2024 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

public class InvalidPositionException extends RuntimeException
{
    public InvalidPositionException(String message)
    {
        super(message);
    }
}
