package net.mehvahdjukaar.supplementaries.reg;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.misc.HolderRef;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModEnchantments {
   public static final HolderRef<Enchantment> STASIS_ENCHANTMENT = HolderRef.of(Supplementaries.res("stasis"), Registries.ENCHANTMENT);
   public static final HolderRef<Enchantment> WHIMSY_ENCHANTMENT = HolderRef.of(Supplementaries.res("whimsy"), Registries.ENCHANTMENT);
   public static final HolderRef<Enchantment> CAROUSEL_ENCHANTMENT = HolderRef.of(Supplementaries.res("carousel"), Registries.ENCHANTMENT);
   public static final Supplier<DataComponentType<Unit>> PROJECTILE_NO_GRAVITY = RegHelper.register(
      Supplementaries.res("projectile_no_gravity"),
      () -> DataComponentType.builder().persistent(Unit.CODEC).build(),
      Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE
   );
   public static final Supplier<DataComponentType<Unit>> SPAWN_BUBBLE_BLOCK = RegHelper.register(
      Supplementaries.res("spawn_bubble_block"), () -> DataComponentType.builder().persistent(Unit.CODEC).build(), Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE
   );
   public static final Supplier<DataComponentType<Unit>> RANDOMIZE_SELECTED_SLOT = RegHelper.register(
      Supplementaries.res("randomize_selected_slot"),
      () -> DataComponentType.builder().persistent(Unit.CODEC).build(),
      Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE
   );
   public static final Supplier<DataComponentType<Unit>> CYCLE_SELECTED_SLOT = RegHelper.register(
      Supplementaries.res("cycle_selected_slot"),
      () -> DataComponentType.builder().persistent(Unit.CODEC).build(),
      Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE
   );

   public static void init() {
   }
}
