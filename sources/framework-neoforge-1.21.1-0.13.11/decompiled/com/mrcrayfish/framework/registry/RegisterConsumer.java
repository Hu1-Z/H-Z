package com.mrcrayfish.framework.registry;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface RegisterConsumer<T> {
   void accept(ResourceKey<Registry<T>> var1, ResourceLocation var2, Supplier<T> var3);
}
