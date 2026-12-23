package com.raiiiden.fracturepoint.pack;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public record GearSpec(
   GearCategory category,
   List<String> curios,
   ArmorDefinition.Toggle toggle,
   ArmorDefinition.GoggleMount goggles,
   ArmorDefinition.Plates plates,
   ArmorDefinition.Storage storage,
   ArmorDefinition.Overlay overlay,
   List<ArmorDefinition.PatchSlot> patchSlots,
   ArmorDefinition.Respirator respirator,
   List<ArmorDefinition.AccessorySlot> accessories,
   List<ResourceLocation> tags,
   JsonObject recipe
) {
}
