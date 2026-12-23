package com.mrcrayfish.furniture.refurbished.data.tag;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public interface TagBuilder<T> {
   TagBuilder<T> add(T var1);

   void add(ResourceLocation var1);

   void add(TagKey<T> var1);

   void addOptional(ResourceLocation var1);

   void addOptional(TagKey<T> var1);
}
