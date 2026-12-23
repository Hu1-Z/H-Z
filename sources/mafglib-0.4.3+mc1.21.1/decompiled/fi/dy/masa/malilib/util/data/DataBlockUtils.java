package fi.dy.masa.malilib.util.data;

import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.util.DataOps;
import fi.dy.masa.malilib.util.data.tag.util.DataTypeUtils;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity.Occupant;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem.Data;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class DataBlockUtils {
   @Nullable
   public static BlockEntityType<?> getBlockEntityType(@Nonnull CompoundData data) {
      return data.contains("id", 8)
         ? (BlockEntityType)BuiltInRegistries.BLOCK_ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.tryParse(data.getString("id")))
         : null;
   }

   public static CompoundData setBlockEntityType(BlockEntityType<?> type, @Nullable CompoundData dataIn) {
      CompoundData data = new CompoundData();
      net.minecraft.resources.ResourceLocation id = BlockEntityType.getKey(type);
      return id != null ? Objects.requireNonNullElse(dataIn, data).putString("id", id.toString()) : data;
   }

   public static Set<Integer> getDisabledSlots(@Nonnull CompoundData data) {
      Set<Integer> list = new HashSet<>();
      if (data.contains("disabled_slots", 11)) {
         int[] is = data.getIntArray("disabled_slots");

         for (int j : is) {
            list.add(j);
         }
      }

      return list;
   }

   public static Pair<Holder<MobEffect>, Holder<MobEffect>> getBeaconEffects(@Nonnull CompoundData data) {
      Set<Holder<MobEffect>> effects = BeaconBlockEntity.BEACON_EFFECTS.stream().flatMap(Collection::stream).collect(Collectors.toSet());
      Holder<MobEffect> primary = null;
      Holder<MobEffect> secondary = null;
      if (data.contains("primary_effect", 8)) {
         primary = data.<Holder<MobEffect>>getCodec("primary_effect", BuiltInRegistries.MOB_EFFECT.holderByNameCodec()).filter(effects::contains).orElse(null);
      }

      if (data.contains("secondary_effect", 8)) {
         secondary = data.<Holder<MobEffect>>getCodec("secondary_effect", BuiltInRegistries.MOB_EFFECT.holderByNameCodec())
            .filter(effects::contains)
            .orElse(null);
      }

      return Pair.of(primary, secondary);
   }

   public static Pair<List<Occupant>, BlockPos> getBeesData(@Nonnull CompoundData data) {
      List<Occupant> bees = new ArrayList<>();
      BlockPos flower = BlockPos.ZERO;
      if (data.contains("bees", 9)) {
         bees = data.<List<Occupant>>getCodec("bees", Occupant.LIST_CODEC).orElse(List.of());
      }

      if (data.containsLenient("flower_pos")) {
         flower = DataTypeUtils.getPosCodec(data, "flower_pos");
      }

      return Pair.of(bees, flower);
   }

   public static Pair<Integer, Data> getSkulkSensorVibrations(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      Data listener = null;
      int lastFreq = -1;
      if (data.contains("last_vibration_frequency", 3)) {
         lastFreq = data.getInt("last_vibration_frequency");
      }

      if (data.contains("listener", 10)) {
         listener = data.<Data>getCodec("listener", Data.CODEC, registry.createSerializationContext(DataOps.INSTANCE)).orElseGet(Data::new);
      }

      return Pair.of(lastFreq, listener);
   }

   public static Pair<Long, BlockPos> getExitPortal(@Nonnull CompoundData data) {
      long age = -1L;
      BlockPos pos = BlockPos.ZERO;
      if (data.contains("Age", 4)) {
         age = data.getLong("Age");
      }

      if (data.containsLenient("exit_portal")) {
         pos = DataTypeUtils.readBlockPosFromArrayTag(data, "exit_portal");
      }

      return Pair.of(age, pos);
   }

   public static Pair<Pair<SignText, SignText>, Boolean> getSignText(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      AtomicReference<SignText> front = new AtomicReference<>(null);
      AtomicReference<SignText> back = new AtomicReference<>(null);
      boolean waxed = false;
      if (data.contains("front_text", 10)) {
         CompoundData comp = data.getCompound("front_text");
         SignText.DIRECT_CODEC.parse(registry.createSerializationContext(DataOps.INSTANCE), comp).resultOrPartial().ifPresent(front::set);
      }

      if (data.contains("back_text", 10)) {
         CompoundData comp = data.getCompound("back_text");
         SignText.DIRECT_CODEC.parse(registry.createSerializationContext(DataOps.INSTANCE), comp).resultOrPartial().ifPresent(back::set);
      }

      if (data.contains("is_waxed", 1)) {
         waxed = data.getBoolean("is_waxed");
      }

      return Pair.of(Pair.of(front.get(), back.get()), waxed);
   }

   public static Pair<ItemStack, Integer> getBook(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      ItemStack book = ItemStack.EMPTY;
      int current = -1;
      if (data.contains("Book", 10)) {
         book = data.<ItemStack>getCodec("Book", ItemStack.CODEC, registry.createSerializationContext(DataOps.INSTANCE)).orElse(ItemStack.EMPTY);
      }

      if (data.contains("Page", 3)) {
         current = data.getInt("Page");
      }

      return Pair.of(book, current);
   }

   public static Pair<ResolvableProfile, Pair<net.minecraft.resources.ResourceLocation, Component>> getSkullData(
      @Nonnull CompoundData data, @Nonnull RegistryAccess registry
   ) {
      ResolvableProfile profile = null;
      net.minecraft.resources.ResourceLocation note = null;
      Component name = null;
      if (data.contains("note_block_sound", 8)) {
         note = data.<net.minecraft.resources.ResourceLocation>getCodec("note_block_sound", net.minecraft.resources.ResourceLocation.CODEC).orElse(null);
      }

      if (data.contains("custom_name", 8)) {
         String str = data.getString("custom_name");

         try {
            name = Serializer.fromJson(str, registry);
         } catch (Exception var7) {
         }
      }

      if (data.contains("profile", 10)) {
         profile = data.<ResolvableProfile>getCodec("profile", ResolvableProfile.CODEC).orElse(null);
      }

      return Pair.of(profile, Pair.of(note, name));
   }

   public static Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> getRecipesUsed(@Nonnull CompoundData data) {
      Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> list = new Reference2IntOpenHashMap();
      if (data.contains("RecipesUsed", 10)) {
         CompoundData compound = data.getCompound("RecipesUsed");

         for (String key : compound.getKeys()) {
            list.put(ResourceKey.create(Registries.RECIPE, net.minecraft.resources.ResourceLocation.parse(key)), compound.getInt(key));
         }
      }

      return list;
   }

   public static int getOutputSignal(@Nonnull CompoundData data) {
      return data.contains("OutputSignal", 3) ? data.getInt("OutputSignal") : 0;
   }
}
