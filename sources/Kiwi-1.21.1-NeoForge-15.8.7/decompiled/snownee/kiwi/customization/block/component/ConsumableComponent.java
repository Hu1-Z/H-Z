package snownee.kiwi.customization.block.component;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import snownee.kiwi.customization.block.KBlockUtils;
import snownee.kiwi.customization.block.behavior.BlockBehaviorRegistry;
import snownee.kiwi.customization.block.loader.KBlockComponents;

public record ConsumableComponent(IntegerProperty property, Optional<FoodProperties> food, Optional<ResourceKey<ResourceLocation>> stat)
   implements KBlockComponent,
   LayeredComponent {
   public static final MapCodec<ConsumableComponent> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            ExtraCodecs.intRange(0, 1).fieldOf("min").forGetter(ConsumableComponent::minValue),
            ExtraCodecs.POSITIVE_INT.fieldOf("max").forGetter(ConsumableComponent::maxValue),
            FoodProperties.DIRECT_CODEC.optionalFieldOf("food").forGetter(ConsumableComponent::food),
            ResourceKey.codec(Registries.CUSTOM_STAT).optionalFieldOf("stat").forGetter(ConsumableComponent::stat)
         )
         .apply(instance, ConsumableComponent::create)
   );

   public static ConsumableComponent create(int min, int max, Optional<FoodProperties> food, Optional<ResourceKey<ResourceLocation>> stat) {
      return new ConsumableComponent(KBlockUtils.internProperty(IntegerProperty.create("uses", min, max)), food, stat);
   }

   @Override
   public KBlockComponent.Type<?> type() {
      return KBlockComponents.CONSUMABLE.getOrCreate();
   }

   @Override
   public void injectProperties(Block block, Builder<Block, BlockState> builder) {
      builder.add(new Property[]{this.property});
   }

   @Override
   public BlockState registerDefaultState(BlockState state) {
      return (BlockState)state.setValue(this.property, this.getDefaultLayer());
   }

   public int minValue() {
      return this.property.min;
   }

   public int maxValue() {
      return this.property.max;
   }

   @Override
   public boolean hasAnalogOutputSignal() {
      return true;
   }

   @Override
   public int getAnalogOutputSignal(BlockState state) {
      return Math.min((Integer)state.getValue(this.property) - this.minValue() + 1, 15);
   }

   @Override
   public void addBehaviors(BlockBehaviorRegistry registry) {
      registry.addUseHandler(
         (pState, pPlayer, pLevel, pHand, pHit) -> {
            int value = (Integer)pState.getValue(this.property);
            if (value == 0) {
               return InteractionResult.PASS;
            }

            this.stat.map(ResourceKey::location).ifPresent(pPlayer::awardStat);
            BlockPos pos = pHit.getBlockPos();
            if (this.food.isPresent()) {
               FoodProperties food = this.food.get();
               if (!pPlayer.canEat(food.canAlwaysEat())) {
                  return InteractionResult.FAIL;
               }

               Item item = pState.getBlock().asItem();
               pLevel.playSound(
                  pPlayer,
                  pPlayer.getX(),
                  pPlayer.getY(),
                  pPlayer.getZ(),
                  item.getEatingSound(),
                  SoundSource.NEUTRAL,
                  1.0F,
                  1.0F + (pLevel.random.nextFloat() - pLevel.random.nextFloat()) * 0.4F
               );
               if (!pLevel.isClientSide) {
                  pPlayer.getFoodData().eat(food.nutrition(), food.saturation());

                  for (PossibleEffect effect : food.effects()) {
                     if (effect.effect() != null && pLevel.random.nextFloat() >= effect.probability()) {
                        pPlayer.addEffect(effect.effect());
                     }
                  }
               }

               pLevel.gameEvent(pPlayer, GameEvent.EAT, pos);
            }

            if (value == this.minValue()) {
               pLevel.removeBlock(pos, false);
            } else {
               pLevel.setBlockAndUpdate(pos, (BlockState)pState.setValue(this.property, value - 1));
            }

            return InteractionResult.sidedSuccess(pLevel.isClientSide);
         }
      );
   }

   @Override
   public IntegerProperty getLayerProperty() {
      return this.property;
   }

   @Override
   public int getDefaultLayer() {
      return this.maxValue();
   }
}
