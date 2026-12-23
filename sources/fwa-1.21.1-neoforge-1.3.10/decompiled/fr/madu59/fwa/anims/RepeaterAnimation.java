package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Backport;
import fr.madu59.fwa.utils.Curves;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class RepeaterAnimation extends Animation {
   private RandomSource random;
   private BakedModel model;

   public RepeaterAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      this.random = RandomSource.create(this.defaultState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.defaultState);
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.REPEATER_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.REPEATER_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.REPEATER_STATE.getValue();
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.DELAY, 1);
   }

   private float getPosition(double nowTick, int newPos, int oldPos) {
      return (float)(oldPos + (newPos - oldPos) * Curves.ease(this.getProgress(nowTick), this.getCurve()));
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      Direction facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      int light = this.getLight();
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.defaultState, null, this.random), false, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.defaultState, dir, this.random), false, light);
      }

      float dx = this.getPosition(
         context.getNowTick(), (Integer)this.newState.getValue(BlockStateProperties.DELAY), (Integer)this.oldState.getValue(BlockStateProperties.DELAY)
      );
      dx = (dx - 1.0F) * 2.0F / 16.0F * facing.getAxisDirection().getStep();
      if (facing.getAxis() == Axis.X) {
         poseStack.translate(dx, 0.0F, 0.0F);
      } else {
         poseStack.translate(0.0F, 0.0F, dx);
      }

      this.renderFilteredQuads(poseStack, this.model.getQuads(this.defaultState, null, this.random), true, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.defaultState, dir, this.random), true, light);
      }
   }

   private void renderFilteredQuads(PoseStack poseStack, List<BakedQuad> quads, boolean wantTorch, int light) {
      Pose pose = poseStack.last().copy();

      for (BakedQuad quad : quads) {
         String path = quad.getSprite().contents().name().getPath();
         if ((
               path.contains("redstone_torch")
                  && (
                     Backport.getPos(quad, 0).x() > 0.3125F && Backport.getPos(quad, 0).x() < 0.6875F
                        || Backport.getPos(quad, 2).x() > 0.3125F && Backport.getPos(quad, 2).x() < 0.6875F
                  )
                  && (
                     Backport.getPos(quad, 0).z() > 0.3125F && Backport.getPos(quad, 0).z() < 0.6875F
                        || Backport.getPos(quad, 2).z() > 0.3125F && Backport.getPos(quad, 2).z() < 0.6875F
                  )
            )
            == wantTorch) {
            AnimationRenderer.renderQuad(pose, quad, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData());
         }
      }
   }
}
