package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.CompressorStreamFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Patch {
   public static void patch(byte[] old, byte[] patch, OutputStream out) throws CompressorException, InvalidHeaderException, IOException {
      InputStream headerIn = new ByteArrayInputStream(patch);
      Header header = new Header(headerIn);
      headerIn.close();
      InputStream controlIn = new ByteArrayInputStream(patch);
      InputStream dataIn = new ByteArrayInputStream(patch);
      InputStream extraIn = new ByteArrayInputStream(patch);

      try {
         controlIn.skip(32L);
         dataIn.skip(32 + header.getControlLength());
         extraIn.skip(32 + header.getControlLength() + header.getDiffLength());
         CompressorStreamFactory compressor = new CompressorStreamFactory();
         controlIn = compressor.createCompressorInputStream(controlIn);
         dataIn = compressor.createCompressorInputStream(dataIn);
         extraIn = compressor.createCompressorInputStream(extraIn);
         int newPointer = 0;
         int oldPointer = 0;
         byte[] output = new byte[header.getOutputLength()];

         while (newPointer < output.length) {
            ControlBlock control = new ControlBlock(controlIn);
            read(dataIn, output, newPointer, control.getDiffLength());

            for (int i = 0; i < control.getDiffLength(); i++) {
               if (oldPointer + i >= 0 && oldPointer + i < old.length) {
                  output[newPointer + i] = (byte)(output[newPointer + i] + old[oldPointer + i]);
               }
            }

            newPointer += control.getDiffLength();
            oldPointer += control.getDiffLength();
            read(extraIn, output, newPointer, control.getExtraLength());
            newPointer += control.getExtraLength();
            oldPointer += control.getSeekLength();
         }

         out.write(output);
      } finally {
         controlIn.close();
         dataIn.close();
         extraIn.close();
      }
   }

   private static void read(InputStream in, byte[] dest, int off, int len) throws IOException {
      if (len != 0) {
         int read = in.read(dest, off, len);
         if (read < len) {
            throw new IOException("Corrupt patch; bytes expected = " + len + " bytes read = " + read);
         }
      }
   }
}
