package com.mrcrayfish.framework.registry;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public interface RegistryProxy<T> {
   boolean containsKey(ResourceLocation var1);

   @Nullable
   T getValue(ResourceLocation var1);

   Holder<T> getHolder(ResourceLocation var1);

   Iterable<T> iterable();
}
