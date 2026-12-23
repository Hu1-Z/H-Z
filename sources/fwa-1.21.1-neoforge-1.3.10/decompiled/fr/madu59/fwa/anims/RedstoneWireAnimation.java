package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class RedstoneWireAnimation extends Animation {
   private RandomSource random;
   private BakedModel model;
   private final float newR;
   private final float newG;
   private final float newB;
   private final float oldR;
   private final float oldG;
   private final float oldB;

   public RedstoneWireAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      int newColor = RedStoneWireBlock.getColorForPower((Integer)newState.getValue(BlockStateProperties.POWER));
      this.newR = (newColor >> 16 & 0xFF) / 255.0F;
      this.newG = (newColor >> 8 & 0xFF) / 255.0F;
      this.newB = (newColor & 0xFF) / 255.0F;
      int oldColor = RedStoneWireBlock.getColorForPower((Integer)oldState.getValue(BlockStateProperties.POWER));
      this.oldR = (oldColor >> 16 & 0xFF) / 255.0F;
      this.oldG = (oldColor >> 8 & 0xFF) / 255.0F;
      this.oldB = (oldColor & 0xFF) / 255.0F;
   }

   @Override
   public void updateModel() {
      this.random = RandomSource.create(this.defaultState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.defaultState);
   }

   @Override
   public double getAnimDuration() {
      return 3.0 / SettingsManager.REDSTONE_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.REDSTONE_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.REDSTONE_STATE.getValue();
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.POWER, 0);
   }

   private float[] getColor(double nowTick, float newR, float newG, float newB, float oldR, float oldG, float oldB) {
      double progress = Curves.ease(this.getProgress(nowTick), this.getCurve());
      return new float[]{(float)(oldR + (newR - oldR) * progress), (float)(oldG + (newG - oldG) * progress), (float)(oldB + (newB - oldB) * progress)};
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      int light = this.getLight();
      float[] color = this.getColor(context.getNowTick(), this.newR, this.newG, this.newB, this.oldR, this.oldG, this.oldB);
      AnimationRenderer.renderModel(
         poseStack.last().copy(), this.model, 1.0F, color[0], color[1], color[2], light, this.getAnimationBlockData(), this.random, this.defaultState
      );
   }
}
