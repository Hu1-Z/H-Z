package com.railwayteam.railways.base.datafixerapi;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.railwayteam.railways.Railways;
import java.util.NoSuchElementException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class DataFixesInternalsImpl extends DataFixesInternals {
   @NotNull
   private final Schema latestVanillaSchema;
   private DataFixesInternals.DataFixerEntry dataFixer;

   public DataFixesInternalsImpl(@NotNull Schema latestVanillaSchema) {
      this.latestVanillaSchema = latestVanillaSchema;
      this.dataFixer = null;
   }

   @Override
   public void registerFixer(@Range(from = 0L, to = 2147483647L) int currentVersion, @NotNull DataFixer dataFixer) {
      if (this.dataFixer != null) {
         throw new IllegalArgumentException("Railways already has a registered data fixer");
      }

      this.dataFixer = new DataFixesInternals.DataFixerEntry(dataFixer, currentVersion);
   }

   @Nullable
   @Override
   public DataFixesInternals.DataFixerEntry getFixerEntry() {
      return this.dataFixer;
   }

   @NotNull
   @Override
   public Schema createBaseSchema() {
      try {
         return new NamespacedSchema(0, this.latestVanillaSchema);
      } catch (NoSuchElementException e) {
         Railways.LOGGER.warn("[Railways DFU] Failed to create base schema, falling back to no-op", e);
         return new Schema(0, null);
      }
   }

   @NotNull
   @Override
   public CompoundTag updateWithAllFixers(@NotNull DataFixTypes dataFixTypes, @NotNull CompoundTag compound) {
      Dynamic<Tag> current = new Dynamic(NbtOps.INSTANCE, compound);
      if (this.dataFixer != null) {
         int modDataVersion = DataFixesInternals.getModDataVersion(compound);
         current = dataFixTypes.update(this.dataFixer.dataFixer(), current, modDataVersion, this.dataFixer.currentVersion());
      }

      return (CompoundTag)current.getValue();
   }

   @NotNull
   @Override
   public CompoundTag addModDataVersions(@NotNull CompoundTag compound) {
      if (this.dataFixer != null) {
         compound.putInt("Railways_DataVersion", this.dataFixer.currentVersion());
      }

      return compound;
   }
}
