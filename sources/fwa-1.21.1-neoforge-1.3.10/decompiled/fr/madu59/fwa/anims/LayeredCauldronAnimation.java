package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.mixin.GetContentHeightInvoker;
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
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.LavaCauldronBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

public class LayeredCauldronAnimation extends Animation {
   private BlockState oldBlockState;
   private BlockState newBlockState;
   private boolean isInverted;
   private RandomSource random;
   private BakedModel model;

   public LayeredCauldronAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      if (this.newState.getBlock() instanceof CauldronBlock) {
         this.newBlockState = this.oldState;
         this.oldBlockState = this.newState;
         this.isInverted = true;
      } else {
         this.newBlockState = this.newState;
         this.oldBlockState = this.oldState;
         this.isInverted = false;
      }

      this.random = RandomSource.create(this.newBlockState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.newBlockState);
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.CAULDRON_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.CAULDRON_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.CAULDRON_STATE.getValue() && !ModCompat.isAmendmentsLoaded();
   }

   private float getPosition(double nowTick, double newPos, double oldPos) {
      return this.isInverted
         ? (float)((oldPos - newPos) * Curves.ease(this.getProgress(nowTick), this.getCurve()))
         : (float)(oldPos - newPos - (oldPos - newPos) * Curves.ease(this.getProgress(nowTick), this.getCurve()));
   }

   private double getHeight(BlockState state) {
      if (state == null) {
         return 0.25;
      } else if (state.getBlock() instanceof LayeredCauldronBlock) {
         return ((GetContentHeightInvoker)state.getBlock()).fwa$getContentHeight(state);
      } else {
         return state.getBlock() instanceof LavaCauldronBlock ? 0.9375 : 0.25;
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

      float dy = this.getPosition(context.getNowTick(), this.getHeight(this.newBlockState), this.getHeight(this.oldBlockState));
      poseStack.translate(0.0F, dy, 0.0F);
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, null, this.random), true, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.newState, dir, this.random), true, light);
      }
   }

   private void renderFilteredQuads(PoseStack poseStack, List<BakedQuad> quads, boolean wantLiquid, int light) {
      Pose pose = poseStack.last().copy();

      for (BakedQuad quad : quads) {
         String path = quad.getSprite().contents().name().getPath();
         String last = path.split("/")[path.split("/").length - 1];
         if ((path.contains("cauldron") && !last.contains("liquid") && !last.contains("water")) != wantLiquid) {
            float r = 1.0F;
            float g = 1.0F;
            float b = 1.0F;
            if (quad.isTinted()) {
               int color = Minecraft.getInstance()
                  .getBlockColors()
                  .getColor(this.newBlockState, Minecraft.getInstance().level, this.position, quad.getTintIndex());
               if (color != -1) {
                  r = (color >> 16 & 0xFF) / 255.0F;
                  g = (color >> 8 & 0xFF) / 255.0F;
                  b = (color & 0xFF) / 255.0F;
               }
            }

            AnimationRenderer.renderQuad(pose, quad, 1.0F, r, g, b, light, this.getAnimationBlockData());
         }
      }
   }
}
