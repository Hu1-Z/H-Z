package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Tilt;

public class DripleafAnimation extends Animation {
   private BakedModel model;
   private RandomSource random;

   public DripleafAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      this.random = RandomSource.create(this.newState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.newState);
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.DRIPLEAF_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.DRIPLEAF_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.DRIPLEAF_STATE.getValue();
   }

   private float getRotation(double nowTick, double newRot, double oldRot) {
      return (float)(oldRot - newRot - (oldRot - newRot) * Curves.ease(this.getProgress(nowTick), this.getCurve()));
   }

   private double getRotation(BlockState state) {
      switch ((Tilt)state.getValue(BlockStateProperties.TILT)) {
         case UNSTABLE:
            return 0.0;
         case PARTIAL:
            return 22.5;
         case FULL:
            return 45.0;
         default:
            return 0.0;
      }
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      int light = this.getLight();
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, null, this.random), false, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, dir, this.random), false, light);
      }

      float tiltAngle = this.getRotation(context.getNowTick(), this.getRotation(this.newState), this.getRotation(this.oldState));
      Direction facing = (Direction)this.newState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      poseStack.translate(0.5, 0.5, 0.5);
      float yRot = -facing.toYRot();
      poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
      poseStack.translate(-0.5, -0.5, -0.5);
      poseStack.translate(0.5, 0.9375, 0.0);
      poseStack.mulPose(Axis.XP.rotationDegrees(tiltAngle));
      poseStack.translate(-0.5, -0.9375, 0.0);
      poseStack.translate(0.5, 0.5, 0.5);
      poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
      poseStack.translate(-0.5, -0.5, -0.5);
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, null, this.random), true, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, dir, this.random), true, light);
      }
   }

   private void renderFilteredQuads(PoseStack poseStack, List<BakedQuad> quads, boolean wantLeaf, int light) {
      Pose pose = poseStack.last().copy();

      for (BakedQuad quad : quads) {
         String path = quad.getSprite().contents().name().getPath();
         if (!path.contains("_stem") == wantLeaf) {
            AnimationRenderer.renderQuad(pose, quad, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData());
         }
      }
   }
}
