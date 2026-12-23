package noppes.npcs;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public class NpcDamageSource {
   public static final ResourceKey<DamageType> NPC = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("customnpcs", "npc"));
}
