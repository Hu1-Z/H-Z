package fi.dy.masa.litematica.schematic.placement;

import com.google.gson.JsonObject;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.interfaces.ISchematicPlacementEventListener;
import fi.dy.masa.litematica.interfaces.ISchematicPlacementEventManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import org.jetbrains.annotations.ApiStatus.Internal;

public class SchematicPlacementEventHandler implements ISchematicPlacementEventManager {
   private static final SchematicPlacementEventHandler INSTANCE = new SchematicPlacementEventHandler();
   private final HashMap<ISchematicPlacementEventListener, List<SchematicPlacementEventFlag>> handlers = new HashMap<>();

   public static SchematicPlacementEventHandler getInstance() {
      return INSTANCE;
   }

   @Override
   public void registerSchematicPlacementEventListener(@Nonnull ISchematicPlacementEventListener listener, @Nonnull List<SchematicPlacementEventFlag> flags) {
      if (flags.isEmpty()) {
         Litematica.LOGGER
            .warn(
               "registerSchematicPlacementEventListener: provided event flags for '{}' are empty.  Ignoring.",
               listener.getClass().getCanonicalName() != null ? listener.getClass().getCanonicalName() : listener.getClass().getName()
            );
      } else {
         if (!this.handlers.containsKey(listener)) {
            if (flags.contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
               this.handlers.put(listener, Arrays.stream(SchematicPlacementEventFlag.values()).toList());
            } else {
               this.handlers.put(listener, flags);
            }
         }
      }
   }

