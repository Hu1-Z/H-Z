package noppes.npcs.items;

import io.netty.buffer.ByteBuf;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.component.CustomData;

public class ItemDataComponents {
   public static final StreamCodec<ByteBuf, CustomData> CUSTOM_DATA_CODEC = new StreamCodec<ByteBuf, CustomData>() {
      public CustomData decode(ByteBuf object) {
         return CustomData.of((CompoundTag)ByteBufCodecs.COMPOUND_TAG.decode(object));
      }

      public void encode(ByteBuf object, CustomData object2) {
         ByteBufCodecs.COMPOUND_TAG.encode(object, object2.copyTag());
      }
   };
   public static final DataComponentType<Integer> NPCID = register(
      "npc_id", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DataComponentType<CustomData> SOULSTONE_DATA = register("soulstone_data", builder -> builder.persistent(CustomData.CODEC));
   public static final DataComponentType<CustomData> SCRIPTED_DATA = register(
      "scripted_data", builder -> builder.persistent(CustomData.CODEC).networkSynchronized(CUSTOM_DATA_CODEC)
   );
   public static final DataComponentType<CustomData> STORED_DATA = register(
      "stored_data", builder -> builder.persistent(CustomData.CODEC).networkSynchronized(CUSTOM_DATA_CODEC)
   );

   public static void init() {
   }

   private static <T> DataComponentType<T> register(String name, UnaryOperator<Builder<T>> builder) {
      return (DataComponentType<T>)Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, name, builder.apply(DataComponentType.builder()).build());
   }
}
