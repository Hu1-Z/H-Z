package dev.acoustics.client;

import com.mojang.blaze3d.audio.SoundBuffer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.CompletionException;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

public final class Mono {
   private Mono() {
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static SoundBuffer decode(ResourceProvider var0, ResourceLocation var1) {
      try {
         Throwable var2 = null;
         Object var3 = null;

         try {
            InputStream var4 = var0.open(var1);

            SoundBuffer var28;
            label295: {
               try {
                  JOrbisAudioStream var5 = new JOrbisAudioStream(var4);

                  try {
                     AudioFormat var6 = var5.getFormat();
                     ByteBuffer var7 = var5.readAll().order(ByteOrder.LITTLE_ENDIAN);
                     if (var6.getChannels() == 1) {
                        var28 = new SoundBuffer(var7, var6);
                        break label295;
                     }

                     int var8 = var6.getChannels();
                     ByteBuffer var9 = ByteBuffer.allocateDirect(var7.remaining() / var8).order(ByteOrder.LITTLE_ENDIAN);

                     while (var7.remaining() >= 2 * var8) {
                        short var10 = 0;

                        for (int var11 = 0; var11 < var8; var11++) {
                           var10 += var7.getShort();
                        }

                        var9.putShort((short)(var10 / var8));
                     }

                     var28 = new SoundBuffer(var9.flip(), new AudioFormat(var6.getSampleRate(), 16, 1, true, false));
                  } finally {
                     if (var5 != null) {
                        var5.close();
                     }
                  }
               } catch (Throwable var25) {
                  if (var2 == null) {
                     var2 = var25;
                  } else if (var2 != var25) {
                     var2.addSuppressed(var25);
                  }

                  if (var4 != null) {
                     var4.close();
                  }

                  throw var2;
               }

               if (var4 != null) {
                  var4.close();
               }

               return var28;
            }

            if (var4 != null) {
               var4.close();
            }

            return var28;
         } catch (Throwable var26) {
            if (var2 == null) {
               var2 = var26;
            } else if (var2 != var26) {
               var2.addSuppressed(var26);
            }

            throw var2;
         }
      } catch (IOException var27) {
         throw new CompletionException(var27);
      }
   }
}
