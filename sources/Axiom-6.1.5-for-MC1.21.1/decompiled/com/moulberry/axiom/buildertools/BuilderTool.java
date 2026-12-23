package com.moulberry.axiom.buildertools;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.renderable.RenderableBoxWithArrow;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.utils.Box;
import com.moulberry.axiom.utils.InputHelper;
import com.moulberry.axiom.utils.IntMatrix;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.utils.RenderHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.HistoryEntry;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;
import net.minecraft.class_3675.class_307;

public interface BuilderTool {
   class_2960 MOUSE_LEFT = class_2960.method_60654("axiom:mouse/left.png");
   class_2960 MOUSE_RIGHT = class_2960.method_60654("axiom:mouse/right.png");
   class_2960 MOUSE_SCROLL = class_2960.method_60654("axiom:mouse/scroll.png");
   RenderableBoxWithArrow renderableBoxWithArrow = new RenderableBoxWithArrow();

   void renderScreen(class_332 var1, int var2, int var3, float var4);

   void renderWorld(AxiomWorldRenderContext var1);

   void leftClick(class_239 var1);

   void rightClick(class_239 var1);

   default void middleClick(class_239 hitResult) {
   }

   default boolean setPos1(class_2338 position) {
      return false;
   }

   default boolean setPos2(class_2338 position) {
      return false;
   }

   boolean scroll(int var1);

   boolean shouldRenderBlockOutline(class_2338 var1);

   String getName();

   default List<String> getKeyHints() {
      return List.of();
   }

   default boolean canBeReset() {
      return false;
   }

   void reset(boolean var1);

   default void handleInput(boolean nudgeForwards, boolean nudgeBackwards, boolean delete) {
   }

   default BuilderToolSelectionState.Restore getSelectionRestore() {
      return null;
   }

   default void applySelectionRestore(BuilderToolSelectionState.Restore restore) {
   }

   EnumSet<AxiomPermission> requiredPermissions();

   static boolean shouldEntityByCopied(class_1297 entity) {
      return entity.method_5805() && !entity.method_5765() && !(entity instanceof class_1657);
   }

   static void renderKeybindHelp(class_332 guiGraphics, int screenWidth, int screenHeight, String text, class_304 mapping, int index) {
      class_310 mc = class_310.method_1551();
      int y = screenHeight / 2 + (9 + 4) * (1 + index);
      int value = mapping.field_1655.method_1444();
      if (mapping.field_1655.method_1442() == class_307.field_1672 && (value == 0 || value == 2 || value == 1)) {
         class_2960 mouse;
         if (value == 0) {
            mouse = MOUSE_LEFT;
         } else if (value == 1) {
            mouse = MOUSE_RIGHT;
         } else {
            mouse = MOUSE_SCROLL;
         }

         int width = mc.field_1772.method_1727(text);
         guiGraphics.method_25303(mc.field_1772, text, screenWidth / 2 - width / 2, y, -2130706433);
         RenderHelper.tryFlush(guiGraphics);
         VersionUtilsClient.genericBlit(
            guiGraphics, Dummy.GUI_TEXTURED, mouse, screenWidth / 2 - width / 2 - 16, y - 4, 0.0F, 0.0F, 16, 16, 16, 16, -2130706433
         );
         RenderHelper.tryFlush(guiGraphics);
      } else {
         String key = mapping.field_1655.method_27445().getString();
         text = "[" + key + "] " + text;
         int width = mc.field_1772.method_1727(text);
         guiGraphics.method_25303(mc.field_1772, text, screenWidth / 2 - width / 2, y, -2130706433);
         RenderHelper.tryFlush(guiGraphics);
      }
   }

   static boolean applyLimitBounds(class_2339 one, class_2339 two) {
      Box globalBounds = ClientRestrictions.restrictions.globalBounds;
      if (globalBounds != null) {
         if (Math.max(one.method_10263(), two.method_10263()) < globalBounds.pos1().method_10263()) {
            return false;
         }

         if (Math.max(one.method_10264(), two.method_10264()) < globalBounds.pos1().method_10264()) {
            return false;
         }

         if (Math.max(one.method_10260(), two.method_10260()) < globalBounds.pos1().method_10260()) {
            return false;
         }

         if (Math.min(one.method_10263(), two.method_10263()) > globalBounds.pos2().method_10263()) {
            return false;
         }

         if (Math.min(one.method_10264(), two.method_10264()) > globalBounds.pos2().method_10264()) {
            return false;
         }

         if (Math.min(one.method_10260(), two.method_10260()) > globalBounds.pos2().method_10260()) {
            return false;
         }

         one.method_33097(Math.min(Math.max(one.method_10263(), globalBounds.pos1().method_10263()), globalBounds.pos2().method_10263()));
         one.method_33098(Math.min(Math.max(one.method_10264(), globalBounds.pos1().method_10264()), globalBounds.pos2().method_10264()));
         one.method_33099(Math.min(Math.max(one.method_10260(), globalBounds.pos1().method_10260()), globalBounds.pos2().method_10260()));
         two.method_33097(Math.min(Math.max(two.method_10263(), globalBounds.pos1().method_10263()), globalBounds.pos2().method_10263()));
         two.method_33098(Math.min(Math.max(two.method_10264(), globalBounds.pos1().method_10264()), globalBounds.pos2().method_10264()));
         two.method_33099(Math.min(Math.max(two.method_10260(), globalBounds.pos1().method_10260()), globalBounds.pos2().method_10260()));
      }

      return true;
   }

