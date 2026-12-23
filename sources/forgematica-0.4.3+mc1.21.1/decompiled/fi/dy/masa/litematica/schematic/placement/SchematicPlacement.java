package fi.dy.masa.litematica.schematic.placement;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.data.SchematicHolder;
import fi.dy.masa.litematica.materials.MaterialListBase;
import fi.dy.masa.litematica.materials.MaterialListPlacement;
import fi.dy.masa.litematica.render.OverlayRenderer;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.verifier.SchematicVerifier;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.util.BlockInfoListType;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.interfaces.IMessageConsumer;
import fi.dy.masa.malilib.interfaces.IStringConsumer;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.JsonUtils;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.PositionUtils.CoordinateType;
import java.io.File;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.apache.commons.lang3.tuple.Pair;

public class SchematicPlacement {
   private static final Set<Integer> USED_COLORS = new HashSet<>();
   private static int nextColorIndex;
   private final UUID hashId;
   protected final SchematicPlacementManager placementManager;
   private final Map<String, SubRegionPlacement> relativeSubRegionPlacements = new HashMap<>();
   private final int subRegionCount;
   private SchematicVerifier verifier;
   private LitematicaSchematic schematic;
   private BlockPos origin;
   private String name;
   private Rotation rotation = Rotation.NONE;
   private Mirror mirror = Mirror.NONE;
   private BlockInfoListType verifierType = BlockInfoListType.ALL;
   private boolean ignoreEntities;
   private boolean enabled;
   private boolean enableRender;
   private boolean renderEnclosingBox;
   private boolean regionPlacementsModified;
   private boolean locked;
   private boolean shouldBeSaved = true;
   private int coordinateLockMask;
   private int boxesBBColor;
   private Color4f boxesBBColorVec = new Color4f(255.0F, 255.0F, 255.0F);
   @Nullable
   private Box enclosingBox;
   @Nullable
   private File schematicFile;
   @Nullable
   private String selectedSubRegionName;
   @Nullable
   private MaterialListBase materialList;

   public SchematicPlacement(LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender) {
      this(schematic, origin, name, enabled, enableRender, DataManager.getSchematicPlacementManager(), null);
   }

   public SchematicPlacement(LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender, UUID hash) {
      this(schematic, origin, name, enabled, enableRender, DataManager.getSchematicPlacementManager(), hash);
   }

   public SchematicPlacement(
      LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender, SchematicPlacementManager placementManager
   ) {
      this(schematic, origin, name, enabled, enableRender, placementManager, null);
   }

   public SchematicPlacement(
      LitematicaSchematic schematic,
      BlockPos origin,
      String name,
      boolean enabled,
      boolean enableRender,
      SchematicPlacementManager placementManager,
      @Nullable UUID hash
   ) {
      this.hashId = hash != null ? hash : UUID.randomUUID();
      this.schematic = schematic;
      this.schematicFile = schematic.getFile();
      this.origin = origin;
      this.name = name;
      this.subRegionCount = schematic.getSubRegionCount();
      this.enabled = enabled;
      this.enableRender = enableRender;
      this.placementManager = placementManager;
      SchematicPlacementEventHandler.getInstance().onPlacementInit(this);
   }

   public static SchematicPlacement createFor(LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender) {
      return createFor(schematic, origin, name, enabled, enableRender, null);
   }

   public static SchematicPlacement createFor(LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender, UUID hash) {
      SchematicPlacement placement = new SchematicPlacement(schematic, origin, name, enabled, enableRender, hash);
      placement.setBoxesBBColorNext();
      placement.resetAllSubRegionsToSchematicValues(InfoUtils.INFO_MESSAGE_CONSUMER);
      SchematicPlacementEventHandler.getInstance().onPlacementCreateFor(placement, schematic, origin, name, enabled, enableRender);
      return placement;
   }

   public static SchematicPlacement createForSchematicConversion(LitematicaSchematic schematic, BlockPos origin) {
      Pair<BlockPos, BlockPos> pair = PositionUtils.getEnclosingAreaCorners(schematic.getAreas().values());
      BlockPos originAdjusted = pair != null ? origin.subtract((Vec3i)pair.getLeft()) : origin;
      return createTemporary(schematic, originAdjusted);
   }

   public static SchematicPlacement createTemporary(LitematicaSchematic schematic, BlockPos origin) {
      return createTemporary(schematic, origin, null);
   }

