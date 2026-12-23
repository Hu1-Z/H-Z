package net.mehvahdjukaar.supplementaries.common.items.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class RandomEnchantFunction extends LootItemConditionalFunction {
   public static final MapCodec<RandomEnchantFunction> CODEC = RecordCodecBuilder.mapCodec(
      instance -> commonFields(instance)
         .and(
            instance.group(
               Codec.DOUBLE.fieldOf("chance").forGetter(f -> f.chance),
               RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).fieldOf("enchantments").forGetter(f -> f.curses)
            )
         )
         .apply(instance, RandomEnchantFunction::new)
   );
   private final double chance;
   private final HolderSet<Enchantment> curses;

   public RandomEnchantFunction(List<LootItemCondition> pConditions, double chance, HolderSet<Enchantment> curses) {
      super(pConditions);
      this.chance = chance;
      this.curses = curses;
   }

   public LootItemFunctionType<RandomEnchantFunction> getType() {
      return ModRegistry.CURSE_LOOT_FUNCTION.get();
   }

   public ItemStack run(ItemStack pStack, LootContext context) {
      Mutable enchantments = new Mutable(EnchantmentHelper.getEnchantmentsForCrafting(pStack));
      RandomSource random = context.getRandom();
      if (random.nextFloat() < this.chance && this.curses.stream().noneMatch(h -> enchantments.getLevel(h) != 0)) {
         List<Holder<Enchantment>> applicable = this.curses
            .stream()
            .filter(h -> ((Enchantment)h.value()).canEnchant(pStack))
            .filter(h -> EnchantmentHelper.isEnchantmentCompatible(enchantments.keySet(), h))
            .toList();
         if (!applicable.isEmpty()) {
            enchantments.set(applicable.get(random.nextInt(applicable.size())), 1);
         }
      }

      EnchantmentHelper.setEnchantments(pStack, enchantments.toImmutable());
      return pStack;
   }
}
