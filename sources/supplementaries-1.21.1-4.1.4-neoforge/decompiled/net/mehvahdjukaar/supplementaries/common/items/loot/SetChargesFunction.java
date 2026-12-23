package net.mehvahdjukaar.supplementaries.common.items.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetChargesFunction extends LootItemConditionalFunction {
   public static final MapCodec<SetChargesFunction> CODEC = RecordCodecBuilder.mapCodec(
      instance -> commonFields(instance).and(IntProvider.CODEC.fieldOf("charges").forGetter(f -> f.amount)).apply(instance, SetChargesFunction::new)
   );
   private final IntProvider amount;

   public SetChargesFunction(List<LootItemCondition> pConditions, IntProvider min) {
      super(pConditions);
      this.amount = min;
   }

   public LootItemFunctionType<SetChargesFunction> getType() {
      return ModRegistry.SET_CHARGES_FUNCTION.get();
   }

   public ItemStack run(ItemStack pStack, LootContext pContext) {
      RandomSource random = pContext.getRandom();
      pStack.set(ModComponents.CHARGES.get(), this.amount.sample(random));
      return pStack;
   }
}
