package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorStreamFactory;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.sort.SearchResult;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.sort.SuffixSort;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class Diff {
   public static void diff(byte[] oldBytes, byte[] newBytes, OutputStream out) throws CompressorException, InvalidHeaderException, IOException {
      diff(oldBytes, newBytes, out, new DefaultDiffSettings());
   }

   public static void diff(byte[] oldBytes, byte[] newBytes, OutputStream out, DiffSettings settings) throws CompressorException, InvalidHeaderException, IOException {
      CompressorStreamFactory compressor = new CompressorStreamFactory();
      String compression = settings.getCompression();
      int[] I = settings.sort(oldBytes);
      ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
      OutputStream patchOut = compressor.createCompressorOutputStream(compression, byteOut);
      SearchResult result = null;
      int scan = 0;
      int len = 0;
      int position = 0;
      int lastScan = 0;
      int lastPos = 0;
      int lastOffset = 0;
      int oldScore = 0;
      int scsc = 0;
      byte[] db = new byte[newBytes.length + 1];
      byte[] eb = new byte[newBytes.length + 1];
      int dblen = 0;
      int eblen = 0;

      while (scan < newBytes.length) {
         oldScore = 0;
         scsc = scan += len;

         while (scan < newBytes.length) {
            result = SuffixSort.search(I, oldBytes, 0, newBytes, scan, 0, oldBytes.length);
            len = result.getLength();
            position = result.getPosition();

            while (scsc < scan + len) {
               if (scsc + lastOffset < oldBytes.length && oldBytes[scsc + lastOffset] == newBytes[scsc]) {
                  oldScore++;
               }

               scsc++;
            }

            if (len == oldScore && len != 0 || len > oldScore + 8) {
               break;
            }

            if (scan + lastOffset < oldBytes.length && oldBytes[scan + lastOffset] == newBytes[scan]) {
               oldScore--;
            }

            scan++;
         }

         if (len != oldScore || scan == newBytes.length) {
            int s = 0;
            int Sf = 0;
            int lenf = 0;
            int i = 0;

            while (lastScan + i < scan && lastPos + i < oldBytes.length) {
               if (oldBytes[lastPos + i] == newBytes[lastScan + i]) {
                  s++;
               }

               if (s * 2 - ++i > Sf * 2 - lenf) {
                  Sf = s;
                  lenf = i;
               }
            }

            int lenb = 0;
            if (scan < newBytes.length) {
               s = 0;
               int Sb = 0;

               for (int ix = 1; scan >= lastScan + ix && position >= ix; ix++) {
                  if (oldBytes[position - ix] == newBytes[scan - ix]) {
                     s++;
                  }

                  if (s * 2 - ix > Sb * 2 - lenb) {
                     Sb = s;
                     lenb = ix;
                  }
               }
            }

            if (lastScan + lenf > scan - lenb) {
               int overlap = lastScan + lenf - (scan - lenb);
               s = 0;
               int Ss = 0;
               int lens = 0;

               for (int ix = 0; ix < overlap; ix++) {
                  if (newBytes[lastScan + lenf - overlap + ix] == oldBytes[lastPos + lenf - overlap + ix]) {
                     s++;
                  }

                  if (newBytes[scan - lenb + ix] == oldBytes[position - lenb + ix]) {
                     s--;
                  }

                  if (s > Ss) {
                     Ss = s;
                     lens = ix + 1;
                  }
               }

               lenf += lens - overlap;
               lenb -= lens;
            }

            for (int ix = 0; ix < lenf; ix++) {
               db[dblen + ix] = (byte)(db[dblen + ix] | newBytes[lastScan + ix] - oldBytes[lastPos + ix]);
            }

            for (int ix = 0; ix < scan - lenb - (lastScan + lenf); ix++) {
               eb[eblen + ix] = newBytes[lastScan + lenf + ix];
            }

            dblen += lenf;
            eblen += scan - lenb - (lastScan + lenf);
            ControlBlock control = new ControlBlock();
            control.setDiffLength(lenf);
            control.setExtraLength(scan - lenb - (lastScan + lenf));
            control.setSeekLength(position - lenb - (lastPos + lenf));
            control.write(patchOut);
            lastScan = scan - lenb;
            lastPos = position - lenb;
            lastOffset = position - scan;
         }
      }

      patchOut.close();
      Header header = new Header();
      header.setControlLength(byteOut.size());
      patchOut = compressor.createCompressorOutputStream(compression, byteOut);
      patchOut.write(db);
      patchOut.close();
      header.setDiffLength(byteOut.size() - header.getControlLength());
      patchOut = compressor.createCompressorOutputStream(compression, byteOut);
      patchOut.write(eb);
      patchOut.close();
      header.setOutputLength(newBytes.length);
      header.write(out);
      out.write(byteOut.toByteArray());
   }
}
