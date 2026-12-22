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
public class Clock implements Comparable<Clock>
{
    private final int seconds;
    
    public Clock(String clockSt) throws InvalidClockException
    {
        String[] clockParts = clockSt.split(":");
        int partCount = clockParts.length;
        if (partCount > 3) throw new InvalidClockException(clockSt);

        try
        {
            if (clockParts[0].charAt(0) == '-') // engine has faulty time management
            {
                clockParts[0] = clockParts[0].substring(1);

                seconds = -(Integer.parseInt(clockParts[partCount - 1]) +
                            (partCount >= 2 ? Integer.parseInt(clockParts[partCount - 2]) * 60 : 0) +
                            (partCount == 3 ? Integer.parseInt(clockParts[0]) * 3600 : 0));
            }

            else seconds = Integer.parseInt(clockParts[partCount - 1]) +
                            (partCount >= 2 ? Integer.parseInt(clockParts[partCount - 2]) * 60 : 0) +
                            (partCount == 3 ? Integer.parseInt(clockParts[0]) * 3600 : 0);
        }

        catch (NumberFormatException e)
        {
            throw new InvalidClockException("invalid time: " + "'" + clockSt + "'");
        }
    }
    
    public int getHrs() { return seconds / 3600; }
    public int getMins() { return (seconds % 3600) / 60; }
    public int getSecs() { return seconds % 60; }

    public int inSecs() { return seconds; }

    @Override
    public boolean equals(Object that) { return seconds == ((Clock)that).seconds; }
    
    @Override
    public int compareTo(Clock that) { return seconds - that.seconds; }
    
    @Override
    public String toString()
    {
        return seconds < 0 ?
                String.format("-%01d:%02d:%02d", Math.abs(getHrs()), Math.abs(getMins()), Math.abs(getSecs())) :
                String.format("%01d:%02d:%02d", getHrs(), getMins(), getSecs());
    }
}
