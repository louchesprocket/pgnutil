/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import com.cedarsoftware.util.StringUtilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Mark Chen
 */
public class AquariumVars
{
    public static class Eval implements Comparable<Eval>
    {
        private int eval; // in centipawns
        private short depth;

        public Eval(String st)
        {
            int comma = st.indexOf(',');

            if (comma > -1)
            {
                try
                {
                    eval = Integer.parseInt(st.substring(0, comma));
                    depth = Short.parseShort(st.substring(comma + 1));
                }

                catch (NumberFormatException | StringIndexOutOfBoundsException ignored) {}
            }
        }

        public int getEval() { return eval; }
        public short getDepth() { return depth; }

        @Override
        public int compareTo(Eval other) { return eval - other.eval; }
    }

    private Clock clk; // my time remaining until time control after this move
    private Clock clko; // opponent's time remaining
    private String emt; // elapsed time for this move
    private String eval; // position evaluation
    private String meval; // similar to emt? plus egtb hits. E.g., "15s|TB:3m"
    private String expectedResponse;
    private final Map<String,String> otherVars;
    
    public AquariumVars(PgnGame.Move move)
    {
        otherVars = new HashMap<>();

        nextComment:
        for (String comment : move.getComments())
        {
            int varNameStartIdx, pos = 0, varNameEndIdx;
            int commentLen = comment.length();

            while ((varNameStartIdx = comment.indexOf("[%", pos)) >= 0 ||
                    (varNameStartIdx = comment.indexOf("(", pos)) >= 0)
            {
                int i;

                if (comment.charAt(varNameStartIdx) == '[')
                {
                    String oneVarName;
                    int varValStartIdx, varValEndIdx;

                    varNameStartIdx += 2;

                    for (i = varNameStartIdx + 1; i < commentLen; i++)
                    {
                        char oneChar = comment.charAt(i);
                        if (oneChar == ' ' || oneChar == '\t') break;
                    }

                    varNameEndIdx = i;
                    oneVarName = comment.substring(varNameStartIdx, varNameEndIdx);

                    for (i = varNameEndIdx; i < commentLen; i++)
                    {
                        char oneChar = comment.charAt(i);
                        if (oneChar != ' ' && oneChar != '\t') break;
                    }

                    varValStartIdx = i;

                    for (i = varValStartIdx + 1; i < commentLen; i++)
                    {
                        try
                        {
                            if (comment.charAt(i) == '\"') do i++; while (comment.charAt(i) != '\"');
                            if (comment.charAt(i) == ']') break;
                        }

                        catch (StringIndexOutOfBoundsException e) { continue nextComment; }
                    }

                    varValEndIdx = i;
                    pos = varValEndIdx + 1;

                    try
                    {
                        switch (oneVarName)
                        {
                            case "clk":
                                clk = new Clock(comment.substring(varValStartIdx, varValEndIdx));
                                break;

                            case "clko":
                                clko = new Clock(comment.substring(varValStartIdx, varValEndIdx));
                                break;

                            case "emt":
                                emt = comment.substring(varValStartIdx, varValEndIdx);
                                break;

                            case "eval":
                                eval = comment.substring(varValStartIdx, varValEndIdx);
                                break;

                            case "meval":
                                meval = comment.substring(varValStartIdx, varValEndIdx);
                                break;

                            default:
                                otherVars.put(oneVarName, comment.substring(varValStartIdx, varValEndIdx));
                        }
                    } catch (InvalidClockException ignored) {} // best effort
                }

                else // "("
                {
                    for (pos = ++varNameStartIdx; pos < commentLen; pos++) if (comment.charAt(pos) == ')') break;
                    expectedResponse = comment.substring(varNameStartIdx, pos);
                }
            }
        }
    }
    
    public Clock getClk() { return clk; }
    public Clock getClko() { return clko; }
    public String getEmt() { return emt; }
    public Eval getEval() { return new Eval(eval); }
    public String getMeval() { return meval; }
    public String getExpectedResponse() { return expectedResponse; }
    public String get(String tag) { return otherVars.get(tag); }
    
    public String getTbHits()
    {
        if (meval == null) return null;
        int tbVarStart = meval.indexOf("|TB:");

        try { if (tbVarStart > -1) return meval.substring(tbVarStart + 4); }
        catch (StringIndexOutOfBoundsException ignored) {}

        return null;
    }

    public Clock suspiciousClock()
    {
        if (clk == null && clko != null) return clko;
        if (clk != null && clko == null) return clk;
        return null;
    }
}