   @Override
   public void invokePrePlacementChange(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SchematicPlacement placement) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.placementManager.onPrePlacementChange(placement);
      }
   }

   @Override
   public void invokePostPlacementChange(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SchematicPlacement placement) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.placementManager.onPostPlacementChange(placement);
      }
   }

   @Override
   public void invokePlacementModified(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SchematicPlacement placement) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.onModified(placement.placementManager);
      }
   }

   @Override
   public void invokeSetSubRegionEnabled(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SubRegionPlacement placement, boolean toggle) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.setEnabled(toggle);
      }
   }

   @Override
   public void invokeSetSubRegionOrigin(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SubRegionPlacement placement, BlockPos pos) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.setPos(pos);
      }
   }

   @Override
   public void invokeSetSubRegionMirror(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SubRegionPlacement placement, Mirror mirror) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.setMirror(mirror);
      }
   }

   @Override
   public void invokeSetSubRegionRotation(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SubRegionPlacement placement, Rotation rot) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.setRotation(rot);
      }
   }

   @Override
   public void invokeResetSubRegion(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SubRegionPlacement placement) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.resetToOriginalValues();
      }
   }

   @Override
   public void invokeSubRegionModified(@Nonnull ISchematicPlacementEventListener listener, @Nonnull SchematicPlacement placement, @Nonnull String regionName) {
      if (this.handlers.containsKey(listener) && this.handlers.get(listener).contains(SchematicPlacementEventFlag.ALL_EVENTS)) {
         placement.onModified(regionName, placement.placementManager);
      }
   }

   @Internal
   public void onPlacementInit(SchematicPlacement placement) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.INIT)) {
            handler.onPlacementInit(placement);
         }
      });
   }

   @Internal
   public void onSubRegionInit(SubRegionPlacement subRegion) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.INIT_SUBREGION)) {
            handler.onSubRegionInit(subRegion);
         }
      });
   }

   @Internal
   public void onPlacementCreateFor(
      SchematicPlacement placement, LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender
   ) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.CREATE_FOR)) {
            handler.onPlacementCreateFor(placement, schematic, origin, name, enabled, enableRender);
         }
      });
   }

   @Internal
   public void onPlacementCreateForConversion(SchematicPlacement placement, LitematicaSchematic schematic, BlockPos origin) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.FOR_CONVERSION)) {
            handler.onPlacementCreateForConversion(placement, schematic, origin);
         }
      });
   }

   @Internal
   public void onPlacementCreateFromJson(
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
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.FROM_JSON)) {
            handler.onPlacementCreateFromJson(placement, schematic, origin, name, rotation, mirror, enabled, enableRender, obj);
         }
      });
   }

   @Internal
   public void onPlacementCreateFromNbt(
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
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.FROM_NBT)) {
            handler.onPlacementCreateFromNbt(placement, schematic, origin, name, rotation, mirror, enabled, enableRender, nbt);
         }
      });
   }

   @Internal
   public void onSavePlacementToJson(SchematicPlacement placement, JsonObject jsonObject) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.TO_JSON)) {
            handler.onSavePlacementToJson(placement, jsonObject);
         }
      });
   }

   @Internal
   public void onSavePlacementToNbt(SchematicPlacement placement, CompoundTag nbt) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.TO_NBT)) {
            handler.onSavePlacementToNbt(placement, nbt);
         }
      });
   }

   @Internal
   public void onSubRegionCreateFromJson(
      SubRegionPlacement subRegion, BlockPos origin, String name, Rotation rotation, Mirror mirror, boolean enabled, boolean enableRender, JsonObject obj
   ) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SUBREGION_FROM_JSON)) {
            handler.onSubRegionCreateFromJson(subRegion, origin, name, rotation, mirror, enabled, enableRender, obj);
         }
      });
   }

   @Internal
   public void onSaveSubRegionToJson(SubRegionPlacement subRegion, JsonObject jsonObject) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SUBREGION_TO_JSON)) {
            handler.onSaveSubRegionToJson(subRegion, jsonObject);
         }
      });
   }

   @Internal
   public void onToggleLocked(SchematicPlacement placement, boolean toggle) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.TOGGLE_LOCKED)) {
            handler.onToggleLocked(placement, toggle);
         }
      });
   }

   @Internal
   public void onSetName(SchematicPlacement placement, String name) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_NAME)) {
            handler.onSetName(placement, name);
         }
      });
   }

   @Internal
   public void onSetEnabled(SchematicPlacement placement, boolean enabled) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_ENABLED)) {
            handler.onSetEnabled(placement, enabled);
         }
      });
   }

   @Internal
   public void onSetRender(SchematicPlacement placement, boolean enabled) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_RENDER)) {
            handler.onSetRender(placement, enabled);
         }
      });
   }

   @Internal
   public void onSetOrigin(SchematicPlacement placement, BlockPos origin) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_ORIGIN)) {
            handler.onSetOrigin(placement, origin);
         }
      });
   }

   @Internal
   public void onSetMirror(SchematicPlacement placement, Mirror mirror) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_MIRROR)) {
            handler.onSetMirror(placement, mirror);
         }
      });
   }

   @Internal
   public void onSetRotation(SchematicPlacement placement, Rotation rotation) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_ROTATION)) {
            handler.onSetRotation(placement, rotation);
         }
      });
   }

   @Internal
   public void onPlacementReset(SchematicPlacement placement) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.ON_RESET)) {
            handler.onPlacementReset(placement);
         }
      });
   }

   @Internal
   public void onSetSubRegionEnabled(SubRegionPlacement subRegion, boolean enabled) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_SUBREGION_ENABLED)) {
            handler.onSetSubRegionEnabled(subRegion, enabled);
         }
      });
   }

   @Internal
   public void onSetSubRegionRender(SubRegionPlacement subRegion, boolean enabled) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_SUBREGION_RENDER)) {
            handler.onSetSubRegionRender(subRegion, enabled);
         }
      });
   }

   @Internal
   public void onSetSubRegionOrigin(SubRegionPlacement subRegion, BlockPos origin) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_SUBREGION_ORIGIN)) {
            handler.onSetSubRegionOrigin(subRegion, origin);
         }
      });
   }

   @Internal
   public void onSetSubRegionMirror(SubRegionPlacement subRegion, Mirror mirror) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_SUBREGION_MIRROR)) {
            handler.onSetSubRegionMirror(subRegion, mirror);
         }
      });
   }

   @Internal
   public void onSetSubRegionRotation(SubRegionPlacement subRegion, Rotation rotation) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.SET_SUBREGION_ROTATION)) {
            handler.onSetSubRegionRotation(subRegion, rotation);
         }
      });
   }

   @Internal
   public void onSubRegionReset(SubRegionPlacement subRegion) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.ON_SUBREGION_RESET)) {
            handler.onSubRegionReset(subRegion);
         }
      });
   }

   @Internal
   public void onPlacementSelected(@Nullable SchematicPlacement prevPlacement, @Nullable SchematicPlacement selected) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.ON_SELECTED)) {
            handler.onPlacementSelected(prevPlacement, selected);
         }
      });
   }

   @Internal
   public void onPlacementAdded(SchematicPlacement placement) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.ON_ADDED)) {
            handler.onPlacementAdded(placement);
         }
      });
   }

   @Internal
   public void onPlacementRemoved(SchematicPlacement placement) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.ON_REMOVED)) {
            handler.onPlacementRemoved(placement);
         }
      });
   }

   @Internal
   public void onPlacementUpdated(SchematicPlacement placement) {
      this.handlers.forEach((handler, list) -> {
         if (list.contains(SchematicPlacementEventFlag.ON_UPDATED)) {
            handler.onPlacementUpdated(placement);
         }
      });
   }
}
