package dev.rilith.swinginglanterns.neoforge.client;

import dev.rilith.swinginglanterns.client.render.AssemblyRenderBounds;
import dev.rilith.swinginglanterns.client.render.SwingingLanternRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

public class NeoForgeSwingingLanternRenderer extends SwingingLanternRenderer {
   public NeoForgeSwingingLanternRenderer(Context context) {
      super(context);
   }

   public AABB getRenderBoundingBox(BlockEntity blockEntity) {
      return AssemblyRenderBounds.assembly(blockEntity.getBlockPos(), AssemblyRenderBounds.lanternLinks(blockEntity));
   }
}
