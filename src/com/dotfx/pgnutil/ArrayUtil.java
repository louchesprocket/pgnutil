/*
 * Copyright (c) 2026 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.stream.Stream;

public class ArrayUtil
{
    static <T> T[] concat(T[] array1, T[] array2)
    {
        return Stream.concat(Arrays.stream(array1), Arrays.stream(array2)).toArray(size ->
                (T[])Array.newInstance(array1.getClass().getComponentType(), size));
    }
}
