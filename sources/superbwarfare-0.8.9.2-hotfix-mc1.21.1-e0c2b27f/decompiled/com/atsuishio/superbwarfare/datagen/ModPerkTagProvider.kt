package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.perk.Perk
import java.util.concurrent.CompletableFuture
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.IntrinsicHolderTagsProvider
import net.minecraft.resources.ResourceKey
import net.neoforged.neoforge.common.data.ExistingFileHelper

public class ModPerkTagProvider(output: PackOutput, lookupProvider: CompletableFuture<Provider>, existingFileHelper: ExistingFileHelper) : IntrinsicHolderTagsProvider(
      output, ModPerks.PERK_KEY, lookupProvider, { perk: Perk ->
         ResourceKey.create(ModPerks.PERK_KEY, Mod.Companion.loc(perk.descriptionId))
      }, "superbwarfare", existingFileHelper
   ) {
   protected open fun addTags(provider: Provider) {
      this.tag(ModTags.Perks.TEST).add(ModPerks.INSTANCE.AP_BULLET.get())
   }
}
