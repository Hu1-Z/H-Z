package com.railwayteam.railways.base.datafixerapi;

import com.google.common.base.Preconditions;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.schemas.Schema;
import com.railwayteam.railways.Railways;
import java.util.function.BiFunction;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public abstract class DataFixesInternals {
   public static final BiFunction<Integer, Schema, Schema> BASE_SCHEMA = (version, parent) -> {
      Preconditions.checkArgument(version == 0, "version must be 0");
      Preconditions.checkArgument(parent == null, "parent must be null");
      return get().createBaseSchema();
   };
   private static DataFixesInternals instance;

   @Contract(pure = true)
   public static @Range(from = 0L, to = 2147483647L) int getModDataVersion(@NotNull CompoundTag compound) {
      return compound.getInt("Railways_DataVersion");
   }

   @NotNull
   public static DataFixesInternals get() {
      if (instance == null) {
         Schema latestVanillaSchema = null;

         try {
            DataFixer dataFixer = DataFixers.getDataFixer();
            if (dataFixer == null) {
               throw new IllegalStateException("DataFixer has not been initialized");
            }

            latestVanillaSchema = dataFixer.getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().getDataVersion().getVersion()));
         } catch (Exception e) {
            Railways.LOGGER.warn("[Railways DFU] Failed to initialize! Exception occurred:", e);
            latestVanillaSchema = null;
         }

         if (latestVanillaSchema == null) {
            Railways.LOGGER.warn("[Railways DFU] Failed to initialize! Either someone stopped DFU from initializing,");
            Railways.LOGGER.warn("[Railways DFU] or this Minecraft build is hosed.");
            Railways.LOGGER.warn("[Railways DFU] Using no-op implementation.");
            instance = new NoOpDataFixesInternals();
         } else {
            instance = new DataFixesInternalsImpl(latestVanillaSchema);
         }
      }

      return instance;
   }

   public abstract void registerFixer(@Range(from = 0L, to = 2147483647L) int var1, @NotNull DataFixer var2);

   @Nullable
   public abstract DataFixesInternals.DataFixerEntry getFixerEntry();

   @Contract(value = "-> new", pure = true)
   @NotNull
   public abstract Schema createBaseSchema();

   @NotNull
   public abstract CompoundTag updateWithAllFixers(@NotNull DataFixTypes var1, @NotNull CompoundTag var2);

   @NotNull
   public abstract CompoundTag addModDataVersions(@NotNull CompoundTag var1);

   public record DataFixerEntry(DataFixer dataFixer, int currentVersion) {
   }
}
