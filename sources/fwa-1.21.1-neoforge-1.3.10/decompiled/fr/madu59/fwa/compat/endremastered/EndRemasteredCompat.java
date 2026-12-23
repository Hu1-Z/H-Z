package fr.madu59.fwa.compat.endremastered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.teamremastered.endrem.block.AncientPortalFrame;
import com.teamremastered.endrem.block.AncientPortalFrameEntity;
import com.teamremastered.endrem.client.AncientPortalRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class EndRemasteredCompat {
   public static boolean isEndRemasteredPortal(BlockState state) {
      return state.getBlock() instanceof AncientPortalFrame;
   }

   public static boolean renderEndPortalFrameAnimation(AnimationRenderingContext context, PoseStack poseStack, BlockPos position, int light) {
      Level level = Minecraft.getInstance().level;
      if (level != null && level.getBlockEntity(position) instanceof AncientPortalFrameEntity portal) {
         BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
         if (dispatcher.getRenderer(portal) instanceof AncientPortalRenderer renderer) {
            renderer.render(portal, (float)context.getNowTick(), poseStack, context.getBufferSource(), light, OverlayTexture.NO_OVERLAY);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
