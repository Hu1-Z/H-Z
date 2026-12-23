package com.sk89q.worldedit.neoforge;

import com.google.common.collect.ImmutableSet;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.registry.BlockCategoryRegistry;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet.ListBacked;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class NeoForgeBlockCategoryRegistry implements BlockCategoryRegistry {
   @Override
   public Set<BlockType> getCategorisedByName(String category) {
      return ServerLifecycleHooks.getCurrentServer()
         .registryAccess()
         .registryOrThrow(Registries.BLOCK)
         .getTag(TagKey.create(Registries.BLOCK, ResourceLocation.parse(category)))
         .stream()
         .flatMap(ListBacked::stream)
         .<Block>map(Holder::value)
         .map(NeoForgeAdapter::adapt)
         .collect(ImmutableSet.toImmutableSet());
   }
}
