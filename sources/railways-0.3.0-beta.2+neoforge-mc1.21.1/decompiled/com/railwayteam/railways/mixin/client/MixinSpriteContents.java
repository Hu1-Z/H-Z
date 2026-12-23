package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.railwayteam.railways.content.custom_tracks.phantom.PhantomSpriteManager;
import com.railwayteam.railways.mixin_interfaces.AnimatedTextureDuck;
import com.railwayteam.railways.mixin_interfaces.IPotentiallyInvisibleSpriteContents;
import java.lang.reflect.Field;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteContents.class)
public abstract class MixinSpriteContents implements IPotentiallyInvisibleSpriteContents {
   @Unique
   private boolean railways$visible = true;
   @Unique
   private boolean railways$shouldDoInvisibility = false;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void railways$onInit(ResourceLocation name, FrameSize frameSize, NativeImage originalImage, ResourceMetadata metadata, CallbackInfo ci) {
      if (PhantomSpriteManager.register((SpriteContents)this)) {
         this.railways$shouldDoInvisibility = true;
      }
   }

   @Override
   public void railways$uploadFrame(boolean visible) {
      this.railways$visible = visible;
      this.railways$shouldDoInvisibility = true;

      try {
         Field f = SpriteContents.class.getDeclaredField("animatedTexture");
         f.setAccessible(true);
         Object anim = f.get(this);
         if (anim != null) {
            ((AnimatedTextureDuck)anim).railways$uploadWithVisibility();
         }
      } catch (ReflectiveOperationException var4) {
      }
   }

   @Override
   public boolean railways$shouldDoInvisibility() {
      return this.railways$shouldDoInvisibility;
   }

   @Override
   public boolean railways$isVisible() {
      return this.railways$visible || !this.railways$shouldDoInvisibility;
   }

   @Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$AnimatedTexture")
   public abstract static class MixinAnimatedTexture implements AnimatedTextureDuck {
      @Shadow(aliases = {"this$0", "field_28469", "f_uqrdoixj"})
      @Final
      private SpriteContents field_28469;
      @Unique
      private int railways$uploadX = 0;
      @Unique
      private int railways$uploadY = 0;

      @Shadow
      abstract void uploadFrame(int var1, int var2, int var3);

      @Inject(method = "uploadFirstFrame", at = @At("HEAD"))
      private void railways$onUploadFirstFrame(int x, int y, CallbackInfo ci) {
         this.railways$uploadX = x;
         this.railways$uploadY = y;
      }

      @ModifyVariable(method = "uploadFrame", argsOnly = true, ordinal = 2, at = @At("LOAD"))
      private int railways$modifyFrameIndex(int frameIndex) {
         if (!((IPotentiallyInvisibleSpriteContents)this.field_28469).railways$shouldDoInvisibility()) {
            return frameIndex;
         } else {
            return ((IPotentiallyInvisibleSpriteContents)this.field_28469).railways$isVisible() ? 0 : 1;
         }
      }

      @Override
      public void railways$uploadWithVisibility() {
         if (((IPotentiallyInvisibleSpriteContents)this.field_28469).railways$shouldDoInvisibility()) {
            this.uploadFrame(this.railways$uploadX, this.railways$uploadY, ((IPotentiallyInvisibleSpriteContents)this.field_28469).railways$isVisible() ? 0 : 1);
         }
      }
   }
}
