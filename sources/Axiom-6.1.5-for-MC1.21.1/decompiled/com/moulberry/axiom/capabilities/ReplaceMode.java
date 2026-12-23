package com.moulberry.axiom.capabilities;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.block_maps.FamilyMap;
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
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.utils.BlockVoxelShapeUtils;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_7202;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.jetbrains.annotations.Nullable;

public class ReplaceMode {
   public static class_243 lastView = null;

   public static class_1269 performUseItemOn(class_746 localPlayer, class_1268 interactionHand, class_3965 blockHitResult) {
      class_638 level = class_310.method_1551().field_1687;
      if (level == null) {
         return class_1269.field_5811;
      }

      if (AxiomClient.isAxiomActive() && Capability.REPLACE_MODE.isEnabled()) {
         class_1799 itemStack = localPlayer.method_5998(interactionHand);
         boolean isBucket = itemStack.method_7909() == class_1802.field_8705 || itemStack.method_7909() == class_1802.field_8187;
         String customBlockPlacer = ItemStackDataHelper.getCustomBlockPlacer(itemStack);
         CustomBlock customBlock = customBlockPlacer == null ? null : ServerCustomBlocks.getCustomBlock(class_2960.method_60654(customBlockPlacer));
         if (itemStack.method_7909() instanceof class_1747 || isBucket || customBlock != null) {
            float range = (float)localPlayer.method_55754();
            int infiniteReachLimit = ClientRestrictions.getInfiniteReachLimit();
            if (Capability.INFINITE_REACH.isEnabled() && infiniteReachLimit > range) {
               range = infiniteReachLimit;
            }

            Map<class_2338, class_2680> changedBlocks = new HashMap<>();
            class_1269 highestResult = blockHitResult.method_17783() == class_240.field_1332 ? class_1269.field_21466 : class_1269.field_5811;

            for (int i = 0; i <= 128; i++) {
               class_243 eye = localPlayer.method_5836(i / 128.0F);
               class_243 view = lastView.method_35590(localPlayer.method_5828(1.0F), i / 128.0F);
               class_3965 hitResult;
               if (Capability.INFINITE_REACH.isEnabled() && infiniteReachLimit < 0) {
                  RayCaster.RaycastResult result = RayCaster.raycast(level, eye, view, false, isBucket);
                  if (result == null) {
                     continue;
                  }

                  hitResult = new class_3965(result.getLocation(), result.direction(), result.blockPos(), false);
               } else {
                  class_243 end = eye.method_1031(view.field_1352 * range, view.field_1351 * range, view.field_1350 * range);
                  hitResult = level.method_17742(
                     new class_3959(eye, end, class_3960.field_17559, isBucket ? class_242.field_1347 : class_242.field_1348, localPlayer)
                  );
               }

               if (hitResult.method_17783() == class_240.field_1332 && !changedBlocks.containsKey(hitResult.method_17777())) {
                  ((MinecraftExt)class_310.method_1551()).axiom$setRightClickDelay(0);
                  class_1269 result = performAction(localPlayer, interactionHand, hitResult, level, itemStack, customBlock, changedBlocks);
                  if (highestResult == class_1269.field_5811) {
                     highestResult = result;
                  } else if (highestResult == class_1269.field_21466 && result == class_1269.field_5812) {
                     highestResult = class_1269.field_5812;
                  }
               }
            }

            if (changedBlocks.isEmpty()) {
               return highestResult;
            }

            changedBlocks = BuildSymmetry.applySymmetry(changedBlocks);
            class_7202 blockStatePredictionHandler = level.method_41925().method_41937();

            try {
               int seq = blockStatePredictionHandler.method_41942();

               for (Entry<class_2338, class_2680> entry : changedBlocks.entrySet()) {
                  level.method_8652(entry.getKey(), entry.getValue(), 19);
               }

               new AxiomServerboundSetBlock(changedBlocks, false, 1, false, blockHitResult, interactionHand, seq).send();
            } catch (Throwable var18) {
               if (blockStatePredictionHandler != null) {
                  try {
                     blockStatePredictionHandler.close();
                  } catch (Throwable var17) {
                     var18.addSuppressed(var17);
                  }
               }

               throw var18;
            }

            if (blockStatePredictionHandler != null) {
               blockStatePredictionHandler.close();
            }

            return highestResult;
         }
      }

      return class_1269.field_5811;
   }

