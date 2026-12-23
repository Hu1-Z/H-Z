package com.railwayteam.railways.registry;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CRPonderTags {
   public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
      PonderTagRegistrationHelper<RegistryEntry<?, ?>> HELPER = helper.withKeyFunction(DeferredHolder::getId);
      HELPER.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
         .add(AllBlocks.TRACK_SIGNAL)
         .add(CRBlocks.TRACK_COUPLER)
         .add(CRBlocks.ANDESITE_SWITCH)
         .add(CRBlocks.BRASS_SWITCH);
      HELPER.addToTag(AllCreatePonderTags.DISPLAY_TARGETS).add(CRBlocks.SEMAPHORE);
   }
}