   static void setOffsetFromBlock(class_3965 hitResult, class_2339 offset, class_2338 pos1, class_2338 pos2) {
      class_2351 axis = hitResult.method_17780().method_10166();
      int pos1Axis = pos1.method_30558(axis);
      int pos2Axis = pos2.method_30558(axis);
      int max = Math.max(pos1Axis, pos2Axis);
      int min = Math.min(pos1Axis, pos2Axis);
      int count = (max - min + 1) / 2 + 1;
      if (Math.abs(max - min) % 2 == 1 && hitResult.method_17780().method_10171() == class_2352.field_11056) {
         count--;
      }

      offset.method_10101(hitResult.method_17777().method_10079(hitResult.method_17780(), count));
   }

   static void delete(class_2338 one, class_2338 two) {
      int minX = Math.min(one.method_10263(), two.method_10263());
      int minY = Math.min(one.method_10264(), two.method_10264());
      int minZ = Math.min(one.method_10260(), two.method_10260());
      int maxX = Math.max(one.method_10263(), two.method_10263());
      int maxY = Math.max(one.method_10264(), two.method_10264());
      int maxZ = Math.max(one.method_10260(), two.method_10260());
      class_1937 level = class_310.method_1551().field_1687;
      BlockBuffer setOperation = new BlockBuffer();
      BlockBuffer previousBlocksForUndo = new BlockBuffer();
      class_2339 mutableBlockPos = new class_2339();
      int changeCount = 0;
      class_2680 air = class_2246.field_10124.method_9564();
      Long2ObjectMap<List<RegionHelper.NbtTarget>> nbtMap = new Long2ObjectOpenHashMap();

      for (int x = minX; x <= maxX; x++) {
         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               class_2680 oldState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
               if (!oldState.method_26215()) {
                  setOperation.set(x, y, z, air);
                  previousBlocksForUndo.set(x, y, z, oldState);
                  if (oldState.method_31709()) {
                     long pos = class_2338.method_10064(x, y, z);
                     ((List)nbtMap.computeIfAbsent(pos, k -> new ArrayList())).add(new RegionHelper.NbtTarget(false, x, y, z));
                  }

                  changeCount++;
               }
            }
         }
      }

      class_2338 center = new class_2338((minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2);
      String countString = NumberFormat.getInstance().format(changeCount);
      String historyDescription = AxiomI18n.get("axiom.history_description.deleted", countString);
      RegionHelper.pushBlockBufferChangeWithNBT(
         level, setOperation, previousBlocksForUndo, center, historyDescription, HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME, nbtMap, true
      );
   }

   static void renderScrollHelp(class_332 guiGraphics, int screenWidth, int screenHeight, String text, int index) {
      class_310 mc = class_310.method_1551();
      int y = screenHeight / 2 + (9 + 4) * (1 + index);
      int width = mc.field_1772.method_1727(text);
      guiGraphics.method_25303(mc.field_1772, text, screenWidth / 2 - width / 2, y, -2130706433);
      RenderHelper.tryFlush(guiGraphics);
      VersionUtilsClient.genericBlit(
         guiGraphics, Dummy.GUI_TEXTURED, MOUSE_SCROLL, screenWidth / 2 - width / 2 - 16, y - 4, 0.0F, 0.0F, 16, 16, 16, 16, -2130706433
      );
      RenderHelper.tryFlush(guiGraphics);
   }

   static class_2350 calculateDirection() {
      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return class_2350.field_11036;
      }

      class_2350[] directions = class_2350.method_10159(player);
      if (Axiom.configuration.builderTools.directionLock) {
         long handle = class_310.method_1551().method_22683().method_4490();
         if (InputHelper.isKeyDownRaw(handle, 569)) {
            for (class_2350 direction : directions) {
               if (direction.method_10166() == class_2351.field_11048) {
                  return direction;
               }
            }
         }

         if (InputHelper.isKeyDownRaw(handle, 570)) {
            for (class_2350 direction : directions) {
               if (direction.method_10166() == class_2351.field_11052) {
                  return direction;
               }
            }
         }

         if (InputHelper.isKeyDownRaw(handle, 571)) {
            for (class_2350 direction : directions) {
               if (direction.method_10166() == class_2351.field_11051) {
                  return direction;
               }
            }
         }
      }

      return directions[0];
   }

   static ChunkedBlockRegion handleMoveableBlockBuffer(
      AxiomWorldRenderContext rc, ChunkedBlockRegion blockRegion, class_2338 regionOffset, IntMatrix matrix, boolean rotatePressed, boolean flipPressed
   ) {
      class_2350 direction = calculateDirection();
      if (rotatePressed) {
         blockRegion = blockRegion.rotate(class_2351.field_11052, -1);
         matrix.rotateY(-1);
      }

      if (flipPressed) {
         blockRegion = blockRegion.flip(direction.method_10166());
         matrix.flip(direction.method_10166());
      }

      class_2338 min = blockRegion.min();
      class_2338 max = blockRegion.max();
      int minX = Math.min(min.method_10263(), max.method_10263());
      int minY = Math.min(min.method_10264(), max.method_10264());
      int minZ = Math.min(min.method_10260(), max.method_10260());
      int maxX = Math.max(min.method_10263(), max.method_10263());
      int maxY = Math.max(min.method_10264(), max.method_10264());
      int maxZ = Math.max(min.method_10260(), max.method_10260());
      class_243 blockOffset = class_243.method_24954(regionOffset);
      float partialX = (maxX - minX) % 2 / 2.0F;
      float partialY = (maxY - minY) % 2 / 2.0F;
      float partialZ = (maxZ - minZ) % 2 / 2.0F;
      int shiftX = (int)(-Math.floor(matrix.transformDoubleX(partialX, partialY, partialZ)));
      int shiftY = (int)(-Math.floor(matrix.transformDoubleY(partialX, partialY, partialZ)));
      int shiftZ = (int)(-Math.floor(matrix.transformDoubleZ(partialX, partialY, partialZ)));
      blockOffset = blockOffset.method_1031(shiftX, shiftY, shiftZ);
      minX += shiftX;
      maxX += shiftX;
      minY += shiftY;
      maxY += shiftY;
      minZ += shiftZ;
      maxZ += shiftZ;
      blockRegion.render(rc, blockOffset, 0.75F, 0.0F);
      minX += regionOffset.method_10263();
      minY += regionOffset.method_10264();
      minZ += regionOffset.method_10260();
      maxX += regionOffset.method_10263();
      maxY += regionOffset.method_10264();
      maxZ += regionOffset.method_10260();
      renderableBoxWithArrow.render(rc, direction, minX, minY, minZ, maxX, maxY, maxZ);
      return blockRegion;
   }

   static void extend(class_2338 to, class_2339 pos1, class_2339 pos2) {
      if (pos1.method_10263() < pos2.method_10263()) {
         if (to.method_10263() < pos1.method_10263()) {
            pos1.method_33097(to.method_10263());
         }

         if (to.method_10263() > pos2.method_10263()) {
            pos2.method_33097(to.method_10263());
         }
      } else {
         if (to.method_10263() < pos2.method_10263()) {
            pos2.method_33097(to.method_10263());
         }

         if (to.method_10263() > pos1.method_10263()) {
            pos1.method_33097(to.method_10263());
         }
      }

      if (pos1.method_10264() < pos2.method_10264()) {
         if (to.method_10264() < pos1.method_10264()) {
            pos1.method_33098(to.method_10264());
         }

         if (to.method_10264() > pos2.method_10264()) {
            pos2.method_33098(to.method_10264());
         }
      } else {
         if (to.method_10264() < pos2.method_10264()) {
            pos2.method_33098(to.method_10264());
         }

         if (to.method_10264() > pos1.method_10264()) {
            pos1.method_33098(to.method_10264());
         }
      }

      if (pos1.method_10260() < pos2.method_10260()) {
         if (to.method_10260() < pos1.method_10260()) {
            pos1.method_33099(to.method_10260());
         }

         if (to.method_10260() > pos2.method_10260()) {
            pos2.method_33099(to.method_10260());
         }
      } else {
         if (to.method_10260() < pos2.method_10260()) {
            pos2.method_33099(to.method_10260());
         }

         if (to.method_10260() > pos1.method_10260()) {
            pos1.method_33099(to.method_10260());
         }
      }
   }
}
