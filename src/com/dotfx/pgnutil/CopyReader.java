/*
 * Copyright 2018 Mark Chen.
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 *
 * Licensed under the MIT + NO CLAUDE License (MITNC-1.0). See LICENSE.txt.
 */

package com.dotfx.pgnutil;

import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;
import java.nio.CharBuffer;

/**
 *
 * @author Mark Chen
 */
public class CopyReader extends Reader
{
    private final Reader in;
    private int markLimit;
    private long charsRead; // count since last mark
    private long prevCharsRead; // count up to last mark
    
    /**
     * 
     * @param in must support mark() and reset() operations
     * @param outBufSize
     * @throws IOException 
     */
    public CopyReader(Reader in, int outBufSize) throws IOException
    {
        this.in = in;
        markLimit = outBufSize;
        in.mark(markLimit);
    }
    
    /**
     * This is only called rarely.
     * 
     * @param minRequired smallest required read-ahead limit
     */
    private void increaseMarkLimit(long minRequired) throws IOException
    {
        in.reset();
        markLimit += Math.max(minRequired - markLimit, markLimit);
        in.mark(markLimit);
        in.skip(charsRead);
    }
    
    @Override public boolean ready() throws IOException { return in.ready(); }
    @Override public void close() throws IOException { in.close(); }
    @Override public boolean markSupported() { return in.markSupported(); }
    
    @Override public int read() throws IOException
    {
        long span = charsRead + 1;
        if (span >= markLimit) increaseMarkLimit(span);

        int ret = in.read();
        if (ret > -1) charsRead++;
        return ret;
    }
    
    @Override public int read(char buf[]) throws IOException
    {
        long span = charsRead + buf.length;
        if (span >= markLimit) increaseMarkLimit(span);

        int ret = in.read(buf);
        if (ret > 0) charsRead += ret;
        return ret;
    }
    
    @Override public int read(char buf[], int off, int len) throws IOException
    {
        long span = charsRead + len;
        if (span >= markLimit) increaseMarkLimit(span);

        int ret = in.read(buf, off, len);
        if (ret > 0) charsRead += ret;
        return ret;
    }
    
    @Override public int read(CharBuffer target)
        throws IOException
    {
        long span = charsRead + target.length();
        if (span >= markLimit) increaseMarkLimit(span);

        int ret = in.read(target);
        if (ret > 0) charsRead += ret;
        return ret;
    }
    
    public int readFully(char buf[], int off, int len) throws IOException
    {
        long span = charsRead + len;
        if (span >= markLimit) increaseMarkLimit(span);
        
        int total = 0;
        
        do
        {
            int read = in.read(buf, off + total, len - total);
            if (read == -1) return -1;
            total += read;
        }
        while (total < len);

        charsRead += total;
        return total;
    }
    
    @Override public void mark(int limit) throws IOException
    {
        prevCharsRead += charsRead;
        charsRead = 0L;
        markLimit = Math.max(limit, markLimit);
        in.mark(markLimit);
    }
    
    @Override public void reset() throws IOException
    {
        in.reset();
        charsRead = 0L;
    }
    
    @Override public long skip(long n) throws IOException
    {
        long ret = in.skip(n);
        charsRead += ret;
        return ret;
    }
    
    public String getCopy() throws EOFException, IOException
    {
        char buf[] = new char[(int)charsRead];
        int total = 0;
        in.reset();
        
        do
        {
            int read = in.read(buf, total, (int)charsRead - total);
            if (read == -1) throw new EOFException();
            total += read;
        }
        while (total < charsRead);
        
        prevCharsRead += charsRead;
        charsRead = 0L;
        in.mark(markLimit);
        
        return new String(buf);
    }
    
    public long charsRead() { return charsRead; }
    public long totalCharsRead() { return prevCharsRead + charsRead; }
}
