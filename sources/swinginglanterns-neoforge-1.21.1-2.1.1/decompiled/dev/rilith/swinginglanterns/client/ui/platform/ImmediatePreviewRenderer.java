package dev.rilith.swinginglanterns.client.ui.platform;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewBlock;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewFrame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ImmediatePreviewRenderer {
   private static final Quaternionf TURN = new Quaternionf().rotationY((float) Math.PI).rotateZ((float) Math.PI);
   private static final float PREVIEW_Z = 100.0F;
   private final Minecraft minecraft;
   private BlockRenderDispatcher blocks;
   private final Matrix4f partPose = new Matrix4f();
   private final Matrix3f partNormal = new Matrix3f();
   private final Vector3f normalScale = new Vector3f();
   private final YarnLegacyPreviewBlockEntities blockEntities = new YarnLegacyPreviewBlockEntities();

   public ImmediatePreviewRenderer(Minecraft minecraft) {
      this.minecraft = minecraft;
   }

   public void draw(GuiGraphics context, PreviewFrame frame, int x0, int y0, int x1, int y1) {
      PreviewFrame.Health health = frame.health();
      if (!health.backendFailed() && frame.count() != 0 && frame.scale() > 0.0F) {
         BufferSource consumers = context.bufferSource();
         PoseStack matrices = context.pose();
         boolean scissored = false;
         boolean pushed = false;

         try {
            context.flush();
            context.enableScissor(x0, y0, x1, y1);
            scissored = true;
            matrices.pushPose();
            pushed = true;
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(true);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
            RenderSystem.clear(256, Minecraft.ON_OSX);
            Lighting.setupForEntityInInventory();
            Pose base = matrices.last();
            base.pose().identity();
            base.normal().identity();
            matrices.translate(frame.originX(), frame.originY(), 100.0F);
            float s = frame.scale();
            base.pose().scale(s, s, -s);
            matrices.mulPose(TURN);
            GuiItemNormals.base(base.normal());
            int tint = tintOf(frame);
            if (tint != -1 && this.emit(frame, matrices, consumers, true)) {
               RenderSystem.setShaderColor(red(tint), green(tint), blue(tint), 1.0F);
               consumers.endBatch();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }

            this.emit(frame, matrices, consumers, false);
            consumers.endBatch();
         } catch (RuntimeException | LinkageError failure) {
            if (health.markBackendFailed()) {
               SwingingLanterns.LOGGER.warn("Settings preview could not be drawn and is turned off for this screen", failure);
            }
         } finally {
            restore(context, matrices, pushed, scissored);
         }
      }
   }

   private static void restore(GuiGraphics context, PoseStack matrices, boolean pushed, boolean scissored) {
      try {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         if (pushed) {
            matrices.popPose();
         }

         if (scissored) {
            RenderSystem.depthMask(true);
            RenderSystem.clear(256, Minecraft.ON_OSX);
         }

         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.enableDepthTest();
         Lighting.setupFor3DItems();
         if (scissored) {
            context.disableScissor();
         }
      } catch (RuntimeException | LinkageError failure) {
         SwingingLanterns.LOGGER.warn("Settings preview: the screen's draw state could not be restored", failure);
      }
   }

   private boolean emit(PreviewFrame frame, PoseStack matrices, BufferSource consumers, boolean tinted) {
      PreviewFrame.Health health = frame.health();
      boolean any = false;
      int count = frame.count();

      for (int i = 0; i < count; i++) {
         if (frame.tint(i) != -1 == tinted) {
            PreviewBlock block = frame.block(i);
            if (!health.leftOut(block)) {
               boolean blockEntity = frame.kind(i) == 1;
               BlockState state = blockEntity
                  ? null
                  : (block == PreviewBlock.CUSTOM ? (frame.customState(i) instanceof BlockState custom ? custom : null) : YarnLegacyPreviewStates.state(block));
               if (blockEntity || state != null) {
                  matrices.pushPose();

                  try {
                     this.partPose.set(frame.poses(), i * 16);
                     Pose entry = matrices.last();
                     entry.pose().mul(this.partPose);
                     entry.normal().mul(this.normalOf(this.partPose));
                     if (blockEntity) {
                        if (block == PreviewBlock.BELL_BODY) {
                           this.blockEntities.renderBell(entry, consumers, frame.light(i));
                        } else if (block == PreviewBlock.SIGN_BER) {
                           this.blockEntities.renderSign(entry, consumers, frame.light(i), frame.signTextApart() ? "" : frame.signText());
                        } else {
                           if (block != PreviewBlock.SIGN_TEXT) {
                              throw new IllegalArgumentException("not a block-entity part: " + block);
                           }

                           this.blockEntities.renderSignText(entry, consumers, frame.light(i), frame.signText());
                        }

                        any = true;
                     } else {
                        any |= this.drawBlock(state, matrices, consumers, frame.light(i));
                     }
                  } catch (RuntimeException | LinkageError failure) {
                     if (health.markFailed(block)) {
                        SwingingLanterns.LOGGER.warn("Settings preview: {} parts could not be drawn and are left out", block, failure);
                     }
                  } finally {
                     matrices.popPose();
                  }
               }
            }
         }
      }

      return any;
   }

   private Matrix3f normalOf(Matrix4f pose) {
      pose.normal(this.partNormal);
      this.partNormal.getScale(this.normalScale);
      if (this.normalScale.x > 1.0E-6F && this.normalScale.y > 1.0E-6F && this.normalScale.z > 1.0E-6F) {
         this.partNormal.scale(1.0F / this.normalScale.x, 1.0F / this.normalScale.y, 1.0F / this.normalScale.z);
      }

      return this.partNormal;
   }

   private boolean drawBlock(BlockState state, PoseStack matrices, BufferSource consumers, int light) {
      BlockRenderDispatcher manager = this.blocks();
      RenderShape type = state.getRenderShape();
      if (type == RenderShape.MODEL) {
         manager.renderSingleBlock(state, matrices, consumers, light, OverlayTexture.NO_OVERLAY);
         return true;
      } else if (type == RenderShape.INVISIBLE) {
         BakedModel model = manager.getBlockModel(state);
         int color = this.minecraft.getBlockColors().getColor(state, null, null, 0);
         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         manager.getModelRenderer()
            .renderModel(
               matrices.last(),
               consumers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)),
               state,
               model,
               r,
               g,
               b,
               light,
               OverlayTexture.NO_OVERLAY
            );
         return true;
      } else {
         return false;
      }
   }

   private BlockRenderDispatcher blocks() {
      BlockRenderDispatcher manager = this.blocks;
      if (manager == null) {
         manager = this.minecraft.getBlockRenderer();
         this.blocks = manager;
      }

      return manager;
   }

   private static int tintOf(PreviewFrame frame) {
      int count = frame.count();

      for (int i = 0; i < count; i++) {
         if (frame.tint(i) != -1) {
            return frame.tint(i);
         }
      }

      return -1;
   }

   private static float red(int argb) {
      return (argb >>> 16 & 0xFF) / 255.0F;
   }

   private static float green(int argb) {
      return (argb >>> 8 & 0xFF) / 255.0F;
   }

   private static float blue(int argb) {
      return (argb & 0xFF) / 255.0F;
   }
}
