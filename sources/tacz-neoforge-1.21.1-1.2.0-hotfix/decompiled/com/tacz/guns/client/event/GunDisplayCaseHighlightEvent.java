package com.tacz.guns.client.event;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.block.GunDisplayCaseBlock;
import com.tacz.guns.block.GunDisplayCaseSlotHelper;
import com.tacz.guns.block.entity.GunDisplayCaseBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;

@EventBusSubscriber(Dist.CLIENT)
public class GunDisplayCaseHighlightEvent {
   @SubscribeEvent
   public static void onRenderBlockHighlight(Block event) {
      BlockHitResult target = event.getTarget();
      BlockPos pos = target.getBlockPos();
      Entity cameraEntity = event.getCamera().getEntity();
      Level level = cameraEntity.level();
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof GunDisplayCaseBlock && !(Boolean)state.getValue(GunDisplayCaseBlock.LOCKED)) {
         GunDisplayCaseBlockEntity displayCase = level.getBlockEntity(pos) instanceof GunDisplayCaseBlockEntity value ? value : null;
         if (cameraEntity.isShiftKeyDown()) {
            renderOccupiedSlots(event, state, pos, displayCase);
         } else {
            renderAimedSlot(event, state, pos, target, displayCase);
         }
      }
   }

   private static void renderAimedSlot(Block event, BlockState state, BlockPos pos, BlockHitResult target, GunDisplayCaseBlockEntity displayCase) {
      int slot = GunDisplayCaseSlotHelper.getSlot(state, pos, target.getLocation());
      if (slot >= 0) {
         boolean occupied = displayCase != null && !displayCase.getItem(slot).isEmpty();
         renderSlotBox(event, state, pos, slot, occupied ? 1.0F : 1.0F, occupied ? 0.0F : 1.0F, 0.0F);
      }
   }

   private static void renderOccupiedSlots(Block event, BlockState state, BlockPos pos, GunDisplayCaseBlockEntity displayCase) {
      if (displayCase != null) {
         for (int slot = 0; slot < 16; slot++) {
            if (!displayCase.getItem(slot).isEmpty()) {
               renderSlotBox(event, state, pos, slot, 1.0F, 0.0F, 0.0F);
            }
         }
      }
   }

   private static void renderSlotBox(Block event, BlockState state, BlockPos pos, int slot, float red, float green, float blue) {
      Vec3 camera = event.getCamera().getPosition();
      AABB aabb = GunDisplayCaseSlotHelper.getSlotAabb(state, pos, slot).move(-camera.x, -camera.y, -camera.z);
      VertexConsumer buffer = event.getMultiBufferSource().getBuffer(GunDisplayCaseHighlightEvent.DisplayCaseHighlightRenderType.getLines());
      LevelRenderer.renderLineBox(event.getPoseStack(), buffer, aabb, red, green, blue, 1.0F);
   }

   private static class DisplayCaseHighlightRenderType extends RenderStateShard {
      private static final RenderType LINES_NO_DEPTH = RenderType.create(
         "tacz_display_case_highlight",
         DefaultVertexFormat.POSITION_COLOR_NORMAL,
         Mode.LINES,
         256,
         false,
         false,
         CompositeState.builder()
            .setShaderState(RENDERTYPE_LINES_SHADER)
            .setLineState(DEFAULT_LINE)
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
            .setDepthTestState(NO_DEPTH_TEST)
            .setWriteMaskState(COLOR_WRITE)
            .setCullState(NO_CULL)
            .createCompositeState(false)
      );

      private DisplayCaseHighlightRenderType(String name, Runnable setupState, Runnable clearState) {
         super(name, setupState, clearState);
      }

      private static RenderType getLines() {
         return LINES_NO_DEPTH;
      }
   }
}
