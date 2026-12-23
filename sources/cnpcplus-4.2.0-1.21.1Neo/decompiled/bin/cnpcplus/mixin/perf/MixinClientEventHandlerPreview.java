package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.BlueprintPreviewCache;
import bin.cnpcplus.perf.client.RenderResourceCaches;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.client.ClientEventHandler;
import noppes.npcs.schematics.SchematicWrapper;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class MixinClientEventHandlerPreview {
   @Inject(
      method = "onRenderTick(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void cnpcplus$bakedPreview(PoseStack matrixStack, BlockPos rpos, BlockEntity te, CallbackInfo ci) {
      if (RenderResourceCaches.blueprintCacheEnabled) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null) {
            ci.cancel();
         } else if (rpos != null && rpos != BlockPos.ZERO) {
            if (rpos.distSqr(player.blockPosition()) > 1000000.0) {
               ci.cancel();
            } else if (te instanceof TileBuilder tile) {
               SchematicWrapper schem = tile.getSchematic();
               if (schem == null) {
                  ci.cancel();
               } else {
                  try {
                     BlueprintPreviewCache.render(matrixStack, tile, schem);
                     ci.cancel();
                  } catch (RuntimeException e) {
                     RenderResourceCaches.blueprintCacheEnabled = false;
                     BlueprintPreviewCache.discard();
                     LogManager.getLogger("CNPCOptimization").error("Preview cache disabled after render error; using original CNPC renderer", e);
                  }
               }
            } else {
               ci.cancel();
            }
         } else {
            ci.cancel();
         }
      }
   }
}
