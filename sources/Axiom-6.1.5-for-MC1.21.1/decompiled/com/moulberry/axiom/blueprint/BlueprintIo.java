package com.moulberry.axiom.blueprint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.block_maps.BlockEntityMap;
import com.moulberry.axiom.hooks.NativeImageExt;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.utils.DFUHelper;
import com.moulberry.axiom.utils.DynamicTextureSupplier;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1011;
import net.minecraft.class_1208;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_2591;
import net.minecraft.class_2680;
import net.minecraft.class_2841;
import net.minecraft.class_2960;
import net.minecraft.class_3551;
import net.minecraft.class_7923;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.system.MemoryStack;

public class BlueprintIo {
   private static final int MAGIC = 182827830;
   private static final IOException NOT_VALID_BLUEPRINT = new IOException("Not a valid Blueprint");

   public static BlueprintHeader readHeader(InputStream inputStream) throws IOException {
      if (inputStream.available() < 4) {
         throw NOT_VALID_BLUEPRINT;
      }

      DataInputStream dataInputStream = new DataInputStream(inputStream);
      int magic = dataInputStream.readInt();
      if (magic != 182827830) {
         throw NOT_VALID_BLUEPRINT;
      }

      dataInputStream.readInt();
      class_2487 headerTag = class_2507.method_10627(dataInputStream);
      return BlueprintHeader.load(headerTag);
   }

