package com.moulberry.axiom.buildertools;

import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.extrude.ExtrudeExpandTask;
import com.moulberry.axiom.tools.extrude.ExtrudeShrinkTask;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.HistoryEntry;
import java.text.NumberFormat;
import java.util.EnumSet;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;

public class ExtrudeBuilderTool implements BuilderTool {
   @Override
   public void renderScreen(class_332 guiGraphics, int screenWidth, int screenHeight, float partialTick) {
      BuilderTool.renderKeybindHelp(
         guiGraphics, screenWidth, screenHeight, AxiomI18n.get("axiom.tool.extrude.mode.expand"), class_310.method_1551().field_1690.field_1904, 0
      );
      BuilderTool.renderKeybindHelp(
         guiGraphics, screenWidth, screenHeight, AxiomI18n.get("axiom.tool.extrude.mode.shrink"), class_310.method_1551().field_1690.field_1886, 1
      );
   }

   @Override
   public void renderWorld(AxiomWorldRenderContext rc) {
   }

   @Override
   public void leftClick(class_239 hitResult) {
      if (hitResult.method_17783() == class_240.field_1332 && hitResult instanceof class_3965 blockHitResult) {
         ExtrudeShrinkTask task = new ExtrudeShrinkTask(
            class_310.method_1551().field_1687, blockHitResult.method_17777(), blockHitResult.method_17780(), 0, true, false, 1, false
         );
         task.perform(1000000);
         String description = AxiomI18n.get("axiom.history_description.shrunk", NumberFormat.getInstance().format(task.chunkedBlockRegion.count()));
         RegionHelper.pushBlockRegionChangeWithNBT(task.chunkedBlockRegion, description, HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME, null);
      }
   }

   @Override
   public void rightClick(class_239 hitResult) {
      if (hitResult.method_17783() == class_240.field_1332 && hitResult instanceof class_3965 blockHitResult) {
         ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
         ExtrudeExpandTask task = new ExtrudeExpandTask(
            class_310.method_1551().field_1687, blockHitResult.method_17777(), blockHitResult.method_17780(), 0, false, 1, false
         );
         task.perform(1000000);
         task.expandBlocks.forEachEntry(chunkedBlockRegion::addBlock);
         int xo = -blockHitResult.method_17780().method_10148();
         int yo = -blockHitResult.method_17780().method_10164();
         int zo = -blockHitResult.method_17780().method_10165();
         int flags = HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME;
         if (BuilderToolManager.keepExisting) {
            flags |= HistoryEntry.MODIFIER_KEEP_EXISTING;
         }

         String description = AxiomI18n.get("axiom.history_description.expanded", Integer.toString(chunkedBlockRegion.count()));
         RegionHelper.pushBlockRegionChangeWithNBT(chunkedBlockRegion, description, flags, pos -> {
            int x = class_2338.method_10061(pos);
            int y = class_2338.method_10071(pos);
            int z = class_2338.method_10083(pos);
            return class_2338.method_10064(x + xo, y + yo, z + zo);
         });
      }
   }

   @Override
   public boolean scroll(int scroll) {
      return false;
   }

   @Override
   public boolean shouldRenderBlockOutline(class_2338 blockPos) {
      return true;
   }

   @Override
   public String getName() {
      return AxiomI18n.get("axiom.tool.extrude");
   }

   @Override
   public void reset(boolean apply) {
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.BUILDERTOOL_EXTRUDE, AxiomPermission.BUILD_SECTION);
   }
}
