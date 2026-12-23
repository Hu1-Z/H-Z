package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.core_rendering.AxiomRenderPipelines;
import com.moulberry.axiom.core_rendering.AxiomRenderer;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.MinecraftExt;
import com.moulberry.axiom.packets.AxiomServerboundSetBlock;
import com.moulberry.axiom.render.BlockTessellator;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import com.moulberry.axiom.utils.PositionUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_7202;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class AngelPlacement {
   public static class_243 lastView = null;
   private static class_2338 lastPos = null;
   private static class_2338 nextPos = null;
   private static int zeroDelayTicks = 0;

   public static void tick() {
      lastPos = nextPos;
      nextPos = null;
      if (Capability.FAST_PLACE.isEnabled()) {
         class_239 hitResult = class_310.method_1551().field_1765;
         boolean reset = false;
         if (zeroDelayTicks > 0) {
            zeroDelayTicks--;
            reset = true;
         } else if (hitResult != null && hitResult.method_17783() == class_240.field_1333) {
            reset = true;
         }

         if (reset) {
            class_310 mc = class_310.method_1551();
            MinecraftExt ext = (MinecraftExt)mc;
            ext.axiom$setRightClickDelay(0);
         }
      } else {
         zeroDelayTicks = 0;
      }
   }

   public static boolean handlePlace(class_638 level, class_746 player, class_1268 hand, class_1799 itemStack) {
      if (!AxiomClient.isAxiomActive() || EditorUI.isActive() || BuilderToolManager.isToolSlotActive()) {
         return false;
      }

      if (!Capability.ANGEL_PLACEMENT.isEnabled()) {
         return false;
      }

      double range = 5.0;
      class_243 viewVec = player.method_5828(1.0F);
      class_243 targetVec = player.method_33571().method_1019(viewVec.method_1021(range));
      class_2338 target = class_2338.method_49638(targetVec);
      class_239 hitResult = class_310.method_1551().field_1765;
      if (hitResult.method_17783() == class_240.field_1331) {
         return false;
      }

      Map<class_2338, class_2680> changedBlocks = new HashMap<>();
      if (Capability.FAST_PLACE.isEnabled() && lastView != null) {
         for (int i = 0; i < 100; i++) {
            class_243 eye = player.method_5836(i / 100.0F);
            class_243 view = lastView.method_35590(player.method_5828(1.0F), i / 100.0F);
            class_243 end = eye.method_1031(view.field_1352 * range, view.field_1351 * range, view.field_1350 * range);
            class_3965 newHitResult = level.method_17742(new class_3959(eye, end, class_3960.field_17559, class_242.field_1348, player));
            if (newHitResult.method_17783() == class_240.field_1333) {
               class_2338 targetEnd = class_2338.method_49638(end);
               if (!changedBlocks.containsKey(targetEnd)) {
                  class_3965 fakeBlockHitResult = new class_3965(
                     end, PositionUtils.getNearestDirection(view.field_1352, view.field_1351, view.field_1350).method_10153(), targetEnd, false
                  );
                  ReplaceMode.ReplacingBlockPlaceContext context = new ReplaceMode.ReplacingBlockPlaceContext(player, hand, itemStack, fakeBlockHitResult);
                  class_2680 blockState = getStateForPlacement(context);
                  if (blockState != null) {
                     changedBlocks.put(targetEnd, blockState);
                     FastPlace.addPlacedPosition(targetEnd);
                  }
               }
            }
         }
      }

      class_3965 blockHitResult;
      if (hitResult.method_17783() == class_240.field_1332) {
         blockHitResult = (class_3965)hitResult;
      } else {
         blockHitResult = new class_3965(
            targetVec, PositionUtils.getNearestDirection(viewVec.field_1352, viewVec.field_1351, viewVec.field_1350).method_10153(), target, false
         );
      }

      if (hitResult.method_17783() == class_240.field_1333 && !changedBlocks.containsKey(target)) {
         ReplaceMode.ReplacingBlockPlaceContext context = new ReplaceMode.ReplacingBlockPlaceContext(player, hand, itemStack, blockHitResult);
         class_2680 blockState = getStateForPlacement(context);
         if (blockState != null) {
            changedBlocks.put(target, blockState);
            FastPlace.addPlacedPosition(target);
         }
      }

      if (changedBlocks.isEmpty()) {
         return false;
      }

      changedBlocks = BuildSymmetry.applySymmetry(changedBlocks);
      boolean updateNeighbors = !Capability.NO_UPDATES.isEnabled();
      class_7202 blockStatePredictionHandler = level.method_41925().method_41937();

      try {
         int seq = blockStatePredictionHandler.method_41942();

         for (Entry<class_2338, class_2680> entry : changedBlocks.entrySet()) {
            level.method_8652(entry.getKey(), entry.getValue(), 19);
         }

         new AxiomServerboundSetBlock(changedBlocks, updateNeighbors, 128, false, blockHitResult, hand, seq).send();
      } catch (Throwable var21) {
         if (blockStatePredictionHandler != null) {
            try {
               blockStatePredictionHandler.close();
            } catch (Throwable var20) {
               var21.addSuppressed(var20);
            }
         }

         throw var21;
      }

      if (blockStatePredictionHandler != null) {
         blockStatePredictionHandler.close();
      }

      VersionUtils.helperLivingEntitySwing(player, hand, Dummy.DEFAULT, false);
      class_310.method_1551().field_1773.field_4012.method_3215(hand);
      zeroDelayTicks = 5;
      return true;
   }

   private static class_2680 getStateForPlacement(class_1750 blockPlaceContext) {
      class_1799 itemStack = blockPlaceContext.method_8041();
      if (itemStack.method_7960()) {
         return getVanillaStateForPlacement(blockPlaceContext);
      } else {
         String customBlockPlacer = ItemStackDataHelper.getCustomBlockPlacer(itemStack);
         if (customBlockPlacer == null) {
            return getVanillaStateForPlacement(blockPlaceContext);
         } else {
            CustomBlock customBlock = ServerCustomBlocks.getCustomBlock(class_2960.method_60654(customBlockPlacer));
            if (customBlock == null) {
               ChatUtils.error("Unknown custom block: " + customBlockPlacer);
               return getVanillaStateForPlacement(blockPlaceContext);
            } else {
               CustomBlockState placedState = customBlock.getCustomStateForPlacement(blockPlaceContext, Capability.FORCE_PLACE.isEnabled());
               return placedState == null ? null : placedState.getVanillaState();
            }
         }
      }
   }

   private static class_2680 getVanillaStateForPlacement(class_1750 blockPlaceContext) {
      class_1799 itemStack = blockPlaceContext.method_8041();
      class_1747 blockItem = (class_1747)itemStack.method_7909();
      class_2680 blockState = blockItem.method_7711().method_9605(blockPlaceContext);
      return blockState == null ? null : ItemStackDataHelper.updateBlockStateFromTag(blockState, itemStack);
   }

   public static void render(class_4587 poseStack, double camX, double camY, double camZ, float partial, class_1268 hand, class_1799 itemStack) {
      if (AxiomClient.isAxiomActive() && !EditorUI.isActive() && !BuilderToolManager.isToolSlotActive()) {
         if (Capability.ANGEL_PLACEMENT.isEnabled()) {
            class_746 player = class_310.method_1551().field_1724;
            if (player != null) {
               class_638 level = class_310.method_1551().field_1687;
               if (level != null) {
                  class_239 hitResult = class_310.method_1551().field_1765;
                  if (hitResult == null || hitResult.method_17783() == class_240.field_1333) {
                     double pickRange = 5.0;
                     class_243 viewVec = player.method_5828(partial);
                     class_243 targetVec = player.method_33571().method_1019(viewVec.method_1021(pickRange));
                     class_2338 target = class_2338.method_49638(targetVec);
                     nextPos = target;
                     class_3965 blockHitResult = new class_3965(
                        targetVec, PositionUtils.getNearestDirection(viewVec.field_1352, viewVec.field_1351, viewVec.field_1350).method_10153(), target, false
                     );
                     ReplaceMode.ReplacingBlockPlaceContext context = new ReplaceMode.ReplacingBlockPlaceContext(player, hand, itemStack, blockHitResult);
                     class_2680 placeState = getStateForPlacement(context);
                     if (placeState != null) {
                        float x = target.method_10263();
                        float y = target.method_10264();
                        float z = target.method_10260();
                        if (lastPos != null) {
                           x = class_3532.method_16439(partial, lastPos.method_10263(), x);
                           y = class_3532.method_16439(partial, lastPos.method_10264(), y);
                           z = class_3532.method_16439(partial, lastPos.method_10260(), z);
                        }

                        poseStack.method_22903();
                        poseStack.method_22904(x - camX, y - camY, z - camZ);
                        AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 0.75F);
                        BlockTessellator.SHARED.renderBlock(AxiomRenderPipelines.AXIOM_BLOCK_WITH_OFFSET, placeState, target.method_10062(), poseStack, null);
                        AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
                        poseStack.method_22909();
                     }
                  }
               }
            }
         }
      }
   }
}
