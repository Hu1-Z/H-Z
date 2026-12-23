package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.madu59.fwa.rendering.AnimationBlockData;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class Animation {
   protected final BlockPos position;
   protected final double startTick;
   protected final boolean oldIsOpen;
   protected final boolean newIsOpen;
   protected final BlockState defaultState;
   protected final BlockState oldState;
   protected final BlockState newState;
   protected final RenderType renderType;
   protected double toRemoveTick = 0.0;
   protected int reverseCount = 0;
   protected boolean toRemove = false;
   protected boolean removalApproved = false;
   protected AABB boundingBox;
   protected int cachedLight = -1;
   protected boolean isOcclusionCulled = false;
   protected AnimationBlockData defaultAnimationBlockData;

   public Animation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      this.position = position;
      this.defaultState = this.getDefaultState(newState);
      this.startTick = startTick;
      this.oldIsOpen = oldIsOpen;
      this.newIsOpen = newIsOpen;
      this.oldState = oldState;
      this.newState = newState;
      this.renderType = this.getRenderType(newState);
      this.defaultAnimationBlockData = new AnimationBlockData(this.defaultState, position, this.getLight());
      this.updateBoundingBox();
      this.updateModel();
   }

   public void updateModel() {
   }

   public RenderType getRenderType(BlockState state) {
      RenderType renderType = ItemBlockRenderTypes.getChunkRenderType(state);
      return renderType == RenderType.translucent() ? RenderType.translucentMovingBlock() : RenderType.cutoutMipped();
   }

   public boolean isUnique() {
      return true;
   }

   public void markForRemoval() {
      this.toRemove = true;
   }

   public void approveRemoval(double nowTick) {
      this.toRemoveTick = nowTick;
      if (this.isForRemoval()) {
         this.removalApproved = true;
      }
   }

   public boolean isApprovedForRemoval(double nowTick) {
      return this.isForRemoval() && this.removalApproved && nowTick - this.toRemoveTick >= 0.5;
   }

   public boolean isForRemoval() {
      return this.toRemove;
   }

   public <T extends Enum<T>> T getCurve() {
      return (T)Curves.Classic.LINEAR;
   }

   public boolean isEnabled(BlockState state) {
      return true;
   }

   public boolean hasInfiniteAnimation() {
      return false;
   }

   public boolean hideOriginalBlock() {
      return true;
   }

   public boolean hideOriginalBlockEntity() {
      return true;
   }

   public BlockPos getPos() {
      return this.position;
   }

   public double getStartTick() {
      return this.startTick;
   }

   public boolean isFinished(double nowTick) {
      return nowTick - this.startTick >= this.getLifeSpan();
   }

   public double getAnimDuration() {
      return 0.0;
   }

   public double getLifeSpan() {
      return this.getAnimDuration();
   }

   public boolean needEndBatch() {
      return false;
   }

   public double getProgress(double nowTick) {
      double duration = this.getAnimDuration();
      return duration <= 0.0 ? 1.0 : Math.clamp((nowTick - this.startTick) / duration, 0.0, 1.0);
   }

   public void updateBoundingBox() {
      this.boundingBox = new AABB(this.position);
   }

   public AABB getBoundingBox() {
      return this.boundingBox;
   }

   protected BlockState getDefaultState(BlockState state) {
      return state;
   }

   public BlockState getDefaultState() {
      return this.defaultState;
   }

   public boolean isRendering() {
      return true;
   }

   public void tick(double nowTick) {
   }

   public void updateCache() {
      this.cachedLight = -1;
   }

   public void render(AnimationRenderingContext context) {
   }

   protected VertexConsumer getBuffer(AnimationRenderingContext context) {
      return context.getBufferSource().getBuffer(this.renderType);
   }

   protected VertexConsumer getBuffer(AnimationRenderingContext context, RenderType renderType) {
      return context.getBufferSource().getBuffer(renderType);
   }

   public int getLight() {
      if (this.cachedLight == -1) {
         this.cachedLight = this.getLight(this.position, this.newState);
      }

      return this.cachedLight;
   }

   public int getLight(BlockPos pos, BlockState state) {
      return LevelRenderer.getLightColor(Minecraft.getInstance().level, state, pos);
   }

   public int getLight(BlockPos pos) {
      return LevelRenderer.getLightColor(Minecraft.getInstance().level, pos);
   }

   public int getRelativeLight(Direction dir) {
      return this.getLight(this.position.relative(dir));
   }

   public boolean isOcclusionCulled() {
      return this.isOcclusionCulled;
   }

   public void setIsOcclusionCulled(boolean isOcclusionCulled) {
      this.isOcclusionCulled = isOcclusionCulled;
   }

   public AnimationBlockData getAnimationBlockData() {
      return this.defaultAnimationBlockData;
   }

   public void setReverseCount(int reverseCount) {
      this.reverseCount = reverseCount;
   }

   public int getReverseCount() {
      return this.reverseCount;
   }

   public double distanceToPlayer() {
      return this.boundingBox.distanceToSqr(Minecraft.getInstance().player.position());
   }

   public void clearModelCache() {
      this.updateModel();
   }
}
