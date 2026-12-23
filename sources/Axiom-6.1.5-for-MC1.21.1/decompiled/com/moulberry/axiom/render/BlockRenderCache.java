package com.moulberry.axiom.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.core_rendering.AxiomGpuTexture;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.hooks.LevelRendererExt;
import com.moulberry.axiom.utils.BoundFramebufferBackup;
import com.moulberry.axiom.utils.FramebufferUtils;
import com.moulberry.axiom.utils.ProjectionMatrixBackup;
import com.moulberry.axiom.utils.RenderHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1059;
import net.minecraft.class_1087;
import net.minecraft.class_1091;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2464;
import net.minecraft.class_2510;
import net.minecraft.class_2680;
import net.minecraft.class_276;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_6367;
import net.minecraft.class_773;
import net.minecraft.class_804;
import net.minecraft.class_809;
import net.minecraft.class_811;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

public class BlockRenderCache {
   private static final int MIN_CAPACITY = 32;
   private static final int MIN_AGE = 16;
   private static final int INFLOW_PER_TICK = 8;
   private static final int OUTFLOW_PER_TICK = 8;
   private static final List<class_6367> textureIdPool = new ArrayList<>();
   private static final Map<BlockRenderCache.SizedBlock, BlockRenderCache.RenderSlot> blockToRenderSlot = new HashMap<>();
   private static BlockRenderCache.RenderSlot head;
   private static BlockRenderCache.RenderSlot tail;
   private static long currentTick = 0L;
   private static long nextTick = 0L;
   private static final Set<BlockRenderCache.SizedBlock> desired = new HashSet<>();
   private static final Set<BlockRenderCache.SizedBlock> desiredPriority = new HashSet<>();

   public static long request(CustomBlockState blockState, int width, int height, boolean priority) {
      AxiomGpuTexture texture = requestTexture(blockState, width, height, priority);
      return ImGuiHelper.textureId(texture);
   }

   public static AxiomGpuTexture requestTexture(CustomBlockState blockState, int width, int height, boolean priority) {
      BlockRenderCache.SizedBlock sizedBlock = new BlockRenderCache.SizedBlock(blockState.getVanillaState(), !(blockState instanceof class_2680), width, height);
      BlockRenderCache.RenderSlot slot = blockToRenderSlot.get(sizedBlock);
      if (slot == null) {
         if (priority) {
            if (desiredPriority.size() >= 8) {
               return null;
            }

            desiredPriority.add(sizedBlock);
            if (desiredPriority.size() + desired.size() > 8) {
               Iterator<BlockRenderCache.SizedBlock> iterator = desired.iterator();
               iterator.next();
               iterator.remove();
            }
         } else {
            if (desiredPriority.size() + desired.size() >= 8) {
               return null;
            }

            desired.add(sizedBlock);
         }

         return null;
      } else {
         slot.lastRequestedTick = currentTick;
         if (slot != head) {
            slot.unlink();
            slot.next = head;
            head.previous = slot;
            head = slot;
         }

         return new AxiomGpuTexture(slot.textureId.method_30277());
      }
   }

   public static void tick() {
      nextTick++;
   }

   public static void renderTick(class_332 guiGraphics) {
      if (currentTick != nextTick) {
         currentTick = nextTick;
         RenderSystem.assertOnRenderThread();
         BoundFramebufferBackup fboBackup = BoundFramebufferBackup.create();
         desired.forEach(sizedBlock -> renderSizedBlock(sizedBlock, guiGraphics));
         desiredPriority.forEach(sizedBlock -> renderSizedBlock(sizedBlock, guiGraphics));
         desired.clear();
         desiredPriority.clear();
         int outflow = 0;

         while (outflow < 8 && blockToRenderSlot.size() > 32) {
            BlockRenderCache.RenderSlot toRemove = tail;
            long age = currentTick - toRemove.lastRequestedTick;
            if (age >= -10L && age <= 16L) {
               break;
            }

            toRemove.unlink();
            BlockRenderCache.RenderSlot removedSlot = blockToRenderSlot.remove(toRemove.key);
            if (removedSlot != toRemove) {
               throw new FaultyImplementationError();
            }

            textureIdPool.add(toRemove.textureId);
            outflow++;
            int textureIdPoolSize = textureIdPool.size();
            if (textureIdPoolSize > Math.max(32, blockToRenderSlot.size())) {
               for (int i = textureIdPoolSize - 1; i >= textureIdPoolSize / 2; i--) {
                  class_6367 id = textureIdPool.remove(i);
                  id.method_1238();
               }
            }
         }

         fboBackup.restore();
      }
   }

