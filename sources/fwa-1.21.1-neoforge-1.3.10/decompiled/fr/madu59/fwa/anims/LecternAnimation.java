package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.compat.mapatlases.MapAtlasesCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class LecternAnimation extends Animation {
   private static final BookModel bookModel = new BookModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.BOOK));
   private final float hash;
   private ResourceLocation textureId;
   private static final ResourceLocation BOOK_TEXTURE = ResourceLocation.tryParse("minecraft:textures/entity/enchanting_table_book.png");

   public LecternAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      this.updateModel();
      this.hash = position.hashCode();
   }

   @Override
   public double getAnimDuration() {
      return 5.0 / SettingsManager.LECTERN_SPEED.getValue();
   }

   @Override
   public double getLifeSpan() {
      return this.hasInfiniteAnimation() && this.newIsOpen ? Double.MAX_VALUE : this.getAnimDuration();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.LECTERN_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.LECTERN_STATE.getValue();
   }

   @Override
   public boolean hideOriginalBlock() {
      return false;
   }

   @Override
   public boolean hideOriginalBlockEntity() {
      return false;
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.HAS_BOOK, false);
   }

   @Override
   public boolean hasInfiniteAnimation() {
      return SettingsManager.LECTERN_INFINITE.getValue();
   }

   private double getAngle(double progress) {
      double startAngle = this.oldIsOpen ? 1.2 : 0.0;
      double endAngle = this.newIsOpen ? 1.2 : 0.0;
      return startAngle + (endAngle - startAngle) * progress;
   }

   private float getPageAngle(float defaultVal, double nowTick) {
      float time = (float)(nowTick - this.startTick);
      if (time <= this.getAnimDuration()) {
         return defaultVal;
      }

      float uniqueOffset = (this.hash + defaultVal * 67.0F) % 100.0F;
      time += uniqueOffset;
      float slowWave = (float)Math.sin(time * 0.1F) * 0.05F;
      float fastWave = (float)Math.sin(time * 0.25F) * 0.02F;
      return defaultVal + (slowWave + fastWave) / 2.0F;
   }

   @Override
   public void render(AnimationRenderingContext context) {
      if (!this.newIsOpen) {
         if (this.textureId == null) {
            if (ModCompat.isMapAtlasesLoaded()) {
               this.textureId = MapAtlasesCompat.resolveTexture(this.position);
            }

            if (this.textureId == null) {
               this.textureId = BOOK_TEXTURE;
            }
         }

         PoseStack poseStack = context.getPoseStack();
         double nowTick = context.getNowTick();
         Direction facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
         VertexConsumer buffer = this.getBuffer(context, RenderType.entityCutout(this.textureId));
         int light = this.getLight();
         this.animate(bookModel, nowTick);
         poseStack.translate(0.5F, 1.0625F, 0.5F);
         poseStack.mulPose(Axis.YP.rotationDegrees(-facing.getClockWise().toYRot()));
         poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
         poseStack.translate(0.0F, -0.125F, 0.0F);
         bookModel.renderToBuffer(poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
      }
   }

   public void animate(BookModel bookModel, double nowTick) {
      bookModel.setupAnim(
         0.0F,
         this.getPageAngle(0.1F, nowTick),
         this.getPageAngle(0.9F, nowTick),
         (float)this.getAngle(Curves.ease(this.getProgress(nowTick), this.getCurve()))
      );
   }
}
