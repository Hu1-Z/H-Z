package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.geforcemods.securitycraft.blockentities.BlockPocketManagerBlockEntity;
import net.geforcemods.securitycraft.blocks.BlockPocketManagerBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.phys.AABB;

public class BlockPocketManagerRenderer implements BlockEntityRenderer<BlockPocketManagerBlockEntity> {
   public static final int RENDER_DISTANCE = 100;

   public BlockPocketManagerRenderer(Context ctx) {
   }

   public void render(BlockPocketManagerBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
      if (be.showsOutline() && be.isOwnedBy(Minecraft.getInstance().player)) {
         Direction facing = (Direction)be.getBlockState().getValue(BlockPocketManagerBlock.FACING);
         int offset = facing != Direction.NORTH && facing != Direction.EAST ? be.getAutoBuildOffset() : -be.getAutoBuildOffset();
         int size = be.getSize();
         int half = (size - 1) / 2;
         int leftX = -half + offset;
         int rightX = half + 1 + offset;
         int frontZ = facing != Direction.NORTH && facing != Direction.WEST ? 1 : 0;
         int backZ = facing != Direction.NORTH && facing != Direction.WEST ? 1 - size : size;
         int packedColor = be.getColor();
         float r = ARGB32.red(packedColor) / 255.0F;
         float g = ARGB32.green(packedColor) / 255.0F;
         float b = ARGB32.blue(packedColor) / 255.0F;
         if (facing == Direction.EAST || facing == Direction.WEST) {
            leftX = frontZ;
            rightX = backZ;
            frontZ = -half + offset;
            backZ = half + 1 + offset;
         }

         LevelRenderer.renderLineBox(pose, buffer.getBuffer(RenderType.lines()), leftX, 0.0, frontZ, rightX, size, backZ, r, g, b, 1.0F);
      }
   }

   public boolean shouldRenderOffScreen(BlockPocketManagerBlockEntity be) {
      return be.showsOutline();
   }

   public AABB getRenderBoundingBox(BlockPocketManagerBlockEntity be) {
      return new AABB(be.getBlockPos()).inflate(100.0);
   }
}
