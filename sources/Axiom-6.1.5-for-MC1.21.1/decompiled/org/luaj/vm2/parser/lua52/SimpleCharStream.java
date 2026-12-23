package org.luaj.vm2.parser.lua52;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;

public class SimpleCharStream extends AbstractCharStream {
   private Reader m_aIS;

   public SimpleCharStream(Reader dstream, int startline, int startcolumn, int buffersize) {
      super(startline, startcolumn, buffersize);
      this.m_aIS = dstream;
   }

   public SimpleCharStream(Reader dstream, int startline, int startcolumn) {
      this(dstream, startline, startcolumn, 4096);
   }

   public SimpleCharStream(Reader dstream) {
      this(dstream, 1, 1, 4096);
   }

   public void reInit(Reader dstream, int startline, int startcolumn, int buffersize) {
      this.m_aIS = dstream;
      super.reInit(startline, startcolumn, buffersize);
   }

   public void reInit(Reader dstream, int startline, int startcolumn) {
      this.reInit(dstream, startline, startcolumn, 4096);
   }

   public void reInit(Reader dstream) {
      this.reInit(dstream, 1, 1, 4096);
   }

   public SimpleCharStream(InputStream dstream, String encoding, int startline, int startcolumn, int buffersize) throws UnsupportedEncodingException {
      this(new InputStreamReader(dstream, encoding), startline, startcolumn, buffersize);
   }

   public SimpleCharStream(InputStream dstream, String encoding, int startline, int startcolumn) throws UnsupportedEncodingException {
      this(dstream, encoding, startline, startcolumn, 4096);
   }

   public SimpleCharStream(InputStream dstream, String encoding) throws UnsupportedEncodingException {
      this(dstream, encoding, 1, 1, 4096);
   }

   public void reInit(InputStream dstream, String encoding) throws UnsupportedEncodingException {
      this.reInit(dstream, encoding, 1, 1, 4096);
   }

   public void reInit(InputStream dstream, String encoding, int startline, int startcolumn) throws UnsupportedEncodingException {
      this.reInit(dstream, encoding, startline, startcolumn, 4096);
   }

   public void reInit(InputStream dstream, String encoding, int startline, int startcolumn, int buffersize) throws UnsupportedEncodingException {
      this.reInit(new InputStreamReader(dstream, encoding), startline, startcolumn, buffersize);
   }

   @Override
   protected int streamRead(char[] aBuf, int nOfs, int nLen) throws IOException {
      return this.m_aIS.read(aBuf, nOfs, nLen);
   }

   @Override
   protected void streamClose() throws IOException {
      if (this.m_aIS != null) {
         this.m_aIS.close();
      }
   }
}
