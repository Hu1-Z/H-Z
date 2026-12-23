package dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class IndustrialFanRenderer extends KineticBlockEntityRenderer<IndustrialFanBE> {
   public IndustrialFanRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(IndustrialFanBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      Level level = be.getLevel();
      if (level != null) {
         Direction direction = (Direction)be.getBlockState().getValue(BlockStateProperties.FACING);
         VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());
         int lightOverall = LevelRenderer.getLightColor(level, be.getBlockPos());
         int lightInFront = LevelRenderer.getLightColor(level, be.getBlockPos().relative(direction));
         SuperByteBuffer cog = CachedBuffers.partialFacing(DesiresPartialModels.INDUSTRIAL_FAN_POWER, be.getBlockState(), direction.getOpposite());
         SuperByteBuffer fanInner = CachedBuffers.partialFacing(DesiresPartialModels.INDUSTRIAL_FAN_INNER, be.getBlockState(), direction.getOpposite());
         float time = AnimationTickHolder.getRenderTime(level);
         float speed = be.getSpeed() * 5.0F;
         if (speed > 0.0F) {
            speed = Mth.clamp(speed, 80.0F, 1280.0F);
         }

         if (speed < 0.0F) {
            speed = Mth.clamp(speed, -1280.0F, -80.0F);
         }

         float angle = time * speed * 3.0F / 10.0F % 360.0F;
         angle = angle / 180.0F * (float) Math.PI;
         standardKineticRotationTransform(cog, be, lightOverall).renderInto(ms, vb);
         kineticRotationTransform(fanInner, be, direction.getAxis(), angle, lightInFront).renderInto(ms, vb);
      }
   }
}
