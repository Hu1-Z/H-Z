package dev.rilith.swinginglanterns.client.render;

import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraWallLanterns;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainCache;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class AssemblyRenderBounds {
   private static volatile BiFunction<Object, BlockEntity, AABB> rendererBox = (renderer, entity) -> new AABB(entity.getBlockPos());

   private AssemblyRenderBounds() {
   }

   public static void setRendererBox(BiFunction<Object, BlockEntity, AABB> box) {
      if (box != null) {
         rendererBox = box;
      }
   }

   public static AABB assembly(BlockPos pos, int links) {
      int chain = Math.max(0, links);
      double swing = 0.5 + 0.25 * chain;
      return new AABB(pos).expandTowards(0.0, chain + 1.0, 0.0).inflate(swing, 0.5, swing);
   }

   public static int lanternLinks(BlockEntity entity) {
      if (entity instanceof SwingingLanternBlockEntity lantern) {
         return lantern.getRenderChainCount();
      } else {
         if (AuroraWallLanterns.isDriven(entity.getBlockState())) {
            return 0;
         }

         Level world = entity.getLevel();
         return world == null ? 0 : LanternChainHelper.countChainAbove(world, entity.getBlockPos());
      }
   }

   public static int addonLinks(BlockEntity entity) {
      return Math.max(0, ClientLanternChainCache.hungBodyLinks(entity.getBlockPos().asLong()));
   }

   public static AABB forAddonDelegate(Object wrappedRenderer, BlockEntity entity) {
      AABB swing = assembly(entity.getBlockPos(), addonLinks(entity));
      AABB own = rendererBox.apply(wrappedRenderer, entity);
      return own == null ? swing : own.minmax(swing);
   }

   public static AABB forBlockEntity(BlockEntity entity, AABB box) {
      if (entity != null && box != null) {
         BlockState state = entity.getBlockState();
         int links;
         if (entity instanceof SwingingLanternBlockEntity) {
            links = lanternLinks(entity);
         } else if (AddonRegistry.hasTypes() && AddonRegistry.typeFor(state) != null) {
            links = addonLinks(entity);
         } else {
            if (!LanternChainHelper.isSupportedHangingLantern(state)) {
               return box;
            }

            links = lanternLinks(entity);
         }

         return box.minmax(assembly(entity.getBlockPos(), links));
      } else {
         return box;
      }
   }
}
