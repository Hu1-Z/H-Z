package fi.dy.masa.litematica.interfaces;

import com.google.gson.JsonObject;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public interface ISchematicPlacementEventListener {
   default void onPlacementInit(SchematicPlacement placement) {
   }

   default void onSubRegionInit(SubRegionPlacement subRegion) {
   }

   default void onPlacementCreateFor(
      SchematicPlacement placement, LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender
   ) {
   }

   default void onPlacementCreateForConversion(SchematicPlacement placement, LitematicaSchematic schematic, BlockPos origin) {
   }

   default void onPlacementCreateFromJson(
      SchematicPlacement placement,
      LitematicaSchematic schematic,
      BlockPos origin,
      String name,
      Rotation rotation,
      Mirror mirror,
      boolean enabled,
      boolean enableRender,
      JsonObject obj
   ) {
   }

   default void onPlacementCreateFromNbt(
      SchematicPlacement placement,
      LitematicaSchematic schematic,
      BlockPos origin,
      String name,
      Rotation rotation,
      Mirror mirror,
      boolean enabled,
      boolean enableRender,
      CompoundTag nbt
   ) {
   }

   default void onSavePlacementToJson(SchematicPlacement placement, JsonObject json) {
   }

   default void onSavePlacementToNbt(SchematicPlacement placement, CompoundTag nbt) {
   }

   default void onSubRegionCreateFromJson(
      SubRegionPlacement subRegion, BlockPos origin, String name, Rotation rotation, Mirror mirror, boolean enabled, boolean enableRender, JsonObject obj
   ) {
   }

   default void onSaveSubRegionToJson(SubRegionPlacement subRegion, JsonObject json) {
   }

   default void onToggleLocked(SchematicPlacement placement, boolean toggle) {
   }

   default void onSetEnabled(SchematicPlacement placement, boolean toggle) {
   }

   default void onSetRender(SchematicPlacement placement, boolean toggle) {
   }

   default void onSetName(SchematicPlacement placement, String name) {
   }

   default void onSetOrigin(SchematicPlacement placement, BlockPos origin) {
   }

   default void onSetMirror(SchematicPlacement placement, Mirror mirror) {
   }

   default void onSetRotation(SchematicPlacement placement, Rotation rotation) {
   }

   default void onPlacementReset(SchematicPlacement placement) {
   }

   default void onSetSubRegionEnabled(SubRegionPlacement subRegion, boolean toggle) {
   }

   default void onSetSubRegionRender(SubRegionPlacement subRegion, boolean toggle) {
   }

   default void onSetSubRegionOrigin(SubRegionPlacement subRegion, BlockPos origin) {
   }

   default void onSetSubRegionMirror(SubRegionPlacement subRegion, Mirror mirror) {
   }

   default void onSetSubRegionRotation(SubRegionPlacement subRegion, Rotation rotation) {
   }

   default void onSubRegionReset(SubRegionPlacement subRegion) {
   }

   default void onPlacementSelected(@Nullable SchematicPlacement prevPlacement, @Nullable SchematicPlacement selected) {
   }

   void onPlacementAdded(SchematicPlacement var1);

   void onPlacementRemoved(SchematicPlacement var1);

   default void onPlacementUpdated(SchematicPlacement placement) {
   }
}
