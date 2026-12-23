package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.ChimesWindMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.cicada.chimes.client.renderer.BambooBERenderer", remap = false)
public abstract class ChimesBambooRendererMixin {
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringLarBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringBigBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringMedBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringSmaBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringLarBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringBigBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringMedBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart BamStringSmaBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringLarBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringBigBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringMedBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringSmaBoneUp;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringLarBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringBigBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringMedBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart CarvStringSmaBoneLo;
   @Shadow(remap = false)
   @Final
   private ModelPart BambooUpper;
   @Unique
   private ModelPart[] livingwind$parts;
   @Unique
   private float[] livingwind$x;
   @Unique
   private float[] livingwind$z;
   @Unique
   private boolean livingwind$applied;
   @Unique
   private boolean livingwind$handled;

   @Inject(
      method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$BambooBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
      at = @At("HEAD"),
      remap = false,
      require = 0
   )
   private void livingwind$begin(@Coerce Object be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
      this.livingwind$applied = false;
      this.livingwind$handled = false;
   }

   @Inject(
      method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$BambooBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V",
         remap = false
      ),
      remap = false,
      require = 0
   )
   private void livingwind$beforeDraw(@Coerce Object be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
      if (!this.livingwind$handled) {
         this.livingwind$handled = true;
         if (this.livingwind$parts == null) {
            this.livingwind$parts = new ModelPart[]{
               this.BamStringLarBoneUp,
               this.BamStringBigBoneUp,
               this.BamStringMedBoneUp,
               this.BamStringSmaBoneUp,
               this.BamStringLarBoneLo,
               this.BamStringBigBoneLo,
               this.BamStringMedBoneLo,
               this.BamStringSmaBoneLo,
               this.CarvStringLarBoneUp,
               this.CarvStringBigBoneUp,
               this.CarvStringMedBoneUp,
               this.CarvStringSmaBoneUp,
               this.CarvStringLarBoneLo,
               this.CarvStringBigBoneLo,
               this.CarvStringMedBoneLo,
               this.CarvStringSmaBoneLo
            };
            this.livingwind$x = new float[this.livingwind$parts.length];
            this.livingwind$z = new float[this.livingwind$parts.length];
         }

         this.livingwind$applied = ChimesWindMotion.apply(
            (BlockEntity)be, this.livingwind$parts, this.livingwind$x, this.livingwind$z, this.BambooUpper.yRot, ChimesWindMotion.Type.BAMBOO
         );
      }
   }

   @Inject(
      method = "render(Lcom/cicada/chimes/block/entity/WindChimeBE$BambooBE;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
      at = @At("TAIL"),
      remap = false,
      require = 0
   )
   private void livingwind$afterDraw(@Coerce Object be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
      if (this.livingwind$applied) {
         ChimesWindMotion.restore(this.livingwind$parts, this.livingwind$x, this.livingwind$z);
      }

      this.livingwind$applied = false;
   }
}
