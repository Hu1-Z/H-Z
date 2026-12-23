package com.railwayteam.railways.mixin.client;

import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHelper;
import java.util.Set;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SuperGlueSelectionHandler.class, remap = false)
public class MixinSuperGlueSelectionHandler {
   @Shadow
   private BlockPos hoveredPos;
   @Shadow
   private Object clusterOutlineSlot;
   @Shadow
   private int clusterCooldown;
   private static final int CONTROL_HIGHLIGHT = 4308422;

   @Inject(method = "tick", at = @At(value = "RETURN", ordinal = 4))
   private void controlHighlightsGlueReturn(CallbackInfo ci) {
      this.controlHighlightsGlue();
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void controlHighlightsGlueTail(CallbackInfo ci) {
      this.controlHighlightsGlue();
   }

   private void controlHighlightsGlue() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.options.keySprint.isDown()) {
         Set<BlockPos> cluster = SuperGlueSelectionHelper.searchGlueGroup(mc.level, this.hoveredPos, this.hoveredPos, true);
         if (cluster != null) {
            Outliner.getInstance()
               .showCluster(this.clusterOutlineSlot, cluster)
               .colored(4308422)
               .withFaceTextures(AllSpecialTextures.GLUE, AllSpecialTextures.HIGHLIGHT_CHECKERED)
               .disableLineNormals()
               .lineWidth(0.041666668F);
            this.clusterCooldown = 10;
         }
      }
   }
}
