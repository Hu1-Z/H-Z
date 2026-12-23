package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class TrophySystemRenderer implements BlockEntityRenderer<TrophySystemBlockEntity> {
   public static final int RENDER_DISTANCE = 50;

   public TrophySystemRenderer(Context ctx) {
   }

   public void render(TrophySystemBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
      ClientHandler.DISGUISED_BLOCK_RENDER_DELEGATE.tryRenderDelegate(be, partialTicks, pose, buffer, combinedLight, combinedOverlay);
      Entity target = be.getTarget();
      if (target != null) {
         VertexConsumer builder = buffer.getBuffer(RenderType.lines());
         Matrix4f positionMatrix = pose.last().pose();
         BlockPos pos = be.getBlockPos();
         ItemStack lens = be.getLensContainer().getItem(0);
         int r = 255;
         int g = 255;
         int b = 255;
         if (lens.has(DataComponents.DYED_COLOR)) {
            int color = ((DyedItemColor)lens.get(DataComponents.DYED_COLOR)).rgb();
            r = color >> 16 & 0xFF;
            g = color >> 8 & 0xFF;
            b = color & 0xFF;
         }

         builder.addVertex(positionMatrix, 0.5F, 0.75F, 0.5F).setColor(r, g, b, 255).setNormal(1.0F, 1.0F, 1.0F);
         builder.addVertex(positionMatrix, (float)(target.getX() - pos.getX()), (float)(target.getY() - pos.getY()), (float)(target.getZ() - pos.getZ()))
            .setColor(r, g, b, 255)
            .setNormal(1.0F, 1.0F, 1.0F);
      }
   }

   public boolean shouldRenderOffScreen(TrophySystemBlockEntity be) {
      return true;
   }

   public AABB getRenderBoundingBox(TrophySystemBlockEntity be) {
      return new AABB(be.getBlockPos()).inflate(50.0);
   }
}
