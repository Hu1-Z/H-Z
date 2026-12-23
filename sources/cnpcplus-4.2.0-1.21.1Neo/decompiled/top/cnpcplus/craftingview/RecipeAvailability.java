package top.cnpcplus.craftingview;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.controllers.data.Availability;

public final class RecipeAvailability {
   private RecipeAvailability() {
   }

   public static Availability copy(Availability source) {
      Frozen registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
      Availability copy = new Availability();
      copy.load(registries, source.save(registries, new CompoundTag()));
      return copy;
   }

   public static boolean allows(Availability availability, Player player) {
      return !availability.hasOptions() || player != null && availability.isAvailable(player);
   }
}
