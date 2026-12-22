/*
 * Copyright 2019 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.text.NumberFormat;

/**
 *
 * @author Mark Chen <chen@dotfx.com>
 */
public class Formats
{
    public static final NumberFormat PERCENT;
    public static final NumberFormat DECIMAL;
    
    static
    {
        PERCENT = NumberFormat.getPercentInstance();
        PERCENT.setMinimumIntegerDigits(1);
        PERCENT.setMinimumFractionDigits(1);
        PERCENT.setMaximumFractionDigits(1);

        DECIMAL = NumberFormat.getInstance();
        DECIMAL.setMinimumIntegerDigits(1);
        DECIMAL.setMinimumFractionDigits(1);
        DECIMAL.setMaximumFractionDigits(1);
    }
}
