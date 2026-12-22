/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;

/**
 *
 * @author Mark Chen
 */
public class PgnFile
{
    public static final int COPY_BUF_INIT_SIZE = 32768;
    private final CopyReader reader;
    private final String fileName;
    private int gameCounter;
    
    /**
     * This constructor uses the exact Reader supplied by the caller (except for wrapping it in a CopyReader so that
     * the original game text can be retrieved).
     * 
     * @param reader Reader containing PGN-formatted text
     * @throws IOException 
     */
    public PgnFile(String fileName, BufferedReader reader) throws IOException
    {
        this.fileName = fileName;
        this.reader = new CopyReader(reader, COPY_BUF_INIT_SIZE);
    }
    
    public PgnGame nextGame() throws IOException, PGNException
    {
        PgnGame ret = PgnGame.gameParser.parseNext(fileName, gameCounter + 1, reader);
        if (ret != null) gameCounter++;
        return ret;
    }
    
    public int getGamesRead() { return gameCounter; }
    public long getTotalCharsRead() { return reader.totalCharsRead(); }
}
