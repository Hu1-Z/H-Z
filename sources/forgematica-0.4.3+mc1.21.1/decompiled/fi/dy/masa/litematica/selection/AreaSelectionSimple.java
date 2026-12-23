package fi.dy.masa.litematica.selection;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fi.dy.masa.malilib.util.JsonUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

public class AreaSelectionSimple extends AreaSelection {
   public AreaSelectionSimple(boolean createDefaultBox) {
      if (createDefaultBox) {
         this.createDefaultBoxIfNeeded();
      }
   }

   @Override
   public boolean setSelectedSubRegionBox(String name) {
      return false;
   }

   @Nullable
   @Override
   public String createNewSubRegionBox(BlockPos pos1, String nameIn) {
      return null;
   }

   @Override
   public boolean addSubRegionBox(Box box, boolean replace) {
      return false;
   }

   @Override
   public void removeAllSubRegionBoxes() {
   }

   @Override
   public boolean removeSubRegionBox(String name) {
      return false;
   }

   @Override
   public boolean removeSelectedSubRegionBox() {
      return false;
   }

   private void createDefaultBoxIfNeeded() {
      if (this.subRegionBoxes.size() != 1) {
         this.subRegionBoxes.clear();
         Box box = new Box(BlockPos.ZERO, BlockPos.ZERO, this.getName());
         this.subRegionBoxes.put(box.getName(), box);
         this.currentBox = box.getName();
      } else if (this.currentBox == null || this.subRegionBoxes.get(this.currentBox) == null) {
         this.currentBox = this.subRegionBoxes.keySet().iterator().next();
      }
   }

   public AreaSelectionSimple copy() {
      return fromJson(this.toJson());
   }

   public static AreaSelectionSimple fromJson(JsonObject obj) {
      AreaSelectionSimple area = new AreaSelectionSimple(false);
      if (JsonUtils.hasArray(obj, "boxes")) {
         JsonArray arr = obj.get("boxes").getAsJsonArray();
         if (arr.size() > 0) {
            JsonElement el = arr.get(0);
            if (el.isJsonObject()) {
               Box box = Box.fromJson(el.getAsJsonObject());
               if (box != null) {
                  area.subRegionBoxes.put(box.getName(), box);
                  area.currentBox = box.getName();
               }
            }
         }
      }

      if (JsonUtils.hasString(obj, "name")) {
         area.setName(obj.get("name").getAsString());
      }

      BlockPos pos = JsonUtils.blockPosFromJson(obj, "origin");
      if (pos != null) {
         area.setExplicitOrigin(pos);
      } else {
         area.updateCalculatedOrigin();
      }

      area.createDefaultBoxIfNeeded();
      return area;
   }
}
