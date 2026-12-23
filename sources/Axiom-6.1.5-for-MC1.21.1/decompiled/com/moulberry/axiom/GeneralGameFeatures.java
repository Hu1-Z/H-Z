package com.moulberry.axiom;

import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.capabilities.BuildSymmetry;
import com.moulberry.axiom.capabilities.Capability;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.hooks.MinecraftExt;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import com.moulberry.axiom.utils.PositionUtils;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class GeneralGameFeatures {
   public static final int CUSTOM_CREATIVE_TAB_COLOUR = 0;
   public static final int CUSTOM_CREATIVE_TAB_GRADIENT = 1;
   public static int lastOpenedCustomCreativeTab = -1;

   public static boolean handleRawKeyInput(int imguiKey, boolean pressed, boolean shiftMod, boolean ctrlMod, boolean altMod, boolean superMod) {
      boolean handled = false;
      if (Keybinds.ROTATE_PLACEMENT.wouldBePressed(imguiKey, shiftMod, ctrlMod, altMod, superMod)) {
         if (BuildSymmetry.isActive()) {
            if (pressed) {
               if (BuildSymmetry.toggleRotY()) {
                  Toasts.addToast(
                     new Toasts.Toast(
                        class_2561.method_43470("Enabled rotational symmetry"),
                        class_2960.method_60654("axiom:gui/tool_swapper.png"),
                        -16711936,
                        200,
                        142,
                        0,
                        256,
                        256
                     )
                  );
               } else {
                  Toasts.addToast(
                     new Toasts.Toast(
                        class_2561.method_43470("Disabled rotational symmetry"),
                        class_2960.method_60654("axiom:gui/tool_swapper.png"),
                        -65536,
                        200,
                        142,
                        0,
                        256,
                        256
                     )
                  );
               }
            }

            handled = true;
         }

         if (BuilderToolManager.isToolSlotActive()) {
            handled = true;
         }
      }

      if (Keybinds.FLIP_PLACEMENT.wouldBePressed(imguiKey, shiftMod, ctrlMod, altMod, superMod)) {
         if (BuildSymmetry.isActive()) {
            if (pressed) {
               class_1297 cameraEntity = class_310.method_1551().field_1719;
               if (cameraEntity != null) {
                  class_243 lookDirection = cameraEntity.method_5720();
                  class_2350 direction = PositionUtils.orderedByNearest(lookDirection)[0];
                  class_2351 axis = direction.method_10166();

                  boolean enabled = switch (axis) {
                     case field_11048 -> BuildSymmetry.toggleFlipX();
                     case field_11052 -> BuildSymmetry.toggleFlipY();
                     case field_11051 -> BuildSymmetry.toggleFlipZ();
                     default -> throw new IncompatibleClassChangeError();
                  };
                  if (enabled) {
                     Toasts.addToast(
                        new Toasts.Toast(
                           class_2561.method_43470("Enabled " + axis.method_10174().toUpperCase(Locale.ROOT) + " symmetry"),
                           class_2960.method_60654("axiom:gui/tool_swapper.png"),
                           -16711936,
                           200,
                           142,
                           0,
                           256,
                           256
                        )
                     );
                  } else {
                     Toasts.addToast(
                        new Toasts.Toast(
                           class_2561.method_43470("Disabled " + axis.method_10174().toUpperCase(Locale.ROOT) + " symmetry"),
                           class_2960.method_60654("axiom:gui/tool_swapper.png"),
                           -65536,
                           200,
                           142,
                           0,
                           256,
                           256
                        )
                     );
                  }
               }
            }

            handled = true;
         }

         if (BuilderToolManager.isToolSlotActive()) {
            handled = true;
         }
      }

      if (BuildSymmetry.isActive() && (imguiKey == 522 || imguiKey == 523)) {
         if (pressed) {
            BuildSymmetry.clear();
         }

         handled = true;
      }

      if (DisplayEntityManipulator.hasActiveGizmo() && (imguiKey == 522 || imguiKey == 523)) {
         if (pressed) {
            DisplayEntityManipulator.deleteActive();
         }

         handled = true;
      }

      if (MarkerEntityManipulator.hasActiveGizmo() && (imguiKey == 522 || imguiKey == 523)) {
         if (pressed) {
            MarkerEntityManipulator.deleteActive();
         }

         handled = true;
      }

      return handled;
   }

   public static UserAction.ActionResult callAction(UserAction userAction, Object object) {
      if (!EditorUI.isActive() && AxiomClient.isAxiomActive()) {
         if (userAction == UserAction.COPY) {
            class_239 hitResult = class_310.method_1551().field_1765;
            if (hitResult != null
               && hitResult.method_17783() == class_240.field_1332
               && hitResult instanceof class_3965 blockHitResult
               && tryAxiomPickBlock(class_310.method_1551().field_1724, class_310.method_1551().field_1687, blockHitResult.method_17777(), true, true, true)) {
               return UserAction.ActionResult.USED_STOP;
            }
         }

         return UserAction.ActionResult.NOT_HANDLED;
      } else {
         return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   public static class_1269 handleUseCustomItemOn(class_746 localPlayer, class_1268 interactionHand, class_3965 blockHitResult) {
      class_1799 heldItem = localPlayer.method_5998(interactionHand);
      class_2487 entityPlacer = ItemStackDataHelper.getEntityPlacer(heldItem);
      if (entityPlacer == null) {
         return class_1269.field_5811;
      }

      class_2338 blockPos = blockHitResult.method_17777();
      class_2338 offset = blockPos.method_10093(blockHitResult.method_17780());
      class_243 spawnPosition = class_243.method_24953(offset);
      class_243 eyePosition = localPlayer.method_33571();
      double dx = eyePosition.field_1352 - spawnPosition.field_1352;
      double dz = eyePosition.field_1350 - spawnPosition.field_1350;
      float yaw;
      if (dx * dx + dz * dz < 0.25) {
         yaw = localPlayer.method_36454() + 180.0F;
      } else {
         yaw = (float)class_3532.method_15338(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      }

      if (localPlayer.method_5715()) {
         yaw = Math.round(yaw);
      } else {
         yaw = Math.round(yaw / 90.0F) * 90;
      }

      new AxiomServerboundSpawnEntity(List.of(new AxiomServerboundSpawnEntity.SpawnEntry(UUID.randomUUID(), spawnPosition, yaw, 0.0F, null, entityPlacer)))
         .send();
      return class_1269.field_5812;
   }

   public static boolean tryAxiomPickBlock(class_746 player, class_1937 level, class_2338 blockPos, boolean force, boolean includeData, boolean exactState) {
      if (!AxiomClient.isAxiomActive() || player == null || level == null) {
         return false;
      }

      if (!player.method_56992()) {
         return false;
      }

      class_2680 blockState = level.method_8320(blockPos);
      if (blockState.method_26215()) {
         return false;
      }

      CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(blockState);
      class_1799 customPickBlockState = customBlockState == null ? null : customBlockState.getCustomBlock().axiom$customPickBlockStack();
      boolean autoSwapToOtherHotbarWithItem = Axiom.configuration.contextMenu.autoSwapToOtherHotbarWithItem;
      boolean shouldCustomPickBecauseOfCustomBlock = customPickBlockState != null && !customBlockState.getCustomBlock().axiom$sendServerPickBlockIfPossible();
      boolean shouldCustomPick = force
         || shouldCustomPickBecauseOfCustomBlock
         || !player.method_56093(blockPos, 0.5) && Axiom.configuration.capabilities.infiniteReach;
      if (!autoSwapToOtherHotbarWithItem && !shouldCustomPick) {
         return false;
      }

      class_1799 itemStack = customPickBlockState;
      if (itemStack == null) {
         itemStack = blockState.method_26204().method_9574(level, blockPos, blockState);
         if (customBlockState != null) {
            ItemStackDataHelper.setCustomBlockPlacer(itemStack, customBlockState.getCustomBlock().axiom$getIdentifier().toString());
         }
      }

      if (itemStack.method_7960()) {
         return true;
      }

      if (includeData && blockState.method_31709()) {
         class_2586 blockEntity = level.method_8321(blockPos);
         if (blockEntity != null) {
            ((MinecraftExt)class_310.method_1551()).axiom$addCustomNbtData(itemStack, blockEntity, level.method_30349());
         }
      }

      if (exactState) {
         ItemStackDataHelper.copyPropertiesToItemStack(blockState, itemStack);
      }

      if (autoSwapToOtherHotbarWithItem && AxiomClient.hasPermission(AxiomPermission.PLAYER_HOTBAR)) {
         int matchingHotbar = HotbarManager.findHotbarWithMatchingItem(itemStack);
         if (matchingHotbar >= 0) {
            ScreenRenderHook.setOverlayText(class_2561.method_43470("Switched to hotbar " + (matchingHotbar + 1)));
            HotbarManager.setActiveHotbarIndex(matchingHotbar);
            class_1661 inventory = player.method_31548();
            int matching = inventory.method_7395(itemStack);
            if (matching != -1 && class_1661.method_7380(matching)) {
               inventory.field_7545 = matching;
            }

            return true;
         }
      }

      if (!shouldCustomPick) {
         return false;
      }

      class_1661 inventory = player.method_31548();
      int matching = inventory.method_7395(itemStack);
      if (matching != -1) {
         if (class_1661.method_7380(matching)) {
            inventory.field_7545 = matching;
         } else {
            inventory.method_7365(matching);
            class_310.method_1551().field_1761.method_2909(inventory.method_5438(matching), 9 + matching);
            class_310.method_1551().field_1761.method_2909(player.method_5998(class_1268.field_5808), 36 + inventory.field_7545);
         }
      } else {
         inventory.method_7374(itemStack);
         class_310.method_1551().field_1761.method_2909(player.method_5998(class_1268.field_5808), 36 + inventory.field_7545);
      }

      return true;
   }

   public static void injectPickReturn(class_310 minecraft, float partialTick, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         if (!BuilderToolManager.isToolSlotActive()
            && Capability.INFINITE_REACH.isEnabled()
            && minecraft.field_1765 != null
            && minecraft.field_1765.method_17783() == class_240.field_1333) {
            class_1297 entity = minecraft.field_1719;
            if (entity == null) {
               return;
            }

            if (minecraft.field_1687 == null) {
               return;
            }

            int infiniteReachLimit = ClientRestrictions.getInfiniteReachLimit();
            if (infiniteReachLimit < 0) {
               class_243 eye = entity.method_5836(partialTick);
               class_243 view = entity.method_5828(1.0F);
               RayCaster.RaycastResult result = RayCaster.raycast(minecraft.field_1687, eye, view, false, false);
               if (result != null) {
                  minecraft.field_1765 = new class_3965(result.getLocation(), result.direction(), result.blockPos(), false);
               }
            } else {
               minecraft.field_1765 = entity.method_5745(infiniteReachLimit, partialTick, false);
            }
         }
      }
   }

   public static void injectPickHead(class_310 minecraft, float partialTick, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         if (BuilderToolManager.isToolSlotActive()) {
            class_1297 entity = minecraft.field_1719;
            if (entity == null) {
               return;
            }

            if (minecraft.field_1687 == null) {
               return;
            }

            class_243 eye = entity.method_5836(partialTick);
            class_243 view = entity.method_5828(1.0F);
            RayCaster.RaycastResult result = RayCaster.raycast(minecraft.field_1687, eye, view, false, false);
            if (result != null) {
               minecraft.field_1765 = new class_3965(result.getLocation(), result.direction(), result.blockPos(), false);
            } else {
               class_243 to = eye.method_1031(view.field_1352 * 64.0, view.field_1351 * 64.0, view.field_1350 * 64.0);
               minecraft.field_1765 = class_3965.method_17778(
                  to, PositionUtils.getNearestDirection(view.field_1352, view.field_1351, view.field_1350), class_2338.method_49638(to)
               );
            }

            ci.cancel();
         }
      }
   }
}
