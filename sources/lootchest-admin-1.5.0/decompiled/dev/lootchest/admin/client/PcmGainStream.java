package dev.lootchest.admin.client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;

final class PcmGainStream implements AudioStream {
   private final AudioStream source;
   private final float gain;
   private final ByteOrder order;

   private PcmGainStream(AudioStream var1, float var2) {
      this.source = var1;
      this.gain = var2;
      this.order = var1.getFormat().isBigEndian() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
   }

   static AudioStream apply(AudioStream var0, float var1) {
      return var1 > 1.0F ? new PcmGainStream(var0, var1) : var0;
   }

   public AudioFormat getFormat() {
      return this.source.getFormat();
   }

   public ByteBuffer read(int var1) throws IOException {
      ByteBuffer var2 = this.source.read(var1).order(this.order);
      if (var2.isReadOnly()) {
         ByteBuffer var3 = ByteBuffer.allocateDirect(var2.remaining()).order(this.order);
         var2 = var3.put(var2).flip();
      }

      for (int var5 = var2.position(); var5 + 1 < var2.limit(); var5 += 2) {
         int var4 = Math.round(var2.getShort(var5) * this.gain);
         var2.putShort(var5, (short)Math.clamp(var4, -32768, 32767));
      }

      return var2;
   }

   public void close() throws IOException {
      this.source.close();
   }
}
