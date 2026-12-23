package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.Diff;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.InvalidHeaderException;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.jbsdiff.Patch;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public final class BsdiffAdapter {
   private BsdiffAdapter() {
   }

   public static byte[] diff(byte[] oldBytes, byte[] newBytes) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(1024, newBytes.length / 4));

      try {
         Diff.diff(oldBytes, newBytes, out);
      } catch (InvalidHeaderException | IOException e) {
         throw new IOException("bsdiff failed: " + e.getMessage(), e);
      }

      return out.toByteArray();
   }

   public static byte[] patch(byte[] oldBytes, byte[] patch) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream(oldBytes.length + 1024);

      try {
         Patch.patch(oldBytes, patch, out);
      } catch (InvalidHeaderException | IOException e) {
         throw new IOException("bspatch failed: " + e.getMessage(), e);
      } catch (RuntimeException e) {
         throw new IOException("bspatch failed on a malformed patch: " + e, e);
      }

      return out.toByteArray();
   }
}
