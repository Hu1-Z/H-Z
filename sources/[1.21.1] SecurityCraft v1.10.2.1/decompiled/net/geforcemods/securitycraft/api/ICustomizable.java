package net.geforcemods.securitycraft.api;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ICustomizable {
   Option<?>[] customOptions();

   default <T> void onOptionChanged(Option<T> option) {
      if (this instanceof BlockEntity be) {
         be.setChanged();
      }
   }

   default void readOptions(CompoundTag tag) {
      Option<?>[] customOptions = this.customOptions();
      if (customOptions.length > 0) {
         for (Option<?> option : customOptions) {
            option.load(tag);
         }
      }
   }

   default CompoundTag writeOptions(CompoundTag tag) {
      Option<?>[] customOptions = this.customOptions();
      if (customOptions.length > 0) {
         for (Option<?> option : customOptions) {
            option.save(tag);
         }
      }

      return tag;
   }
}
