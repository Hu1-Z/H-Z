package fi.dy.masa.litematica.schematic;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.schematic.container.LitematicaBlockStateContainer;
import fi.dy.masa.litematica.schematic.conversion.SchematicConversionFixers;
import fi.dy.masa.litematica.schematic.conversion.SchematicConversionMaps;
import fi.dy.masa.litematica.schematic.conversion.SchematicConverter;
import fi.dy.masa.litematica.util.DataFixerMode;
import fi.dy.masa.litematica.util.EntityUtils;
import fi.dy.masa.litematica.util.FileType;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.Schema;
import fi.dy.masa.malilib.util.nbt.NbtUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunk.EntityCreationType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

public class SchematicaSchematic {
   public static final String FILE_EXTENSION = ".schematic";
   private final SchematicMetadata metadata = new SchematicMetadata();
   private final SchematicConverter converter;
   private final BlockState[] palette = new BlockState[65536];
   private LitematicaBlockStateContainer blocks;
   private Map<BlockPos, CompoundTag> tiles = new HashMap<>();
   private List<CompoundTag> entities = new ArrayList<>();
   private Vec3i size = Vec3i.ZERO;
   private String fileName;
   private IdentityHashMap<BlockState, SchematicConversionFixers.IStateFixer> postProcessingFilter;
   private boolean needsConversionPostProcessing;

   protected SchematicaSchematic() {
      this.converter = SchematicConverter.createForSchematica();
   }

   public SchematicMetadata getMetadata() {
      return this.metadata;
   }

   public Vec3i getSize() {
      return this.size;
   }

   public Map<BlockPos, CompoundTag> getTiles() {
      return this.tiles;
   }

   public List<LitematicaSchematic.EntityInfo> getEntities() {
      List<LitematicaSchematic.EntityInfo> entityList = new ArrayList<>();
      int size = this.entities.size();

      for (int i = 0; i < size; i++) {
         CompoundTag entityData = this.entities.get(i);
         Vec3 posVec = NbtUtils.readEntityPositionFromTag(entityData);
         if (posVec != null && !entityData.isEmpty()) {
            entityList.add(new LitematicaSchematic.EntityInfo(posVec, entityData));
         }
      }

      return entityList;
   }

