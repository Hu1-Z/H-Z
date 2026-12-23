package net.geforcemods.securitycraft.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record GlobalPositions(List<GlobalPos> positions) implements GlobalPositionComponent<GlobalPositions, GlobalPos, Void> {
   public static Codec<GlobalPositions> codec(int size) {
      return RecordCodecBuilder.create(
         instance -> instance.group(
               GlobalPositionComponent.nullableSizedCodec(GlobalPos.CODEC, size).fieldOf("positions").forGetter(GlobalPositions::positions)
            )
            .apply(instance, GlobalPositions::new)
      );
   }

   public static StreamCodec<ByteBuf, GlobalPositions> streamCodec(int size) {
      return StreamCodec.composite(
         GlobalPositionComponent.nullableSizedStreamCodec(GlobalPos.STREAM_CODEC, size, DUMMY_GLOBAL_POS), GlobalPositions::positions, GlobalPositions::new
      );
   }

   public static GlobalPositions sized(int size) {
      return new GlobalPositions(Arrays.asList());
   }

   @Override
   public boolean isPositionAdded(GlobalPos globalPos) {
      return globalPos != null && this.positions.contains(globalPos);
   }

   public GlobalPos getGlobalPos(GlobalPos globalPos) {
      return globalPos;
   }

   public GlobalPos createEntry(GlobalPos globalPos, Void extra) {
      return globalPos;
   }

   @Override
   public void setOnStack(Supplier<DataComponentType<GlobalPositions>> dataComponentType, ItemStack stack, List<GlobalPos> newPositionList) {
      stack.set(dataComponentType, new GlobalPositions(newPositionList));
   }

   public boolean add(Supplier<DataComponentType<GlobalPositions>> boundCameras, ItemStack stack, GlobalPos globalPos) {
      return this.add(boundCameras, stack, globalPos, null);
   }
}