   public static DynamicTextureSupplier readThumbnail(InputStream inputStream) throws IOException {
      if (inputStream.available() < 4) {
         throw NOT_VALID_BLUEPRINT;
      }

      DataInputStream dataInputStream = new DataInputStream(inputStream);
      int magic = dataInputStream.readInt();
      if (magic != 182827830) {
         throw NOT_VALID_BLUEPRINT;
      }

      int headerLength = dataInputStream.readInt();
      if (dataInputStream.skip(headerLength) < headerLength) {
         throw NOT_VALID_BLUEPRINT;
      }

      int thumbnailLength = dataInputStream.readInt();
      byte[] thumbnailBytes = dataInputStream.readNBytes(thumbnailLength);
      if (thumbnailBytes.length < thumbnailLength) {
         throw NOT_VALID_BLUEPRINT;
      }

      MemoryStack memoryStack = MemoryStack.stackPush();

      class_1011 nativeImage;
      try {
         ByteBuffer byteBuffer = memoryStack.malloc(thumbnailBytes.length);
         byteBuffer.put(thumbnailBytes);
         byteBuffer.rewind();
         nativeImage = class_1011.method_4324(byteBuffer);
      } catch (Throwable var11) {
         if (memoryStack != null) {
            try {
               memoryStack.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (memoryStack != null) {
         memoryStack.close();
      }

      return new DynamicTextureSupplier(nativeImage);
   }

   public static RawBlueprint readRawBlueprint(InputStream inputStream) throws IOException {
      if (inputStream.available() < 4) {
         throw NOT_VALID_BLUEPRINT;
      }

      DataInputStream dataInputStream = new DataInputStream(inputStream);
      int magic = dataInputStream.readInt();
      if (magic != 182827830) {
         throw NOT_VALID_BLUEPRINT;
      }

      dataInputStream.readInt();
      class_2487 headerTag = class_2507.method_10627(dataInputStream);
      BlueprintHeader header = BlueprintHeader.load(headerTag);
      int thumbnailLength = dataInputStream.readInt();
      byte[] thumbnailBytes = dataInputStream.readNBytes(thumbnailLength);
      if (thumbnailBytes.length < thumbnailLength) {
         throw NOT_VALID_BLUEPRINT;
      }

      int currentDataVersion = DFUHelper.DATA_VERSION;
      dataInputStream.readInt();
      class_2487 blockDataTag = class_2507.method_10629(dataInputStream, class_2505.method_53898());
      int blueprintDataVersion = VersionUtilsNbt.helperCompoundTagGetIntOr(blockDataTag, "DataVersion", 0);
      if (blueprintDataVersion == 0) {
         blueprintDataVersion = currentDataVersion;
      }

      class_2499 listTag = NbtHelper.getList(blockDataTag, "BlockRegion", 10);
      Long2ObjectMap<class_2841<class_2680>> blockMap = readBlocks(listTag, blueprintDataVersion, header.emptyBlockState());
      class_2499 blockEntitiesTag = NbtHelper.getList(blockDataTag, "BlockEntities", 10);
      Long2ObjectMap<CompressedBlockEntity> blockEntities = new Long2ObjectOpenHashMap();
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      Set<String> loggedWarnings = new HashSet<>();

      for (class_2520 tag : blockEntitiesTag) {
         class_2487 blockEntityCompound = (class_2487)tag;
         if (blueprintDataVersion != currentDataVersion) {
            Dynamic<class_2520> dynamic = new Dynamic(class_2509.field_11560, blockEntityCompound);
            Dynamic<class_2520> output = class_3551.method_15450().update(class_1208.field_5727, dynamic, blueprintDataVersion, currentDataVersion);
            blockEntityCompound = (class_2487)output.getValue();
         }

         int x = VersionUtilsNbt.helperCompoundTagGetIntOr(blockEntityCompound, "x", 0);
         int y = VersionUtilsNbt.helperCompoundTagGetIntOr(blockEntityCompound, "y", 0);
         int z = VersionUtilsNbt.helperCompoundTagGetIntOr(blockEntityCompound, "z", 0);
         class_2338 blockPos = new class_2338(x, y, z);
         long pos = blockPos.method_10063();
         String id = VersionUtilsNbt.helperCompoundTagGetStringOr(blockEntityCompound, "id", "");
         class_2591<?> type = (class_2591<?>)class_7923.field_41181.method_17966(class_2960.method_60654(id)).orElse(null);
         if (type != null) {
            class_2841<class_2680> container = (class_2841<class_2680>)blockMap.get(
               class_2338.method_10064(blockPos.method_10263() >> 4, blockPos.method_10264() >> 4, blockPos.method_10260() >> 4)
            );
            if (container != null) {
               class_2680 blockState = (class_2680)container.method_12321(
                  blockPos.method_10263() & 15, blockPos.method_10264() & 15, blockPos.method_10260() & 15
               );
               if (type.method_20526(blockState)) {
                  class_2487 newTag = blockEntityCompound.method_10553();
                  newTag.method_10551("x");
                  newTag.method_10551("y");
                  newTag.method_10551("z");
                  newTag.method_10551("id");
                  CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(newTag, baos);
                  blockEntities.put(pos, compressedBlockEntity);
               } else if (loggedWarnings.add(id)) {
                  Axiom.LOGGER.info("BlockState " + class_2259.method_9685(blockState) + " isn't valid for BlockEntity with id " + id);
               }
            }
         } else if (loggedWarnings.add(id)) {
            Axiom.LOGGER.info("Unknown id for Block Entity: " + id);
         }
      }

      class_2499 entitiesTag = NbtHelper.getList(blockDataTag, "Entities", 10);
      List<class_2487> entities = new ArrayList<>();

      for (class_2520 tag : entitiesTag) {
         class_2487 entityCompound = (class_2487)tag;
         if (blueprintDataVersion != currentDataVersion) {
            Dynamic<class_2520> dynamic = new Dynamic(class_2509.field_11560, entityCompound);
            Dynamic<class_2520> output = class_3551.method_15450().update(class_1208.field_5729, dynamic, blueprintDataVersion, currentDataVersion);
            entityCompound = (class_2487)output.getValue();
         }

         entities.add(entityCompound);
      }

      return new RawBlueprint(header, thumbnailBytes, blockMap, blockEntities, entities);
   }

   public static Long2ObjectMap<class_2841<class_2680>> readBlocks(class_2499 list, int dataVersion, class_2680 empty) {
      Long2ObjectMap<class_2841<class_2680>> map = new Long2ObjectOpenHashMap();
      Codec<class_2841<class_2680>> containerCodec = BlockBuffer.getCodecForEmptyBlockState(empty);

      for (class_2520 tag : list) {
         if (tag instanceof class_2487 compoundTag) {
            int cx = VersionUtilsNbt.helperCompoundTagGetIntOr(compoundTag, "X", 0);
            int cy = VersionUtilsNbt.helperCompoundTagGetIntOr(compoundTag, "Y", 0);
            int cz = VersionUtilsNbt.helperCompoundTagGetIntOr(compoundTag, "Z", 0);
            class_2487 blockStates = compoundTag.method_10562("BlockStates");
            blockStates = DFUHelper.updatePalettedContainer(blockStates, dataVersion);
            class_2841<class_2680> container = VersionUtils.getOrThrow(containerCodec.parse(class_2509.field_11560, blockStates));
            map.put(class_2338.method_10064(cx, cy, cz), container);
         }
      }

      return map;
   }

   public static Blueprint createFromRaw(RawBlueprint rawBlueprint) throws IOException {
      MemoryStack memoryStack = MemoryStack.stackPush();

      class_1011 nativeImage;
      try {
         ByteBuffer byteBuffer = memoryStack.malloc(rawBlueprint.thumbnail().length);
         byteBuffer.put(rawBlueprint.thumbnail());
         byteBuffer.rewind();
         nativeImage = class_1011.method_4324(byteBuffer);
      } catch (Throwable var17) {
         if (memoryStack != null) {
            try {
               memoryStack.close();
            } catch (Throwable var16) {
               var17.addSuppressed(var16);
            }
         }

         throw var17;
      }

      if (memoryStack != null) {
         memoryStack.close();
      }

      DynamicTextureSupplier thumbnail = new DynamicTextureSupplier(nativeImage);
      ChunkedBlockRegion chunkedBlockRegion = new ChunkedBlockRegion();
      ObjectIterator var4 = rawBlueprint.blocks().long2ObjectEntrySet().iterator();

      while (var4.hasNext()) {
         Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)var4.next();
         long key = entry.getLongKey();
         class_2841<class_2680> value = (class_2841<class_2680>)entry.getValue();
         int cx = class_2338.method_10061(key);
         int cy = class_2338.method_10071(key);
         int cz = class_2338.method_10083(key);

         for (int z = 0; z < 16; z++) {
            for (int y = 0; y < 16; y++) {
               for (int x = 0; x < 16; x++) {
                  class_2680 state = (class_2680)value.method_12321(x, y, z);
                  if (state != BlockBuffer.EMPTY_STATE) {
                     chunkedBlockRegion.addBlockWithoutDirty(cx * 16 + x, cy * 16 + y, cz * 16 + z, state);
                  }
               }
            }
         }
      }

      chunkedBlockRegion.dirtyAll();
      return new Blueprint(rawBlueprint.header(), thumbnail, chunkedBlockRegion, rawBlueprint.blockEntities(), rawBlueprint.entities());
   }

   public static Blueprint readBlueprint(InputStream inputStream) throws IOException {
      return createFromRaw(readRawBlueprint(inputStream));
   }

   public static void writeHeader(Path inPath, Path outPath, BlueprintHeader newHeader) throws IOException {
      byte[] thumbnailAndBlockBytes;
      try (InputStream inputStream = new BufferedInputStream(Files.newInputStream(inPath))) {
         if (inputStream.available() < 4) {
            throw NOT_VALID_BLUEPRINT;
         }

         DataInputStream dataInputStream = new DataInputStream(inputStream);
         int magic = dataInputStream.readInt();
         if (magic != 182827830) {
            throw NOT_VALID_BLUEPRINT;
         }

         int headerLength = dataInputStream.readInt();
         if (dataInputStream.skip(headerLength) < headerLength) {
            throw NOT_VALID_BLUEPRINT;
         }

         thumbnailAndBlockBytes = dataInputStream.readAllBytes();
      }

      try (BufferedOutputStream var17 = new BufferedOutputStream(Files.newOutputStream(outPath))) {
         DataOutputStream dataOutputStream = new DataOutputStream(var17);
         dataOutputStream.writeInt(182827830);
         class_2487 headerTag = newHeader.save(new class_2487());
         ByteArrayOutputStream baos = new ByteArrayOutputStream();

         try (DataOutputStream os = new DataOutputStream(baos)) {
            class_2507.method_10628(headerTag, os);
         }

         dataOutputStream.writeInt(baos.size());
         baos.writeTo(dataOutputStream);
         dataOutputStream.write(thumbnailAndBlockBytes);
      }
   }

   public static void writeRaw(OutputStream outputStream, RawBlueprint rawBlueprint) throws IOException {
      DataOutputStream dataOutputStream = new DataOutputStream(outputStream);
      dataOutputStream.writeInt(182827830);
      class_2487 headerTag = rawBlueprint.header().save(new class_2487());
      ByteArrayOutputStream baos = new ByteArrayOutputStream();

      try (DataOutputStream os = new DataOutputStream(baos)) {
         class_2507.method_10628(headerTag, os);
      }

      dataOutputStream.writeInt(baos.size());
      baos.writeTo(dataOutputStream);
      dataOutputStream.writeInt(rawBlueprint.thumbnail().length);
      dataOutputStream.write(rawBlueprint.thumbnail());
      class_2487 var20 = new class_2487();
      class_2499 savedBlockRegions = new class_2499();
      Codec blockStateCodec = BlockBuffer.getCodecForEmptyBlockState(rawBlueprint.header().emptyBlockState());
      ObjectIterator blockEntitiesTag = rawBlueprint.blocks().long2ObjectEntrySet().iterator();

      while (blockEntitiesTag.hasNext()) {
         Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)blockEntitiesTag.next();
         long pos = entry.getLongKey();
         class_2841<class_2680> container = (class_2841<class_2680>)entry.getValue();
         int cx = class_2338.method_10061(pos);
         int cy = class_2338.method_10071(pos);
         int cz = class_2338.method_10083(pos);
         class_2487 tag = new class_2487();
         tag.method_10569("X", cx);
         tag.method_10569("Y", cy);
         tag.method_10569("Z", cz);
         class_2520 encoded = VersionUtils.getOrThrow(blockStateCodec.encodeStart(class_2509.field_11560, container));
         tag.method_10566("BlockStates", encoded);
         savedBlockRegions.add(tag);
      }

      var20.method_10569("DataVersion", DFUHelper.DATA_VERSION);
      var20.method_10566("BlockRegion", savedBlockRegions);
      class_2499 blockEntitiesTagx = new class_2499();
      rawBlueprint.blockEntities().forEach((posx, compressedBlockEntity) -> {
         int x = class_2338.method_10061(posx);
         int y = class_2338.method_10071(posx);
         int z = class_2338.method_10083(posx);
         class_2841<class_2680> containerx = (class_2841<class_2680>)rawBlueprint.blocks().get(class_2338.method_10064(x >> 4, y >> 4, z >> 4));
         class_2680 blockState = (class_2680)containerx.method_12321(x & 15, y & 15, z & 15);
         class_2591<?> type = BlockEntityMap.get(blockState);
         if (type != null) {
            class_2960 resourceLocation = class_7923.field_41181.method_10221(type);
            if (resourceLocation != null) {
               class_2487 tagx = compressedBlockEntity.decompress();
               tagx.method_10569("x", x);
               tagx.method_10569("y", y);
               tagx.method_10569("z", z);
               tagx.method_10582("id", resourceLocation.toString());
               blockEntitiesTag.add(tagx);
            }
         }
      });
      var20.method_10566("BlockEntities", blockEntitiesTagx);
      class_2499 entitiesTag = new class_2499();
      entitiesTag.addAll(rawBlueprint.entities());
      var20.method_10566("Entities", entitiesTag);
      baos.reset();
      class_2507.method_10634(var20, baos);
      dataOutputStream.writeInt(baos.size());
      baos.writeTo(dataOutputStream);
   }

   public static void write(
      OutputStream outputStream,
      @NotNull BlueprintHeader header,
      @NotNull class_1011 thumbnail,
      @NotNull ChunkedBlockRegion chunkedBlockRegion,
      Long2ObjectMap<CompressedBlockEntity> blockEntities,
      List<class_2487> entities
   ) throws IOException {
      DataOutputStream dataOutputStream = new DataOutputStream(outputStream);
      dataOutputStream.writeInt(182827830);
      class_2487 headerTag = header.save(new class_2487());
      ByteArrayOutputStream baos = new ByteArrayOutputStream();

      try (DataOutputStream os = new DataOutputStream(baos)) {
         class_2507.method_10628(headerTag, os);
      }

      dataOutputStream.writeInt(baos.size());
      baos.writeTo(dataOutputStream);
      byte[] var14 = ((NativeImageExt)thumbnail).axiom$asByteArray();
      dataOutputStream.writeInt(var14.length);
      dataOutputStream.write(var14);
      class_2487 compound = saveBlockData(new class_2487(), chunkedBlockRegion, blockEntities, entities);
      baos.reset();
      class_2507.method_10634(compound, baos);
      dataOutputStream.writeInt(baos.size());
      baos.writeTo(dataOutputStream);
   }

   private static class_2487 saveBlockData(
      class_2487 compound, ChunkedBlockRegion chunkedBlockRegion, Long2ObjectMap<CompressedBlockEntity> blockEntities, List<class_2487> entities
   ) {
      class_2499 savedBlockRegions = new class_2499();
      chunkedBlockRegion.save(savedBlockRegions);
      compound.method_10569("DataVersion", DFUHelper.DATA_VERSION);
      compound.method_10566("BlockRegion", savedBlockRegions);
      class_2499 blockEntitiesTag = new class_2499();
      blockEntities.forEach((pos, compressedBlockEntity) -> {
         int x = class_2338.method_10061(pos);
         int y = class_2338.method_10071(pos);
         int z = class_2338.method_10083(pos);
         class_2680 blockState = chunkedBlockRegion.getBlockStateOrAir(x, y, z);
         class_2591<?> type = BlockEntityMap.get(blockState);
         if (type != null) {
            class_2960 resourceLocation = class_7923.field_41181.method_10221(type);
            if (resourceLocation != null) {
               class_2487 tag = compressedBlockEntity.decompress();
               tag.method_10569("x", x);
               tag.method_10569("y", y);
               tag.method_10569("z", z);
               tag.method_10582("id", resourceLocation.toString());
               blockEntitiesTag.add(tag);
            }
         }
      });
      compound.method_10566("BlockEntities", blockEntitiesTag);
      class_2499 entitiesTag = new class_2499();
      entitiesTag.addAll(entities);
      compound.method_10566("Entities", entitiesTag);
      return compound;
   }
}
