package net.geforcemods.securitycraft.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;

public record NamedPositions(List<NamedPositions.Entry> positions) implements GlobalPositionComponent<NamedPositions, NamedPositions.Entry, Optional<String>> {
   public static final Codec<NamedPositions> codec(int size) {
      return Codec.withAlternative(
         RecordCodecBuilder.create(
            instance -> instance.group(
                  GlobalPositionComponent.nullableSizedCodec(NamedPositions.Entry.CODEC, size).fieldOf("positions").forGetter(NamedPositions::positions)
               )
               .apply(instance, NamedPositions::new)
         ),
         RecordCodecBuilder.create(
            instance -> instance.group(
                  GlobalPositionComponent.nullableSizedCodec(GlobalPos.CODEC, size)
                     .fieldOf("positions")
                     .forGetter(namedPositions -> namedPositions.positions().stream().map(NamedPositions.Entry::globalPos).toList())
               )
               .apply(
                  instance, list -> new NamedPositions(list.stream().map(gp -> gp == null ? null : new NamedPositions.Entry(gp, Optional.empty())).toList())
               )
         )
      );
   }

   public static final StreamCodec<ByteBuf, NamedPositions> streamCodec(int size) {
      return StreamCodec.composite(
         GlobalPositionComponent.nullableSizedStreamCodec(NamedPositions.Entry.STREAM_CODEC, size, new NamedPositions.Entry(DUMMY_GLOBAL_POS, Optional.empty())),
         NamedPositions::positions,
         NamedPositions::new
      );
   }

   public static NamedPositions sized(int size) {
      return new NamedPositions(Arrays.asList());
   }

   @Override
   public boolean isPositionAdded(GlobalPos pos) {
      return this.positions().stream().filter(Objects::nonNull).map(NamedPositions.Entry::globalPos).anyMatch(pos::equals);
   }

   public GlobalPos getGlobalPos(NamedPositions.Entry entry) {
      return entry == null ? null : entry.globalPos;
   }

   public NamedPositions.Entry createEntry(GlobalPos globalPos, Optional<String> name) {
      return new NamedPositions.Entry(globalPos, name);
   }

   @Override
   public void setOnStack(Supplier<DataComponentType<NamedPositions>> dataComponentType, ItemStack stack, List<NamedPositions.Entry> newPositionList) {
      stack.set(dataComponentType, new NamedPositions(newPositionList));
   }

   public static void updateComponentWithNames(
      Supplier<DataComponentType<NamedPositions>> dataComponentType, ItemStack stack, Function<NamedPositions.Entry, Nameable> nameableGetter
   ) {
      NamedPositions positions = (NamedPositions)stack.get(dataComponentType);
      if (positions != null && !positions.isEmpty()) {
         List<NamedPositions.Entry> newEntries = new ArrayList<>(positions.positions());
         boolean changed = false;

         for (int i = 0; i < newEntries.size(); i++) {
            NamedPositions.Entry entry = newEntries.get(i);
            if (entry != null) {
               Nameable nameable = nameableGetter.apply(entry);
               if (nameable != null) {
                  String name = null;
                  if (nameable.hasCustomName()) {
                     name = nameable.getCustomName().getString();
                  }

                  Optional<String> optional = Optional.ofNullable(name);
                  if (!optional.equals(entry.name)) {
                     newEntries.set(i, new NamedPositions.Entry(entry.globalPos, optional));
                     changed = true;
                  }
               }
            }
         }

         if (changed) {
            stack.set(dataComponentType, new NamedPositions(newEntries));
         }
      }
   }

   public record Entry(GlobalPos globalPos, Optional<String> name) {
      public static final Codec<NamedPositions.Entry> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               GlobalPos.CODEC.fieldOf("global_pos").forGetter(NamedPositions.Entry::globalPos),
               Codec.STRING.optionalFieldOf("name").forGetter(NamedPositions.Entry::name)
            )
            .apply(instance, NamedPositions.Entry::new)
      );
      public static final StreamCodec<ByteBuf, NamedPositions.Entry> STREAM_CODEC = StreamCodec.composite(
         GlobalPos.STREAM_CODEC,
         NamedPositions.Entry::globalPos,
         ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional),
         NamedPositions.Entry::name,
         NamedPositions.Entry::new
      );
   }
}
