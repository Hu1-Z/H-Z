package net.geforcemods.securitycraft.misc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.geforcemods.securitycraft.SCContent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder;

public record BlockEntityNBTCondition(String key, boolean value) implements LootItemCondition {
   public static final MapCodec<BlockEntityNBTCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.fieldOf("key").forGetter(BlockEntityNBTCondition::key), Codec.BOOL.fieldOf("value").forGetter(BlockEntityNBTCondition::value)
         )
         .apply(instance, BlockEntityNBTCondition::new)
   );

   public Set<LootContextParam<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.ORIGIN);
   }

   public boolean test(LootContext lootContext) {
      BlockEntity be = (BlockEntity)lootContext.getParamOrNull(LootContextParams.BLOCK_ENTITY);
      if (be == null) {
         return false;
      }

      CompoundTag nbt = be.saveWithFullMetadata(lootContext.getLevel().registryAccess());
      return nbt.contains(this.key) && nbt.getBoolean(this.key) == this.value;
   }

   public LootItemConditionType getType() {
      return (LootItemConditionType)SCContent.BLOCK_ENTITY_NBT.get();
   }

   public static Builder nbt(String key, boolean value) {
      return () -> new BlockEntityNBTCondition(key, value);
   }
}
