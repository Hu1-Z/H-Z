package com.railwayteam.railways.ponder;

import com.railwayteam.railways.ponder.scenes.ConductorScenes;
import com.railwayteam.railways.ponder.scenes.DoorScenes;
import com.railwayteam.railways.ponder.scenes.TrainScenes;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRItems;
import com.simibubi.create.AllBlocks;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CRPonderIndex {
   public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
      PonderSceneRegistrationHelper<RegistryEntry<?, ?>> HELPER = helper.withKeyFunction(DeferredHolder::getId);
      HELPER.forComponents(new RegistryEntry[]{CRBlocks.SEMAPHORE}).addStoryBoard("train_semaphore", TrainScenes::signaling);
      HELPER.forComponents(new RegistryEntry[]{CRBlocks.TRACK_COUPLER}).addStoryBoard("train_coupler", TrainScenes::coupling);
      HELPER.forComponents(CRItems.ITEM_CONDUCTOR_CAP.values().toArray(RegistryEntry[]::new))
         .addStoryBoard("conductor_constructing", ConductorScenes::constructing)
         .addStoryBoard("conductor_redstoning", ConductorScenes::redstoning)
         .addStoryBoard("conductor_toolboxing", ConductorScenes::toolboxing);
      HELPER.forComponents(
            new RegistryEntry[]{AllBlocks.ANDESITE_DOOR, AllBlocks.BRASS_DOOR, AllBlocks.COPPER_DOOR, AllBlocks.TRAIN_DOOR, AllBlocks.FRAMED_GLASS_DOOR}
         )
         .addStoryBoard("door_modes", DoorScenes::modes);
      HELPER.forComponents(new RegistryEntry[]{CRBlocks.ANDESITE_SWITCH, CRBlocks.BRASS_SWITCH}).addStoryBoard("train_switch", TrainScenes::trackSwitch);
   }
}
