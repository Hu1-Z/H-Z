package com.sk89q.worldedit.world.storage;

import com.sk89q.jnbt.CompoundTag;
import com.sk89q.jnbt.NBTInputStream;
import com.sk89q.jnbt.Tag;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.Platform;
import com.sk89q.worldedit.world.DataException;
import com.sk89q.worldedit.world.DataFixer;
import com.sk89q.worldedit.world.chunk.AnvilChunk;
import com.sk89q.worldedit.world.chunk.AnvilChunk13;
import com.sk89q.worldedit.world.chunk.AnvilChunk16;
import com.sk89q.worldedit.world.chunk.AnvilChunk18;
import com.sk89q.worldedit.world.chunk.Chunk;
import com.sk89q.worldedit.world.chunk.OldChunk;
import java.io.IOException;
import java.io.InputStream;
import org.enginehub.linbus.tree.LinCompoundTag;
import org.enginehub.linbus.tree.LinNumberTag;
import org.enginehub.linbus.tree.LinTagType;

public class ChunkStoreHelper {
   @Deprecated
   public static CompoundTag readCompoundTag(ChunkStoreHelper.ChunkDataInputSupplier input) throws DataException, IOException {
      try (
         InputStream stream = input.openInputStream();
         NBTInputStream nbt = new NBTInputStream(stream);
      ) {
         Tag<?, ?> tag = nbt.readNamedTag().getTag();
         if (!(tag instanceof CompoundTag var4)) {
            throw new ChunkStoreException("CompoundTag expected for chunk; got " + tag.getClass().getName());
         }
      }

      return var4;
   }

   @Deprecated
   public static Chunk getChunk(CompoundTag rootTag) throws DataException {
      return getChunk(rootTag.toLinTag());
   }

   public static Chunk getChunk(LinCompoundTag rootTag) throws DataException {
      int dataVersion = rootTag.value().get("DataVersion") instanceof LinNumberTag<?> t ? t.value().intValue() : -1;
      Platform platform = WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.WORLD_EDITING);
      int currentDataVersion = platform.getDataVersion();
      if ((dataVersion > 0 || hasLevelSections(rootTag)) && dataVersion < currentDataVersion) {
         DataFixer dataFixer = platform.getDataFixer();
         if (dataFixer != null) {
            rootTag = dataFixer.fixUp(DataFixer.FixTypes.CHUNK, rootTag, dataVersion);
            dataVersion = currentDataVersion;
         }
      }

      if (dataVersion >= 2860) {
         return new AnvilChunk18(rootTag);
      } else {
         LinCompoundTag tag = rootTag.findTag("Level", LinTagType.compoundTag());
         if (tag == null) {
            throw new ChunkStoreException("Missing root 'Level' tag");
         } else if (dataVersion >= 2566) {
            return new AnvilChunk16(tag);
         } else if (dataVersion >= 1519) {
            return new AnvilChunk13(tag);
         } else {
            return tag.value().containsKey("Sections") ? new AnvilChunk(tag) : new OldChunk(tag);
         }
      }
   }

   private static boolean hasLevelSections(LinCompoundTag rootTag) {
      LinCompoundTag levelTag = rootTag.findTag("Level", LinTagType.compoundTag());
      return levelTag != null && levelTag.value().containsKey("Sections");
   }

   private ChunkStoreHelper() {
   }

   @FunctionalInterface
   public interface ChunkDataInputSupplier {
      InputStream openInputStream() throws DataException, IOException;
   }
}