   private static class_1269 performAction(
      class_746 localPlayer,
      class_1268 interactionHand,
      class_3965 blockHitResult,
      class_638 level,
      class_1799 itemStack,
      @Nullable CustomBlock customBlock,
      Map<class_2338, class_2680> changedBlocks
   ) {
      class_2338 blockPos = blockHitResult.method_17777();
      ReplaceMode.ReplacingBlockPlaceContext context = new ReplaceMode.ReplacingBlockPlaceContext(localPlayer, interactionHand, itemStack, blockHitResult);
      class_2680 existingBlock = level.method_8320(blockHitResult.method_17777());
      CustomBlockState customExistingBlock = getCustomState(existingBlock);
      class_2680 blockState;
      if (itemStack.method_7909() == class_1802.field_8705) {
         blockState = class_2246.field_10382.method_9564();
      } else if (itemStack.method_7909() == class_1802.field_8187) {
         blockState = class_2246.field_10164.method_9564();
      } else {
         blockState = getStateForPlacement(context, customBlock, customExistingBlock);
         if (blockState == null) {
            blockState = ((class_1747)itemStack.method_7909()).method_7711().method_9564();

            for (class_2769<?> property : customExistingBlock.getProperties()) {
               if (blockState.method_28498(property)) {
                  blockState = copyProperty(customExistingBlock, blockState, property);
               }
            }
         }
      }

      if (blockState == null) {
         return class_1269.field_5811;
      }

      if (blockState == existingBlock) {
         return class_1269.field_21466;
      }

      class_2498 soundType = blockState.method_26231();
      level.method_8396(
         localPlayer, blockPos, soundType.method_10598(), class_3419.field_15245, (soundType.method_10597() + 1.0F) / 2.0F, soundType.method_10599() * 0.8F
      );
      level.method_31595(blockPos, existingBlock);
      changedBlocks.put(blockPos, blockState);
      return class_1269.field_5812;
   }

   private static CustomBlockState getCustomState(class_2680 blockState) {
      CustomBlockState custom = ServerCustomBlocks.getCustomStateFor(blockState);
      return custom != null ? custom : (CustomBlockState)blockState;
   }

   private static class_2680 getStateForPlacement(class_1750 blockPlaceContext, @Nullable CustomBlock customPlacingBlock, CustomBlockState existingBlockState) {
      if (customPlacingBlock != null) {
         CustomBlockState placedState = customPlacingBlock.getCustomStateForPlacement(blockPlaceContext, Capability.FORCE_PLACE.isEnabled());
         if (placedState == null) {
            return null;
         }

         for (class_2769<?> property : existingBlockState.getProperties()) {
            if (placedState.axiomHasProperty(property)) {
               placedState = placedState.setPropertyUnsafe(property, existingBlockState.getProperty((class_2769<Comparable<?>>)property));
            }
         }

         return placedState.getVanillaState();
      } else {
         class_1799 itemStack = blockPlaceContext.method_8041();
         if (itemStack.method_7960()) {
            return getVanillaStateForPlacement(blockPlaceContext, existingBlockState);
         }

         boolean typeReplace = Axiom.configuration.capabilities.typeReplace;
         class_2248 existingBlock = existingBlockState.getVanillaState().method_26204();
         FamilyMap.AxiomBlockVariant existingVariant = FamilyMap.getVariantFor(existingBlock);
         if (existingVariant != null) {
            class_2248 block = ((class_1747)itemStack.method_7909()).method_7711();
            FamilyMap.AxiomBlockFamily family = FamilyMap.getFamilyFor(block);
            FamilyMap.AxiomBlockVariant heldVariant = FamilyMap.getVariantFor(block);
            boolean doTypeReplace = heldVariant == null && typeReplace;
            if (family != null) {
               class_2248 newBlock = doTypeReplace ? family.getVariant(existingVariant) : null;
               if (newBlock != null) {
                  class_2680 newState = newBlock.method_9564();

                  for (class_2769<?> property : existingBlockState.getProperties()) {
                     if (newState.method_28498(property)) {
                        newState = copyProperty(existingBlockState, newState, property);
                     }
                  }

                  return newState;
               }

               Map<FamilyMap.AxiomBlockVariant, FamilyMap.VariantConverter> converters = FamilyMap.getVariantConverters(existingVariant);
               if (converters != null) {
                  for (Entry<FamilyMap.AxiomBlockVariant, FamilyMap.VariantConverter> entry : converters.entrySet()) {
                     newBlock = !doTypeReplace && heldVariant != entry.getKey() ? null : family.getVariant(entry.getKey());
                     if (newBlock != null) {
                        class_2680 newState = newBlock.method_9564();

                        for (class_2769<?> property : existingBlockState.getProperties()) {
                           if (newState.method_28498(property)) {
                              newState = copyProperty(existingBlockState, newState, property);
                           }
                        }

                        return entry.getValue()
                           .convert(existingBlockState.getVanillaState(), newState, blockPlaceContext.method_8037(), blockPlaceContext.method_8045());
                     }
                  }
               }
            }
         }

         return getVanillaStateForPlacement(blockPlaceContext, existingBlockState);
      }
   }

