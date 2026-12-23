package dev.lootchest.admin.client;

import dev.lootchest.admin.SoundPadCatalog;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.sound.sampled.AudioFormat;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.decoder.SampleBuffer;
import net.minecraft.Util;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.Sound.Type;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.LoopingAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.client.sounds.LoopingAudioStream.AudioStreamProvider;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.phys.Vec3;

final class FileSoundInstance extends PadSoundInstance {
   private final Path file;
   private final WeighedSoundEvents samples;

   FileSoundInstance(SoundPadCatalog.Clip var1, float var2, Vec3 var3, boolean var4) {
      super(var1.id(), var2, var3, var4);
      this.file = var1.file();
      this.sound = new Sound(var1.id(), ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Type.FILE, true, false, 16);
      this.samples = new WeighedSoundEvents(var1.id(), null);
      this.samples.addSound(this.sound);
   }

   @Override
   public WeighedSoundEvents resolve(SoundManager var1) {
      return this.samples;
   }

   @Override
   public CompletableFuture<AudioStream> getStream(SoundBufferLibrary var1, Sound var2, boolean var3) {
      return CompletableFuture.supplyAsync(
         () -> {
            try {
               InputStream var2x = Files.newInputStream(this.file, LinkOption.NOFOLLOW_LINKS);

               try {
                  AudioStreamProvider var3x = this.file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".mp3")
                     ? FileSoundInstance.Mp3Stream::new
                     : JOrbisAudioStream::new;
                  Object var4 = var3 ? new LoopingAudioStream(var3x, var2x) : var3x.create(var2x);
                  if (!this.isRelative() && var4.getFormat().getChannels() == 2) {
                     var4 = new FileSoundInstance.MonoStream((AudioStream)var4);
                  }

                  return PcmGainStream.apply((AudioStream)var4, this.gain);
               } catch (IOException | RuntimeException var5) {
                  var2x.close();
                  throw var5;
               }
            } catch (IOException var6) {
               throw new CompletionException(var6);
            }
         },
         Util.backgroundExecutor()
      );
   }

   private static final class MonoStream implements AudioStream {
      private final AudioStream stereo;
      private final AudioFormat format;
      private final ByteOrder order;

      MonoStream(AudioStream var1) {
         this.stereo = var1;
         AudioFormat var2 = var1.getFormat();
         this.format = new AudioFormat(var2.getSampleRate(), 16, 1, true, var2.isBigEndian());
         this.order = var2.isBigEndian() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
      }

      public AudioFormat getFormat() {
         return this.format;
      }

      public ByteBuffer read(int var1) throws IOException {
         ByteBuffer var2 = this.stereo.read(var1 * 2).order(this.order);
         ByteBuffer var3 = ByteBuffer.allocateDirect(var2.remaining() / 4 * 2).order(this.order);

         while (var2.remaining() >= 4) {
            var3.putShort((short)((var2.getShort() + var2.getShort()) / 2));
         }

         return var3.flip();
      }

      public void close() throws IOException {
         this.stereo.close();
      }
   }

   private static final class Mp3Stream implements AudioStream {
      private final Bitstream bits;
      private final Decoder decoder = new Decoder();
      private final AudioFormat format;
      private SampleBuffer frame;
      private int index;

      Mp3Stream(InputStream var1) throws IOException {
         this.bits = new Bitstream(var1);
         if (!this.nextFrame()) {
            throw new IOException("Empty MP3");
         }

         this.format = new AudioFormat(this.frame.getSampleFrequency(), 16, this.frame.getChannelCount(), true, ByteOrder.nativeOrder() == ByteOrder.BIG_ENDIAN);
      }

      private boolean nextFrame() throws IOException {
         try {
            Header var1 = this.bits.readFrame();
            if (var1 == null) {
               return false;
            }

            try {
               this.frame = (SampleBuffer)this.decoder.decodeFrame(var1, this.bits);
               this.index = 0;
               return true;
            } finally {
               this.bits.closeFrame();
            }
         } catch (JavaLayerException var7) {
            throw new IOException("Could not decode MP3", var7);
         }
      }

      public AudioFormat getFormat() {
         return this.format;
      }

      public ByteBuffer read(int var1) throws IOException {
         ByteBuffer var2 = ByteBuffer.allocateDirect(var1).order(ByteOrder.nativeOrder());
         int var3 = this.format.getFrameSize();

         while (var2.remaining() >= var3 && (this.index != this.frame.getBufferLength() || this.nextFrame())) {
            short[] var4 = this.frame.getBuffer();

            for (int var5 = 0; var5 < this.format.getChannels(); var5++) {
               var2.putShort(var4[this.index++]);
            }
         }

         return var2.flip();
      }

      public void close() throws IOException {
         try {
            this.bits.close();
         } catch (JavaLayerException var2) {
            throw new IOException("Could not close MP3", var2);
         }
      }
   }
}