   public static SchematicPlacement createTemporary(LitematicaSchematic schematic, BlockPos origin, UUID hash) {
      SchematicPlacement placement = new SchematicPlacement(schematic, origin, "?", true, true, hash);
      placement.resetAllSubRegionsToSchematicValues(InfoUtils.INFO_MESSAGE_CONSUMER, false);
      SchematicPlacementEventHandler.getInstance().onPlacementCreateForConversion(placement, schematic, origin);
      return placement;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isRenderingEnabled() {
      return this.isEnabled() && this.enableRender;
   }

   public boolean isLocked() {
      return this.locked;
   }

   public boolean shouldRenderEnclosingBox() {
      return this.renderEnclosingBox;
   }

   public boolean shouldBeSaved() {
      return this.shouldBeSaved;
   }

   public void setShouldBeSaved(boolean shouldbeSaved) {
      this.shouldBeSaved = shouldbeSaved;
   }

   public boolean matchesRequirement(SubRegionPlacement.RequiredEnabled required) {
      switch (required) {
         case ANY:
            return true;
         case PLACEMENT_ENABLED:
            return this.isEnabled();
         default:
            return this.isEnabled() && this.enableRender;
      }
   }

   public boolean isRegionPlacementModified() {
      return this.regionPlacementsModified;
   }

   public boolean ignoreEntities() {
      return this.ignoreEntities;
   }

   public void toggleIgnoreEntities(IMessageConsumer feedback) {
      this.placementManager.onPrePlacementChange(this);
      this.ignoreEntities = !this.ignoreEntities;
      this.onModified(this.placementManager);
   }

   public void toggleRenderEnclosingBox() {
      this.renderEnclosingBox = !this.renderEnclosingBox;
      if (this.shouldRenderEnclosingBox()) {
         this.updateEnclosingBox();
      }
   }

   public void toggleLocked() {
      this.locked = !this.locked;
      SchematicPlacementEventHandler.getInstance().onToggleLocked(this, this.locked);
   }

   public void setCoordinateLocked(CoordinateType coord, boolean locked) {
      int mask = 1 << coord.ordinal();
      if (locked) {
         this.coordinateLockMask |= mask;
      } else {
         this.coordinateLockMask &= ~mask;
      }
   }

   public boolean isCoordinateLocked(CoordinateType coord) {
      int mask = 1 << coord.ordinal();
      return (this.coordinateLockMask & mask) != 0;
   }

   public String getName() {
      return this.name;
   }

   public LitematicaSchematic getSchematic() {
      return this.schematic;
   }

   @Nullable
   public File getSchematicFile() {
      return this.schematicFile;
   }

   @Nullable
   public Box getEclosingBox() {
      return this.enclosingBox;
   }

   public void setName(String name) {
      this.name = name;
      SchematicPlacementEventHandler.getInstance().onSetName(this, name);
   }

   public SchematicPlacement setBoxesBBColor(int color) {
      this.boxesBBColor = color;
      this.boxesBBColorVec = Color4f.fromColor(color, 1.0F);
      USED_COLORS.add(color);
      return this;
   }

   public UUID getHashId() {
      return this.hashId;
   }

   public BlockPos getOrigin() {
      return this.origin;
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   public Mirror getMirror() {
      return this.mirror;
   }

   public Color4f getBoxesBBColor() {
      return this.boxesBBColorVec;
   }

   public int getSubRegionCount() {
      return this.subRegionCount;
   }

   public BlockInfoListType getSchematicVerifierType() {
      return this.verifierType;
   }

   public void setSchematicVerifierType(BlockInfoListType type) {
      this.verifierType = type;
   }

   public MaterialListBase getMaterialList() {
      if (this.materialList == null) {
         this.materialList = new MaterialListPlacement(this, true);
      }

      return this.materialList;
   }

   public boolean hasVerifier() {
      return this.verifier != null;
   }

   public SchematicVerifier getSchematicVerifier() {
      if (this.verifier == null) {
         this.verifier = new SchematicVerifier();
      }

      return this.verifier;
   }

   public StructurePlaceSettings getPlacementSettings() {
      StructurePlaceSettings placement = new StructurePlaceSettings();
      placement.setMirror(this.mirror);
      placement.setRotation(this.rotation);
      placement.setIgnoreEntities(this.ignoreEntities);
      return placement;
   }

   @Nullable
   public String getSelectedSubRegionName() {
      return this.selectedSubRegionName;
   }

   public void setSelectedSubRegionName(@Nullable String name) {
      this.selectedSubRegionName = name;
   }

   @Nullable
   public SubRegionPlacement getSelectedSubRegionPlacement() {
      return this.selectedSubRegionName != null ? this.relativeSubRegionPlacements.get(this.selectedSubRegionName) : null;
   }

   @Nullable
   public SubRegionPlacement getRelativeSubRegionPlacement(String areaName) {
      return this.relativeSubRegionPlacements.get(areaName);
   }

   public Collection<SubRegionPlacement> getAllSubRegionsPlacements() {
      return this.relativeSubRegionPlacements.values();
   }

   public ImmutableMap<String, SubRegionPlacement> getEnabledRelativeSubRegionPlacements() {
      Builder<String, SubRegionPlacement> builder = ImmutableMap.builder();

      for (Entry<String, SubRegionPlacement> entry : this.relativeSubRegionPlacements.entrySet()) {
         SubRegionPlacement placement = entry.getValue();
         if (placement.matchesRequirement(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED)) {
            builder.put(entry.getKey(), entry.getValue());
         }
      }

      return builder.build();
   }

   private void updateEnclosingBox() {
      if (this.shouldRenderEnclosingBox()) {
         ImmutableMap<String, Box> boxes = this.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.ANY);
         BlockPos pos1 = null;
         BlockPos pos2 = null;
         UnmodifiableIterator var4 = boxes.values().iterator();

         while (var4.hasNext()) {
            Box box = (Box)var4.next();
            BlockPos tmp = PositionUtils.getMinCorner(box.getPos1(), box.getPos2());
            if (pos1 == null) {
               pos1 = tmp;
            } else if (tmp.getX() < pos1.getX() || tmp.getY() < pos1.getY() || tmp.getZ() < pos1.getZ()) {
               pos1 = PositionUtils.getMinCorner(tmp, pos1);
            }

            tmp = PositionUtils.getMaxCorner(box.getPos1(), box.getPos2());
            if (pos2 == null) {
               pos2 = tmp;
            } else if (tmp.getX() > pos2.getX() || tmp.getY() > pos2.getY() || tmp.getZ() > pos2.getZ()) {
               pos2 = PositionUtils.getMaxCorner(tmp, pos2);
            }
         }

         if (pos1 != null && pos2 != null) {
            this.enclosingBox = new Box(pos1, pos2, "Enclosing Box");
         }
      }
   }

   public ImmutableMap<String, Box> getSubRegionBoxes(SubRegionPlacement.RequiredEnabled required) {
      if (!this.matchesRequirement(required)) {
         return ImmutableMap.of();
      }

      Builder<String, Box> builder = ImmutableMap.builder();
      Map<String, BlockPos> areaSizes = this.schematic.getAreaSizes();

      for (Entry<String, SubRegionPlacement> entry : this.relativeSubRegionPlacements.entrySet()) {
         String name = entry.getKey();
         BlockPos areaSize = areaSizes.get(name);
         if (areaSize == null) {
            Litematica.LOGGER
               .warn(
                  "SchematicPlacement.getSubRegionBoxes(): Size for sub-region '{}' not found in the schematic '{}'",
                  name,
                  this.schematic.getMetadata().getName()
               );
         } else {
            SubRegionPlacement placement = entry.getValue();
            if (placement.matchesRequirement(required)) {
               BlockPos boxOriginRelative = placement.getPos();
               BlockPos boxOriginAbsolute = PositionUtils.getTransformedBlockPos(boxOriginRelative, this.mirror, this.rotation).offset(this.origin);
               BlockPos pos2 = PositionUtils.getRelativeEndPositionFromAreaSize(areaSize);
               pos2 = PositionUtils.getTransformedBlockPos(pos2, this.mirror, this.rotation);
               pos2 = PositionUtils.getTransformedBlockPos(pos2, placement.getMirror(), placement.getRotation()).offset(boxOriginAbsolute);
               builder.put(name, new Box(boxOriginAbsolute, pos2, name));
            }
         }
      }

      return builder.build();
   }

   public ImmutableMap<String, Box> getSubRegionBoxFor(String regionName, SubRegionPlacement.RequiredEnabled required) {
      Builder<String, Box> builder = ImmutableMap.builder();
      Map<String, BlockPos> areaSizes = this.schematic.getAreaSizes();
      SubRegionPlacement placement = this.relativeSubRegionPlacements.get(regionName);
      if (placement != null && placement.matchesRequirement(required)) {
         BlockPos areaSize = areaSizes.get(regionName);
         if (areaSize != null) {
            BlockPos boxOriginRelative = placement.getPos();
            BlockPos boxOriginAbsolute = PositionUtils.getTransformedBlockPos(boxOriginRelative, this.mirror, this.rotation).offset(this.origin);
            BlockPos pos2 = PositionUtils.getRelativeEndPositionFromAreaSize(areaSize);
            pos2 = PositionUtils.getTransformedBlockPos(pos2, this.mirror, this.rotation);
            pos2 = PositionUtils.getTransformedBlockPos(pos2, placement.getMirror(), placement.getRotation()).offset(boxOriginAbsolute);
            builder.put(regionName, new Box(boxOriginAbsolute, pos2, regionName));
         } else {
            Litematica.LOGGER
               .warn(
                  "SchematicPlacement.getSubRegionBoxFor(): Size for sub-region '{}' not found in the schematic '{}'",
                  regionName,
                  this.schematic.getMetadata().getName()
               );
         }
      }

      return builder.build();
   }

   public Set<String> getRegionsTouchingChunk(int chunkX, int chunkZ) {
      ImmutableMap<String, Box> map = this.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED);
      int chunkXMin = chunkX << 4;
      int chunkZMin = chunkZ << 4;
      int chunkXMax = chunkXMin + 15;
      int chunkZMax = chunkZMin + 15;
      Set<String> set = new HashSet<>();
      UnmodifiableIterator var9 = map.entrySet().iterator();

      while (var9.hasNext()) {
         Entry<String, Box> entry = (Entry<String, Box>)var9.next();
         Box box = entry.getValue();
         int boxXMin = Math.min(box.getPos1().getX(), box.getPos2().getX());
         int boxZMin = Math.min(box.getPos1().getZ(), box.getPos2().getZ());
         int boxXMax = Math.max(box.getPos1().getX(), box.getPos2().getX());
         int boxZMax = Math.max(box.getPos1().getZ(), box.getPos2().getZ());
         boolean notOverlapping = boxXMin > chunkXMax || boxZMin > chunkZMax || boxXMax < chunkXMin || boxZMax < chunkZMin;
         if (!notOverlapping) {
            set.add(entry.getKey());
         }
      }

      return set;
   }

