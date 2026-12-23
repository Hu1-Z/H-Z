package fi.dy.masa.litematica.selection;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.render.infohud.StatusInfoRenderer;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.interfaces.IMessageConsumer;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.JsonUtils;
import fi.dy.masa.malilib.util.PositionUtils.CoordinateType;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.apache.commons.lang3.tuple.Pair;

public class AreaSelection {
   protected final Map<String, Box> subRegionBoxes = new HashMap<>();
   protected String name = "Unnamed";
   protected boolean originSelected;
   protected BlockPos calculatedOrigin = BlockPos.ZERO;
   protected boolean calculatedOriginDirty = true;
   @Nullable
   protected BlockPos explicitOrigin = null;
   @Nullable
   protected String currentBox;

   public static AreaSelection fromPlacement(SchematicPlacement placement) {
      ImmutableMap<String, Box> boxes = placement.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED);
      BlockPos origin = placement.getOrigin();
      AreaSelection selection = new AreaSelection();
      selection.setExplicitOrigin(origin);
      selection.name = placement.getName();
      selection.subRegionBoxes.putAll(boxes);
      return selection;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String name) {
      this.name = name;
   }

   protected void markDirty() {
      this.calculatedOriginDirty = true;
      if (!Configs.Visuals.ENABLE_AREA_SELECTION_RENDERING.getBooleanValue()) {
         StatusInfoRenderer.getInstance().startOverrideDelay();
      }
   }

   @Nullable
   public String getCurrentSubRegionBoxName() {
      return this.currentBox;
   }

   public boolean setSelectedSubRegionBox(@Nullable String name) {
      if (name != null && !this.subRegionBoxes.containsKey(name)) {
         return false;
      }

      this.currentBox = name;
      return true;
   }

   public boolean isOriginSelected() {
      return this.originSelected;
   }

   public void setOriginSelected(boolean selected) {
      this.originSelected = selected;
   }

   public BlockPos getEffectiveOrigin() {
      if (this.explicitOrigin != null) {
         return this.explicitOrigin;
      }

      if (this.calculatedOriginDirty) {
         this.updateCalculatedOrigin();
      }

      return this.calculatedOrigin;
   }

   @Nullable
   public BlockPos getExplicitOrigin() {
      return this.explicitOrigin;
   }

   public void setExplicitOrigin(@Nullable BlockPos origin) {
      this.explicitOrigin = origin;
      if (origin == null) {
         this.originSelected = false;
      }
   }

   protected void updateCalculatedOrigin() {
      Pair<BlockPos, BlockPos> pair = PositionUtils.getEnclosingAreaCorners(this.subRegionBoxes.values());
      if (pair != null) {
         this.calculatedOrigin = (BlockPos)pair.getLeft();
      } else {
         this.calculatedOrigin = BlockPos.ZERO;
      }

      this.calculatedOriginDirty = false;
   }

   @Nullable
   public Box getSubRegionBox(String name) {
      return this.subRegionBoxes.get(name);
   }

   @Nullable
   public Box getSelectedSubRegionBox() {
      return this.currentBox != null ? this.subRegionBoxes.get(this.currentBox) : null;
   }

   public Collection<String> getAllSubRegionNames() {
      return this.subRegionBoxes.keySet();
   }

   public List<Box> getAllSubRegionBoxes() {
      return ImmutableList.copyOf(this.subRegionBoxes.values());
   }

   public ImmutableMap<String, Box> getAllSubRegions() {
      Builder<String, Box> builder = ImmutableMap.builder();
      builder.putAll(this.subRegionBoxes);
      return builder.build();
   }

   @Nullable
   public String createNewSubRegionBox(BlockPos pos1, String nameIn) {
      this.clearCurrentSelectedCorner();
      this.setOriginSelected(false);
      String name = nameIn;

      for (int i = 1; this.subRegionBoxes.containsKey(name); i++) {
         name = nameIn + " " + i;
      }

      Box box = new Box();
      box.setName(name);
      box.setSelectedCorner(PositionUtils.Corner.CORNER_1);
      this.currentBox = name;
      this.subRegionBoxes.put(name, box);
      this.setSubRegionCornerPos(box, PositionUtils.Corner.CORNER_1, pos1);
      this.setSubRegionCornerPos(box, PositionUtils.Corner.CORNER_2, pos1);
      return name;
   }

   public void clearCurrentSelectedCorner() {
      this.setCurrentSelectedCorner(PositionUtils.Corner.NONE);
   }

   public void setCurrentSelectedCorner(PositionUtils.Corner corner) {
      Box box = this.getSelectedSubRegionBox();
      if (box != null) {
         box.setSelectedCorner(corner);
      }
   }

   public boolean addSubRegionBox(Box box, boolean replace) {
      if (!replace && this.subRegionBoxes.containsKey(box.getName())) {
         return false;
      }

      this.subRegionBoxes.put(box.getName(), box);
      this.markDirty();
      return true;
   }

   public void removeAllSubRegionBoxes() {
      this.subRegionBoxes.clear();
      this.markDirty();
   }

   public boolean removeSubRegionBox(String name) {
      boolean success = this.subRegionBoxes.remove(name) != null;
      this.markDirty();
      if (success && name.equals(this.currentBox)) {
         this.currentBox = null;
      }

      return success;
   }

   public boolean removeSelectedSubRegionBox() {
      boolean success = this.currentBox != null ? this.subRegionBoxes.remove(this.currentBox) != null : false;
      this.currentBox = null;
      this.markDirty();
      return success;
   }

   public boolean renameSubRegionBox(String oldName, String newName) {
      return this.renameSubRegionBox(oldName, newName, null);
   }

   public boolean renameSubRegionBox(String oldName, String newName, @Nullable IMessageConsumer feedback) {
      Box box = this.subRegionBoxes.get(oldName);
      if (box != null) {
         if (this.subRegionBoxes.containsKey(newName)) {
            if (feedback != null) {
               feedback.addMessage(MessageType.ERROR, "litematica.error.area_editor.rename_sub_region.exists", new Object[]{newName});
            }

            return false;
         } else {
            this.subRegionBoxes.remove(oldName);
            box.setName(newName);
            this.subRegionBoxes.put(newName, box);
            if (this.currentBox != null && this.currentBox.equals(oldName)) {
               this.currentBox = newName;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public void moveEntireSelectionTo(BlockPos newOrigin, boolean printMessage) {
      BlockPos old = this.getEffectiveOrigin();
      BlockPos diff = newOrigin.subtract(old);

      for (Box box : this.subRegionBoxes.values()) {
         if (box.getPos1() != null) {
            this.setSubRegionCornerPos(box, PositionUtils.Corner.CORNER_1, box.getPos1().offset(diff));
         }

         if (box.getPos2() != null) {
            this.setSubRegionCornerPos(box, PositionUtils.Corner.CORNER_2, box.getPos2().offset(diff));
         }
      }

      if (this.getExplicitOrigin() != null) {
         this.setExplicitOrigin(newOrigin);
      }

      if (printMessage) {
         String oldStr = String.format("x: %d, y: %d, z: %d", old.getX(), old.getY(), old.getZ());
         String newStr = String.format("x: %d, y: %d, z: %d", newOrigin.getX(), newOrigin.getY(), newOrigin.getZ());
         InfoUtils.showGuiOrActionBarMessage(MessageType.SUCCESS, "litematica.message.moved_selection", new Object[]{oldStr, newStr});
      }
   }

   public void moveSelectedElement(Direction direction, int amount) {
      Box box = this.getSelectedSubRegionBox();
      if (this.isOriginSelected()) {
         if (this.getExplicitOrigin() != null) {
            this.setExplicitOrigin(this.getExplicitOrigin().relative(direction, amount));
         }
      } else if (box != null) {
         PositionUtils.Corner corner = box.getSelectedCorner();
         if ((corner == PositionUtils.Corner.NONE || corner == PositionUtils.Corner.CORNER_1) && box.getPos1() != null) {
            BlockPos pos = this.getSubRegionCornerPos(box, PositionUtils.Corner.CORNER_1).relative(direction, amount);
            this.setSubRegionCornerPos(box, PositionUtils.Corner.CORNER_1, pos);
         }

         if ((corner == PositionUtils.Corner.NONE || corner == PositionUtils.Corner.CORNER_2) && box.getPos2() != null) {
            BlockPos pos = this.getSubRegionCornerPos(box, PositionUtils.Corner.CORNER_2).relative(direction, amount);
            this.setSubRegionCornerPos(box, PositionUtils.Corner.CORNER_2, pos);
         }
      }
   }

   public void setSelectedSubRegionCornerPos(BlockPos pos, PositionUtils.Corner corner) {
      Box box = this.getSelectedSubRegionBox();
      if (box != null) {
         this.setSubRegionCornerPos(box, corner, pos);
      }
   }

   public void setSubRegionCornerPos(Box box, PositionUtils.Corner corner, BlockPos pos) {
      if (corner == PositionUtils.Corner.CORNER_1) {
         box.setPos1(pos);
         this.markDirty();
      } else if (corner == PositionUtils.Corner.CORNER_2) {
         box.setPos2(pos);
         this.markDirty();
      }
   }

   public void setCoordinate(@Nullable Box box, PositionUtils.Corner corner, CoordinateType type, int value) {
      if (box != null && corner != null && corner != PositionUtils.Corner.NONE) {
         box.setCoordinate(value, corner, type);
         this.markDirty();
      } else if (this.explicitOrigin != null) {
         this.setExplicitOrigin(PositionUtils.getModifiedPosition(this.explicitOrigin, value, type));
      }
   }

   public BlockPos getSubRegionCornerPos(Box box, PositionUtils.Corner corner) {
      return corner == PositionUtils.Corner.CORNER_2 ? box.getPos2() : box.getPos1();
   }

   public AreaSelection copy() {
      return fromJson(this.toJson());
   }

   public static AreaSelection fromJson(JsonObject obj) {
      AreaSelection area = new AreaSelection();
      if (JsonUtils.hasArray(obj, "boxes")) {
         JsonArray arr = obj.get("boxes").getAsJsonArray();
         int size = arr.size();

         for (int i = 0; i < size; i++) {
            JsonElement el = arr.get(i);
            if (el.isJsonObject()) {
               Box box = Box.fromJson(el.getAsJsonObject());
               if (box != null) {
                  area.subRegionBoxes.put(box.getName(), box);
               }
            }
         }
      }

      if (JsonUtils.hasString(obj, "name")) {
         area.name = obj.get("name").getAsString();
      }

      if (JsonUtils.hasString(obj, "current")) {
         area.currentBox = obj.get("current").getAsString();
      }

      BlockPos pos = JsonUtils.blockPosFromJson(obj, "origin");
      if (pos != null) {
         area.setExplicitOrigin(pos);
      } else {
         area.updateCalculatedOrigin();
      }

      return area;
   }

   public JsonObject toJson() {
      JsonObject obj = new JsonObject();
      JsonArray arr = new JsonArray();

      for (Box box : this.subRegionBoxes.values()) {
         JsonObject o = box.toJson();
         if (o != null) {
            arr.add(o);
         }
      }

      obj.add("name", new JsonPrimitive(this.name));
      if (arr.size() > 0) {
         if (this.currentBox != null) {
            obj.add("current", new JsonPrimitive(this.currentBox));
         }

         obj.add("boxes", arr);
      }

      if (this.getExplicitOrigin() != null) {
         obj.add("origin", JsonUtils.blockPosToJson(this.getExplicitOrigin()));
      }

      return obj;
   }
}
