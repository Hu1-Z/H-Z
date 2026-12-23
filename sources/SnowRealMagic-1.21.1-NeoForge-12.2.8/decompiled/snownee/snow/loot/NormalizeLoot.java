package snownee.snow.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;
import snownee.snow.CoreModule;
import snownee.snow.block.entity.SnowBlockEntity;

public class NormalizeLoot extends LootPoolSingletonContainer {
   public static final MapCodec<NormalizeLoot> CODEC = RecordCodecBuilder.mapCodec(instance -> singletonFields(instance).apply(instance, NormalizeLoot::new));

   private NormalizeLoot(int weightIn, int qualityIn, List<LootItemCondition> conditionsIn, List<LootItemFunction> functionsIn) {
      super(weightIn, qualityIn, conditionsIn, functionsIn);
   }

   public static Builder<?> builder() {
      return simpleBuilder(NormalizeLoot::new);
   }

   protected void createItemStack(Consumer<ItemStack> consumer, LootContext context) {
      BlockEntity tile = (BlockEntity)context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
      if (tile instanceof SnowBlockEntity) {
         BlockState state = ((SnowBlockEntity)tile).getContainedState();
         if (!state.isAir()) {
            ResourceKey<LootTable> lootTable = state.getBlock().getLootTable();
            if (lootTable != BuiltInLootTables.EMPTY) {
               net.minecraft.world.level.storage.loot.LootParams.Builder builder = new net.minecraft.world.level.storage.loot.LootParams.Builder(
                  context.getLevel()
               );
               builder.withParameter(LootContextParams.BLOCK_STATE, state);
               context.params.params.forEach((p, v) -> {
                  if (p != LootContextParams.BLOCK_STATE && p != LootContextParams.BLOCK_ENTITY) {
                     builder.withOptionalParameter(p, v);
                  }
               });
               builder.withLuck(context.getLuck());
               state.getDrops(builder).forEach(consumer);
            }
         }
      }
   }

   @NotNull
   public LootPoolEntryType getType() {
      return (LootPoolEntryType)CoreModule.NORMALIZE.get();
   }
}
