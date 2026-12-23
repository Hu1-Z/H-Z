package org.teacon.xkdeco.mixin;

import com.google.common.collect.Maps;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.Collection;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.tags.TagManager.LoadResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.teacon.xkdeco.init.MimicWallsLoader;

@Mixin(ReloadableServerResources.class)
public class ReloadableServerResourcesMixin {
   @Inject(method = "updateRegistryTags(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/tags/TagManager$LoadResult;)V", at = @At("HEAD"))
   private static <T> void xkdeco$addDynamicTags(
      RegistryAccess pRegistryAccess, LoadResult<T> pLoadResult, CallbackInfo ci, @Local(argsOnly = true) LocalRef<LoadResult<T>> resultRef
   ) {
      if (pLoadResult.key().equals(Registries.BLOCK)) {
         Map<ResourceLocation, Collection<Holder<Block>>> tags = Maps.newHashMap(pLoadResult.tags());
         MimicWallsLoader.addMimicWallBlockTags(tags);
         resultRef.set(new LoadResult(Registries.BLOCK, tags));
      } else if (pLoadResult.key().equals(Registries.ITEM)) {
         Map<ResourceLocation, Collection<Holder<Item>>> tags = Maps.newHashMap(pLoadResult.tags());
         MimicWallsLoader.addMimicWallItemTags(tags);
         resultRef.set(new LoadResult(Registries.ITEM, tags));
      }
   }
}
