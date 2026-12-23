package fi.dy.masa.malilib.util.nbt;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem.Data;
import org.apache.commons.lang3.tuple.Pair;

public class NbtBlockUtils {
   @Nullable
   public static BlockEntityType<?> getBlockEntityTypeFromNbt(@Nonnull CompoundTag nbt) {
      if (nbt.contains("id", 8)) {
         Holder<BlockEntityType<?>> entry = (Holder<BlockEntityType<?>>)BuiltInRegistries.BLOCK_ENTITY_TYPE
            .getHolder(ResourceLocation.tryParse(nbt.getString("id")))
            .orElse(null);
         if (entry != null && entry.isBound()) {
            return (BlockEntityType<?>)entry.value();
         }
      }

      return null;
   }

   public static CompoundTag setBlockEntityTypeToNbt(BlockEntityType<?> type, @Nullable CompoundTag nbtIn) {
      CompoundTag nbt = new CompoundTag();
      ResourceLocation id = BlockEntityType.getKey(type);
      if (id != null) {
         if (nbtIn != null) {
            nbtIn.putString("id", id.toString());
            return nbtIn;
         }

         nbt.putString("id", id.toString());
      }

      return nbt;
   }

   public static Set<Integer> getDisabledSlotsFromNbt(@Nonnull CompoundTag nbt) {
      Set<Integer> list = new HashSet<>();
      if (nbt.contains("disabled_slots", 11)) {
         int[] is = nbt.getIntArray("disabled_slots");

         for (int j : is) {
            list.add(j);
         }
      }

      return list;
   }

   public static Pair<Holder<MobEffect>, Holder<MobEffect>> getBeaconEffectsFromNbt(@Nonnull CompoundTag nbt) {
      Holder<MobEffect> primary = null;
      Holder<MobEffect> secondary = null;
      if (nbt.contains("primary_effect", 8)) {
         ResourceLocation id = ResourceLocation.tryParse(nbt.getString("primary_effect"));
         if (id != null) {
            primary = (Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
         }
      }

      if (nbt.contains("secondary_effect", 8)) {
         ResourceLocation id = ResourceLocation.tryParse(nbt.getString("secondary_effect"));
         if (id != null) {
            secondary = (Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
         }
      }

      return Pair.of(primary, secondary);
   }

   public static Pair<List<Occupant>, BlockPos> getBeesDataFromNbt(@Nonnull CompoundTag nbt) {
      List<Occupant> bees = new ArrayList<>();
      BlockPos flower = BlockPos.ZERO;
      if (nbt.contains("bees")) {
         Occupant.LIST_CODEC.parse(NbtOps.INSTANCE, nbt.get("bees")).resultOrPartial().ifPresent(bees::addAll);
      }

      if (nbt.contains("flower_pos", 11)) {
         flower = NbtUtils.readBlockPosFromIntArray(nbt, "flower_pos");
      }

      return Pair.of(bees, flower);
   }

   public static Pair<Integer, Data> getSkulkSensorVibrationsFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      AtomicReference<Data> data = new AtomicReference<>(null);
      int lastFreq = -1;
      if (nbt.contains("last_vibration_frequency", 3)) {
         lastFreq = nbt.getInt("last_vibration_frequency");
      }

      if (nbt.contains("listener", 10)) {
         Data.CODEC.parse(registry.createSerializationContext(NbtOps.INSTANCE), nbt.getCompound("listener")).resultOrPartial().ifPresent(data::set);
      }

      return Pair.of(lastFreq, data.get());
   }

   public static Pair<Long, BlockPos> getExitPortalFromNbt(@Nonnull CompoundTag nbt) {
      long age = -1L;
      BlockPos pos = BlockPos.ZERO;
      if (nbt.contains("Age", 4)) {
         age = nbt.getLong("Age");
      }

      if (nbt.contains("exit_portal", 11)) {
         pos = NbtUtils.readBlockPosFromIntArray(nbt, "exit_portal");
      }

      return Pair.of(age, pos);
   }

   public static Pair<Pair<SignText, SignText>, Boolean> getSignTextFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      AtomicReference<SignText> front = new AtomicReference<>(null);
      AtomicReference<SignText> back = new AtomicReference<>(null);
      boolean waxed = false;
      if (nbt.contains("front_text")) {
         SignText.DIRECT_CODEC
            .parse(registry.createSerializationContext(NbtOps.INSTANCE), nbt.getCompound("front_text"))
            .resultOrPartial()
            .ifPresent(front::set);
      }

      if (nbt.contains("back_text")) {
         SignText.DIRECT_CODEC.parse(registry.createSerializationContext(NbtOps.INSTANCE), nbt.getCompound("back_text")).resultOrPartial().ifPresent(back::set);
      }

      if (nbt.contains("is_waxed")) {
         waxed = nbt.getBoolean("is_waxed");
      }

      return Pair.of(Pair.of(front.get(), back.get()), waxed);
   }

   public static Pair<ItemStack, Integer> getBookFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      ItemStack book = ItemStack.EMPTY;
      int current = -1;
      if (nbt.contains("Book", 10)) {
         book = ItemStack.parseOptional(registry, nbt.getCompound("Book"));
      }

      if (nbt.contains("Page", 3)) {
         current = nbt.getInt("Page");
      }

      return Pair.of(book, current);
   }

   public static Pair<ResolvableProfile, Pair<ResourceLocation, Component>> getSkullDataFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      AtomicReference<ResolvableProfile> profile = new AtomicReference<>(null);
      ResourceLocation note = null;
      Component name = Component.empty();
      if (nbt.contains("note_block_sound", 8)) {
         note = ResourceLocation.tryParse(nbt.getString("note_block_sound"));
      }

      if (nbt.contains("custom_name", 8)) {
         String str = nbt.getString("custom_name");

         try {
            name = Serializer.fromJson(str, registry);
         } catch (Exception var7) {
         }
      }

      if (nbt.contains("profile")) {
         ResolvableProfile.CODEC.parse(NbtOps.INSTANCE, nbt.get("profile")).resultOrPartial().ifPresent(profile::set);
      }

      return Pair.of(profile.get(), Pair.of(note, name));
   }

   public static Object2IntOpenHashMap<ResourceLocation> getRecipesUsedFromNbt(@Nonnull CompoundTag nbt) {
      Object2IntOpenHashMap<ResourceLocation> list = new Object2IntOpenHashMap();
      if (nbt.contains("RecipesUsed", 10)) {
         CompoundTag compound = nbt.getCompound("RecipesUsed");

         for (String key : compound.getAllKeys()) {
            list.put(ResourceLocation.parse(key), compound.getInt(key));
         }
      }

      return list;
   }

   public static int getOutputSignalFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("OutputSignal", 3) ? nbt.getInt("OutputSignal") : 0;
   }
}
