package fi.dy.masa.litematica.schematic;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.data.EntitiesDataStorage;
import fi.dy.masa.litematica.mixin.world.IMixinWorldTickScheduler;
import fi.dy.masa.litematica.network.ServuxLitematicaHandler;
import fi.dy.masa.litematica.network.ServuxLitematicaPacket;
import fi.dy.masa.litematica.schematic.container.ILitematicaBlockStatePalette;
import fi.dy.masa.litematica.schematic.container.LitematicaBlockStateContainer;
import fi.dy.masa.litematica.schematic.conversion.SchematicConversionFixers;
import fi.dy.masa.litematica.schematic.conversion.SchematicConversionMaps;
import fi.dy.masa.litematica.schematic.conversion.SchematicConverter;
import fi.dy.masa.litematica.schematic.conversion.SchematicDowngradeConverter;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.schematic.transmit.SchematicBufferManager;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.util.BlockUtils;
import fi.dy.masa.litematica.util.DataFixerMode;
import fi.dy.masa.litematica.util.EntityUtils;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.litematica.util.ReplaceBehavior;
import fi.dy.masa.litematica.util.SchematicPlacingUtils;
import fi.dy.masa.litematica.util.WorldUtils;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.interfaces.IStringConsumer;
import fi.dy.masa.malilib.util.FileNameUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.Schema;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.nbt.NbtUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class LitematicaSchematic {
   public static final String FILE_EXTENSION = ".litematic";
   public static final int SCHEMATIC_VERSION_1_13_2 = 5;
   public static final int MINECRAFT_DATA_VERSION_1_12 = 1139;
   public static final int MINECRAFT_DATA_VERSION_1_13_2 = 1631;
   public static final int MINECRAFT_DATA_VERSION_1_20_4 = 3700;
   public static final int MINECRAFT_DATA_VERSION = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
   public static final int SCHEMATIC_VERSION = 7;
   public static final int SCHEMATIC_VERSION_SUB = 1;
   private final Map<String, LitematicaBlockStateContainer> blockContainers = new HashMap<>();
   private final Map<String, Map<BlockPos, CompoundTag>> tileEntities = new HashMap<>();
   private final Map<String, Map<BlockPos, ScheduledTick<Block>>> pendingBlockTicks = new HashMap<>();
   private final Map<String, Map<BlockPos, ScheduledTick<Fluid>>> pendingFluidTicks = new HashMap<>();
   private final Map<String, List<LitematicaSchematic.EntityInfo>> entities = new HashMap<>();
   private final Map<String, BlockPos> subRegionPositions = new HashMap<>();
   private final Map<String, BlockPos> subRegionSizes = new HashMap<>();
   private final SchematicMetadata metadata = new SchematicMetadata();
   private final SchematicConverter converter;
   private int totalBlocksReadFromWorld;
   @Nullable
   private final File schematicFile;
   private final FileType schematicType;

   public LitematicaSchematic(Path file, CompoundTag nbt, FileType type) {
      this.readFromNBT(nbt);
      this.schematicFile = file.toFile();
      this.schematicType = type;
      this.converter = SchematicConverter.createForLitematica();
   }

   private LitematicaSchematic(@Nullable File file) {
      this(file, FileType.LITEMATICA_SCHEMATIC);
   }

   private LitematicaSchematic(@Nullable File file, FileType schematicType) {
      this.schematicFile = file;
      this.schematicType = schematicType;
      this.converter = SchematicConverter.createForLitematica();
   }

   private LitematicaSchematic(@Nullable Path file, FileType schematicType) {
      this.schematicFile = file.toFile();
      this.schematicType = schematicType;
      this.converter = SchematicConverter.createForLitematica();
   }

   @Nullable
   public File getFile() {
      return this.schematicFile;
   }

   public Vec3i getTotalSize() {
      return this.metadata.getEnclosingSize();
   }

   public int getTotalBlocksReadFromWorld() {
      return this.totalBlocksReadFromWorld;
   }

   public SchematicMetadata getMetadata() {
      return this.metadata;
   }

   public int getSubRegionCount() {
      return this.blockContainers.size();
   }

   @Nullable
   public BlockPos getSubRegionPosition(String areaName) {
      return this.subRegionPositions.get(areaName);
   }

   public Map<String, BlockPos> getAreaPositions() {
      Builder<String, BlockPos> builder = ImmutableMap.builder();

      for (String name : this.subRegionPositions.keySet()) {
         BlockPos pos = this.subRegionPositions.get(name);
         builder.put(name, pos);
      }

      return builder.build();
   }

   public Map<String, BlockPos> getAreaSizes() {
      Builder<String, BlockPos> builder = ImmutableMap.builder();

      for (String name : this.subRegionSizes.keySet()) {
         BlockPos pos = this.subRegionSizes.get(name);
         builder.put(name, pos);
      }

      return builder.build();
   }

   @Nullable
   public BlockPos getAreaSize(String regionName) {
      return this.subRegionSizes.get(regionName);
   }

   @Nullable
   public Vec3i getAreaSizeAsVec3i(String regionName) {
      return (Vec3i)this.subRegionSizes.get(regionName);
   }

   public Map<String, Box> getAreas() {
      Builder<String, Box> builder = ImmutableMap.builder();

      for (String name : this.subRegionPositions.keySet()) {
         BlockPos pos = this.subRegionPositions.get(name);
         BlockPos posEndRel = PositionUtils.getRelativeEndPositionFromAreaSize((Vec3i)this.subRegionSizes.get(name));
         Box box = new Box(pos, pos.offset(posEndRel), name);
         builder.put(name, box);
      }

      return builder.build();
   }

   @Nullable
   public static LitematicaSchematic createFromWorld(
      Level world, AreaSelection area, LitematicaSchematic.SchematicSaveInfo info, String author, IStringConsumer feedback
   ) {
      List<Box> boxes = PositionUtils.getValidBoxes(area);
      if (boxes.isEmpty()) {
         feedback.setString(StringUtils.translate("litematica.error.schematic.create.no_selections", new Object[0]));
         return null;
      }

      LitematicaSchematic schematic = new LitematicaSchematic(null);
      long time = System.currentTimeMillis();
      BlockPos origin = area.getEffectiveOrigin();
      schematic.setSubRegionPositions(boxes, origin);
      schematic.setSubRegionSizes(boxes);
      schematic.takeBlocksFromWorld(world, boxes, info);
      if (!info.ignoreEntities) {
         schematic.takeEntitiesFromWorld(world, boxes, origin);
      }

      schematic.metadata.setAuthor(author);
      schematic.metadata.setName(area.getName());
      schematic.metadata.setTimeCreated(time);
      schematic.metadata.setTimeModified(time);
      schematic.metadata.setRegionCount(boxes.size());
      schematic.metadata.setTotalVolume(PositionUtils.getTotalVolume(boxes));
      schematic.metadata.setEnclosingSize(PositionUtils.getEnclosingAreaSize(boxes));
      schematic.metadata.setTotalBlocks(schematic.totalBlocksReadFromWorld);
      schematic.metadata.setSchematicVersion(7);
      schematic.metadata.setMinecraftDataVersion(MINECRAFT_DATA_VERSION);
      schematic.metadata.setFileType(FileType.LITEMATICA_SCHEMATIC);
      return schematic;
   }

   public static LitematicaSchematic createEmptySchematic(AreaSelection area, String author) {
      List<Box> boxes = PositionUtils.getValidBoxes(area);
      if (boxes.isEmpty()) {
         InfoUtils.showGuiOrInGameMessage(
            MessageType.ERROR, StringUtils.translate("litematica.error.schematic.create.no_selections", new Object[0]), new Object[0]
         );
         return null;
      }

      LitematicaSchematic schematic = new LitematicaSchematic(null);
      schematic.setSubRegionPositions(boxes, area.getEffectiveOrigin());
      schematic.setSubRegionSizes(boxes);
      schematic.metadata.setAuthor(author);
      schematic.metadata.setName(area.getName());
      schematic.metadata.setRegionCount(boxes.size());
      schematic.metadata.setTotalVolume(PositionUtils.getTotalVolume(boxes));
      schematic.metadata.setEnclosingSize(PositionUtils.getEnclosingAreaSize(boxes));
      schematic.metadata.setSchematicVersion(7);
      schematic.metadata.setMinecraftDataVersion(MINECRAFT_DATA_VERSION);
      schematic.metadata.setFileType(FileType.LITEMATICA_SCHEMATIC);

      for (Box box : boxes) {
         String regionName = box.getName();
         BlockPos size = box.getSize();
         int sizeX = Math.abs(size.getX());
         int sizeY = Math.abs(size.getY());
         int sizeZ = Math.abs(size.getZ());
         LitematicaBlockStateContainer container = new LitematicaBlockStateContainer(sizeX, sizeY, sizeZ);
         schematic.blockContainers.put(regionName, container);
         schematic.tileEntities.put(regionName, new HashMap<>());
         schematic.entities.put(regionName, new ArrayList<>());
         schematic.pendingBlockTicks.put(regionName, new HashMap<>());
         schematic.pendingFluidTicks.put(regionName, new HashMap<>());
      }

      return schematic;
   }

   public static LitematicaSchematic createEmptySchematicFromExisting(@Nonnull LitematicaSchematic existing, String newAuthor) {
      LitematicaSchematic newSchematic = new LitematicaSchematic((File)null, existing.schematicType);
      if (!newAuthor.isEmpty()) {
         newSchematic.metadata.setAuthor(newAuthor);
      } else {
         newSchematic.metadata.setAuthor(existing.getMetadata().getAuthor());
      }

      newSchematic.metadata.setName(existing.getMetadata().getName());
      newSchematic.metadata.setDescription(existing.getMetadata().getDescription());
      newSchematic.metadata.setTimeCreated(existing.getMetadata().getTimeCreated());
      newSchematic.metadata.setTimeModifiedToNow();
      newSchematic.metadata.setRegionCount(existing.getMetadata().getRegionCount());
      newSchematic.metadata.setTotalVolume(existing.getMetadata().getTotalVolume());
      newSchematic.metadata.setTotalBlocks(existing.getMetadata().getTotalBlocks());
      newSchematic.metadata.setEnclosingSize(existing.getMetadata().getEnclosingSize());
      newSchematic.metadata.setSchematicVersion(existing.getMetadata().getSchematicVersion());
      newSchematic.metadata.setMinecraftDataVersion(existing.getMetadata().getMinecraftDataVersion());
      newSchematic.metadata.setFileType(existing.getMetadata().getFileType());
      return newSchematic;
   }

   public boolean downgradeV7toV6Schematic(LitematicaSchematic v7Schematic) {
      Map<String, Box> areas = v7Schematic.getAreas();

      for (Box box : areas.values()) {
         String regionName = box.getName();
         BlockPos size = box.getSize();
         int sizeX = Math.abs(size.getX());
         int sizeY = Math.abs(size.getY());
         int sizeZ = Math.abs(size.getZ());
         this.blockContainers.put(regionName, v7Schematic.blockContainers.get(regionName));
         this.tileEntities.put(regionName, this.downgradeTileEntities_to_1_20_4(v7Schematic.tileEntities.get(regionName), MINECRAFT_DATA_VERSION));
         ListTag list = this.writeEntitiesToNBT(v7Schematic.entities.get(regionName));
         list = this.downgradeEntities_to_1_20_4(list, MINECRAFT_DATA_VERSION);
         this.entities.put(regionName, this.readEntitiesFromNBT(list));
         this.pendingBlockTicks.put(regionName, v7Schematic.pendingBlockTicks.get(regionName));
         this.pendingFluidTicks.put(regionName, v7Schematic.pendingFluidTicks.get(regionName));
         this.subRegionPositions.put(regionName, v7Schematic.subRegionPositions.get(regionName));
         this.subRegionSizes.put(regionName, v7Schematic.subRegionSizes.get(regionName));
      }

      return false;
   }

   public void takeEntityDataFromSchematicaSchematic(SchematicaSchematic schematic, String subRegionName) {
      this.tileEntities.put(subRegionName, schematic.getTiles());
      this.entities.put(subRegionName, schematic.getEntities());
   }

   public boolean placeToWorld(Level world, SchematicPlacement schematicPlacement, boolean notifyNeighbors) {
      return this.placeToWorld(world, schematicPlacement, notifyNeighbors, false);
   }

   public boolean placeToWorld(Level world, SchematicPlacement schematicPlacement, boolean notifyNeighbors, boolean ignoreEntities) {
      WorldUtils.setShouldPreventBlockUpdates(world, true);
      ImmutableMap<String, SubRegionPlacement> relativePlacements = schematicPlacement.getEnabledRelativeSubRegionPlacements();
      BlockPos origin = schematicPlacement.getOrigin();
      UnmodifiableIterator var7 = relativePlacements.keySet().iterator();

      while (var7.hasNext()) {
         String regionName = (String)var7.next();
         SubRegionPlacement placement = (SubRegionPlacement)relativePlacements.get(regionName);
         if (placement.isEnabled()) {
            BlockPos regionPos = placement.getPos();
            BlockPos regionSize = this.subRegionSizes.get(regionName);
            LitematicaBlockStateContainer container = this.blockContainers.get(regionName);
            Map<BlockPos, CompoundTag> tileMap = this.tileEntities.get(regionName);
            List<LitematicaSchematic.EntityInfo> entityList = this.entities.get(regionName);
            Map<BlockPos, ScheduledTick<Block>> scheduledBlockTicks = this.pendingBlockTicks.get(regionName);
            Map<BlockPos, ScheduledTick<Fluid>> scheduledFluidTicks = this.pendingFluidTicks.get(regionName);
            if (regionPos != null && regionSize != null && container != null && tileMap != null) {
               this.placeBlocksToWorld(
                  world,
                  origin,
                  regionPos,
                  regionSize,
                  schematicPlacement,
                  placement,
                  container,
                  tileMap,
                  scheduledBlockTicks,
                  scheduledFluidTicks,
                  notifyNeighbors
               );
            } else {
               Litematica.LOGGER.warn("Invalid/missing schematic data in schematic '{}' for sub-region '{}'", this.metadata.getName(), regionName);
            }

            if (!ignoreEntities && !schematicPlacement.ignoreEntities() && !placement.ignoreEntities() && entityList != null) {
               this.placeEntitiesToWorld(world, origin, regionPos, regionSize, schematicPlacement, placement, entityList);
            }
         }
      }

      WorldUtils.setShouldPreventBlockUpdates(world, false);
      return true;
   }

   private boolean placeBlocksToWorld(
      Level world,
      BlockPos origin,
      BlockPos regionPos,
      BlockPos regionSize,
      SchematicPlacement schematicPlacement,
      SubRegionPlacement placement,
      LitematicaBlockStateContainer container,
      Map<BlockPos, CompoundTag> tileMap,
      @Nullable Map<BlockPos, ScheduledTick<Block>> scheduledBlockTicks,
      @Nullable Map<BlockPos, ScheduledTick<Fluid>> scheduledFluidTicks,
      boolean notifyNeighbors
   ) {
      BlockPos posEndRelSub = PositionUtils.getRelativeEndPositionFromAreaSize(regionSize);
      BlockPos posEndRel = posEndRelSub.offset(regionPos);
      BlockPos posMinRel = PositionUtils.getMinCorner(regionPos, posEndRel);
      BlockPos regionPosTransformed = PositionUtils.getTransformedBlockPos(regionPos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
      BlockPos regionPosAbs = regionPosTransformed.offset(origin);
      int sizeX = Math.abs(regionSize.getX());
      int sizeY = Math.abs(regionSize.getY());
      int sizeZ = Math.abs(regionSize.getZ());
      BlockState barrier = Blocks.BARRIER.defaultBlockState();
      boolean ignoreInventories = Configs.Generic.PASTE_IGNORE_INVENTORY.getBooleanValue();
      MutableBlockPos posMutable = new MutableBlockPos();
      ReplaceBehavior replace = (ReplaceBehavior)Configs.Generic.PASTE_REPLACE_BEHAVIOR.getOptionListValue();
      Rotation rotationCombined = schematicPlacement.getRotation().getRotated(placement.getRotation());
      Mirror mirrorMain = schematicPlacement.getMirror();
      Mirror mirrorSub = placement.getMirror();
      if (mirrorSub != Mirror.NONE
         && (schematicPlacement.getRotation() == Rotation.CLOCKWISE_90 || schematicPlacement.getRotation() == Rotation.COUNTERCLOCKWISE_90)) {
         mirrorSub = mirrorSub == Mirror.FRONT_BACK ? Mirror.LEFT_RIGHT : Mirror.FRONT_BACK;
      }

      int bottomY = world.getMinBuildHeight();
      int topY = world.getMaxBuildHeight();
      int tmp = posMinRel.getY() - regionPos.getY() + regionPosTransformed.getY() + origin.getY();
      int startY = 0;
      int endY = sizeY;
      if (tmp < bottomY) {
         startY += bottomY - tmp;
      }

      tmp = posMinRel.getY() - regionPos.getY() + regionPosTransformed.getY() + origin.getY() + (endY - 1);
      if (tmp > topY) {
         endY -= tmp - topY;
      }

      for (int y = startY; y < endY; y++) {
         for (int z = 0; z < sizeZ; z++) {
            for (int x = 0; x < sizeX; x++) {
               BlockState state = container.get(x, y, z);
               if (state.getBlock() != Blocks.STRUCTURE_VOID) {
                  posMutable.set(x, y, z);
                  CompoundTag teNBT = tileMap.get(posMutable);
                  posMutable.set(posMinRel.getX() + x - regionPos.getX(), posMinRel.getY() + y - regionPos.getY(), posMinRel.getZ() + z - regionPos.getZ());
                  BlockPos pos = PositionUtils.getTransformedPlacementPosition(posMutable, schematicPlacement, placement);
                  pos = pos.offset(regionPosTransformed).offset(origin);
                  BlockState stateOld = world.getBlockState(pos);
                  if ((replace != ReplaceBehavior.NONE || stateOld.isAir()) && (replace != ReplaceBehavior.WITH_NON_AIR || !state.isAir())) {
                     if (mirrorMain != Mirror.NONE) {
                        state = state.mirror(mirrorMain);
                     }

                     if (mirrorSub != Mirror.NONE) {
                        state = state.mirror(mirrorSub);
                     }

                     if (rotationCombined != Rotation.NONE) {
                        state = state.rotate(rotationCombined);
                     }

                     if (stateOld != state || state.hasBlockEntity()) {
                        BlockEntity teOld = world.getBlockEntity(pos);
                        if (teOld != null) {
                           if (teOld instanceof Container) {
                              ((Container)teOld).clearContent();
                           }

                           world.setBlock(pos, barrier, 20);
                        }

                        if (world.setBlock(pos, state, 18) && teNBT != null) {
                           BlockEntity te = world.getBlockEntity(pos);
                           if (te != null) {
                              teNBT = teNBT.copy();
                              teNBT.putInt("x", pos.getX());
                              teNBT.putInt("y", pos.getY());
                              teNBT.putInt("z", pos.getZ());
                              if (ignoreInventories) {
                                 teNBT.remove("Items");
                              }

                              try {
                                 te.loadWithComponents(teNBT, world.registryAccess());
                                 if (ignoreInventories && te instanceof Container) {
                                    ((Container)te).clearContent();
                                 }
                              } catch (Exception e) {
                                 Litematica.LOGGER.warn("Failed to load TileEntity data for {} @ {}", state, pos);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return true;
   }

   private void placeEntitiesToWorld(
      Level world,
      BlockPos origin,
      BlockPos regionPos,
      BlockPos regionSize,
      SchematicPlacement schematicPlacement,
      SubRegionPlacement placement,
      List<LitematicaSchematic.EntityInfo> entityList
   ) {
      BlockPos regionPosRelTransformed = PositionUtils.getTransformedBlockPos(regionPos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
      int offX = regionPosRelTransformed.getX() + origin.getX();
      int offY = regionPosRelTransformed.getY() + origin.getY();
      int offZ = regionPosRelTransformed.getZ() + origin.getZ();
      Rotation rotationCombined = schematicPlacement.getRotation().getRotated(placement.getRotation());
      Mirror mirrorMain = schematicPlacement.getMirror();
      Mirror mirrorSub = placement.getMirror();
      if (mirrorSub != Mirror.NONE
         && (schematicPlacement.getRotation() == Rotation.CLOCKWISE_90 || schematicPlacement.getRotation() == Rotation.COUNTERCLOCKWISE_90)) {
         mirrorSub = mirrorSub == Mirror.FRONT_BACK ? Mirror.LEFT_RIGHT : Mirror.FRONT_BACK;
      }

      for (LitematicaSchematic.EntityInfo info : entityList) {
         Entity entity = EntityUtils.createEntityAndPassengersFromNBT(info.nbt, world);
         if (entity != null) {
            Vec3 pos = info.posVec;
            pos = PositionUtils.getTransformedPosition(pos, schematicPlacement.getMirror(), schematicPlacement.getRotation());
            pos = PositionUtils.getTransformedPosition(pos, placement.getMirror(), placement.getRotation());
            double x = pos.x + offX;
            double y = pos.y + offY;
            double z = pos.z + offZ;
            SchematicPlacingUtils.rotateEntity(entity, x, y, z, rotationCombined, mirrorMain, mirrorSub);
            EntityUtils.spawnEntityAndPassengersInWorld(entity, world);
         }
      }
   }

   private void takeEntitiesFromWorld(Level world, List<Box> boxes, BlockPos origin) {
      for (Box box : boxes) {
         AABB bb = PositionUtils.createEnclosingAABB(box.getPos1(), box.getPos2());
         BlockPos regionPosAbs = box.getPos1();
         List<LitematicaSchematic.EntityInfo> list = new ArrayList<>();

         for (Entity entity : world.getEntities(null, bb, EntityUtils.NOT_PLAYER)) {
            CompoundTag tag = new CompoundTag();
            if (entity.save(tag)) {
               Vec3 posVec = new Vec3(entity.getX() - regionPosAbs.getX(), entity.getY() - regionPosAbs.getY(), entity.getZ() - regionPosAbs.getZ());
               NbtUtils.writeEntityPositionToTag(posVec, tag);
               list.add(new LitematicaSchematic.EntityInfo(posVec, tag));
            }
         }

         this.entities.put(box.getName(), list);
      }
   }

   public void takeEntitiesFromWorldWithinChunk(
      Level world,
      int chunkX,
      int chunkZ,
      ImmutableMap<String, IntBoundingBox> volumes,
      ImmutableMap<String, Box> boxes,
      Set<UUID> existingEntities,
      BlockPos origin
   ) {
      UnmodifiableIterator var8 = volumes.entrySet().iterator();

      while (var8.hasNext()) {
         Entry<String, IntBoundingBox> entry = (Entry<String, IntBoundingBox>)var8.next();
         String regionName = entry.getKey();
         List<LitematicaSchematic.EntityInfo> list = this.entities.get(regionName);
         Box box = (Box)boxes.get(regionName);
         if (box != null && list != null) {
            AABB bb = PositionUtils.createAABBFrom(entry.getValue());
            List<Entity> entities = world.getEntities(null, bb, EntityUtils.NOT_PLAYER);
            BlockPos regionPosAbs = box.getPos1();

            for (Entity entity : entities) {
               UUID uuid = entity.getUUID();
               if (!existingEntities.contains(uuid)) {
                  CompoundTag tag = new CompoundTag();
                  if (EntitiesDataStorage.getInstance().hasServuxServer()) {
                     CompoundTag serverTags = EntitiesDataStorage.getInstance().getFromEntityCacheNbt(entity.getId());
                     if (serverTags != null && !serverTags.isEmpty()) {
                        tag.merge(serverTags);
                     }
                  } else {
                     entity.save(tag);
                  }

                  if (!tag.isEmpty()) {
                     Vec3 posVec = new Vec3(entity.getX() - regionPosAbs.getX(), entity.getY() - regionPosAbs.getY(), entity.getZ() - regionPosAbs.getZ());
                     if (entity instanceof HangingEntity decorationEntity) {
                        BlockPos p = decorationEntity.blockPosition();
                        tag.putInt("TileX", p.getX() - regionPosAbs.getX());
                        tag.putInt("TileY", p.getY() - regionPosAbs.getY());
                        tag.putInt("TileZ", p.getZ() - regionPosAbs.getZ());
                     }

                     NbtUtils.writeEntityPositionToTag(posVec, tag);
                     list.add(new LitematicaSchematic.EntityInfo(posVec, tag));
                     existingEntities.add(uuid);
                  }
               }
            }
         }
      }
   }

   private void takeBlocksFromWorld(Level world, List<Box> boxes, LitematicaSchematic.SchematicSaveInfo info) {
      MutableBlockPos posMutable = new MutableBlockPos(0, 0, 0);

      for (Box box : boxes) {
         BlockPos size = box.getSize();
         int sizeX = Math.abs(size.getX());
         int sizeY = Math.abs(size.getY());
         int sizeZ = Math.abs(size.getZ());
         LitematicaBlockStateContainer container = new LitematicaBlockStateContainer(sizeX, sizeY, sizeZ);
         Map<BlockPos, CompoundTag> tileEntityMap = new HashMap<>();
         Map<BlockPos, ScheduledTick<Block>> blockTickMap = new HashMap<>();
         Map<BlockPos, ScheduledTick<Fluid>> fluidTickMap = new HashMap<>();
         BlockPos minCorner = PositionUtils.getMinCorner(box.getPos1(), box.getPos2());
         int startX = minCorner.getX();
         int startY = minCorner.getY();
         int startZ = minCorner.getZ();
         boolean visibleOnly = info.visibleOnly;
         boolean includeSupport = info.includeSupportBlocks;

         for (int y = 0; y < sizeY; y++) {
            for (int z = 0; z < sizeZ; z++) {
               for (int x = 0; x < sizeX; x++) {
                  posMutable.set(x + startX, y + startY, z + startZ);
                  if (!visibleOnly || isExposed(world, posMutable) || includeSupport && isSupport(world, posMutable)) {
                     BlockState state = world.getBlockState(posMutable);
                     container.set(x, y, z, state);
                     if (!state.isAir()) {
                        this.totalBlocksReadFromWorld++;
                     }

                     if (state.hasBlockEntity()) {
                        BlockEntity te = world.getBlockEntity(posMutable);
                        if (te != null) {
                           BlockPos pos = new BlockPos(x, y, z);
                           CompoundTag tag = te.saveWithId(world.registryAccess());
                           NbtUtils.writeBlockPosToTag(pos, tag);
                           tileEntityMap.put(pos, tag);
                        }
                     }
                  }
               }
            }
         }

         if (world instanceof ServerLevel serverWorld) {
            IntBoundingBox tickBox = IntBoundingBox.createProper(startX, startY, startZ, startX + sizeX, startY + sizeY, startZ + sizeZ);
            long currentTick = world.getGameTime();
            this.getTicksFromScheduler(
               ((IMixinWorldTickScheduler)serverWorld.getBlockTicks()).litematica_getChunkTickSchedulers(), blockTickMap, tickBox, minCorner, currentTick
            );
            this.getTicksFromScheduler(
               ((IMixinWorldTickScheduler)serverWorld.getFluidTicks()).litematica_getChunkTickSchedulers(), fluidTickMap, tickBox, minCorner, currentTick
            );
         }

         this.blockContainers.put(box.getName(), container);
         this.tileEntities.put(box.getName(), tileEntityMap);
         this.pendingBlockTicks.put(box.getName(), blockTickMap);
         this.pendingFluidTicks.put(box.getName(), fluidTickMap);
      }
   }

   private <T> void getTicksFromScheduler(
      Long2ObjectMap<LevelChunkTicks<T>> chunkTickSchedulers,
      Map<BlockPos, ScheduledTick<T>> outputMap,
      IntBoundingBox box,
      BlockPos minCorner,
      long currentTick
   ) {
      int minCX = SectionPos.blockToSectionCoord(box.minX);
      int minCZ = SectionPos.blockToSectionCoord(box.minZ);
      int maxCX = SectionPos.blockToSectionCoord(box.maxX);
      int maxCZ = SectionPos.blockToSectionCoord(box.maxZ);

      for (int cx = minCX; cx <= maxCX; cx++) {
         for (int cz = minCZ; cz <= maxCZ; cz++) {
            long cp = ChunkPos.asLong(cx, cz);
            LevelChunkTicks<T> chunkTickScheduler = (LevelChunkTicks<T>)chunkTickSchedulers.get(cp);
            if (chunkTickScheduler != null) {
               chunkTickScheduler.getAll()
                  .filter(t -> box.containsPos(t.pos()))
                  .forEach(t -> this.addRelativeTickToMap(outputMap, (ScheduledTick<T>)t, minCorner, currentTick));
            }
         }
      }
   }

   private <T> void addRelativeTickToMap(Map<BlockPos, ScheduledTick<T>> outputMap, ScheduledTick<T> tick, BlockPos minCorner, long currentTick) {
      BlockPos pos = tick.pos();
      BlockPos relativePos = new BlockPos(pos.getX() - minCorner.getX(), pos.getY() - minCorner.getY(), pos.getZ() - minCorner.getZ());
      ScheduledTick<T> newTick = new ScheduledTick(tick.type(), relativePos, tick.triggerTick() - currentTick, tick.priority(), tick.subTickOrder());
      outputMap.put(relativePos, newTick);
   }

   public static boolean isExposed(Level world, BlockPos pos) {
      for (Direction dir : fi.dy.masa.malilib.util.PositionUtils.ALL_DIRECTIONS) {
         BlockPos posAdj = pos.relative(dir);
         BlockState stateAdj = world.getBlockState(posAdj);
         if (!stateAdj.canOcclude() || !stateAdj.isFaceSturdy(world, posAdj, dir.getOpposite())) {
            return true;
         }
      }

      return false;
   }

   public static boolean isGravityBlock(BlockState state) {
      return state.is(BlockTags.SAND) || state.is(BlockTags.CONCRETE_POWDER) || state.getBlock() == Blocks.GRAVEL;
   }

   public static boolean isGravityBlock(Level world, BlockPos pos) {
      return isGravityBlock(world.getBlockState(pos));
   }

   public static boolean supportsExposedBlocks(Level world, BlockPos pos) {
      BlockPos posUp = pos.relative(Direction.UP);
      BlockState stateUp = world.getBlockState(posUp);

      while (true) {
         if (needsSupportNonGravity(stateUp)) {
            return true;
         }

         if (!isGravityBlock(stateUp)) {
            break;
         }

         if (isExposed(world, posUp)) {
            return true;
         }

         posUp = posUp.relative(Direction.UP);
         if (posUp.getY() >= world.getMaxBuildHeight()) {
            break;
         }

         stateUp = world.getBlockState(posUp);
      }

      return false;
   }

   public static boolean needsSupportNonGravity(BlockState state) {
      Block block = state.getBlock();
      return block == Blocks.REPEATER || block == Blocks.COMPARATOR || block == Blocks.SNOW || block instanceof CarpetBlock;
   }

   public static boolean isSupport(Level world, BlockPos pos) {
      BlockPos posUp = pos.relative(Direction.UP);
      BlockState stateUp = world.getBlockState(posUp);
      return needsSupportNonGravity(stateUp) ? true : isGravityBlock(stateUp) && (isExposed(world, posUp) || supportsExposedBlocks(world, posUp));
   }

   public void takeBlocksFromWorldWithinChunk(
      Level world, ImmutableMap<String, IntBoundingBox> volumes, ImmutableMap<String, Box> boxes, LitematicaSchematic.SchematicSaveInfo info
   ) {
      MutableBlockPos posMutable = new MutableBlockPos(0, 0, 0);
      UnmodifiableIterator var6 = volumes.entrySet().iterator();

      while (var6.hasNext()) {
         Entry<String, IntBoundingBox> volumeEntry = (Entry<String, IntBoundingBox>)var6.next();
         String regionName = volumeEntry.getKey();
         IntBoundingBox bb = volumeEntry.getValue();
         Box box = (Box)boxes.get(regionName);
         if (box == null) {
            Litematica.LOGGER.error("null Box for sub-region '{}' while trying to save chunk-wise schematic", regionName);
         } else {
            LitematicaBlockStateContainer container = this.blockContainers.get(regionName);
            Map<BlockPos, CompoundTag> tileEntityMap = this.tileEntities.get(regionName);
            Map<BlockPos, ScheduledTick<Block>> blockTickMap = this.pendingBlockTicks.get(regionName);
            Map<BlockPos, ScheduledTick<Fluid>> fluidTickMap = this.pendingFluidTicks.get(regionName);
            if (container != null && tileEntityMap != null && blockTickMap != null && fluidTickMap != null) {
               BlockPos minCorner = PositionUtils.getMinCorner(box.getPos1(), box.getPos2());
               int offsetX = minCorner.getX();
               int offsetY = minCorner.getY();
               int offsetZ = minCorner.getZ();
               int startX = bb.minX - minCorner.getX();
               int startY = bb.minY - minCorner.getY();
               int startZ = bb.minZ - minCorner.getZ();
               int endX = startX + (bb.maxX - bb.minX);
               int endY = startY + (bb.maxY - bb.minY);
               int endZ = startZ + (bb.maxZ - bb.minZ);
               boolean visibleOnly = info.visibleOnly;
               boolean includeSupport = info.includeSupportBlocks;

               for (int y = startY; y <= endY; y++) {
                  for (int z = startZ; z <= endZ; z++) {
                     for (int x = startX; x <= endX; x++) {
                        posMutable.set(x + offsetX, y + offsetY, z + offsetZ);
                        if (!visibleOnly || isExposed(world, posMutable) || includeSupport && isSupport(world, posMutable)) {
                           BlockState state = world.getBlockState(posMutable);
                           container.set(x, y, z, state);
                           if (!state.isAir()) {
                              this.totalBlocksReadFromWorld++;
                           }

                           if (state.hasBlockEntity()) {
                              BlockEntity te = world.getBlockEntity(posMutable);
                              if (te != null) {
                                 BlockPos pos = new BlockPos(x, y, z);
                                 CompoundTag tag = te.saveWithId(world.registryAccess());
                                 NbtUtils.writeBlockPosToTag(pos, tag);
                                 tileEntityMap.put(pos, tag);
                              } else if (EntitiesDataStorage.getInstance().hasServuxServer()) {
                                 CompoundTag tag = EntitiesDataStorage.getInstance().getFromBlockEntityCacheNbt(posMutable);
                                 if (tag != null && !tag.isEmpty()) {
                                    BlockPos pos = new BlockPos(x, y, z);
                                    NbtUtils.writeBlockPosToTag(pos, tag);
                                    tileEntityMap.put(pos, tag);
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (world instanceof ServerLevel serverWorld) {
                  IntBoundingBox tickBox = IntBoundingBox.createProper(
                     offsetX + startX, offsetY + startY, offsetZ + startZ, offsetX + endX + 1, offsetY + endY + 1, offsetZ + endZ + 1
                  );
                  long currentTick = world.getGameTime();
                  this.getTicksFromScheduler(
                     ((IMixinWorldTickScheduler)serverWorld.getBlockTicks()).litematica_getChunkTickSchedulers(), blockTickMap, tickBox, minCorner, currentTick
                  );
                  this.getTicksFromScheduler(
                     ((IMixinWorldTickScheduler)serverWorld.getFluidTicks()).litematica_getChunkTickSchedulers(), fluidTickMap, tickBox, minCorner, currentTick
                  );
               }
            } else {
               Litematica.LOGGER.error("null map(s) for sub-region '{}' while trying to save chunk-wise schematic", regionName);
            }
         }
      }
   }

   private void setSubRegionPositions(List<Box> boxes, BlockPos areaOrigin) {
      for (Box box : boxes) {
         this.subRegionPositions.put(box.getName(), box.getPos1().subtract(areaOrigin));
      }
   }

   private void setSubRegionSizes(List<Box> boxes) {
      for (Box box : boxes) {
         this.subRegionSizes.put(box.getName(), box.getSize());
      }
   }

   @Nullable
   public LitematicaBlockStateContainer getSubRegionContainer(String regionName) {
      return this.blockContainers.get(regionName);
   }

   @Nullable
   public Map<BlockPos, CompoundTag> getBlockEntityMapForRegion(String regionName) {
      return this.tileEntities.get(regionName);
   }

   @Nullable
   public List<LitematicaSchematic.EntityInfo> getEntityListForRegion(String regionName) {
      return this.entities.get(regionName);
   }

   @Nullable
   public Map<BlockPos, ScheduledTick<Block>> getScheduledBlockTicksForRegion(String regionName) {
      return this.pendingBlockTicks.get(regionName);
   }

   @Nullable
   public Map<BlockPos, ScheduledTick<Fluid>> getScheduledFluidTicksForRegion(String regionName) {
      return this.pendingFluidTicks.get(regionName);
   }

   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("MinecraftDataVersion", MINECRAFT_DATA_VERSION);
      nbt.putInt("Version", 7);
      nbt.putInt("SubVersion", 1);
      nbt.put("Metadata", this.metadata.writeToNBT());
      nbt.put("Regions", this.writeSubRegionsToNBT());
      return nbt;
   }

   public CompoundTag writeToNBT_v6() {
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("MinecraftDataVersion", 3700);
      nbt.putInt("Version", 6);
      nbt.putInt("SubVersion", 1);
      nbt.put("Metadata", this.metadata.writeToNBT());
      nbt.put("Regions", this.writeSubRegionsToNBT());
      return nbt;
   }

   private CompoundTag writeSubRegionsToNBT() {
      CompoundTag wrapper = new CompoundTag();
      if (!this.blockContainers.isEmpty()) {
         for (String regionName : this.blockContainers.keySet()) {
            LitematicaBlockStateContainer blockContainer = this.blockContainers.get(regionName);
            Map<BlockPos, CompoundTag> tileMap = this.tileEntities.get(regionName);
            List<LitematicaSchematic.EntityInfo> entityList = this.entities.get(regionName);
            Map<BlockPos, ScheduledTick<Block>> pendingBlockTicks = this.pendingBlockTicks.get(regionName);
            Map<BlockPos, ScheduledTick<Fluid>> pendingFluidTicks = this.pendingFluidTicks.get(regionName);
            CompoundTag tag = new CompoundTag();
            tag.put("BlockStatePalette", blockContainer.getPalette().writeToNBT());
            tag.put("BlockStates", new LongArrayTag(blockContainer.getBackingLongArray()));
            tag.put("TileEntities", this.writeTileEntitiesToNBT(tileMap));
            if (pendingBlockTicks != null) {
               tag.put("PendingBlockTicks", this.writePendingTicksToNBT(pendingBlockTicks, BuiltInRegistries.BLOCK, "Block"));
            }

            if (pendingFluidTicks != null) {
               tag.put("PendingFluidTicks", this.writePendingTicksToNBT(pendingFluidTicks, BuiltInRegistries.FLUID, "Fluid"));
            }

            if (entityList != null) {
               tag.put("Entities", this.writeEntitiesToNBT(entityList));
            }

            BlockPos pos = this.subRegionPositions.get(regionName);
            tag.put("Position", NbtUtils.createBlockPosTag(pos));
            pos = this.subRegionSizes.get(regionName);
            tag.put("Size", NbtUtils.createBlockPosTag(pos));
            wrapper.put(regionName, tag);
         }
      }

      return wrapper;
   }

   private ListTag writeEntitiesToNBT(List<LitematicaSchematic.EntityInfo> entityList) {
      ListTag tagList = new ListTag();
      if (!entityList.isEmpty()) {
         for (LitematicaSchematic.EntityInfo info : entityList) {
            tagList.add(info.nbt);
         }
      }

      return tagList;
   }

   private <T> ListTag writePendingTicksToNBT(Map<BlockPos, ScheduledTick<T>> tickMap, Registry<T> registry, String tagName) {
      ListTag tagList = new ListTag();
      if (!tickMap.isEmpty()) {
         for (ScheduledTick<T> entry : tickMap.values()) {
            T target = (T)entry.type();
            ResourceLocation id = registry.getKey(target);
            if (id != null) {
               CompoundTag tag = new CompoundTag();
               tag.putString(tagName, id.toString());
               tag.putInt("Priority", entry.priority().getValue());
               tag.putLong("SubTick", entry.subTickOrder());
               tag.putInt("Time", (int)entry.triggerTick());
               tag.putInt("x", entry.pos().getX());
               tag.putInt("y", entry.pos().getY());
               tag.putInt("z", entry.pos().getZ());
               tagList.add(tag);
            }
         }
      }

      return tagList;
   }

   private ListTag writeTileEntitiesToNBT(Map<BlockPos, CompoundTag> tileMap) {
      ListTag tagList = new ListTag();
      if (!tileMap.isEmpty()) {
         tagList.addAll(tileMap.values());
      }

      return tagList;
   }

   @Deprecated(forRemoval = true)
   @Experimental
   public void sendTransmitFile(CompoundTag nbtIn, long sessionKey, boolean printMessage) {
      if (!EntitiesDataStorage.getInstance().hasServuxServer()) {
         if (printMessage) {
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.message.error.schematic_transmit_not_available", new Object[0]);
         }

         Litematica.LOGGER.error("transmitFileToServux: Cannot transmit a Litematic without having Servux present.");
      } else {
         if (printMessage) {
            InfoUtils.showGuiOrInGameMessage(MessageType.INFO, "litematica.message.schematic_transmit_start", new Object[0]);
         }

         Path file = this.getFile().toPath();
         CompoundTag output = new CompoundTag();
         int bufferSize = 16384;

         long totalBytes;
         int totalSlices;
         try {
            totalBytes = Files.size(file);
            totalSlices = (int)((totalBytes + 16384L - 1L) / 16384L);
         } catch (IOException e) {
            Litematica.LOGGER.error("sendTransmitFile: Unable to read file size; {}", e.getLocalizedMessage());
            return;
         }

         output.putString("Task", "Litematic-TransmitStart");
         output.put("FileType", (Tag)FileType.CODEC.encodeStart(NbtOps.INSTANCE, this.schematicType).getOrThrow());
         output.putLong("SliceKey", sessionKey);
         output.putInt("TotalSlices", totalSlices);
         output.putLong("TotalSize", totalBytes);
         if (!nbtIn.isEmpty()) {
            output.put("PlacementData", nbtIn);
         }

         ServuxLitematicaHandler.getInstance().encodeClientData(ServuxLitematicaPacket.ResponseC2SStart(output));
         output.putLong("SliceKey", sessionKey);
         byte[] buffer = new byte[16384];
         int currentSlice = 0;

         try (InputStream is = Files.newInputStream(file)) {
            int bytesRead = 0;
            output.putString("Task", "Litematic-TransmitData");

            while ((bytesRead = is.read(buffer, 0, 16384)) != -1) {
               output.remove("Slice");
               output.remove("Size");
               output.remove("Data");
               output.putInt("Slice", totalSlices);
               output.putInt("Size", bytesRead);
               byte[] correctedData = new byte[bytesRead];
               System.arraycopy(buffer, 0, correctedData, 0, bytesRead);
               output.putByteArray("Data", correctedData);
               ServuxLitematicaHandler.getInstance().encodeClientData(ServuxLitematicaPacket.ResponseC2SStart(output));
               currentSlice++;
            }
         } catch (Exception err) {
            if (printMessage) {
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.message.error.schematic_transmit_fail", new Object[0]);
            }

            output = new CompoundTag();
            output.putLong("SliceKey", sessionKey);
            output.putString("Task", "Litematic-TransmitCancel");
            ServuxLitematicaHandler.getInstance().encodeClientData(ServuxLitematicaPacket.ResponseC2SStart(output));
            Litematica.LOGGER.error("sliceForServux: Exception reading file; {}", err.getLocalizedMessage());
            return;
         }

         output.remove("Slice");
         output.remove("Size");
         output.remove("Data");
         output.putString("Task", "Litematic-TransmitEnd");
         ServuxLitematicaHandler.getInstance().encodeClientData(ServuxLitematicaPacket.ResponseC2SStart(output));
         Litematica.debugLog("receiveFileTransmit: Treansmitted file '{}', [tS: {}, tB: {}]", file.toAbsolutePath().toString(), totalSlices, totalBytes);
         if (printMessage) {
            InfoUtils.showGuiOrInGameMessage(MessageType.INFO, "litematica.message.schematic_transmit_complete", new Object[]{totalBytes});
         }
      }
   }

   @Deprecated(forRemoval = true)
   @Nullable
   @Experimental
   public static Pair<LitematicaSchematic, CompoundTag> receiveFileTransmit(CompoundTag nbt) {
      SchematicBufferManager manager = DataManager.getSchematicBufferManager();
      String task = nbt.getString("Task");
      long key = nbt.getLong("SliceKey");
      if (!task.isEmpty() && key != -1L) {
         switch (task) {
            case "Litematic-TransmitStart": {
               FileType type = (FileType)FileType.CODEC.parse(NbtOps.INSTANCE, nbt.get("FileType")).getPartialOrThrow();
               int totalSlices = nbt.getInt("TotalSlices");
               long totalSize = nbt.getLong("TotalSize");
               manager.createBuffer(totalSlices, totalSize, type, key, nbt.getCompound("PlacementData"));
               break;
            }
            case "Litematic-TransmitData":
               int slice = nbt.getInt("Slice");
               int size = nbt.getInt("Size");
               byte[] data = nbt.getByteArray("Data");
               if (slice < 0 || size < 0 || data.length == 0) {
                  Litematica.LOGGER.error("receiveFileTransmit: Invalid Slice Data received for session key [{}]", key);
                  return null;
               }

               manager.receiveSlice(key, slice, data, size);
               break;
            case "Litematic-TransmitCancel":
               Litematica.LOGGER.warn("receiveFileTransmit: Cancel received for session key [{}]", key);
               manager.cancelBuffer(key);
               break;
            case "Litematic-TransmitEnd": {
               int totalSlices = nbt.getInt("TotalSlices");
               long totalSize = nbt.getLong("TotalSize");
               Path dir = DataManager.getSchematicTransmitDirectory();
               CompoundTag optional = manager.getOptionalNbt(key);
               LitematicaSchematic schematic = manager.finishBuffer(key, dir);
               if (schematic == null) {
                  Litematica.LOGGER.warn("receiveFileTransmit: Failed to create Schematic for finishing session key [{}]", key);
                  return null;
               }

               Litematica.LOGGER
                  .warn("receiveFileTransmit: Received file '{}', [tS: {}, tB: {}]", schematic.getFile().getAbsoluteFile().toString(), totalSlices, totalSize);
               return Pair.of(schematic, optional);
            }
            default:
               Litematica.LOGGER.error("receiveFileTransmit: Invalid sessionKey or Task received.");
         }

         return null;
      } else {
         Litematica.LOGGER.error("receiveFileTransmit: Invalid sessionKey or Task received.");
         return null;
      }
   }

   private boolean readFromNBT(CompoundTag nbt) {
      this.blockContainers.clear();
      this.tileEntities.clear();
      this.entities.clear();
      this.pendingBlockTicks.clear();
      this.subRegionPositions.clear();
      this.subRegionSizes.clear();
      if (nbt.contains("Version", 3)) {
         int version = nbt.getInt("Version");
         int minecraftDataVersion = nbt.contains("MinecraftDataVersion")
            ? nbt.getInt("MinecraftDataVersion")
            : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
         if (version >= 1 && version <= 7) {
            if (minecraftDataVersion - MINECRAFT_DATA_VERSION > 100) {
               InfoUtils.showGuiOrInGameMessage(
                  MessageType.WARNING, "litematica.error.schematic_load.newer_minecraft_version", new Object[]{minecraftDataVersion, MINECRAFT_DATA_VERSION}
               );
            }

            this.metadata.readFromNBT(nbt.getCompound("Metadata"));
            this.metadata.setSchematicVersion(version);
            this.metadata.setMinecraftDataVersion(minecraftDataVersion);
            this.metadata.setFileType(FileType.LITEMATICA_SCHEMATIC);
            this.readSubRegionsFromNBT(nbt.getCompound("Regions"), version, minecraftDataVersion);
            return true;
         }

         InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_load.unsupported_schematic_version", new Object[]{version});
      } else {
         InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_load.no_schematic_version_information", new Object[0]);
      }

      return false;
   }

   private void readSubRegionsFromNBT(CompoundTag tag, int version, int minecraftDataVersion) {
      for (String regionName : tag.getAllKeys()) {
         if (tag.get(regionName).getId() == 10) {
            CompoundTag regionTag = tag.getCompound(regionName);
            BlockPos regionPos = NbtUtils.readBlockPos(regionTag.getCompound("Position"));
            BlockPos regionSize = NbtUtils.readBlockPos(regionTag.getCompound("Size"));
            Map<BlockPos, CompoundTag> tiles = null;
            if (regionPos != null && regionSize != null) {
               this.subRegionPositions.put(regionName, regionPos);
               this.subRegionSizes.put(regionName, regionSize);
               if (version >= 2) {
                  Map<BlockPos, CompoundTag> var18 = this.readTileEntitiesFromNBT(regionTag.getList("TileEntities", 10));
                  tiles = this.convertTileEntities_to_1_20_5(var18, minecraftDataVersion);
                  this.tileEntities.put(regionName, tiles);
                  ListTag entities = regionTag.getList("Entities", 10);
                  entities = this.convertEntities_to_1_20_5(entities, minecraftDataVersion);
                  this.entities.put(regionName, this.readEntitiesFromNBT(entities));
               } else if (version == 1) {
                  tiles = this.readTileEntitiesFromNBT_v1(regionTag.getList("TileEntities", 10));
                  this.tileEntities.put(regionName, tiles);
                  this.entities.put(regionName, this.readEntitiesFromNBT_v1(regionTag.getList("Entities", 10)));
               }

               if (version >= 3) {
                  ListTag list = regionTag.getList("PendingBlockTicks", 10);
                  this.pendingBlockTicks.put(regionName, this.readPendingTicksFromNBT(list, BuiltInRegistries.BLOCK, "Block", Blocks.AIR));
               }

               if (version >= 5) {
                  ListTag list = regionTag.getList("PendingFluidTicks", 10);
                  this.pendingFluidTicks.put(regionName, this.readPendingTicksFromNBT(list, BuiltInRegistries.FLUID, "Fluid", Fluids.EMPTY));
               }

               Tag nbtBase = regionTag.get("BlockStates");
               if (nbtBase != null && nbtBase.getId() == 12) {
                  ListTag palette = regionTag.getList("BlockStatePalette", 10);
                  long[] blockStateArr = ((LongArrayTag)nbtBase).getAsLongArray();
                  BlockPos posEndRel = PositionUtils.getRelativeEndPositionFromAreaSize(regionSize).offset(regionPos);
                  BlockPos posMin = PositionUtils.getMinCorner(regionPos, posEndRel);
                  BlockPos posMax = PositionUtils.getMaxCorner(regionPos, posEndRel);
                  BlockPos size = posMax.subtract(posMin).offset(1, 1, 1);
                  palette = this.convertBlockStatePalette_1_12_to_1_13_2(palette, version, minecraftDataVersion);
                  palette = this.convertBlockStatePalette_to_1_20_5(palette, minecraftDataVersion);
                  LitematicaBlockStateContainer container = LitematicaBlockStateContainer.createFrom(palette, blockStateArr, size);
                  if (minecraftDataVersion < MINECRAFT_DATA_VERSION) {
                     this.postProcessContainerIfNeeded(palette, container, tiles);
                  }

                  this.blockContainers.put(regionName, container);
               }
            }
         }
      }
   }

   public static boolean isSizeValid(@Nullable Vec3i size) {
      return size != null && size.getX() > 0 && size.getY() > 0 && size.getZ() > 0;
   }

   @Nullable
   private static Vec3i readSizeFromTagImpl(CompoundTag tag) {
      if (tag.contains("size", 9)) {
         ListTag tagList = tag.getList("size", 3);
         if (tagList.size() == 3) {
            return new Vec3i(tagList.getInt(0), tagList.getInt(1), tagList.getInt(2));
         }
      }

      return null;
   }

   @Nullable
   public static BlockPos readBlockPosFromNbtList(CompoundTag tag, String tagName) {
      if (tag.contains(tagName, 9)) {
         ListTag tagList = tag.getList(tagName, 3);
         if (tagList.size() == 3) {
            return new BlockPos(tagList.getInt(0), tagList.getInt(1), tagList.getInt(2));
         }
      }

      return null;
   }

   protected boolean readPaletteFromLitematicaFormatTag(ListTag tagList, ILitematicaBlockStatePalette palette) {
      int size = tagList.size();
      List<BlockState> list = new ArrayList<>(size);
      HolderGetter<Block> lookup = BuiltInRegistries.BLOCK.asLookup();

      for (int id = 0; id < size; id++) {
         CompoundTag tag = tagList.getCompound(id);
         BlockState state = net.minecraft.nbt.NbtUtils.readBlockState(lookup, tag);
         list.add(state);
      }

      return palette.setMapping(list);
   }

   public static boolean isValidSpongeSchematic(CompoundTag tag) {
      return tag.contains("Width", 99)
            && tag.contains("Height", 99)
            && tag.contains("Length", 99)
            && tag.contains("Version", 3)
            && tag.contains("Palette", 10)
            && tag.contains("BlockData", 7)
         ? isSizeValid(readSizeFromTagSponge(tag))
         : false;
   }

   public static boolean isValidSpongeSchematicv3(CompoundTag tag) {
      if (tag.contains("Schematic", 10)) {
         CompoundTag nbtV3 = tag.getCompound("Schematic");
         if (nbtV3.contains("Width", 99)
            && nbtV3.contains("Height", 99)
            && nbtV3.contains("Length", 99)
            && nbtV3.contains("Version", 3)
            && nbtV3.getInt("Version") >= 3
            && nbtV3.contains("Blocks")
            && nbtV3.contains("DataVersion")) {
            return isSizeValid(readSizeFromTagSponge(nbtV3));
         }
      }

      return false;
   }

   public static Vec3i readSizeFromTagSponge(CompoundTag tag) {
      return new Vec3i(tag.getInt("Width"), tag.getInt("Height"), tag.getInt("Length"));
   }

   protected boolean readSpongePaletteFromTag(CompoundTag tag, ILitematicaBlockStatePalette palette, int minecraftDataVersion) {
      int size = tag.getAllKeys().size();
      List<BlockState> list = new ArrayList<>(size);
      BlockState air = Blocks.AIR.defaultBlockState();

      for (int i = 0; i < size; i++) {
         list.add(air);
      }

      for (String key : tag.getAllKeys()) {
         int id = tag.getInt(key);
         Optional<BlockState> stateOptional = BlockUtils.getBlockStateFromString(key, minecraftDataVersion);
         BlockState state;
         if (stateOptional.isPresent()) {
            state = stateOptional.get();
         } else {
            InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, "Unknown block in the Sponge schematic palette: '" + key + "'", new Object[0]);
            state = LitematicaBlockStateContainer.AIR_BLOCK_STATE;
         }

         if (id < 0 || id >= size) {
            String msg = "Invalid ID in the Sponge schematic palette: '" + id + "'";
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, msg, new Object[0]);
            Litematica.LOGGER.error(msg);
            return false;
         }

         list.set(id, state);
      }

      return palette.setMapping(list);
   }

   protected boolean readSpongeBlocksFromTagMetadataOnly(CompoundTag tag, String schematicName, Vec3i size, int minecraftDataVersion, int spongeVersion) {
      new CompoundTag();
      if (spongeVersion >= 3 && tag.contains("Blocks")) {
         CompoundTag blocksTag = tag.getCompound("Blocks");
         if (!blocksTag.contains("Palette") || !blocksTag.contains("Data")) {
            return false;
         }

         byte[] blockData = blocksTag.getByteArray("Data");
         this.totalBlocksReadFromWorld = blockData.length;
      } else {
         if (!tag.contains("Palette") || !tag.contains("BlockData")) {
            return false;
         }

         byte[] blockData = tag.getByteArray("BlockData");
         this.totalBlocksReadFromWorld = blockData.length;
      }

      return true;
   }

   protected boolean readSpongeBlocksFromTag(CompoundTag tag, String schematicName, Vec3i size, int minecraftDataVersion, int spongeVersion) {
      CompoundTag blocksTag = new CompoundTag();
      CompoundTag paletteTag;
      byte[] blockData;
      int paletteSize;
      if (spongeVersion >= 3 && tag.contains("Blocks")) {
         blocksTag = tag.getCompound("Blocks");
         if (!blocksTag.contains("Palette", 10) || !blocksTag.contains("Data", 7)) {
            return false;
         }

         paletteTag = blocksTag.getCompound("Palette");
         blockData = blocksTag.getByteArray("Data");
         paletteSize = paletteTag.getAllKeys().size();
      } else {
         if (!tag.contains("Palette", 10) || !tag.contains("BlockData", 7)) {
            return false;
         }

         paletteTag = tag.getCompound("Palette");
         blockData = tag.getByteArray("BlockData");
         paletteSize = paletteTag.getAllKeys().size();
      }

      LitematicaBlockStateContainer container = LitematicaBlockStateContainer.createContainer(paletteSize, blockData, size);
      if (container == null) {
         String msg = "Failed to read blocks from Sponge schematic";
         InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, msg, new Object[0]);
         Litematica.LOGGER.error(msg);
         return false;
      }

      this.blockContainers.put(schematicName, container);
      if (!this.readSpongePaletteFromTag(paletteTag, container.getPalette(), minecraftDataVersion)) {
         return false;
      }

      if (spongeVersion >= 3) {
         if (blocksTag.isEmpty()) {
            return false;
         }

         Map<BlockPos, CompoundTag> tileEntities = this.readSpongeBlockEntitiesFromTag(blocksTag, spongeVersion);
         tileEntities = this.convertTileEntities_to_1_20_5(tileEntities, minecraftDataVersion);
         this.tileEntities.put(schematicName, tileEntities);
      }

      return true;
   }

   protected Map<BlockPos, CompoundTag> readSpongeBlockEntitiesFromTag(CompoundTag tag, int spongeVersion) {
      Map<BlockPos, CompoundTag> blockEntities = new HashMap<>();
      String tagName = spongeVersion == 1 ? "TileEntities" : "BlockEntities";
      if (!tag.contains(tagName)) {
         return blockEntities;
      }

      ListTag tagList = tag.getList(tagName, 10);
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag beTag = SchematicConversionMaps.checkForIdTag(tagList.getCompound(i));
         BlockPos pos = NbtUtils.readBlockPosFromArrayTag(beTag, "Pos");
         if (pos != null && !beTag.isEmpty()) {
            beTag.putString("id", beTag.getString("Id"));
            beTag.remove("Id");
            beTag.remove("Pos");
            if (spongeVersion == 1) {
               beTag.remove("ContentVersion");
            }

            if (spongeVersion >= 3) {
               CompoundTag beData = beTag.getCompound("Data");
               blockEntities.put(pos, beData);
            } else {
               blockEntities.put(pos, beTag);
            }
         }
      }

      return blockEntities;
   }

   protected List<LitematicaSchematic.EntityInfo> readSpongeEntitiesFromTag(CompoundTag tag, Vec3i offset, int spongeVersion) {
      List<LitematicaSchematic.EntityInfo> entities = new ArrayList<>();
      ListTag tagList = tag.getList("Entities", 10);
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag entityEntry = tagList.getCompound(i);
         Vec3 pos = NbtUtils.readVec3dFromListTag(entityEntry);
         if (pos != null && !entityEntry.isEmpty()) {
            entityEntry.putString("id", entityEntry.getString("Id"));
            entityEntry.remove("Id");
            if (spongeVersion >= 3) {
               CompoundTag entityData = entityEntry.getCompound("Data");
               if (!entityData.contains("id", 8)) {
                  entityData.putString("id", entityEntry.getString("id"));
               }

               entities.add(new LitematicaSchematic.EntityInfo(pos, SchematicConversionMaps.fixEntityTypesFrom1_21_2(entityData)));
            } else {
               pos = new Vec3(pos.x - offset.getX(), pos.y - offset.getY(), pos.z - offset.getZ());
               entities.add(new LitematicaSchematic.EntityInfo(pos, SchematicConversionMaps.fixEntityTypesFrom1_21_2(entityEntry)));
            }
         }
      }

      return entities;
   }

   public boolean readFromSpongeSchematicMetadataOnly(String name, CompoundTag tag) {
      if (isValidSpongeSchematicv3(tag)) {
         CompoundTag spongeTag = tag.getCompound("Schematic");
         tag.remove("Schematic");
         tag.merge(spongeTag);
      } else if (!isValidSpongeSchematic(tag)) {
         return false;
      }

      int spongeVersion = tag.contains("Version") ? tag.getInt("Version") : -1;
      int minecraftDataVersion = tag.contains("DataVersion") ? tag.getInt("DataVersion") : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      Vec3i size = readSizeFromTagSponge(tag);
      if (!this.readSpongeBlocksFromTagMetadataOnly(tag, name, size, minecraftDataVersion, spongeVersion)) {
         return false;
      }

      if (tag.contains("Metadata")) {
         CompoundTag metadata = tag.getCompound("Metadata");
         this.metadata.setName(metadata.contains("Name") ? metadata.getString("Name") : name);
         this.metadata.setAuthor(metadata.contains("Author") ? metadata.getString("Author") : "unknown");
         this.metadata.setTimeCreated(metadata.contains("Date") ? metadata.getLong("Date") : System.currentTimeMillis());
      } else {
         this.metadata.setAuthor("unknown");
         this.metadata.setName(name);
         this.metadata.setTimeCreated(System.currentTimeMillis());
      }

      if (tag.contains("author")) {
         this.metadata.setAuthor(tag.getString("author"));
      }

      this.metadata.setRegionCount(1);
      this.metadata.setTotalVolume(size.getX() * size.getY() * size.getZ());
      this.metadata.setEnclosingSize(size);
      this.metadata.setTimeModified(this.metadata.getTimeCreated());
      this.metadata.setTotalBlocks(this.totalBlocksReadFromWorld);
      this.metadata.setSchematicVersion(spongeVersion);
      this.metadata.setMinecraftDataVersion(minecraftDataVersion);
      this.metadata.setFileType(FileType.SPONGE_SCHEMATIC);
      return true;
   }

   public boolean readFromSpongeSchematic(String name, CompoundTag tag) {
      if (isValidSpongeSchematicv3(tag)) {
         CompoundTag spongeTag = tag.getCompound("Schematic");
         tag.remove("Schematic");
         tag.merge(spongeTag);
      } else if (!isValidSpongeSchematic(tag)) {
         return false;
      }

      int spongeVersion = tag.contains("Version") ? tag.getInt("Version") : -1;
      int minecraftDataVersion = tag.contains("DataVersion") ? tag.getInt("DataVersion") : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      Vec3i size = readSizeFromTagSponge(tag);
      if (!this.readSpongeBlocksFromTag(tag, name, size, minecraftDataVersion, spongeVersion)) {
         return false;
      }

      Vec3i offset = NbtUtils.readVec3iFromIntArray(tag, "Offset");
      if (offset == null) {
         offset = Vec3i.ZERO;
      }

      if (spongeVersion < 3) {
         Map<BlockPos, CompoundTag> tileEntities = this.readSpongeBlockEntitiesFromTag(tag, spongeVersion);
         tileEntities = this.convertTileEntities_to_1_20_5(tileEntities, minecraftDataVersion);
         this.tileEntities.put(name, tileEntities);
      }

      List<LitematicaSchematic.EntityInfo> entities = this.readSpongeEntitiesFromTag(tag, offset, spongeVersion);
      entities = this.convertSpongeEntities_to_1_20_5(entities, minecraftDataVersion);
      this.entities.put(name, entities);
      if (tag.contains("Metadata", 10)) {
         CompoundTag metadata = tag.getCompound("Metadata");
         this.metadata.setName(metadata.contains("Name", 8) ? metadata.getString("Name") : name);
         this.metadata.setAuthor(metadata.contains("Author", 8) ? metadata.getString("Author") : "unknown");
         this.metadata.setTimeCreated(metadata.contains("Date", 4) ? metadata.getLong("Date") : System.currentTimeMillis());
      } else {
         this.metadata.setAuthor("unknown");
         this.metadata.setName(name);
         this.metadata.setTimeCreated(System.currentTimeMillis());
      }

      if (tag.contains("author", 8)) {
         this.metadata.setAuthor(tag.getString("author"));
      }

      this.subRegionPositions.put(name, BlockPos.ZERO);
      this.subRegionSizes.put(name, new BlockPos(size));
      this.metadata.setRegionCount(1);
      this.metadata.setTotalVolume(size.getX() * size.getY() * size.getZ());
      this.metadata.setEnclosingSize(size);
      this.metadata.setTimeModified(this.metadata.getTimeCreated());
      this.metadata.setTotalBlocks(this.totalBlocksReadFromWorld);
      this.metadata.setSchematicVersion(spongeVersion);
      this.metadata.setMinecraftDataVersion(minecraftDataVersion);
      this.metadata.setFileType(FileType.SPONGE_SCHEMATIC);
      return true;
   }

   public boolean readFromVanillaStructureMetadataOnly(String name, CompoundTag tag) {
      Vec3i size = readSizeFromTagImpl(tag);
      if (tag.contains("palette") && tag.contains("blocks") && isSizeValid(size)) {
         int minecraftDataVersion = tag.contains("DataVersion") ? tag.getInt("DataVersion") : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
         if (tag.contains("author")) {
            this.getMetadata().setAuthor(tag.getString("author"));
         }

         this.metadata.setName(name);
         this.metadata.setRegionCount(1);
         this.metadata.setTotalVolume(size.getX() * size.getY() * size.getZ());
         this.metadata.setEnclosingSize(size);
         this.metadata.setTimeCreated(System.currentTimeMillis());
         this.metadata.setTimeModified(this.metadata.getTimeCreated());
         this.metadata.setSchematicVersion(0);
         this.metadata.setMinecraftDataVersion(minecraftDataVersion);
         this.metadata.setFileType(FileType.VANILLA_STRUCTURE);
         ListTag blockList = tag.getList("blocks", 10);
         this.metadata.setTotalBlocks(blockList.size());
         return true;
      } else {
         return false;
      }
   }

   public boolean readFromVanillaStructure(String name, CompoundTag tag) {
      Vec3i size = readSizeFromTagImpl(tag);
      if (tag.contains("palette", 9) && tag.contains("blocks", 9) && isSizeValid(size)) {
         ListTag paletteTag = tag.getList("palette", 10);
         int minecraftDataVersion = tag.contains("DataVersion") ? tag.getInt("DataVersion") : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
         Map<BlockPos, CompoundTag> tileMap = new HashMap<>();
         this.tileEntities.put(name, tileMap);
         BlockState air = Blocks.AIR.defaultBlockState();
         int paletteSize = paletteTag.size();
         List<BlockState> list = new ArrayList<>(paletteSize);
         HolderGetter<Block> lookup = BuiltInRegistries.BLOCK.asLookup();
         Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
         if (minecraftDataVersion < MINECRAFT_DATA_VERSION && effective != null) {
            Litematica.LOGGER
               .info("VanillaStructure: executing Vanilla DataFixer for Block State Palette DataVersion {} -> {}", minecraftDataVersion, MINECRAFT_DATA_VERSION);
         } else if (effective == null) {
            Litematica.LOGGER
               .warn(
                  "readFromVanillaStructure(): Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Block State Palette DataVersion {}",
                  minecraftDataVersion
               );
         }

         for (int id = 0; id < paletteSize; id++) {
            CompoundTag t = paletteTag.getCompound(id);
            if (minecraftDataVersion < MINECRAFT_DATA_VERSION && effective != null) {
               t = SchematicConversionMaps.updateBlockStates(t, minecraftDataVersion);
            }

            BlockState state = net.minecraft.nbt.NbtUtils.readBlockState(lookup, t);
            list.add(state);
         }

         BlockState zeroState = list.get(0);
         int airId = -1;

         for (int i = 0; i < paletteSize; i++) {
            if (list.get(i) == air) {
               airId = i;
               break;
            }
         }

         if (airId != 0) {
            if (airId == -1) {
               list.add(0, air);
               paletteSize++;
            } else {
               list.set(0, air);
               list.set(airId, zeroState);
            }
         }

         int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(paletteSize - 1));
         LitematicaBlockStateContainer container = new LitematicaBlockStateContainer(size.getX(), size.getY(), size.getZ(), bits, null);
         ILitematicaBlockStatePalette palette = container.getPalette();
         palette.setMapping(list);
         this.blockContainers.put(name, container);
         if (tag.contains("author", 8)) {
            this.getMetadata().setAuthor(tag.getString("author"));
         }

         this.subRegionPositions.put(name, BlockPos.ZERO);
         this.subRegionSizes.put(name, new BlockPos(size));
         this.metadata.setName(name);
         this.metadata.setRegionCount(1);
         this.metadata.setTotalVolume(size.getX() * size.getY() * size.getZ());
         this.metadata.setEnclosingSize(size);
         this.metadata.setTimeCreated(System.currentTimeMillis());
         this.metadata.setTimeModified(this.metadata.getTimeCreated());
         this.metadata.setSchematicVersion(0);
         this.metadata.setMinecraftDataVersion(minecraftDataVersion);
         this.metadata.setFileType(FileType.VANILLA_STRUCTURE);
         ListTag blockList = tag.getList("blocks", 10);
         int count = blockList.size();
         int totalBlocks = 0;

         for (int i = 0; i < count; i++) {
            CompoundTag blockTag = blockList.getCompound(i);
            BlockPos pos = readBlockPosFromNbtList(blockTag, "pos");
            if (pos == null) {
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "Failed to read block position for vanilla structure", new Object[0]);
               return false;
            }

            int id = blockTag.getInt("state");
            BlockState state;
            if (airId == -1) {
               state = palette.getBlockState(id + 1);
            } else if (airId != 0) {
               if (id == 0) {
                  state = zeroState;
               } else if (id == airId) {
                  state = air;
               } else {
                  state = palette.getBlockState(id);
               }
            } else {
               state = palette.getBlockState(id);
            }

            if (state == null) {
               state = air;
            } else if (state != air) {
               totalBlocks++;
            }

            container.set(pos.getX(), pos.getY(), pos.getZ(), state);
            if (blockTag.contains("nbt", 10)) {
               tileMap.put(pos, blockTag.getCompound("nbt"));
            }
         }

         this.metadata.setTotalBlocks(totalBlocks);
         this.entities.put(name, this.readEntitiesFromVanillaStructure(tag, minecraftDataVersion));
         return true;
      } else {
         return false;
      }
   }

   protected List<LitematicaSchematic.EntityInfo> readEntitiesFromVanillaStructure(CompoundTag tag, int minecraftDataVersion) {
      List<LitematicaSchematic.EntityInfo> entities = new ArrayList<>();
      ListTag tagList = tag.getList("entities", 10);
      int size = tagList.size();
      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      if (minecraftDataVersion < MINECRAFT_DATA_VERSION && effective != null) {
         Litematica.LOGGER
            .info("VanillaStructure: executing Vanilla DataFixer for Entities DataVersion {} -> {}", minecraftDataVersion, MINECRAFT_DATA_VERSION);
      } else if (effective == null) {
         Litematica.LOGGER
            .warn(
               "readEntitiesFromVanillaStructure(): Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Entities DataVersion {}",
               minecraftDataVersion
            );
      }

      for (int i = 0; i < size; i++) {
         CompoundTag entityData = tagList.getCompound(i);
         if (minecraftDataVersion < MINECRAFT_DATA_VERSION && effective != null) {
            entityData = SchematicConversionMaps.updateEntity(entityData, minecraftDataVersion);
         }

         Vec3 pos = readVec3dFromNbtList(entityData, "pos");
         if (pos != null && entityData.contains("nbt", 10)) {
            entities.add(new LitematicaSchematic.EntityInfo(pos, SchematicConversionMaps.fixEntityTypesFrom1_21_2(entityData.getCompound("nbt"))));
         }
      }

      return entities;
   }

   @Nullable
   public static Vec3 readVec3dFromNbtList(@Nullable CompoundTag tag, String tagName) {
      if (tag != null && tag.contains(tagName, 9)) {
         ListTag tagList = tag.getList(tagName, 6);
         if (tagList.getElementType() == 6 && tagList.size() == 3) {
            return new Vec3(tagList.getDouble(0), tagList.getDouble(1), tagList.getDouble(2));
         }
      }

      return null;
   }

   private void postProcessContainerIfNeeded(ListTag palette, LitematicaBlockStateContainer container, @Nullable Map<BlockPos, CompoundTag> tiles) {
      List<BlockState> states = getStatesFromPaletteTag(palette);
      if (this.converter.createPostProcessStateFilter(states)) {
         IdentityHashMap<BlockState, SchematicConversionFixers.IStateFixer> postProcessingFilter = this.converter.getPostProcessStateFilter();
         SchematicConverter.postProcessBlocks(container, tiles, postProcessingFilter);
      }
   }

   public static List<BlockState> getStatesFromPaletteTag(ListTag palette) {
      List<BlockState> states = new ArrayList<>();
      HolderGetter<Block> lookup = BuiltInRegistries.BLOCK.asLookup();
      int size = palette.size();

      for (int i = 0; i < size; i++) {
         CompoundTag tag = palette.getCompound(i);
         BlockState state = net.minecraft.nbt.NbtUtils.readBlockState(lookup, tag);
         if (i > 0 || state != LitematicaBlockStateContainer.AIR_BLOCK_STATE) {
            states.add(state);
         }
      }

      return states;
   }

   private ListTag convertBlockStatePalette_1_12_to_1_13_2(ListTag oldPalette, int version, int minecraftDataVersion) {
      if (version < 5 || minecraftDataVersion < 1631 && minecraftDataVersion > 0) {
         ListTag newPalette = new ListTag();
         int count = oldPalette.size();

         for (int i = 0; i < count; i++) {
            newPalette.add(SchematicConversionMaps.get_1_13_2_StateTagFor_1_12_Tag(oldPalette.getCompound(i)));
         }

         return newPalette;
      } else {
         return oldPalette;
      }
   }

   private ListTag convertBlockStatePalette_to_1_20_5(ListTag oldPalette, int minecraftDataVersion) {
      if (minecraftDataVersion < Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue()) {
         minecraftDataVersion = Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      }

      if (minecraftDataVersion >= MINECRAFT_DATA_VERSION) {
         return oldPalette;
      }

      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      if (effective == null) {
         Litematica.LOGGER
            .warn(
               "LitematicaSchematic: Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Block State Palette DataVersion {}",
               minecraftDataVersion
            );
         return oldPalette;
      }

      ListTag newPalette = new ListTag();
      int count = oldPalette.size();
      Litematica.LOGGER
         .info("LitematicaSchematic: executing Vanilla DataFixer for Block State Palette DataVersion {} -> {}", minecraftDataVersion, MINECRAFT_DATA_VERSION);

      for (int i = 0; i < count; i++) {
         newPalette.add(SchematicConversionMaps.updateBlockStates(oldPalette.getCompound(i), minecraftDataVersion));
      }

      return newPalette;
   }

   private Map<BlockPos, CompoundTag> convertTileEntities_to_1_20_5(Map<BlockPos, CompoundTag> oldTE, int minecraftDataVersion) {
      if (minecraftDataVersion < Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue()) {
         minecraftDataVersion = Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      }

      if (minecraftDataVersion >= MINECRAFT_DATA_VERSION) {
         return oldTE;
      }

      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      if (effective == null) {
         Litematica.LOGGER
            .warn(
               "LitematicaSchematic: Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Tile Entities DataVersion {}",
               minecraftDataVersion
            );
         return oldTE;
      }

      Map<BlockPos, CompoundTag> newTE = new HashMap<>();
      Litematica.LOGGER
         .info("LitematicaSchematic: executing Vanilla DataFixer for Tile Entities DataVersion {} -> {}", minecraftDataVersion, MINECRAFT_DATA_VERSION);

      for (BlockPos key : oldTE.keySet()) {
         newTE.put(key, SchematicConversionMaps.updateBlockEntity(SchematicConversionMaps.checkForIdTag(oldTE.get(key)), minecraftDataVersion));
      }

      return newTE;
   }

   private ListTag convertEntities_to_1_20_5(ListTag oldEntitiesList, int minecraftDataVersion) {
      if (minecraftDataVersion < Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue()) {
         minecraftDataVersion = Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      }

      if (minecraftDataVersion >= MINECRAFT_DATA_VERSION) {
         return oldEntitiesList;
      }

      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      if (effective == null) {
         Litematica.LOGGER
            .warn("LitematicaSchematic: Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Entities DataVersion {}", minecraftDataVersion);
         return oldEntitiesList;
      }

      ListTag newEntitiesList = new ListTag();
      int size = oldEntitiesList.size();
      Litematica.LOGGER
         .info("LitematicaSchematic: executing Vanilla DataFixer for Entities DataVersion {} -> {}", minecraftDataVersion, MINECRAFT_DATA_VERSION);

      for (int i = 0; i < size; i++) {
         newEntitiesList.add(
            SchematicConversionMaps.updateEntity(SchematicConversionMaps.fixEntityTypesFrom1_21_2(oldEntitiesList.getCompound(i)), minecraftDataVersion)
         );
      }

      return newEntitiesList;
   }

   private List<LitematicaSchematic.EntityInfo> convertSpongeEntities_to_1_20_5(List<LitematicaSchematic.EntityInfo> oldEntitiesList, int minecraftDataVersion) {
      if (minecraftDataVersion < Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue()) {
         minecraftDataVersion = Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      }

      if (minecraftDataVersion >= MINECRAFT_DATA_VERSION) {
         return oldEntitiesList;
      }

      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      if (effective == null) {
         Litematica.LOGGER
            .warn("SpongeSchematic: Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Entities DataVersion {}", minecraftDataVersion);
         return oldEntitiesList;
      }

      List<LitematicaSchematic.EntityInfo> newEntitiesList = new ArrayList<>();
      Litematica.LOGGER.info("SpongeSchematic: executing Vanilla DataFixer for Entities DataVersion {} -> {}", minecraftDataVersion, MINECRAFT_DATA_VERSION);

      for (LitematicaSchematic.EntityInfo oldEntityInfo : oldEntitiesList) {
         newEntitiesList.add(
            new LitematicaSchematic.EntityInfo(
               oldEntityInfo.posVec,
               SchematicConversionMaps.updateEntity(SchematicConversionMaps.fixEntityTypesFrom1_21_2(oldEntityInfo.nbt), minecraftDataVersion)
            )
         );
      }

      return newEntitiesList;
   }

   private Map<BlockPos, CompoundTag> downgradeTileEntities_to_1_20_4(Map<BlockPos, CompoundTag> oldTE, int minecraftDataVersion) {
      Map<BlockPos, CompoundTag> newTE = new HashMap<>();
      Litematica.LOGGER.info("LitematicaSchematic: Downgrade Tile Entities from DataVersion {} -> {}", minecraftDataVersion, 3700);

      for (BlockPos key : oldTE.keySet()) {
         newTE.put(
            key,
            SchematicDowngradeConverter.downgradeBlockEntity_to_1_20_4(oldTE.get(key), minecraftDataVersion, Minecraft.getInstance().level.registryAccess())
         );
      }

      return newTE;
   }

   private ListTag downgradeEntities_to_1_20_4(ListTag oldEntitiesList, int minecraftDataVersion) {
      ListTag newEntitiesList = new ListTag();
      int size = oldEntitiesList.size();
      Litematica.LOGGER.info("LitematicaSchematic: Downgrade Entities from DataVersion {} -> {}", minecraftDataVersion, 3700);

      for (int i = 0; i < size; i++) {
         newEntitiesList.add(
            SchematicDowngradeConverter.downgradeEntity_to_1_20_4(
               SchematicConversionMaps.fixEntityTypesFrom1_21_2(oldEntitiesList.getCompound(i)),
               minecraftDataVersion,
               Minecraft.getInstance().level.registryAccess()
            )
         );
      }

      return newEntitiesList;
   }

   private List<LitematicaSchematic.EntityInfo> readEntitiesFromNBT(ListTag tagList) {
      List<LitematicaSchematic.EntityInfo> entityList = new ArrayList<>();
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag entityData = SchematicConversionMaps.fixEntityTypesFrom1_21_2(tagList.getCompound(i));
         Vec3 posVec = NbtUtils.readEntityPositionFromTag(entityData);
         if (posVec != null && !entityData.isEmpty()) {
            entityList.add(new LitematicaSchematic.EntityInfo(posVec, entityData));
         }
      }

      return entityList;
   }

   private Map<BlockPos, CompoundTag> readTileEntitiesFromNBT(ListTag tagList) {
      Map<BlockPos, CompoundTag> tileMap = new HashMap<>();
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag tag = SchematicConversionMaps.checkForIdTag(tagList.getCompound(i));
         BlockPos pos = NbtUtils.readBlockPos(tag);
         if (pos != null && !tag.isEmpty()) {
            tileMap.put(pos, tag);
         }
      }

      return tileMap;
   }

   private <T> Map<BlockPos, ScheduledTick<T>> readPendingTicksFromNBT(ListTag tagList, Registry<T> registry, String tagName, T emptyValue) {
      Map<BlockPos, ScheduledTick<T>> tickMap = new HashMap<>();
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag tag = tagList.getCompound(i);
         if (tag.contains("Time", 99)) {
            T target = null;

            try {
               Optional<Reference<T>> opt = registry.getHolder(ResourceLocation.tryParse(tag.getString(tagName)));
               if (!opt.isPresent() || !opt.get().isBound()) {
                  continue;
               }

               target = (T)opt.get().value();
            } catch (Exception var15) {
            }

            if (target != null) {
               BlockPos pos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
               TickPriority priority = TickPriority.byValue(tag.getInt("Priority"));
               int scheduledTime = tag.getInt("Time");
               long subTick = tag.getLong("SubTick");
               tickMap.put(pos, new ScheduledTick(target, pos, scheduledTime, priority, subTick));
            }
         }
      }

      return tickMap;
   }

   private List<LitematicaSchematic.EntityInfo> readEntitiesFromNBT_v1(ListTag tagList) {
      List<LitematicaSchematic.EntityInfo> entityList = new ArrayList<>();
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag tag = tagList.getCompound(i);
         Vec3 posVec = NbtUtils.readVec3d(tag);
         CompoundTag entityData = tag.getCompound("EntityData");
         if (posVec != null && !entityData.isEmpty()) {
            NbtUtils.writeEntityPositionToTag(posVec, entityData);
            entityList.add(new LitematicaSchematic.EntityInfo(posVec, entityData));
         }
      }

      return entityList;
   }

   private Map<BlockPos, CompoundTag> readTileEntitiesFromNBT_v1(ListTag tagList) {
      Map<BlockPos, CompoundTag> tileMap = new HashMap<>();
      int size = tagList.size();

      for (int i = 0; i < size; i++) {
         CompoundTag tag = tagList.getCompound(i);
         CompoundTag tileNbt = tag.getCompound("TileNBT");
         BlockPos pos = NbtUtils.readBlockPos(tag);
         if (pos != null && !tileNbt.isEmpty()) {
            NbtUtils.writeBlockPos(pos, tileNbt);
            tileMap.put(pos, tileNbt);
         }
      }

      return tileMap;
   }

   public boolean writeToFile(File dir, String fileNameIn, boolean override) {
      return this.writeToFile(dir, fileNameIn, override, false);
   }

   public boolean writeToFile(File dir, String fileNameIn, boolean override, boolean downgrade) {
      String fileName = fileNameIn;
      if (!fileName.endsWith(".litematic")) {
         fileName = fileName + ".litematic";
      }

      File fileSchematic = new File(dir, fileName);

      try {
         if (!dir.exists() && !dir.mkdirs()) {
            InfoUtils.showGuiOrInGameMessage(
               MessageType.ERROR, "litematica.error.schematic_write_to_file_failed.directory_creation_failed", new Object[]{dir.getAbsolutePath()}
            );
            return false;
         }

         if (!override && fileSchematic.exists()) {
            InfoUtils.showGuiOrInGameMessage(
               MessageType.ERROR, "litematica.error.schematic_write_to_file_failed.exists", new Object[]{fileSchematic.getAbsolutePath()}
            );
            return false;
         }

         FileOutputStream os = new FileOutputStream(fileSchematic);
         if (downgrade) {
            NbtIo.writeCompressed(this.writeToNBT_v6(), os);
         } else {
            NbtIo.writeCompressed(this.writeToNBT(), os);
         }

         os.close();
         return true;
      } catch (Exception e) {
         InfoUtils.showGuiOrInGameMessage(
            MessageType.ERROR, "litematica.error.schematic_write_to_file_failed.exception", new Object[]{fileSchematic.getAbsolutePath()}
         );
         Litematica.LOGGER
            .error(StringUtils.translate("litematica.error.schematic_write_to_file_failed.exception", new Object[]{fileSchematic.getAbsolutePath()}), e);
         Litematica.LOGGER.error(e.getMessage());
         return false;
      }
   }

   public boolean readFromFile() {
      return this.readFromFile(this.schematicType);
   }

   private boolean readFromFile(FileType schematicType) {
      try {
         CompoundTag nbt = readNbtFromFile(this.schematicFile);
         if (nbt != null) {
            if (schematicType == FileType.SPONGE_SCHEMATIC) {
               String name = FileNameUtils.getFileNameWithoutExtension(this.schematicFile.getName()) + " (Converted Sponge)";
               return this.readFromSpongeSchematic(name, nbt);
            }

            if (schematicType == FileType.VANILLA_STRUCTURE) {
               String name = FileNameUtils.getFileNameWithoutExtension(this.schematicFile.getName()) + " (Converted Structure)";
               return this.readFromVanillaStructure(name, nbt);
            }

            if (schematicType == FileType.LITEMATICA_SCHEMATIC) {
               return this.readFromNBT(nbt);
            }

            InfoUtils.showGuiOrInGameMessage(
               MessageType.ERROR, "litematica.error.schematic_read_from_file_failed.cant_read", new Object[]{this.schematicFile.getAbsolutePath()}
            );
         }
      } catch (Exception e) {
         InfoUtils.showGuiOrInGameMessage(
            MessageType.ERROR, "litematica.error.schematic_read_from_file_failed.exception", new Object[]{this.schematicFile.getAbsolutePath()}
         );
         Litematica.LOGGER.error(e);
      }

      return false;
   }

   public static CompoundTag readNbtFromFile(File file) {
      if (file == null) {
         InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_read_from_file_failed.no_file", new Object[0]);
         return null;
      }

      if (file.exists() && file.canRead()) {
         return NbtUtils.readNbtFromFileAsPath(file.toPath());
      }

      InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_read_from_file_failed.cant_read", new Object[]{file.getAbsolutePath()});
      return null;
   }

   public static CompoundTag readNbtFromPath(Path path) {
      if (path == null) {
         InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_read_from_file_failed.no_file", new Object[0]);
         return null;
      }

      if (Files.exists(path) && Files.isReadable(path)) {
         return NbtUtils.readNbtFromFileAsPath(path);
      }

      InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "litematica.error.schematic_read_from_file_failed.cant_read", new Object[]{path.toString()});
      return null;
   }

   public static File fileFromDirAndName(File dir, String fileName, FileType schematicType) {
      if (!fileName.endsWith(".litematic") && schematicType == FileType.LITEMATICA_SCHEMATIC) {
         fileName = fileName + ".litematic";
      }

      return new File(dir, fileName);
   }

   public static Path fileFromDirAndName(Path dir, String fileName, FileType schematicType) {
      if (!fileName.endsWith(".litematic") && schematicType == FileType.LITEMATICA_SCHEMATIC) {
         fileName = fileName + ".litematic";
      }

      return dir.resolve(fileName);
   }

   public static void updateMetadataWithFileTime(Path file, SchematicMetadata metadata) {
      try {
         BasicFileAttributes attr = Files.readAttributes(file, BasicFileAttributes.class);
         metadata.setTimeCreated(attr.creationTime().toMillis());
         metadata.setTimeModified(attr.lastModifiedTime().toMillis());
      } catch (Exception err) {
         Litematica.LOGGER.error("getFileCreatedTime(): Exception reading file '{}'; {}", file.getFileName().toString(), err.getLocalizedMessage());
      }
   }

   @Nullable
   public static SchematicMetadata readMetadataFromFile(File dir, String fileName) {
      File file = new File(dir, fileName);
      FileType type = FileType.fromFile(file);
      if (type == FileType.INVALID) {
         file = fileFromDirAndName(dir, fileName, FileType.LITEMATICA_SCHEMATIC);
         type = FileType.fromFile(file);
      }

      if (type == FileType.INVALID) {
         return null;
      }

      CompoundTag nbt = readNbtFromFile(file);
      if (nbt != null) {
         switch (type) {
            case LITEMATICA_SCHEMATIC:
               SchematicMetadata metadata = new SchematicMetadata();
               if (nbt.contains("Version", 3)) {
                  int version = nbt.getInt("Version");
                  if (version >= 1 && version <= 7) {
                     metadata.readFromNBT(nbt.getCompound("Metadata"));
                     metadata.setFileType(type);
                     return metadata;
                  }
               }
               break;
            case SPONGE_SCHEMATIC:
               LitematicaSchematic schemxx = new LitematicaSchematic(file, type);
               if (schemxx.readFromSpongeSchematicMetadataOnly(fileName, nbt)) {
                  SchematicMetadata meta = schemxx.getMetadata();
                  updateMetadataWithFileTime(file.toPath(), meta);
                  return meta;
               }
               break;
            case VANILLA_STRUCTURE:
               LitematicaSchematic schemx = new LitematicaSchematic(file, type);
               if (schemx.readFromVanillaStructureMetadataOnly(fileName, nbt)) {
                  SchematicMetadata meta = schemx.getMetadata();
                  updateMetadataWithFileTime(file.toPath(), meta);
                  return meta;
               }
               break;
            case SCHEMATICA_SCHEMATIC:
               SchematicaSchematic schem = new SchematicaSchematic();
               if (schem.readBlocksFromNBTMetadataOnly(file, nbt)) {
                  SchematicMetadata meta = schem.getMetadata();
                  updateMetadataWithFileTime(file.toPath(), meta);
                  return meta;
               }
         }
      }

      return null;
   }

   @Nullable
   public static Pair<SchematicSchema, SchematicMetadata> readMetadataAndVersionFromFile(File dir, String fileName) {
      File file = new File(dir, fileName);
      FileType type = FileType.fromFile(file);
      if (type == FileType.INVALID) {
         file = fileFromDirAndName(dir, fileName, FileType.LITEMATICA_SCHEMATIC);
         type = FileType.fromFile(file);
      }

      if (type == FileType.INVALID) {
         return null;
      }

      CompoundTag nbt = readNbtFromFile(file);
      if (nbt != null) {
         switch (type) {
            case LITEMATICA_SCHEMATIC:
               SchematicMetadata metadata = new SchematicMetadata();
               if (nbt.contains("Version", 3)) {
                  int version = nbt.getInt("Version");
                  int dataVersion = nbt.contains("MinecraftDataVersion") ? nbt.getInt("MinecraftDataVersion") : -1;
                  if (version >= 1 && version <= 7) {
                     metadata.readFromNBT(nbt.getCompound("Metadata"));
                     metadata.setFileType(type);
                     return Pair.of(new SchematicSchema(version, dataVersion), metadata);
                  }
               }
               break;
            case SPONGE_SCHEMATIC:
               LitematicaSchematic schemxx = new LitematicaSchematic(file, type);
               if (schemxx.readFromSpongeSchematicMetadataOnly(fileName, nbt)) {
                  SchematicMetadata meta = schemxx.getMetadata();
                  updateMetadataWithFileTime(file.toPath(), meta);
                  return Pair.of(meta.getSchematicSchema(), meta);
               }
               break;
            case VANILLA_STRUCTURE:
               LitematicaSchematic schemx = new LitematicaSchematic(file, type);
               if (schemx.readFromVanillaStructureMetadataOnly(fileName, nbt)) {
                  SchematicMetadata meta = schemx.getMetadata();
                  updateMetadataWithFileTime(file.toPath(), meta);
                  return Pair.of(meta.getSchematicSchema(), meta);
               }
               break;
            case SCHEMATICA_SCHEMATIC:
               SchematicaSchematic schem = new SchematicaSchematic();
               if (schem.readBlocksFromNBTMetadataOnly(file, nbt)) {
                  SchematicMetadata meta = schem.getMetadata();
                  updateMetadataWithFileTime(file.toPath(), meta);
                  return Pair.of(meta.getSchematicSchema(), meta);
               }
         }
      }

      return null;
   }

   @Nullable
   public static SchematicSchema readDataVersionFromFile(File dir, String fileName) {
      File file = new File(dir, fileName);
      FileType type = FileType.fromFile(file);
      if (type == FileType.INVALID) {
         file = fileFromDirAndName(dir, fileName, FileType.LITEMATICA_SCHEMATIC);
         type = FileType.fromFile(file);
      }

      if (type == FileType.INVALID) {
         return null;
      }

      CompoundTag nbt = readNbtFromFile(file);
      if (nbt != null) {
         switch (type) {
            case LITEMATICA_SCHEMATIC:
               if (nbt.contains("Version", 3)) {
                  int version = nbt.getInt("Version");
                  int dataVersion = nbt.contains("MinecraftDataVersion")
                     ? nbt.getInt("MinecraftDataVersion")
                     : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
                  if (version >= 1) {
                     return new SchematicSchema(version, dataVersion);
                  }
               }
               break;
            case SPONGE_SCHEMATIC: {
               CompoundTag spongeTag = new CompoundTag();
               if (isValidSpongeSchematicv3(nbt)) {
                  spongeTag.merge(nbt.getCompound("Schematic"));
               } else if (isValidSpongeSchematic(nbt)) {
                  spongeTag.merge(nbt);
               }

               int spongeVersion = spongeTag.contains("Version") ? spongeTag.getInt("Version") : -1;
               int minecraftDataVersion = spongeTag.contains("DataVersion")
                  ? spongeTag.getInt("DataVersion")
                  : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
               return new SchematicSchema(spongeVersion, minecraftDataVersion);
            }
            case VANILLA_STRUCTURE: {
               int minecraftDataVersion = nbt.contains("DataVersion") ? nbt.getInt("DataVersion") : Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
               return new SchematicSchema(0, minecraftDataVersion);
            }
         }
      }

      return null;
   }

   @Nullable
   public static LitematicaSchematic createFromFile(File dir, String fileName) {
      return createFromFile(dir, fileName, FileType.LITEMATICA_SCHEMATIC);
   }

   @Nullable
   public static LitematicaSchematic createFromFile(File dir, String fileName, FileType schematicType) {
      File file = fileFromDirAndName(dir, fileName, schematicType);
      LitematicaSchematic schematic = new LitematicaSchematic(file, schematicType);
      return schematic.readFromFile(schematicType) ? schematic : null;
   }

   @Nullable
   public static LitematicaSchematic createFromFile(Path dir, String fileName, FileType schematicType) {
      Path file = fileFromDirAndName(dir, fileName, schematicType);
      LitematicaSchematic schematic = new LitematicaSchematic(file, schematicType);
      return schematic.readFromFile(schematicType) ? schematic : null;
   }

   public static class EntityInfo {
      public final Vec3 posVec;
      public final CompoundTag nbt;

      public EntityInfo(Vec3 posVec, CompoundTag nbt) {
         this.posVec = posVec;
         if (nbt.contains("SleepingX", 3)) {
            nbt.putInt("SleepingX", Mth.floor(posVec.x));
         }

         if (nbt.contains("SleepingY", 3)) {
            nbt.putInt("SleepingY", Mth.floor(posVec.y));
         }

         if (nbt.contains("SleepingZ", 3)) {
            nbt.putInt("SleepingZ", Mth.floor(posVec.z));
         }

         this.nbt = nbt;
      }

      public Vec3 toVanilla() {
         return this.posVec;
      }
   }

   public static class SchematicSaveInfo {
      public final boolean visibleOnly;
      public final boolean includeSupportBlocks;
      public final boolean ignoreEntities;
      public final boolean fromSchematicWorld;

      public SchematicSaveInfo(boolean visibleOnly, boolean ignoreEntities) {
         this(visibleOnly, false, ignoreEntities, false);
      }

      public SchematicSaveInfo(boolean visibleOnly, boolean includeSupportBlocks, boolean ignoreEntities, boolean fromSchematicWorld) {
         this.visibleOnly = visibleOnly;
         this.includeSupportBlocks = includeSupportBlocks;
         this.ignoreEntities = ignoreEntities;
         this.fromSchematicWorld = fromSchematicWorld;
      }
   }
}
