package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.compat.scholar.ScholarCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class ChiseledBookShelfAnimation extends Animation {
   int slot;
   boolean isAdding;
   private final ResourceLocation atlasId = ResourceLocation.tryParse("minecraft:textures/atlas/blocks.png");
   private final ResourceLocation textureId = ResourceLocation.tryParse("minecraft:block/chiseled_bookshelf_occupied");

   public ChiseledBookShelfAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      this.slot = 0;

      for (BooleanProperty prop : ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES) {
         if (this.defaultState.getValue(prop) != oldState.getValue(prop)) {
            this.isAdding = (Boolean)this.defaultState.getValue(prop);
            break;
         }

         this.slot++;
      }
   }

   @Override
   public double getAnimDuration() {
      return 5.0 / SettingsManager.CHISELED_BOOKSHELF_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.CHISELED_BOOKSHELF_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.CHISELED_BOOKSHELF_STATE.getValue();
   }

   @Override
   public boolean isUnique() {
      return false;
   }

   @Override
   public boolean hideOriginalBlock() {
      return false;
   }

   private float getDistance(double nowTick) {
      float max = 0.1875F;
      float min = 0.0625F;
      float progress = (float)Curves.ease(this.getProgress(nowTick), this.getCurve());
      return this.isAdding ? min + (max - min) * progress : max - (max - min) * progress;
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      Minecraft client = Minecraft.getInstance();
      List<TextureAtlasSprite> sprites;
      List<Integer> colors;
      if (ModCompat.isScholarLoaded()) {
         sprites = List.of(
            (TextureAtlasSprite)client.getTextureAtlas(this.atlasId).apply(this.textureId),
            (TextureAtlasSprite)client.getTextureAtlas(this.atlasId).apply(ScholarCompat.BOOKS_TEXTURE)
         );
         if (this.isAdding) {
            colors = List.of(-1, Minecraft.getInstance().getBlockColors().getColor(this.defaultState, Minecraft.getInstance().level, this.position, this.slot));
         } else {
            colors = List.of(-1, ScholarCompat.getColor(ScholarCompat.getBookshelfItemStack(this.position, this.slot), this.defaultState, this.slot));
         }
      } else {
         sprites = List.of((TextureAtlasSprite)client.getTextureAtlas(this.atlasId).apply(this.textureId));
         colors = List.of(-1);
      }

      Direction facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      Pose entry = poseStack.last();
      float w = 0.25F;
      float h = this.slot != 0 && this.slot != 4 ? 0.375F : 0.3125F;
      float d = 0.33333334F;
      float y = this.slot > 2 ? 0.25F : 0.75F;
      float x = 0.1875F + this.slot % 3 * 5.0F / 16.0F;
      float z = this.getDistance(context.getNowTick());
      if (facing == Direction.EAST) {
         x = 1.0F - x;
         z = 1.0F - z;
      }

      if (facing == Direction.SOUTH || facing == Direction.NORTH) {
         float temp = z;
         z = x;
         x = temp;
         if (facing == Direction.NORTH) {
            z = 1.0F - z;
         }

         if (facing == Direction.SOUTH) {
            x = 1.0F - x;
         }
      }

      poseStack.translate(z, y, x);
      poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
      poseStack.translate(-w / 2.0F, -0.1875F, -d / 2.0F);
      float u1 = 0.0625F + this.slot % 3 * 5.0F / 16.0F;
      float u2 = u1 + w;
      float v1 = 1.0F - (y - 0.1875F + h);
      float v2 = v1 + h;
      int light = this.getRelativeLight(facing);
      VertexConsumer buffer = this.getBuffer(context, RenderType.cutoutMipped());

      for (int i = 0; i < sprites.size(); i++) {
         TextureAtlasSprite sprite = sprites.get(i);
         int color = colors.get(i);
         int r = 255;
         int g = 255;
         int b = 255;
         if (color != -1) {
            r = color >> 16 & 0xFF;
            g = color >> 8 & 0xFF;
            b = color & 0xFF;
         }

         this.writeQuad(entry, buffer, 0.0F, 0.0F, d, 0.0F, h, d, w, h, d, w, 0.0F, d, u1, v1, u2, v2, light, 0.0F, 0.0F, -1.0F, sprite, r, g, b);
         this.writeQuad(entry, buffer, w, 0.0F, 0.0F, w, h, 0.0F, 0.0F, h, 0.0F, 0.0F, 0.0F, 0.0F, u1, v1, u2, v2, light, 0.0F, 0.0F, 1.0F, sprite, r, g, b);
         this.writeQuad(entry, buffer, 0.0F, h, d, 0.0F, h, 0.0F, w, h, 0.0F, w, h, d, u1, v1, u2, v2, light, 0.0F, -1.0F, 0.0F, sprite, r, g, b);
         this.writeQuad(entry, buffer, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, d, w, 0.0F, d, w, 0.0F, 0.0F, u1, v1, u2, v2, light, 0.0F, 1.0F, 0.0F, sprite, r, g, b);
         this.writeQuad(entry, buffer, w, 0.0F, d, w, h, d, w, h, 0.0F, w, 0.0F, 0.0F, u1, v1, u2, v2, light, -1.0F, 0.0F, 0.0F, sprite, r, g, b);
         this.writeQuad(entry, buffer, 0.0F, 0.0F, 0.0F, 0.0F, h, 0.0F, 0.0F, h, d, 0.0F, 0.0F, d, u1, v1, u2, v2, light, 1.0F, 0.0F, 0.0F, sprite, r, g, b);
      }
   }

   private void writeQuad(
      Pose pose,
      VertexConsumer buffer,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4,
      float uMin,
      float vMin,
      float uMax,
      float vMax,
      int light,
      float nx,
      float ny,
      float nz,
      TextureAtlasSprite sprite,
      int r,
      int g,
      int b
   ) {
      uMin = sprite.getU(uMin);
      uMax = sprite.getU(uMax);
      vMin = sprite.getV(vMin);
      vMax = sprite.getV(vMax);
      float shade = AnimationRenderer.getShade(nx, ny, nz, pose);
      r = (int)(r * shade);
      g = (int)(g * shade);
      b = (int)(b * shade);
      this.vertex(pose, buffer, x1, y1, z1, uMin, vMax, light, nx, ny, nz, r, g, b);
      this.vertex(pose, buffer, x4, y4, z4, uMax, vMax, light, nx, ny, nz, r, g, b);
      this.vertex(pose, buffer, x3, y3, z3, uMax, vMin, light, nx, ny, nz, r, g, b);
      this.vertex(pose, buffer, x2, y2, z2, uMin, vMin, light, nx, ny, nz, r, g, b);
   }

   private void vertex(
      Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v, int light, float nx, float ny, float nz, int r, int g, int b
   ) {
      buffer.addVertex(pose, x, y, z).setColor(r, g, b, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
   }
}
