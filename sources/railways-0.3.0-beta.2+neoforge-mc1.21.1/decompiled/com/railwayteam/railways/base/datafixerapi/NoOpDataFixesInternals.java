package com.railwayteam.railways.base.datafixerapi;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

public class NoOpDataFixesInternals extends DataFixesInternals {
   private final Schema schema = new EmptySchema(0);

   @Override
   public void registerFixer(@Range(from = 0L, to = 2147483647L) int currentVersion, @NotNull DataFixer dataFixer) {
   }

   @Nullable
   @Override
   public DataFixesInternals.DataFixerEntry getFixerEntry() {
      return null;
   }

   @NotNull
   @Override
   public Schema createBaseSchema() {
      return this.schema;
   }

   @NotNull
   @Override
   public CompoundTag updateWithAllFixers(@NotNull DataFixTypes dataFixTypes, @NotNull CompoundTag compound) {
      return compound.copy();
   }

   @NotNull
   @Override
   public CompoundTag addModDataVersions(@NotNull CompoundTag compound) {
      return compound;
   }
}
