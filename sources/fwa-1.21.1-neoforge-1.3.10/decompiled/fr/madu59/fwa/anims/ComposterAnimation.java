package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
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

public class ComposterAnimation extends Animation {
   private RandomSource random;
   private BakedModel model;

   public ComposterAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.newState);
      this.random = RandomSource.create(this.newState.getSeed(this.position));
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.COMPOSTER_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.COMPOSTER_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.COMPOSTER_STATE.getValue();
   }

   private float getPosition(double nowTick, double newPos, double oldPos) {
      return (float)(oldPos - newPos - (oldPos - newPos) * Curves.ease(this.getProgress(nowTick), this.getCurve()));
   }

   private double getHeight(BlockState state) {
      return Math.min((((Integer)state.getValue(BlockStateProperties.LEVEL_COMPOSTER)).intValue() * 2.0 + 1.0) / 16.0, 0.9375);
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      int light = this.getLight();
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, null, this.random), false, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, dir, this.random), false, light);
      }

      float dy = this.getPosition(context.getNowTick(), this.getHeight(this.newState), this.getHeight(this.oldState));
      poseStack.translate(0.0F, dy, 0.0F);
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, null, this.random), true, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, dir, this.random), true, light);
      }
   }

   private void renderFilteredQuads(PoseStack poseStack, List<BakedQuad> quads, boolean wantCompost, int light) {
      Pose pose = poseStack.last().copy();

      for (BakedQuad quad : quads) {
         String path = quad.getSprite().contents().name().getPath();
         if ((path.endsWith("_compost") || path.contains("_ready")) == wantCompost) {
            AnimationRenderer.renderQuad(pose, quad, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData());
         }
      }
   }
}
