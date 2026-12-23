package org.admany.taczt.platform.fabric.v21.client.gpu;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HashMap;

public final class IndexedGunGeometry {
   public final byte[] vertices;
   public final int[] indices;

   public IndexedGunGeometry(byte[] source) {
      if (source.length != 0 && source.length % 144 == 0) {
         int count = source.length / 36;
         ByteBuffer input = ByteBuffer.wrap(source).order(ByteOrder.nativeOrder());
         byte[] compact = new byte[source.length];
         int[] remap = new int[count];
         HashMap<ByteBuffer, Integer> unique = new HashMap<>();
         int size = 0;

         for (int i = 0; i < count; i++) {
            ByteBuffer key = input.slice(i * 36, 36).asReadOnlyBuffer();
            Integer existing = unique.get(key);
            if (existing == null) {
               existing = size++;
               unique.put(key, existing);
               System.arraycopy(source, i * 36, compact, existing * 36, 36);
            }

            remap[i] = existing;
         }

         this.vertices = Arrays.copyOf(compact, size * 36);
         this.indices = new int[count / 4 * 6];
         int out = 0;

         for (int i = 0; i < count; i += 4) {
            this.indices[out++] = remap[i];
            this.indices[out++] = remap[i + 1];
            this.indices[out++] = remap[i + 2];
            this.indices[out++] = remap[i + 2];
            this.indices[out++] = remap[i + 3];
            this.indices[out++] = remap[i];
         }
      } else {
         throw new IllegalArgumentException("Expected complete quads");
      }
   }
}
