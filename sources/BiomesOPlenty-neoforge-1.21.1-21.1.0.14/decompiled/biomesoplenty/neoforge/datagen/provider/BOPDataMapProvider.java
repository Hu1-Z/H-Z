package biomesoplenty.neoforge.datagen.provider;

import biomesoplenty.init.ModVanillaCompat;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.common.data.DataMapProvider.Builder;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public class BOPDataMapProvider extends DataMapProvider {
   Builder<Compostable, Item> compostables = this.builder(NeoForgeDataMaps.COMPOSTABLES);

   public BOPDataMapProvider(PackOutput packOutput, CompletableFuture<Provider> lookupProvider) {
      super(packOutput, lookupProvider);
   }

   protected void gather() {
      ModVanillaCompat.compostables.forEach(this::addCompostable);
   }

   protected void addCompostable(ItemLike item, float chance) {
      this.compostables.add(item.asItem().builtInRegistryHolder(), new Compostable(chance), false, new ICondition[0]);
   }
}