   private static class_2680 getVanillaStateForPlacement(class_1750 blockPlaceContext, CustomBlockState existingBlock) {
      class_1799 itemStack = blockPlaceContext.method_8041();
      class_1747 blockItem = (class_1747)itemStack.method_7909();
      class_2680 blockState = blockItem.method_7711().method_9605(blockPlaceContext);
      if (blockState == null) {
         return null;
      }

      for (class_2769<?> property : existingBlock.getProperties()) {
         if (blockState.method_28498(property)) {
            blockState = copyProperty(existingBlock, blockState, property);
         }
      }

      return ItemStackDataHelper.updateBlockStateFromTag(blockState, itemStack);
   }

   public static ReplaceMode.ReplaceModeRenderState extractRenderState(class_1937 level, class_1297 entity, class_2680 existingState, class_2338 blockPos) {
      if (level == null) {
         return null;
      }

      if (!AxiomClient.isAxiomActive() || EditorUI.isActive() || BuilderToolManager.isToolSlotActive()) {
         return null;
      }

      if (AxiomClient.isAxiomActive() && Capability.REPLACE_MODE.isEnabled()) {
         String customBlockPlacer = null;
         CustomBlock customBlock = null;
         if (entity instanceof class_746 localPlayer) {
            class_1799 itemStack = localPlayer.method_5998(class_1268.field_5808);
            customBlockPlacer = ItemStackDataHelper.getCustomBlockPlacer(itemStack);
            customBlock = customBlockPlacer == null ? null : ServerCustomBlocks.getCustomBlock(class_2960.method_60654(customBlockPlacer));
            class_1268 interactionHand;
            if (!(itemStack.method_7909() instanceof class_1747) && customBlock == null) {
               itemStack = localPlayer.method_5998(class_1268.field_5810);
               customBlockPlacer = ItemStackDataHelper.getCustomBlockPlacer(itemStack);
               customBlock = customBlockPlacer == null ? null : ServerCustomBlocks.getCustomBlock(class_2960.method_60654(customBlockPlacer));
               if (!(itemStack.method_7909() instanceof class_1747) && customBlock == null) {
                  return null;
               }

               interactionHand = class_1268.field_5810;
            } else {
               interactionHand = class_1268.field_5808;
            }

            ReplaceMode.ReplacingBlockPlaceContext context = new ReplaceMode.ReplacingBlockPlaceContext(
               localPlayer, interactionHand, itemStack, (class_3965)class_310.method_1551().field_1765
            );
            CustomBlockState customExistingState = getCustomState(existingState);
            class_2680 placeState = getStateForPlacement(context, customBlock, customExistingState);
            if (placeState == null) {
               placeState = ((class_1747)itemStack.method_7909()).method_7711().method_9564();

               for (class_2769<?> property : customExistingState.getProperties()) {
                  if (placeState.method_28498(property)) {
                     placeState = copyProperty(customExistingState, placeState, property);
                  }
               }
            }

            class_265 shape1 = placeState.method_26172(class_2682.field_12294, class_2338.field_10980, class_3726.method_16194());
            class_265 shape2 = existingState.method_26172(level, blockPos, class_3726.method_16194());
            boolean ignoreDepth = !BlockVoxelShapeUtils.firstCompletelyOverlapsSecond(shape1, shape2);
            return new ReplaceMode.ReplaceModeRenderState(placeState, blockPos, ignoreDepth);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void renderHitOutline(class_4587 poseStack, double camX, double camY, double camZ, ReplaceMode.ReplaceModeRenderState renderState) {
      class_2680 placeState = renderState.placeState;
      class_2338 blockPos = renderState.blockPos;
      poseStack.method_22903();
      poseStack.method_22904(blockPos.method_10263() - camX, blockPos.method_10264() - camY, blockPos.method_10260() - camZ);
      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 0.5F);
      if (renderState.ignoreDepth) {
         BlockTessellator.SHARED.renderBlock(AxiomRenderPipelines.AXIOM_BLOCK_WITH_OFFSET_NO_DEPTH, placeState, blockPos, poseStack, null);
      } else {
         BlockTessellator.SHARED.renderBlock(AxiomRenderPipelines.AXIOM_BLOCK_WITH_OFFSET, placeState, blockPos, poseStack, null);
      }

      AxiomRenderer.setShaderColour(1.0F, 1.0F, 1.0F, 1.0F);
      poseStack.method_22909();
   }

   public static <T extends Comparable<T>> class_2680 copyProperty(CustomBlockState blockState, class_2680 blockState2, class_2769<T> property) {
      return (class_2680)blockState2.method_11657(property, blockState.getProperty(property));
   }

   public record ReplaceModeRenderState(class_2680 placeState, class_2338 blockPos, boolean ignoreDepth) {
   }

   public static class ReplacingBlockPlaceContext extends class_1750 {
      public ReplacingBlockPlaceContext(class_1657 player, class_1268 interactionHand, class_1799 itemStack, class_3965 blockHitResult) {
         super(player, interactionHand, itemStack, blockHitResult);
         this.field_7904 = true;
      }
   }
}