   public ImmutableMap<String, IntBoundingBox> getBoxesWithinChunk(int chunkX, int chunkZ) {
      ImmutableMap<String, Box> subRegions = this.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED);
      return PositionUtils.getBoxesWithinChunk(chunkX, chunkZ, subRegions);
   }

   @Nullable
   public IntBoundingBox getBoxWithinChunkForRegion(String regionName, int chunkX, int chunkZ) {
      Box box = (Box)this.getSubRegionBoxFor(regionName, SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED).get(regionName);
      return box != null ? PositionUtils.getBoundsWithinChunkForBox(box, chunkX, chunkZ) : null;
   }

   public Set<ChunkPos> getTouchedChunks() {
      return PositionUtils.getTouchedChunks(this.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED));
   }

   public Set<ChunkPos> getTouchedChunksForRegion(String regionName) {
      return PositionUtils.getTouchedChunks(this.getSubRegionBoxFor(regionName, SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED));
   }

   private void checkAreSubRegionsModified() {
      Map<String, BlockPos> areaPositions = this.schematic.getAreaPositions();
      if (areaPositions.size() != this.relativeSubRegionPlacements.size()) {
         this.regionPlacementsModified = true;
      } else {
         for (Entry<String, BlockPos> entry : areaPositions.entrySet()) {
            SubRegionPlacement placement = this.relativeSubRegionPlacements.get(entry.getKey());
            if (placement == null || placement.isRegionPlacementModified(entry.getValue())) {
               this.regionPlacementsModified = true;
               return;
            }
         }

         this.regionPlacementsModified = false;
      }
   }

   public void moveSubRegionTo(String regionName, BlockPos newPos, IStringConsumer feedback) {
      if (this.isLocked()) {
         feedback.setString("litematica.message.placement.cant_modify_is_locked");
      } else {
         if (this.relativeSubRegionPlacements.containsKey(regionName)) {
            this.placementManager.onPrePlacementChange(this);
            newPos = newPos.subtract(this.origin);
            newPos = PositionUtils.getReverseTransformedBlockPos(newPos, this.mirror, this.rotation);
            this.relativeSubRegionPlacements.get(regionName).setPos(newPos);
            this.onModified(regionName, this.placementManager);
         }
      }
   }

   public void setSubRegionRotation(String regionName, Rotation rotation, IMessageConsumer feedback) {
      if (this.isLocked()) {
         feedback.addMessage(MessageType.ERROR, "litematica.message.placement.cant_modify_is_locked", new Object[0]);
      } else {
         if (this.relativeSubRegionPlacements.containsKey(regionName)) {
            this.placementManager.onPrePlacementChange(this);
            SubRegionPlacement placement = this.relativeSubRegionPlacements.get(regionName);
            placement.setRotation(rotation);
            this.onModified(regionName, this.placementManager);
         }
      }
   }

   public void setSubRegionMirror(String regionName, Mirror mirror, IMessageConsumer feedback) {
      if (this.isLocked()) {
         feedback.addMessage(MessageType.ERROR, "litematica.message.placement.cant_modify_is_locked", new Object[0]);
      } else {
         if (this.relativeSubRegionPlacements.containsKey(regionName)) {
            this.placementManager.onPrePlacementChange(this);
            this.relativeSubRegionPlacements.get(regionName).setMirror(mirror);
            this.onModified(regionName, this.placementManager);
         }
      }
   }

   public void setSubRegionsEnabledState(boolean state, Collection<SubRegionPlacement> subRegions, IMessageConsumer feedback) {
      this.placementManager.onPrePlacementChange(this);

      for (SubRegionPlacement placement : subRegions) {
         placement = this.relativeSubRegionPlacements.get(placement.getName());
         if (placement != null && placement.isEnabled() != state) {
            placement.setEnabled(state);
         }
      }

      this.checkAreSubRegionsModified();
      this.onModified(this.placementManager);
   }

   public void toggleSubRegionEnabled(String regionName, IMessageConsumer feedback) {
      if (this.relativeSubRegionPlacements.containsKey(regionName)) {
         this.placementManager.onPrePlacementChange(this);
         this.relativeSubRegionPlacements.get(regionName).toggleEnabled();
         this.onModified(regionName, this.placementManager);
      }
   }

   public void toggleSubRegionIgnoreEntities(String regionName, IMessageConsumer feedback) {
      if (this.relativeSubRegionPlacements.containsKey(regionName)) {
         this.placementManager.onPrePlacementChange(this);
         this.relativeSubRegionPlacements.get(regionName).toggleIgnoreEntities();
         this.onModified(regionName, this.placementManager);
      }
   }

   public void resetAllSubRegionsToSchematicValues(IStringConsumer feedback) {
      this.resetAllSubRegionsToSchematicValues(feedback, true);
   }

   public void resetAllSubRegionsToSchematicValues(IStringConsumer feedback, boolean updatePlacementManager) {
      if (this.isLocked()) {
         feedback.setString("litematica.message.placement.cant_modify_is_locked");
      } else {
         if (updatePlacementManager) {
            this.placementManager.onPrePlacementChange(this);
         }

         SchematicPlacementEventHandler.getInstance().onPlacementReset(this);
         Map<String, BlockPos> areaPositions = this.schematic.getAreaPositions();
         this.relativeSubRegionPlacements.clear();
         this.regionPlacementsModified = false;

         for (Entry<String, BlockPos> entry : areaPositions.entrySet()) {
            String name = entry.getKey();
            this.relativeSubRegionPlacements.put(name, new SubRegionPlacement(entry.getValue(), name));
         }

         if (updatePlacementManager) {
            this.onModified(this.placementManager);
         }
      }
   }

   public void resetSubRegionToSchematicValues(String regionName, IMessageConsumer feedback) {
      if (this.isLocked()) {
         feedback.addMessage(MessageType.ERROR, "litematica.message.placement.cant_modify_is_locked", new Object[0]);
      } else {
         BlockPos pos = this.schematic.getSubRegionPosition(regionName);
         SubRegionPlacement placement = this.relativeSubRegionPlacements.get(regionName);
         if (pos != null && placement != null) {
            this.placementManager.onPrePlacementChange(this);
            placement.resetToOriginalValues();
            this.onModified(regionName, this.placementManager);
         }
      }
   }

   public void setEnabled(boolean enabled) {
      if (enabled != this.enabled) {
         this.placementManager.onPrePlacementChange(this);
         this.enabled = enabled;
         SchematicPlacementEventHandler.getInstance().onSetEnabled(this, enabled);
         this.onModified(this.placementManager);
      }
   }

   public void toggleEnabled() {
      this.setEnabled(!this.enabled);
   }

   public void setRenderSchematic(boolean render) {
      if (render != this.enableRender) {
         this.placementManager.onPrePlacementChange(this);
         this.enableRender = render;
         SchematicPlacementEventHandler.getInstance().onSetRender(this, render);
         this.onModified(this.placementManager);
      }
   }

   public void toggleSubRegionRenderingEnabled(String regionName) {
      SubRegionPlacement placement = this.relativeSubRegionPlacements.get(regionName);
      if (placement != null) {
         placement.toggleRenderingEnabled();
      }
   }

   public SchematicPlacement setOrigin(BlockPos origin, IStringConsumer feedback) {
      if (this.isLocked()) {
         feedback.setString("litematica.message.placement.cant_modify_is_locked");
         return this;
      }

      origin = PositionUtils.getModifiedPartiallyLockedPosition(this.origin, origin, this.coordinateLockMask);
      if (!this.origin.equals(origin)) {
         this.placementManager.onPrePlacementChange(this);
         this.origin = origin;
         SchematicPlacementEventHandler.getInstance().onSetOrigin(this, origin);
         this.onModified(this.placementManager);
      }

      return this;
   }

   public SchematicPlacement setRotation(Rotation rotation, IMessageConsumer feedback) {
      if (this.isLocked()) {
         feedback.addMessage(MessageType.ERROR, "litematica.message.placement.cant_modify_is_locked", new Object[0]);
         return this;
      }

      if (this.rotation != rotation) {
         this.placementManager.onPrePlacementChange(this);
         this.rotation = rotation;
         SchematicPlacementEventHandler.getInstance().onSetRotation(this, rotation);
         this.onModified(this.placementManager);
      }

      return this;
   }

   public SchematicPlacement setMirror(Mirror mirror, IMessageConsumer feedback) {
      if (this.isLocked()) {
         feedback.addMessage(MessageType.ERROR, "litematica.message.placement.cant_modify_is_locked", new Object[0]);
         return this;
      }

      if (this.mirror != mirror) {
         this.placementManager.onPrePlacementChange(this);
         this.mirror = mirror;
         SchematicPlacementEventHandler.getInstance().onSetMirror(this, mirror);
         this.onModified(this.placementManager);
      }

      return this;
   }

   private SchematicPlacement setBoxesBBColorNext() {
      return this.setBoxesBBColor(getNextBoxColor());
   }

   protected void onModified(SchematicPlacementManager manager) {
      this.updateEnclosingBox();
      manager.onPostPlacementChange(this);
      OverlayRenderer.getInstance().updatePlacementCache();
   }

   protected void onModified(String regionName, SchematicPlacementManager manager) {
      this.checkAreSubRegionsModified();
      this.updateEnclosingBox();
      manager.onPostPlacementChange(this);
      OverlayRenderer.getInstance().updatePlacementCache();
   }

   public void onRemoved() {
      SchematicPlacementEventHandler.getInstance().onPlacementRemoved(this);
      USED_COLORS.remove(this.boxesBBColor);
      if (USED_COLORS.isEmpty()) {
         nextColorIndex = 0;
      }
   }

   @Nullable
   public JsonObject toJson() {
      if (this.schematic.getFile() == null) {
         return null;
      }

      JsonObject obj = new JsonObject();
      JsonArray arr = new JsonArray();
      arr.add(this.origin.getX());
      arr.add(this.origin.getY());
      arr.add(this.origin.getZ());
      obj.add("schematic", new JsonPrimitive(this.schematic.getFile().getAbsolutePath()));
      obj.add("name", new JsonPrimitive(this.name));
      obj.add("origin", arr);
      obj.add("rotation", new JsonPrimitive(this.rotation.name()));
      obj.add("mirror", new JsonPrimitive(this.mirror.name()));
      obj.add("ignore_entities", new JsonPrimitive(this.ignoreEntities()));
      obj.add("enabled", new JsonPrimitive(this.isEnabled()));
      obj.add("enable_render", new JsonPrimitive(this.enableRender));
      obj.add("render_enclosing_box", new JsonPrimitive(this.shouldRenderEnclosingBox()));
      obj.add("locked", new JsonPrimitive(this.isLocked()));
      obj.add("locked_coords", new JsonPrimitive(this.coordinateLockMask));
      obj.add("bb_color", new JsonPrimitive(this.boxesBBColor));
      obj.add("verifier_type", new JsonPrimitive(this.verifierType.getStringValue()));
      obj.add("hash_code", new JsonPrimitive(this.hashId.toString()));
      if (this.selectedSubRegionName != null) {
         obj.add("selected_region", new JsonPrimitive(this.selectedSubRegionName));
      }

      if (this.materialList != null) {
         obj.add("material_list", this.materialList.toJson());
      }

      if (!this.relativeSubRegionPlacements.isEmpty()) {
         arr = new JsonArray();

         for (Entry<String, SubRegionPlacement> entry : this.relativeSubRegionPlacements.entrySet()) {
            JsonObject placementObj = new JsonObject();
            placementObj.add("name", new JsonPrimitive(entry.getKey()));
            placementObj.add("placement", entry.getValue().toJson());
            arr.add(placementObj);
         }

         obj.add("placements", arr);
      }

      SchematicPlacementEventHandler.getInstance().onSavePlacementToJson(this, obj);
      return obj;
   }

   @Nullable
   public static SchematicPlacement fromJson(JsonObject obj) {
      if (JsonUtils.hasString(obj, "schematic")
         && JsonUtils.hasString(obj, "name")
         && JsonUtils.hasArray(obj, "origin")
         && JsonUtils.hasString(obj, "rotation")
         && JsonUtils.hasString(obj, "mirror")
         && JsonUtils.hasArray(obj, "placements")) {
         File file = new File(obj.get("schematic").getAsString());
         LitematicaSchematic schematic = SchematicHolder.getInstance().getOrLoad(file);
         if (schematic == null) {
            Litematica.LOGGER.warn("Failed to load schematic '{}'", file.getAbsolutePath());
            return null;
         }

         JsonArray posArr = obj.get("origin").getAsJsonArray();
         if (posArr.size() != 3) {
            Litematica.LOGGER.warn("Failed to load schematic placement for '{}', invalid origin position", file.getAbsolutePath());
            return null;
         }

         UUID hashCode = JsonUtils.hasString(obj, "hash_code") ? UUID.fromString(JsonUtils.getString(obj, "hash_code")) : null;
         String name = obj.get("name").getAsString();
         BlockPos pos = new BlockPos(posArr.get(0).getAsInt(), posArr.get(1).getAsInt(), posArr.get(2).getAsInt());
         Rotation rotation = Rotation.valueOf(obj.get("rotation").getAsString());
         Mirror mirror = Mirror.valueOf(obj.get("mirror").getAsString());
         boolean enabled = JsonUtils.getBoolean(obj, "enabled");
         boolean enableRender = JsonUtils.getBoolean(obj, "enable_render");
         SchematicPlacement schematicPlacement = new SchematicPlacement(schematic, pos, name, enabled, enableRender, hashCode);
         schematicPlacement.rotation = rotation;
         schematicPlacement.mirror = mirror;
         schematicPlacement.ignoreEntities = JsonUtils.getBoolean(obj, "ignore_entities");
         schematicPlacement.renderEnclosingBox = JsonUtils.getBoolean(obj, "render_enclosing_box");
         schematicPlacement.locked = JsonUtils.getBoolean(obj, "locked");
         schematicPlacement.coordinateLockMask = JsonUtils.getInteger(obj, "locked_coords");
         if (JsonUtils.hasInteger(obj, "bb_color")) {
            schematicPlacement.setBoxesBBColor(JsonUtils.getInteger(obj, "bb_color"));
         } else {
            schematicPlacement.setBoxesBBColorNext();
         }

         if (JsonUtils.hasObject(obj, "material_list")) {
            schematicPlacement.materialList = new MaterialListPlacement(schematicPlacement);
            schematicPlacement.materialList.fromJson(JsonUtils.getNestedObject(obj, "material_list", false));
         }

         if (JsonUtils.hasString(obj, "verifier_type")) {
            schematicPlacement.verifierType = BlockInfoListType.fromStringStatic(JsonUtils.getString(obj, "verifier_type"));
         }

         if (JsonUtils.hasString(obj, "selected_region")) {
            schematicPlacement.selectedSubRegionName = JsonUtils.getString(obj, "selected_region");
         }

         JsonArray placementArr = obj.get("placements").getAsJsonArray();

         for (int i = 0; i < placementArr.size(); i++) {
            JsonElement el = placementArr.get(i);
            if (el.isJsonObject()) {
               JsonObject placementObj = el.getAsJsonObject();
               if (JsonUtils.hasString(placementObj, "name") && JsonUtils.hasObject(placementObj, "placement")) {
                  SubRegionPlacement placement = SubRegionPlacement.fromJson(placementObj.get("placement").getAsJsonObject());
                  if (placement != null) {
                     String placementName = placementObj.get("name").getAsString();
                     schematicPlacement.relativeSubRegionPlacements.put(placementName, placement);
                  }
               }
            }
         }

         SchematicPlacementEventHandler.getInstance()
            .onPlacementCreateFromJson(schematicPlacement, schematic, pos, name, rotation, mirror, enabled, enableRender, obj);
         schematicPlacement.checkAreSubRegionsModified();
         schematicPlacement.updateEnclosingBox();
         return schematicPlacement;
      } else {
         return null;
      }
   }

   private static int getNextBoxColor() {
      int length = OverlayRenderer.KELLY_COLORS.length;
      int color = OverlayRenderer.KELLY_COLORS[nextColorIndex];
      nextColorIndex = (nextColorIndex + 1) % length;

      for (int i = 0; i < length; i++) {
         if (!USED_COLORS.contains(color)) {
            return color;
         }

         color = OverlayRenderer.KELLY_COLORS[nextColorIndex];
         nextColorIndex = (nextColorIndex + 1) % length;
      }

      return color;
   }

   public CompoundTag toNbt(boolean withSchematic) {
      CompoundTag compound = new CompoundTag();
      compound.putString("Name", this.name);
      compound.putString("HashCode", this.hashId.toString());
      if (withSchematic) {
         compound.put("Schematics", this.schematic.writeToNBT());
      }

      compound.put("Origin", NbtUtils.writeBlockPos(this.origin));
      compound.putInt("Rotation", this.rotation.ordinal());
      compound.putInt("Mirror", this.mirror.ordinal());
      CompoundTag subs = new CompoundTag();

      for (String name : this.relativeSubRegionPlacements.keySet()) {
         CompoundTag sub = new CompoundTag();
         SubRegionPlacement subRegionPlacement = this.relativeSubRegionPlacements.get(name);
         subs.put(name, sub);
         sub.put("Pos", NbtUtils.writeBlockPos(subRegionPlacement.getPos()));
         sub.putInt("Rotation", subRegionPlacement.getRotation().ordinal());
         sub.putInt("Mirror", subRegionPlacement.getMirror().ordinal());
         sub.putString("Name", subRegionPlacement.getName());
         sub.putBoolean("Enabled", subRegionPlacement.isEnabled());
         sub.putBoolean("IgnoreEntities", subRegionPlacement.ignoreEntities());
      }

      compound.put("SubRegions", subs);
      compound.putString("ReplaceMode", Configs.Generic.PASTE_REPLACE_BEHAVIOR.getStringValue());
      compound.putString("PasteLayerBehavior", Configs.Generic.PASTE_LAYER_BEHAVIOR.getStringValue());
      LayerRange.CODEC
         .encodeStart(NbtOps.INSTANCE, DataManager.getRenderLayerRange())
         .resultOrPartial()
         .ifPresent(range -> compound.put("RenderLayerRange", range));
      SchematicPlacementEventHandler.getInstance().onSavePlacementToNbt(this, compound);
      return compound;
   }

   @Nullable
   public static SchematicPlacement createFromNbt(CompoundTag nbt) {
      String name = nbt.getString("Name");
      UUID hashCode = nbt.contains("HashCode") ? UUID.fromString(nbt.getString("HashCode")) : null;
      LitematicaSchematic schematic = new LitematicaSchematic(Path.of(name), nbt.getCompound("Schematics"), FileType.LITEMATICA_SCHEMATIC);
      BlockPos origin = fi.dy.masa.malilib.util.nbt.NbtUtils.readBlockPosFromArrayTag(nbt, "Origin");
      Rotation rot = Rotation.values()[nbt.getInt("Rotation")];
      Mirror mirror = Mirror.values()[nbt.getInt("Mirror")];
      SchematicPlacement placement = createFor(schematic, origin, name, true, true, hashCode);
      placement.rotation = rot;
      placement.mirror = mirror;
      CompoundTag subs = nbt.getCompound("SubRegions");

      for (String key : subs.getAllKeys()) {
         CompoundTag entry = subs.getCompound(key);
         if (!entry.isEmpty()) {
            name = entry.getString("Name");
            origin = fi.dy.masa.malilib.util.nbt.NbtUtils.readBlockPosFromArrayTag(entry, "Pos");
            rot = Rotation.values()[entry.getInt("Rotation")];
            mirror = Mirror.values()[entry.getInt("Mirror")];
            boolean enabled = entry.getBoolean("Enabled");
            boolean ignore = entry.getBoolean("IgnoreEntities");
            SubRegionPlacement subRegion = new SubRegionPlacement(origin, name);
            subRegion.setMirror(mirror);
            subRegion.setRotation(rot);
            subRegion.setEnabled(enabled);
            if (ignore) {
               subRegion.toggleIgnoreEntities();
            }

            placement.relativeSubRegionPlacements.put(key, subRegion);
         }
      }

      SchematicPlacementEventHandler.getInstance()
         .onPlacementCreateFromNbt(placement, schematic, origin, name, rot, mirror, placement.enabled, placement.enableRender, nbt);
      placement.checkAreSubRegionsModified();
      placement.updateEnclosingBox();
      return placement;
   }

   @Nullable
   public static SchematicPlacement createFromNbt(@Nonnull LitematicaSchematic schematic, CompoundTag nbt) {
      String name = nbt.getString("Name");
      UUID hashCode = nbt.contains("HashCode") ? UUID.fromString(nbt.getString("HashCode")) : null;
      BlockPos origin = fi.dy.masa.malilib.util.nbt.NbtUtils.readBlockPosFromArrayTag(nbt, "Origin");
      Rotation rot = Rotation.values()[nbt.getInt("Rotation")];
      Mirror mirror = Mirror.values()[nbt.getInt("Mirror")];
      SchematicPlacement placement = createFor(schematic, origin, name, true, true, hashCode);
      placement.rotation = rot;
      placement.mirror = mirror;
      CompoundTag subs = nbt.getCompound("SubRegions");

      for (String key : subs.getAllKeys()) {
         CompoundTag entry = subs.getCompound(key);
         if (!entry.isEmpty()) {
            name = entry.getString("Name");
            origin = fi.dy.masa.malilib.util.nbt.NbtUtils.readBlockPosFromArrayTag(entry, "Pos");
            rot = Rotation.values()[entry.getInt("Rotation")];
            mirror = Mirror.values()[entry.getInt("Mirror")];
            boolean enabled = entry.getBoolean("Enabled");
            boolean ignore = entry.getBoolean("IgnoreEntities");
            SubRegionPlacement subRegion = new SubRegionPlacement(origin, name);
            subRegion.setMirror(mirror);
            subRegion.setRotation(rot);
            subRegion.setEnabled(enabled);
            if (ignore) {
               subRegion.toggleIgnoreEntities();
            }

            placement.relativeSubRegionPlacements.put(key, subRegion);
         }
      }

      SchematicPlacementEventHandler.getInstance()
         .onPlacementCreateFromNbt(placement, schematic, origin, name, rot, mirror, placement.enabled, placement.enableRender, nbt);
      placement.checkAreSubRegionsModified();
      placement.updateEnclosingBox();
      return placement;
   }
}
