package net.mehvahdjukaar.supplementaries.common.utils;

import io.netty.buffer.ByteBuf;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.util.codec.CodecUtils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public interface SlotReference {
   SlotReference.Empty EMPTY = new SlotReference.Empty();
   ResourceKey<Registry<StreamCodec<ByteBuf, SlotReference>>> TYPE_REGISTRY_KEY = ResourceKey.createRegistryKey(Supplementaries.res("slot_reference_type"));
   Registry<StreamCodec<ByteBuf, SlotReference>> TYPE_REGISTRY = (Registry<StreamCodec<ByteBuf, SlotReference>>)Util.make(() -> {
      Registry<StreamCodec<ByteBuf, SlotReference>> reg = RegHelper.registerRegistry(TYPE_REGISTRY_KEY, true);
      RegHelper.register(Supplementaries.res("hand"), () -> SlotReference.Hand.CODEC, TYPE_REGISTRY_KEY);
      RegHelper.register(Supplementaries.res("inv"), () -> SlotReference.Inv.CODEC, TYPE_REGISTRY_KEY);
      RegHelper.register(Supplementaries.res("empty"), () -> SlotReference.Empty.CODEC, TYPE_REGISTRY_KEY);
      RegHelper.register(Supplementaries.res("eq_slot"), () -> SlotReference.EqSlot.CODEC, TYPE_REGISTRY_KEY);
      RegHelper.register(Supplementaries.res("quiver"), () -> SlotReference.Quiver.CODEC, TYPE_REGISTRY_KEY);
      return reg;
   });
   StreamCodec<RegistryFriendlyByteBuf, SlotReference> STREAM_CODEC = ByteBufCodecs.registry(TYPE_REGISTRY_KEY).dispatch(o -> o.getCodec(), c -> c);

   static SlotReference hand(InteractionHand pUsedHand) {
      return new SlotReference.Hand(pUsedHand);
   }

   static SlotReference slot(EquipmentSlot equipmentSlot) {
      return new SlotReference.EqSlot(equipmentSlot);
   }

   static SlotReference inv(int invSlot) {
      return new SlotReference.Inv(invSlot);
   }

   @NotNull
   static SlotReference quiver(IQuiverEntity e) {
      return SlotReference.Quiver.INSTANCE;
   }

   default Item getItem(LivingEntity player) {
      return this.get(player).getItem();
   }

   ItemStack get(LivingEntity var1);

   default boolean isEmpty() {
      return this == EMPTY;
   }

   StreamCodec<? super RegistryFriendlyByteBuf, ? extends SlotReference> getCodec();

   record Empty() implements SlotReference {
      public static final StreamCodec<ByteBuf, SlotReference.Empty> CODEC = StreamCodec.unit(EMPTY);

      @Override
      public ItemStack get(LivingEntity player) {
         return ItemStack.EMPTY;
      }

      @Override
      public StreamCodec<ByteBuf, SlotReference.Empty> getCodec() {
         return CODEC;
      }
   }

   record EqSlot(EquipmentSlot slot) implements SlotReference {
      public static final StreamCodec<FriendlyByteBuf, SlotReference.EqSlot> CODEC = CodecUtils.enumStreamCodec(EquipmentSlot.class)
         .map(SlotReference.EqSlot::new, SlotReference.EqSlot::slot);

      @Override
      public ItemStack get(LivingEntity player) {
         return player.getItemBySlot(this.slot);
      }

      @Override
      public StreamCodec<FriendlyByteBuf, SlotReference.EqSlot> getCodec() {
         return CODEC;
      }
   }

   record Hand(InteractionHand hand) implements SlotReference {
      public static final StreamCodec<FriendlyByteBuf, SlotReference.Hand> CODEC = CodecUtils.enumStreamCodec(InteractionHand.class)
         .map(SlotReference.Hand::new, SlotReference.Hand::hand);

      @Override
      public ItemStack get(LivingEntity player) {
         return player.getItemInHand(this.hand);
      }

      @Override
      public StreamCodec<FriendlyByteBuf, SlotReference.Hand> getCodec() {
         return CODEC;
      }
   }

   record Inv(int invSlot) implements SlotReference {
      public static final StreamCodec<ByteBuf, SlotReference.Inv> CODEC = ByteBufCodecs.INT.map(SlotReference.Inv::new, SlotReference.Inv::invSlot);

      @Override
      public ItemStack get(LivingEntity player) {
         return player.getSlot(this.invSlot).get();
      }

      @Override
      public StreamCodec<ByteBuf, SlotReference.Inv> getCodec() {
         return CODEC;
      }
   }

   record Quiver() implements SlotReference {
      private static final SlotReference.Quiver INSTANCE = new SlotReference.Quiver();
      private static final StreamCodec<FriendlyByteBuf, SlotReference.Quiver> CODEC = StreamCodec.unit(INSTANCE);

      @Override
      public ItemStack get(LivingEntity player) {
         return player instanceof Player p ? QuiverItem.findActiveQuiver(p) : ItemStack.EMPTY;
      }

      @Override
      public StreamCodec<FriendlyByteBuf, SlotReference.Quiver> getCodec() {
         return CODEC;
      }
   }
}
