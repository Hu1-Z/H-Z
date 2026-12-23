package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.compat.endremastered.EndRemasteredCompat;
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

public class EndPortalFrameAnimation extends Animation {
   private RandomSource random;
   private BakedModel model;
   private RandomSource eyeRandom;
   private BakedModel eyeModel;
   private BlockState eyeState;

   public EndPortalFrameAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      this.random = RandomSource.create(this.defaultState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.defaultState);
      this.eyeState = (BlockState)this.defaultState.setValue(BlockStateProperties.EYE, true);
      this.eyeRandom = RandomSource.create(this.eyeState.getSeed(this.position));
      this.eyeModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.eyeState);
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.END_PORTAL_FRAME_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.END_PORTAL_FRAME_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState states) {
      return SettingsManager.END_PORTAL_FRAME_STATE.getValue();
   }

   @Override
   public boolean hideOriginalBlock() {
      return this.newIsOpen;
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.EYE, false);
   }

   @Override
   public boolean hasInfiniteAnimation() {
      return SettingsManager.END_PORTAL_FRAME_INFINITE.getValue();
   }

   @Override
   public double getLifeSpan() {
      return this.hasInfiniteAnimation() && !this.newIsOpen ? Double.MAX_VALUE : this.getAnimDuration();
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      int light = this.getLight();
      if (this.newIsOpen) {
         AnimationRenderer.renderModel(
            poseStack.last().copy(), this.model, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData(), this.random, this.defaultState
         );
         poseStack.translate(0.0F, 0.25F - (float)Curves.ease(this.getProgress(context.getNowTick()), this.getCurve()) / 4.0F, 0.0F);
         if (ModCompat.isEndRemasteredLoaded()
            && EndRemasteredCompat.isEndRemasteredPortal(this.defaultState)
            && EndRemasteredCompat.renderEndPortalFrameAnimation(context, poseStack, this.position, light)) {
            return;
         }

         this.renderFilteredQuads(poseStack, this.eyeModel.getQuads(this.eyeState, null, this.eyeRandom), true, light, 1.0F, 1.0F, 1.0F, 1.0F);

         for (Direction dir : Direction.values()) {
            this.renderFilteredQuads(poseStack, this.eyeModel.getQuads(this.eyeState, dir, this.eyeRandom), true, light, 1.0F, 1.0F, 1.0F, 1.0F);
         }
      } else {
         float time = (float)(context.getNowTick() - this.startTick);
         float alpha = 0.1F + Math.abs((float)Math.sin(time * 0.07)) * 0.3F;
         this.renderFilteredQuads(poseStack, this.eyeModel.getQuads(this.eyeState, null, this.eyeRandom), true, light, 0.0F, 1.0F, 0.0F, alpha);

         for (Direction dir : Direction.values()) {
            this.renderFilteredQuads(poseStack, this.eyeModel.getQuads(this.eyeState, dir, this.eyeRandom), true, light, 0.0F, 1.0F, 0.0F, alpha);
         }
      }
   }

   private void renderFilteredQuads(PoseStack poseStack, List<BakedQuad> quads, boolean wantEye, int light, float r, float g, float b, float a) {
      Pose pose = poseStack.last().copy();

      for (BakedQuad quad : quads) {
         String path = quad.getSprite().contents().name().getPath();
         if (path.contains("eye") == wantEye) {
            AnimationRenderer.renderQuad(pose, quad, a, r, g, b, light, this.getAnimationBlockData());
         }
      }
   }
}
