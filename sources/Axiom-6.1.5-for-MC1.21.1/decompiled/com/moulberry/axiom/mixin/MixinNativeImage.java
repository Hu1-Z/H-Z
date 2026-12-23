package com.moulberry.axiom.mixin;

import com.moulberry.axiom.hooks.NativeImageExt;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import net.minecraft.class_1011;
import org.lwjgl.stb.STBImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_1011.class)
public abstract class MixinNativeImage implements NativeImageExt {
   @Shadow
   protected abstract boolean method_24032(WritableByteChannel var1) throws IOException;

   @Override
   public byte[] axiom$asByteArray() {
      try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
         try (WritableByteChannel writableByteChannel = Channels.newChannel(byteArrayOutputStream)) {
            if (!this.method_24032(writableByteChannel)) {
               throw new IOException("Could not write image to byte array: " + STBImage.stbi_failure_reason());
            } else {
               return byteArrayOutputStream.toByteArray();
            }
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }
}
