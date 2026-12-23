package com.railwayteam.railways.multiloader;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class CommonTag<T> {
   public final TagKey<T> tag;
   public final TagKey<T> fabric;
   public final TagKey<T> forge;

   public CommonTag(TagKey<T> common, TagKey<T> fabric, TagKey<T> forge) {
      this.tag = common;
      this.fabric = fabric;
      this.forge = forge;
   }

   public CommonTag(ResourceKey<? extends Registry<T>> registry, ResourceLocation common, ResourceLocation fabric, ResourceLocation forge) {
      this(TagKey.create(registry, common), TagKey.create(registry, fabric), TagKey.create(registry, forge));
   }

   public static <T> CommonTag<T> conventional(ResourceKey<? extends Registry<T>> registry, String common, String fabric, String forge) {
      ResourceLocation commonId = ResourceLocation.fromNamespaceAndPath("c", forge);
      TagKey<T> commonTag = TagKey.create(registry, commonId);
      return new CommonTag<>(commonTag, commonTag, commonTag);
   }
}
