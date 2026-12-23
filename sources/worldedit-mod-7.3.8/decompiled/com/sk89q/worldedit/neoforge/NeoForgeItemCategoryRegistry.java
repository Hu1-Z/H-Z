package com.sk89q.worldedit.neoforge;

import com.google.common.collect.ImmutableSet;
import com.sk89q.worldedit.world.item.ItemType;
import com.sk89q.worldedit.world.registry.ItemCategoryRegistry;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet.ListBacked;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class NeoForgeItemCategoryRegistry implements ItemCategoryRegistry {
   @Override
   public Set<ItemType> getCategorisedByName(String category) {
      return ServerLifecycleHooks.getCurrentServer()
         .registryAccess()
         .registryOrThrow(Registries.ITEM)
         .getTag(TagKey.create(Registries.ITEM, ResourceLocation.parse(category)))
         .stream()
         .flatMap(ListBacked::stream)
         .<Item>map(Holder::value)
         .map(NeoForgeAdapter::adapt)
         .collect(ImmutableSet.toImmutableSet());
   }
}
