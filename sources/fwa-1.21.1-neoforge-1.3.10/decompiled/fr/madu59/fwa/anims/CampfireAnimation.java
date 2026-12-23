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

public class CampfireAnimation extends Animation {
   private BlockState state;
   private BakedModel model;
   private RandomSource random;

   public CampfireAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      if (this.oldIsOpen) {
         this.state = this.oldState;
      } else {
         this.state = this.newState;
      }

      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.state);
      this.random = RandomSource.create(this.state.getSeed(this.position));
   }

   @Override
   public double getAnimDuration() {
      return 15.0 / SettingsManager.CAMPFIRE_SPEED.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.CAMPFIRE_STATE.getValue();
   }

   @Override
   public boolean hideOriginalBlockEntity() {
      return false;
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)Curves.Door.DEFAULT;
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.LIT, false);
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      int light = this.getLight();
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.state, null, this.random), false, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.state, dir, this.random), false, light);
      }

      float scaleY;
      if (this.newIsOpen) {
         scaleY = (float)(
            1.0 + 2.70158 * Math.pow(this.getProgress(context.getNowTick()) - 1.0, 3.0) + 1.70158 * Math.pow(this.getProgress(context.getNowTick()) - 1.0, 2.0)
         );
      } else {
         scaleY = 1.0F - (float)Curves.ease(this.getProgress(context.getNowTick()), Curves.Door.DEFAULT);
      }

      float scaleXZ = Math.min(1.0F, scaleY);
      poseStack.translate(0.5F, 0.0625F, 0.5F);
      poseStack.scale(scaleXZ, scaleY, scaleXZ);
      poseStack.translate(-0.5F, -0.0625F, -0.5F);
      this.renderFilteredQuads(poseStack, this.model.getQuads(this.state, null, this.random), true, light);

      for (Direction dir : Direction.values()) {
         this.renderFilteredQuads(poseStack, this.model.getQuads(this.state, dir, this.random), true, light);
      }
   }

   private void renderFilteredQuads(PoseStack poseStack, List<BakedQuad> quads, boolean wantFire, int light) {
      Pose pose = poseStack.last().copy();

      for (BakedQuad quad : quads) {
         String path = quad.getSprite().contents().name().getPath();
         if (path.contains("fire_fire") == wantFire) {
            AnimationRenderer.renderQuad(pose, quad, 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData());
         }
      }
   }
}