   public void placeSchematicToWorld(Level world, BlockPos posStart, StructurePlaceSettings placement, int setBlockStateFlags) {
      int width = this.size.getX();
      int height = this.size.getY();
      int length = this.size.getZ();
      int numBlocks = width * height * length;
      if (this.blocks != null && numBlocks > 0 && this.blocks.getSize().equals(this.size)) {
         Rotation rotation = placement.getRotation();
         Mirror mirror = placement.getMirror();

         for (int y = 0; y < height; y++) {
            for (int z = 0; z < length; z++) {
               for (int x = 0; x < width; x++) {
                  BlockState state = this.blocks.get(x, y, z);
                  BlockPos pos = new BlockPos(x, y, z);
                  CompoundTag teNBT = this.tiles.get(pos);
                  pos = StructureTemplate.calculateRelativePosition(placement, pos).offset(posStart);
                  state = state.mirror(mirror);
                  state = state.rotate(rotation);
                  if (teNBT != null) {
                     BlockEntity te = world.getBlockEntity(pos);
                     if (te != null) {
                        if (te instanceof Container) {
                           ((Container)te).clearContent();
                        }

                        world.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 20);
                     }
                  }

                  if (world.setBlock(pos, state, setBlockStateFlags) && teNBT != null) {
                     BlockEntity te = world.getBlockEntity(pos);
                     if (te != null) {
                        teNBT.putInt("x", pos.getX());
                        teNBT.putInt("y", pos.getY());
                        teNBT.putInt("z", pos.getZ());

                        try {
                           te.loadWithComponents(teNBT, world.registryAccess());
                        } catch (Exception e) {
                           Litematica.LOGGER.warn("Failed to load TileEntity data for {} @ {}", state, pos);
                        }
                     }
                  }
               }
            }
         }

         if ((setBlockStateFlags & 1) != 0) {
            for (int y = 0; y < height; y++) {
               for (int z = 0; z < length; z++) {
                  for (int x = 0; x < width; x++) {
                     BlockPos pos = new BlockPos(x, y, z);
                     CompoundTag teNBT = this.tiles.get(pos);
                     pos = StructureTemplate.calculateRelativePosition(placement, pos).offset(posStart);
                     world.blockUpdated(pos, world.getBlockState(pos).getBlock());
                     if (teNBT != null) {
                        BlockEntity te = world.getBlockEntity(pos);
                        if (te != null) {
                           te.setChanged();
                        }
                     }
                  }
               }
            }
         }

         if (!placement.isIgnoreEntities()) {
            this.addEntitiesToWorld(world, posStart, placement);
         }
      }
   }

   public void placeSchematicDirectlyToChunks(Level world, BlockPos posStart, StructurePlaceSettings placement) {
      int width = this.size.getX();
      int height = this.size.getY();
      int length = this.size.getZ();
      int numBlocks = width * height * length;
      BlockPos posEnd = posStart.offset(this.size).offset(-1, -1, -1);
      if (this.blocks != null && numBlocks > 0 && this.blocks.getSize().equals(this.size) && PositionUtils.arePositionsWithinWorld(world, posStart, posEnd)) {
         BlockPos posMin = PositionUtils.getMinCorner(posStart, posEnd);
         BlockPos posMax = PositionUtils.getMaxCorner(posStart, posEnd);
         int cxStart = posMin.getX() >> 4;
         int czStart = posMin.getZ() >> 4;
         int cxEnd = posMax.getX() >> 4;
         int czEnd = posMax.getZ() >> 4;
         MutableBlockPos posMutable = new MutableBlockPos();

         for (int cz = czStart; cz <= czEnd; cz++) {
            for (int cx = cxStart; cx <= cxEnd; cx++) {
               int xMinChunk = Math.max(cx << 4, posMin.getX());
               int zMinChunk = Math.max(cz << 4, posMin.getZ());
               int xMaxChunk = Math.min((cx << 4) + 15, posMax.getX());
               int zMaxChunk = Math.min((cz << 4) + 15, posMax.getZ());
               LevelChunk chunk = world.getChunk(cx, cz);
               if (chunk != null) {
                  int y = posMin.getY();

                  for (int ySrc = 0; ySrc < height; ySrc++) {
                     int z = zMinChunk;

                     for (int zSrc = zMinChunk - posStart.getZ(); z <= zMaxChunk; zSrc++) {
                        int x = xMinChunk;

                        for (int xSrc = xMinChunk - posStart.getX(); x <= xMaxChunk; xSrc++) {
                           BlockState state = this.blocks.get(xSrc, ySrc, zSrc);
                           posMutable.set(xSrc, ySrc, zSrc);
                           CompoundTag teNBT = this.tiles.get(posMutable);
                           BlockPos pos = new BlockPos(x, y, z);
                           if (teNBT != null) {
                              BlockEntity te = chunk.getBlockEntity(pos, EntityCreationType.CHECK);
                              if (te != null) {
                                 if (te instanceof Container) {
                                    ((Container)te).clearContent();
                                 }

                                 world.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 20);
                              }
                           }

                           chunk.setBlockState(pos, state, false);
                           if (teNBT != null) {
                              BlockEntity te = chunk.getBlockEntity(pos, EntityCreationType.CHECK);
                              if (te != null) {
                                 teNBT.putInt("x", pos.getX());
                                 teNBT.putInt("y", pos.getY());
                                 teNBT.putInt("z", pos.getZ());

                                 try {
                                    te.loadWithComponents(teNBT, world.registryAccess());
                                 } catch (Exception e) {
                                    Litematica.LOGGER.warn("Failed to load TileEntity data for {} @ {}", state, pos);
                                 }
                              }
                           }

                           x++;
                        }

                        z++;
                     }

                     y++;
                  }
               }
            }
         }

         if (!placement.isIgnoreEntities()) {
            this.addEntitiesToWorld(world, posStart, placement);
         }
      }
   }

   private void addEntitiesToWorld(Level world, BlockPos posStart, StructurePlaceSettings placement) {
      Mirror mirror = placement.getMirror();
      Rotation rotation = placement.getRotation();

      for (CompoundTag tag : this.entities) {
         Vec3 relativePos = NbtUtils.readEntityPositionFromTag(tag);
         if (relativePos != null) {
            Vec3 transformedRelativePos = PositionUtils.getTransformedPosition(relativePos, mirror, rotation);
            Vec3 realPos = transformedRelativePos.add(posStart.getX(), posStart.getY(), posStart.getZ());
            Entity entity = EntityUtils.createEntityAndPassengersFromNBT(tag, world);
            if (entity != null) {
               float rotationYaw = entity.mirror(mirror);
               rotationYaw += entity.getYRot() - entity.rotate(rotation);
               entity.moveTo(realPos.x, realPos.y, realPos.z, rotationYaw, entity.getXRot());
               EntityUtils.spawnEntityAndPassengersInWorld(entity, world);
            }
         }
      }
   }

   public Map<BlockPos, String> getDataStructureBlocks(BlockPos posStart, StructurePlaceSettings placement) {
      Map<BlockPos, String> map = new HashMap<>();

      for (Entry<BlockPos, CompoundTag> entry : this.tiles.entrySet()) {
         CompoundTag tag = entry.getValue();
         if (tag.getString("id").equals("minecraft:structure_block") && StructureMode.valueOf(tag.getString("mode")) == StructureMode.DATA) {
            BlockPos pos = entry.getKey();
            pos = StructureTemplate.calculateRelativePosition(placement, pos).offset(posStart);
            map.put(pos, tag.getString("metadata"));
         }
      }

      return map;
   }

   private void readBlocksFromWorld(Level world, BlockPos posStart, BlockPos size) {
      int startX = posStart.getX();
      int startY = posStart.getY();
      int startZ = posStart.getZ();
      int endX = startX + size.getX();
      int endY = startY + size.getY();
      int endZ = startZ + size.getZ();
      MutableBlockPos posMutable = new MutableBlockPos(0, 0, 0);
      this.blocks = new LitematicaBlockStateContainer(size.getX(), size.getY(), size.getZ());
      this.tiles.clear();
      this.size = size;

      for (int y = startY; y < endY; y++) {
         for (int z = startZ; z < endZ; z++) {
            for (int x = startX; x < endX; x++) {
               int relX = x - startX;
               int relY = y - startY;
               int relZ = z - startZ;
               posMutable.set(x, y, z);
               BlockState state = world.getBlockState(posMutable);
               this.blocks.set(relX, relY, relZ, state);
               BlockEntity te = world.getBlockEntity(posMutable);
               if (te != null) {
                  try {
                     CompoundTag nbt = te.saveWithId(world.registryAccess());
                     BlockPos pos = new BlockPos(relX, relY, relZ);
                     NbtUtils.writeBlockPosToTag(pos, nbt);
                     this.tiles.put(pos, nbt);
                  } catch (Exception e) {
                     Litematica.LOGGER
                        .warn("SchematicaSchematic: Exception while trying to store TileEntity data for block '{}' at {}", state, posMutable.toString(), e);
                  }
               }
            }
         }
      }
   }

   private void readEntitiesFromWorld(Level world, BlockPos posStart, BlockPos size) {
      this.entities.clear();

      for (Entity entity : world.getEntities(null, PositionUtils.createEnclosingAABB(posStart, posStart.offset(size)), e -> !(e instanceof Player))) {
         CompoundTag tag = new CompoundTag();
         if (entity.save(tag)) {
            Vec3 pos = new Vec3(entity.getX() - posStart.getX(), entity.getY() - posStart.getY(), entity.getZ() - posStart.getZ());
            NbtUtils.writeEntityPositionToTag(pos, tag);
            this.entities.add(tag);
         }
      }
   }

   public static SchematicaSchematic createFromWorld(Level world, BlockPos posStart, BlockPos size, boolean ignoreEntities) {
      SchematicaSchematic schematic = new SchematicaSchematic();
      schematic.readBlocksFromWorld(world, posStart, size);
      if (!ignoreEntities) {
         schematic.readEntitiesFromWorld(world, posStart, size);
      }

      return schematic;
   }

   @Nullable
   public static SchematicaSchematic createFromFile(File file) {
      SchematicaSchematic schematic = new SchematicaSchematic();
      if (schematic.readFromFile(file)) {
         schematic.metadata.setName(file.getName());
         return schematic;
      } else {
         return null;
      }
   }

   public boolean readFromNBT(CompoundTag nbt) {
      if (this.readBlocksFromNBT(nbt)) {
         this.readEntitiesFromNBT(nbt);
         this.readTileEntitiesFromNBT(nbt);

         try {
            this.postProcessBlocks();
         } catch (Exception e) {
            Litematica.LOGGER.error("SchematicaSchematic: Exception while post-processing blocks for '{}'", this.fileName, e);
         }

         return true;
      } else {
         Litematica.LOGGER.error("SchematicaSchematic: Missing block data in the schematic '{}'", this.fileName);
         return false;
      }
   }

   private boolean readPaletteFromNBT(CompoundTag nbt) {
      Arrays.fill(this.palette, Blocks.AIR.defaultBlockState());
      if (nbt.contains("SchematicaMapping", 10)) {
         CompoundTag tag = nbt.getCompound("SchematicaMapping");

         for (String key : tag.getAllKeys()) {
            int id = tag.getShort(key);
            if (id < 0 || id >= 4096) {
               String str = String.format("SchematicaSchematic: Invalid ID '%d' in SchematicaMapping for block '%s', range: 0 - 4095", id, key);
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
               Litematica.LOGGER.warn(str);
               return false;
            }

            if (!this.converter.getConvertedStatesForBlock(id, key, this.palette)) {
               String str = String.format("SchematicaSchematic: Missing/non-existing block '%s' in SchematicaMapping", key);
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
               Litematica.LOGGER.warn(str);
            }
         }
      } else if (nbt.contains("BlockIDs", 10)) {
         CompoundTag tag = nbt.getCompound("BlockIDs");

         for (String idStr : tag.getAllKeys()) {
            String key = tag.getString(idStr);

            int id;
            try {
               id = Integer.parseInt(idStr);
            } catch (NumberFormatException e) {
               String str = String.format("SchematicaSchematic: Invalid ID '%d' (not a number) in MCEdit2 palette for block '%s'", idStr, key);
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
               Litematica.LOGGER.warn(str);
               return false;
            }

            if (id < 0 || id >= 4096) {
               String str = String.format("SchematicaSchematic: Invalid ID '%d' in MCEdit2 palette for block '%s', range: 0 - 4095", id, key);
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
               Litematica.LOGGER.warn(str);
               return false;
            }

            if (!this.converter.getConvertedStatesForBlock(id, key, this.palette)) {
               String str = String.format("SchematicaSchematic: Missing/non-existing block '%s' in MCEdit2 palette", key);
               InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
               Litematica.LOGGER.warn(str);
            }
         }
      } else {
         this.converter.getVanillaBlockPalette(this.palette);
      }

      if (this.converter.createPostProcessStateFilter(this.palette)) {
         this.postProcessingFilter = this.converter.getPostProcessStateFilter();
         this.needsConversionPostProcessing = true;
      }

      return true;
   }

   protected boolean readBlocksFromNBTMetadataOnly(File file, CompoundTag nbt) {
      if (nbt.contains("Blocks") && nbt.contains("Data") && nbt.contains("Width") && nbt.contains("Height") && nbt.contains("Length")) {
         this.fileName = file.getName();
         int sizeX = nbt.getShort("Width");
         int sizeY = nbt.getShort("Height");
         int sizeZ = nbt.getShort("Length");
         byte[] blockIdsByte = nbt.getByteArray("Blocks");
         byte[] metaArr = nbt.getByteArray("Data");
         int numBlocks = blockIdsByte.length;
         int layerSize = sizeX * sizeZ;
         if (numBlocks != sizeX * sizeY * sizeZ) {
            String str = String.format(
               "SchematicaSchematic: Mismatched block array size compared to the width/height/length,\nblocks: %d, W x H x L: %d x %d x %d",
               numBlocks,
               sizeX,
               sizeY,
               sizeZ
            );
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
            return false;
         } else if (numBlocks != metaArr.length) {
            String str = String.format("SchematicaSchematic: Mismatched block ID and metadata array sizes, blocks: %d, meta: %d", numBlocks, metaArr.length);
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
            return false;
         } else {
            this.size = new Vec3i(sizeX, sizeY, sizeZ);
            this.metadata.setEnclosingSize(this.size);
            this.metadata.setTotalBlocks(numBlocks);
            this.metadata.setTotalVolume(sizeX * sizeY * sizeZ);
            this.metadata.setRegionCount(1);
            this.metadata.setFileType(FileType.SCHEMATICA_SCHEMATIC);
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean readBlocksFromNBT(CompoundTag nbt) {
      if (nbt.contains("Blocks", 7) && nbt.contains("Data", 7) && nbt.contains("Width", 2) && nbt.contains("Height", 2) && nbt.contains("Length", 2)) {
         int sizeX = nbt.getShort("Width");
         int sizeY = nbt.getShort("Height");
         int sizeZ = nbt.getShort("Length");
         byte[] blockIdsByte = nbt.getByteArray("Blocks");
         byte[] metaArr = nbt.getByteArray("Data");
         int numBlocks = blockIdsByte.length;
         int layerSize = sizeX * sizeZ;
         if (numBlocks != sizeX * sizeY * sizeZ) {
            String str = String.format(
               "SchematicaSchematic: Mismatched block array size compared to the width/height/length,\nblocks: %d, W x H x L: %d x %d x %d",
               numBlocks,
               sizeX,
               sizeY,
               sizeZ
            );
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
            return false;
         }

         if (numBlocks != metaArr.length) {
            String str = String.format("SchematicaSchematic: Mismatched block ID and metadata array sizes, blocks: %d, meta: %d", numBlocks, metaArr.length);
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
            return false;
         }

         if (!this.readPaletteFromNBT(nbt)) {
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "SchematicaSchematic: Failed to read the block palette", new Object[0]);
            return false;
         }

         this.size = new Vec3i(sizeX, sizeY, sizeZ);
         this.blocks = new LitematicaBlockStateContainer(sizeX, sizeY, sizeZ);
         this.metadata.setEnclosingSize(this.size);
         this.metadata.setTotalBlocks(numBlocks);
         this.metadata.setTotalVolume(sizeX * sizeY * sizeZ);
         this.metadata.setRegionCount(1);
         this.metadata.setFileType(FileType.SCHEMATICA_SCHEMATIC);
         if (nbt.contains("Add", 7)) {
            InfoUtils.showGuiOrInGameMessage(
               MessageType.ERROR, "SchematicaSchematic: Old Schematica format detected, not currently implemented...", new Object[0]
            );
            return false;
         }

         byte[] add = null;
         if (nbt.contains("AddBlocks", 7)) {
            add = nbt.getByteArray("AddBlocks");
            int expectedAddLength = (int)Math.ceil(blockIdsByte.length / 2.0);
            if (add.length != expectedAddLength) {
               String str = String.format(
                  "SchematicaSchematic: Add array size mismatch, blocks: %d, add: %d, expected add: %d", numBlocks, add.length, expectedAddLength
               );
               if (add.length < expectedAddLength) {
                  InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, str, new Object[0]);
                  return false;
               }

               InfoUtils.showGuiOrInGameMessage(MessageType.WARNING, str, new Object[0]);
            }
         }

         int loopMax;
         if (numBlocks % 2 == 0) {
            loopMax = numBlocks - 1;
         } else {
            loopMax = numBlocks - 2;
         }

         int bi = 0;

         int ai;
         for (ai = 0; bi < loopMax; ai++) {
            int addValue = add != null ? add[ai] : 0;
            int byteId = blockIdsByte[bi] & 255;
            BlockState state = this.palette[(addValue & 240) << 8 | byteId << 4 | metaArr[bi]];
            int x = bi % sizeX;
            int y = bi / layerSize;
            int z = bi % layerSize / sizeX;
            this.blocks.set(x, y, z, state);
            x = (bi + 1) % sizeX;
            y = (bi + 1) / layerSize;
            z = (bi + 1) % layerSize / sizeX;
            byteId = blockIdsByte[bi + 1] & 255;
            state = this.palette[(addValue & 15) << 12 | byteId << 4 | metaArr[bi + 1]];
            this.blocks.set(x, y, z, state);
            bi += 2;
         }

         if (numBlocks % 2 != 0) {
            int addValue = add != null ? add[ai] : 0;
            int byteId = blockIdsByte[bi] & 255;
            BlockState state = this.palette[(addValue & 240) << 8 | byteId << 4 | metaArr[bi]];
            int x = bi % sizeX;
            int y = bi / layerSize;
            int z = bi % layerSize / sizeX;
            this.blocks.set(x, y, z, state);
         }

         return true;
      } else {
         return false;
      }
   }

   private void postProcessBlocks() {
      if (this.needsConversionPostProcessing) {
         SchematicConverter.postProcessBlocks(this.blocks, this.tiles, this.postProcessingFilter);
      }
   }

   private void readEntitiesFromNBT(CompoundTag nbt) {
      this.entities.clear();
      ListTag tagList = nbt.getList("Entities", 10);
      int minecraftDataVersion = Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      this.metadata.setSchematicVersion(-1);
      this.metadata.setMinecraftDataVersion(minecraftDataVersion);
      this.metadata.setSchema();
      if (effective != null) {
         Litematica.LOGGER
            .info(
               "SchematicaSchematic: executing Vanilla DataFixer for Entities DataVersion {} -> {}",
               minecraftDataVersion,
               LitematicaSchematic.MINECRAFT_DATA_VERSION
            );
      } else {
         Litematica.LOGGER
            .warn("SchematicaSchematic: Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Entities DataVersion {}", minecraftDataVersion);
      }

      for (int i = 0; i < tagList.size(); i++) {
         if (effective != null) {
            this.entities
               .add(SchematicConversionMaps.updateEntity(SchematicConversionMaps.fixEntityTypesFrom1_21_2(tagList.getCompound(i)), minecraftDataVersion));
         } else {
            this.entities.add(SchematicConversionMaps.fixEntityTypesFrom1_21_2(tagList.getCompound(i)));
         }
      }
   }

   private void readTileEntitiesFromNBT(CompoundTag nbt) {
      this.tiles.clear();
      ListTag tagList = nbt.getList("TileEntities", 10);
      int minecraftDataVersion = Configs.Generic.DATAFIXER_DEFAULT_SCHEMA.getIntegerValue();
      Schema effective = DataFixerMode.getEffectiveSchema(minecraftDataVersion);
      if (effective != null) {
         Litematica.LOGGER
            .info(
               "SchematicaSchematic: executing Vanilla DataFixer for Tile Entities DataVersion {} -> {}",
               minecraftDataVersion,
               LitematicaSchematic.MINECRAFT_DATA_VERSION
            );
      } else {
         Litematica.LOGGER
            .warn(
               "SchematicaSchematic: Effective Schema has been bypassed.  Not applying Vanilla Data Fixer for Tile Entities DataVersion {}",
               minecraftDataVersion
            );
      }

      for (int i = 0; i < tagList.size(); i++) {
         CompoundTag tag = tagList.getCompound(i);
         BlockPos pos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
         Vec3i size = this.blocks.getSize();
         if (pos.getX() >= 0 && pos.getX() < size.getX() && pos.getY() >= 0 && pos.getY() < size.getY() && pos.getZ() >= 0 && pos.getZ() < size.getZ()) {
            if (effective != null) {
               this.tiles.put(pos, SchematicConversionMaps.updateBlockEntity(SchematicConversionMaps.checkForIdTag(tag), minecraftDataVersion));
            } else {
               this.tiles.put(pos, SchematicConversionMaps.checkForIdTag(tag));
            }
         }
      }
   }

   public boolean readFromFile(File file) {
      if (file.exists() && file.isFile() && file.canRead()) {
         this.fileName = file.getName();

         try {
            CompoundTag nbt = NbtUtils.readNbtFromFileAsPath(file.toPath());
            return this.readFromNBT(nbt);
         } catch (Exception e) {
            Litematica.LOGGER.error("SchematicaSchematic: Failed to read Schematic data from file '{}'", file.getAbsolutePath());
         }
      }

      return false;
   }
}