   private static void renderItem(class_332 guiGraphics, class_1799 itemStack, class_6367 target) {
      guiGraphics.method_51445(itemStack, 0, 0);
   }

   private static void renderSizedBlock(BlockRenderCache.SizedBlock sizedBlock, class_332 guiGraphics) {
      class_6367 target;
      if (textureIdPool.isEmpty()) {
         int w = sizedBlock.width;
         int h = sizedBlock.height;
         target = VersionUtilsClient.legacyCreateNewTextureTarget(null, w, h, Dummy.RGBA8_UNORM, Dummy.D32_FLOAT);
      } else {
         target = textureIdPool.remove(textureIdPool.size() - 1);
      }

      RenderHelper.legacyEndRenderBufferBatch();
      RenderHelper.tryFlush(guiGraphics);
      if (target.field_1482 != sizedBlock.width || target.field_1481 != sizedBlock.height) {
         int w = sizedBlock.width;
         int h = sizedBlock.height;
         target.method_1234(w, h, class_310.field_1703);
      }

      FramebufferUtils.clear(target, 0);
      RenderHelper.pushMainRenderTarget(target);
      ((LevelRendererExt)class_310.method_1551().field_1769).axiom$pushTranslucentRenderTarget(target);
      target.method_1235(true);
      class_1799 itemStack = new class_1799(sizedBlock.state.method_26204().method_8389());
      ProjectionMatrixBackup projectionMatrixBackup = ProjectionMatrixBackup.create();
      RenderHelper.setOrthoProjectionMatrix(sizedBlock.width, sizedBlock.height);
      RenderHelper.pushModelViewStackWithIdentity();
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.translate(0.0F, 0.0F, -2000.0F);
      modelViewStack.scale(sizedBlock.width / 16.0F, sizedBlock.height / 16.0F, 1.0F);
      RenderHelper.tryApplyModelViewMatrix();
      if (!sizedBlock.forceAsBlock && shouldRenderAsItem(sizedBlock.state, itemStack)) {
         renderItem(guiGraphics, itemStack, target);
      } else {
         try {
            renderAsBlock(sizedBlock, modelViewStack, target);
         } catch (Exception e) {
            renderItem(guiGraphics, itemStack, target);
         }
      }

      RenderHelper.legacyEndRenderBufferBatch();
      RenderHelper.tryFlush(guiGraphics);
      RenderHelper.popModelViewStack();
      projectionMatrixBackup.restore();
      RenderHelper.popMainRenderTarget();
      ((LevelRendererExt)class_310.method_1551().field_1769).axiom$popTranslucentRenderTarget();
      RenderHelper.getMainRenderTarget().method_1235(true);
      BlockRenderCache.RenderSlot slot = new BlockRenderCache.RenderSlot(sizedBlock, target, currentTick);
      if (head == null) {
         head = slot;
         tail = slot;
      } else {
         head.previous = slot;
         slot.next = head;
         head = slot;
      }

      blockToRenderSlot.put(sizedBlock, slot);
   }

