package com.copycatsplus.copycats.utility;

import com.copycatsplus.copycats.utility.neoforge.ItemUtilsImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ItemUtils {
   @ExpectPlatform
   @NotNull
   @Transformed
   public static ItemStack copyStackWithSize(ItemStack itemStack, int size) {
      return ItemUtilsImpl.copyStackWithSize(itemStack, size);
   }

   @ExpectPlatform
   @NotNull
   @Transformed
   public static Tag serializeNBT(ItemStack stack, Provider registries) {
      return ItemUtilsImpl.serializeNBT(stack, registries);
   }
}
