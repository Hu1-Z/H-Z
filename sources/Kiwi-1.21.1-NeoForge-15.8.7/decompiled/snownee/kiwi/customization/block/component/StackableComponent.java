package snownee.kiwi.customization.block.component;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.customization.block.KBlockSettings;
import snownee.kiwi.customization.block.KBlockUtils;
import snownee.kiwi.customization.block.loader.KBlockComponents;

public record StackableComponent(IntegerProperty property) implements KBlockComponent, LayeredComponent {
   public static final MapCodec<StackableComponent> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            ExtraCodecs.intRange(0, 1).optionalFieldOf("min", 1).forGetter(StackableComponent::minValue),
            ExtraCodecs.POSITIVE_INT.fieldOf("max").forGetter(StackableComponent::maxValue)
         )
         .apply(instance, StackableComponent::create)
   );

   public static StackableComponent create(int max) {
      return create(1, max);
   }

   public static StackableComponent create(int min, int max) {
      return new StackableComponent(KBlockUtils.internProperty(IntegerProperty.create("c", min, max)));
   }

   @Override
   public KBlockComponent.Type<?> type() {
      return KBlockComponents.STACKABLE.getOrCreate();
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
   public BlockState getStateForPlacement(KBlockSettings settings, BlockState state, BlockPlaceContext context) {
      BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
      return blockState.is(state.getBlock())
         ? (BlockState)blockState.setValue(this.property, Math.min(this.maxValue(), (Integer)blockState.getValue(this.property) + 1))
         : state;
   }

   @Nullable
   @Override
   public Boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return !context.isSecondaryUseActive() && context.getItemInHand().is(state.getBlock().asItem()) && state.getValue(this.property) < this.maxValue()
         ? Boolean.TRUE
         : null;
   }

   @Override
   public IntegerProperty getLayerProperty() {
      return this.property;
   }

   @Override
   public int getDefaultLayer() {
      return this.minValue();
   }
}