   private static void renderAsBlock(BlockRenderCache.SizedBlock sizedBlock, Matrix4fStack modelViewStack, class_276 renderTarget) {
      class_1087 model = class_310.method_1551().method_1541().method_3349(sizedBlock.state);
      class_310.method_1551().method_1531().method_4619(class_1059.field_5275).method_4527(false, false);
      AxiomRenderer.setMainTexture(class_1059.field_5275);
      RenderSystem.enableBlend();
      RenderSystem.enableDepthTest();
      RenderSystem.defaultBlendFunc();
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      modelViewStack.translate(0.0F, 0.0F, 100.0F);
      modelViewStack.translate(8.0F, 8.0F, 0.0F);
      modelViewStack.scale(16.0F, 16.0F, 16.0F);
      RenderHelper.tryApplyModelViewMatrix();
      class_4587 poseStack2 = new class_4587();
      poseStack2.method_22905(1.0F, -1.0F, 1.0F);
      boolean useFlatLight = !model.method_24304();
      if (useFlatLight) {
         class_308.method_24210();
      }

      class_804 transform = getTransformsForBlock(sizedBlock.state);
      if (transform != class_804.field_4284) {
         transform.method_23075(false, poseStack2);
      } else {
         poseStack2.method_22907(new Quaternionf().rotationXYZ((float)Math.toRadians(30.0), (float)Math.toRadians(225.0), 0.0F));
         poseStack2.method_22905(0.625F, 0.625F, 0.625F);
      }

      if (sizedBlock.state.method_26204() instanceof class_2510) {
         poseStack2.method_22907(new Quaternionf().rotateY((float) (-Math.PI / 2)));
      }

      poseStack2.method_46416(-0.5F, -0.5F, -0.5F);
      RenderHelper.setup3DLighting();
      BlockTessellator.SHARED.renderBlock(AxiomRenderPipelines.AXIOM_BLOCK_NO_MIPMAP, sizedBlock.state, class_2338.field_10980, poseStack2, renderTarget);
      class_310.method_1551().method_22940().method_23000().method_22993();
      RenderHelper.setup3DLighting();
      RenderSystem.enableDepthTest();
   }

   public static class_804 getTransformsForBlock(class_2680 blockState) {
      class_1792 item = blockState.method_26204().method_8389();
      if (item != class_1802.field_8162 && item instanceof class_1747) {
         class_1091 modelIdentifier = class_773.method_3340(blockState);
         class_1087 bakedModel = class_310.method_1551().method_1554().method_4742(modelIdentifier);
         class_809 transforms = bakedModel.method_4709();
         return transforms == null ? class_804.field_4284 : transforms.method_3503(class_811.field_4317);
      } else {
         return class_804.field_4284;
      }
   }

   private static boolean shouldRenderAsItem(class_2680 state, class_1799 itemStack) {
      if (itemStack.method_7960()) {
         return false;
      } else if (!state.method_31709() && state.method_26217() == class_2464.field_11458) {
         class_1792 item = itemStack.method_7909();
         return item == class_1802.field_8638 ? false : state.method_28501().isEmpty() && state.method_26227().method_15769();
      } else {
         return true;
      }
   }

   private static class RenderSlot {
      private BlockRenderCache.RenderSlot previous;
      private BlockRenderCache.RenderSlot next;
      private final BlockRenderCache.SizedBlock key;
      private final class_6367 textureId;
      private long lastRequestedTick;

      public RenderSlot(BlockRenderCache.SizedBlock key, class_6367 textureId, long lastRequestedTick) {
         this.key = key;
         this.textureId = textureId;
         this.lastRequestedTick = lastRequestedTick;
      }

      private void unlink() {
         if (this == BlockRenderCache.head && this == BlockRenderCache.tail) {
            BlockRenderCache.head = null;
            BlockRenderCache.tail = null;
         } else if (this == BlockRenderCache.head) {
            this.next.previous = null;
            BlockRenderCache.head = this.next;
         } else if (this == BlockRenderCache.tail) {
            this.previous.next = null;
            BlockRenderCache.tail = this.previous;
         } else {
            this.next.previous = this.previous;
            this.previous.next = this.next;
         }

         this.previous = null;
         this.next = null;
      }
   }

   private record SizedBlock(class_2680 state, boolean forceAsBlock, int width, int height) {
   }
}
