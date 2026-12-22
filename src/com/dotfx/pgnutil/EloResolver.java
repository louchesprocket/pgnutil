/*
 * Copyright (c) 2023 Mark Chen <chen@dotfx.com>.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;

public class EloResolver
{
    private static final Map<String,Integer> eloMap = new HashMap<>();

    public static void readEloMap(File eloFile)
    {
        final Pattern playerPattern = Pattern.compile("^(\\S.*\\S)\\s+-?\\d+$");
        final Pattern eloPattern = Pattern.compile("^.*\\s+(-?\\d+)$");

        try (Scanner fileScanner = new Scanner(eloFile))
        {
            while (fileScanner.hasNextLine())
            {
                String s = fileScanner.nextLine().trim();
                if (s.length() == 0) continue;

                eloMap.put(playerPattern.matcher(s).replaceAll("$1"),
                        Integer.valueOf(eloPattern.matcher(s).replaceAll("$1")));
            }
        }

        catch (FileNotFoundException e)
        {
            System.err.println("File '" + eloFile + "' not found.");
            System.exit(-1);
        }

        catch (NumberFormatException e)
        {
            System.err.println("Invalid integer value.  " + e.getMessage());
            System.exit(-1);
        }
    }

    public static Integer getWhiteElo(PgnGame game)
    {
        Integer ret = eloMap.get(game.getWhite());
        try { return ret == null ? Integer.valueOf(game.getValue("WhiteElo")) : ret; }
        catch (NumberFormatException e) { return null; }
    }

    public static Integer getBlackElo(PgnGame game)
    {
        Integer ret = eloMap.get(game.getBlack());
        try { return ret == null ? Integer.valueOf(game.getValue("BlackElo")) : ret; }
        catch (NumberFormatException e) { return null; }
    }
}
