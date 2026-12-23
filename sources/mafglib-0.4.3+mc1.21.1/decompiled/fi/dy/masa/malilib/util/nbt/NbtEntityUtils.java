package fi.dy.masa.malilib.util.nbt;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Dynamic;
import fi.dy.masa.malilib.util.EntityUtils;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.entity.animal.WolfVariant;
import net.minecraft.world.entity.animal.WolfVariants;
import net.minecraft.world.entity.animal.Fox.Type;
import net.minecraft.world.entity.animal.Panda.Gene;
import net.minecraft.world.entity.animal.TropicalFish.Pattern;
import net.minecraft.world.entity.animal.axolotl.Axolotl.Variant;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;

public class NbtEntityUtils {
   @Nullable
   public static EntityType<?> getEntityTypeFromNbt(@Nonnull CompoundTag nbt) {
      if (nbt.contains("id", 8)) {
         Holder<EntityType<?>> entry = (Holder<EntityType<?>>)BuiltInRegistries.ENTITY_TYPE
            .getHolder(ResourceLocation.tryParse(nbt.getString("id")))
            .orElse(null);
         if (entry != null && entry.isBound()) {
            return (EntityType<?>)entry.value();
         }
      }

      return null;
   }

   public CompoundTag setEntityTypeToNbt(EntityType<?> type, @Nullable CompoundTag nbtIn) {
      CompoundTag nbt = new CompoundTag();
      ResourceLocation id = EntityType.getKey(type);
      if (id != null) {
         if (nbtIn != null) {
            nbtIn.putString("id", id.toString());
            return nbtIn;
         }

         nbt.putString("id", id.toString());
      }

      return nbt;
   }

   @Nullable
   public static AttributeMap getAttributesFromNbt(@Nonnull CompoundTag nbt) {
      EntityType<?> type = getEntityTypeFromNbt(nbt);
      if (type != null && nbt.contains("attributes", 9)) {
         AttributeMap container = new AttributeMap(DefaultAttributes.getSupplier(type));
         container.load(nbt.getList("attributes", 10));
         return container;
      } else {
         return null;
      }
   }

   public static double getAttributeBaseValueFromNbt(@Nonnull CompoundTag nbt, Holder<Attribute> attribute) {
      AttributeMap attributes = getAttributesFromNbt(nbt);
      return attributes != null ? attributes.getBaseValue(attribute) : -1.0;
   }

   public static double getAttributeValueFromNbt(@Nonnull CompoundTag nbt, Holder<Attribute> attribute) {
      AttributeMap attributes = getAttributesFromNbt(nbt);
      return attributes != null ? attributes.getValue(attribute) : -1.0;
   }

   public static Pair<Double, Double> getHealthFromNbt(@Nonnull CompoundTag nbt) {
      double health = 0.0;
      if (nbt.contains("Health", 99)) {
         health = nbt.getFloat("Health");
      }

      double maxHealth = getAttributeValueFromNbt(nbt, Attributes.MAX_HEALTH);
      if (maxHealth < 0.0) {
         maxHealth = 20.0;
      }

      return Pair.of(health, maxHealth);
   }

   public static Pair<Double, Double> getSpeedAndJumpStrengthFromNbt(@Nonnull CompoundTag nbt) {
      AttributeMap container = getAttributesFromNbt(nbt);
      double moveSpeed = 0.0;
      double jumpStrength = 0.0;
      if (container != null) {
         moveSpeed = container.getValue(Attributes.MOVEMENT_SPEED);
         jumpStrength = container.getValue(Attributes.JUMP_STRENGTH);
      }

      return Pair.of(moveSpeed, jumpStrength);
   }

   @Nullable
   public static UUID getUUIDFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.hasUUID("UUID") ? nbt.getUUID("UUID") : null;
   }

   @Nullable
   public static Component getCustomNameFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      if (nbt.contains("CustomName", 8)) {
         String string = nbt.getString("CustomName");

         try {
            return Serializer.fromJson(string, registry);
         } catch (Exception var4) {
         }
      }

      return null;
   }

   public static CompoundTag setCustomNameToNbt(@Nonnull Component name, @Nonnull RegistryAccess registry, @Nullable CompoundTag nbtIn) {
      CompoundTag nbt = new CompoundTag();

      try {
         if (nbtIn != null) {
            nbtIn.putString("CustomName", Serializer.toJson(name, registry));
            return nbtIn;
         }

         nbt.putString("CustomName", Serializer.toJson(name, registry));
      } catch (Exception var5) {
      }

      return nbt;
   }

   public static Map<Holder<MobEffect>, MobEffectInstance> getActiveStatusEffectsFromNbt(@Nonnull CompoundTag nbt) {
      Map<Holder<MobEffect>, MobEffectInstance> statusEffects = Maps.newHashMap();
      if (nbt.contains("active_effects", 9)) {
         ListTag list = nbt.getList("active_effects", 10);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag data = list.getCompound(i);
            MobEffectInstance instance = MobEffectInstance.load(data);
            if (instance != null) {
               statusEffects.put(instance.getEffect(), instance);
            }
         }
      }

      return statusEffects;
   }

   public static NonNullList<ItemStack> getHandItemsFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      NonNullList<ItemStack> list = NonNullList.withSize(2, ItemStack.EMPTY);
      if (nbt.contains("HandItems", 9)) {
         ListTag nbtList = nbt.getList("HandItems", 10);

         for (int i = 0; i < list.size(); i++) {
            list.set(i, ItemStack.parseOptional(registry, nbtList.getCompound(i)));
         }
      }

      return list;
   }

   public static NonNullList<ItemStack> getArmorItemsFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      NonNullList<ItemStack> list = NonNullList.withSize(4, ItemStack.EMPTY);
      if (nbt.contains("ArmorItems", 9)) {
         ListTag nbtList = nbt.getList("ArmorItems", 10);

         for (int i = 0; i < list.size(); i++) {
            list.set(i, ItemStack.parseOptional(registry, nbtList.getCompound(i)));
         }
      }

      return list;
   }

   public static ItemStack getBodyArmorFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      return nbt.contains("body_armor_item", 10) ? ItemStack.parseOptional(registry, nbt.getCompound("body_armor_item")) : ItemStack.EMPTY;
   }

   public static Pair<UUID, ItemStack> getOwnerAndSaddle(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      UUID owner = Util.NIL_UUID;
      ItemStack saddle = ItemStack.EMPTY;
      if (nbt.hasUUID("Owner")) {
         owner = nbt.getUUID("Owner");
      }

      if (nbt.contains("SaddleItem", 10)) {
         saddle = ItemStack.parseOptional(registry, nbt.getCompound("SaddleItem"));
      }

      return Pair.of(owner, saddle);
   }

   public static Pair<Integer, Integer> getAgeFromNbt(@Nonnull CompoundTag nbt) {
      int breedingAge = 0;
      int forcedAge = 0;
      if (nbt.contains("Age")) {
         breedingAge = nbt.getInt("Age");
      }

      if (nbt.contains("ForcedAge")) {
         forcedAge = nbt.getInt("ForcedAge");
      }

      return Pair.of(breedingAge, forcedAge);
   }

   @Nullable
   public static MerchantOffers getTradeOffersFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      if (nbt.contains("Offers")) {
         Optional<MerchantOffers> opt = MerchantOffers.CODEC.parse(registry.createSerializationContext(NbtOps.INSTANCE), nbt.get("Offers")).resultOrPartial();
         if (opt.isPresent()) {
            return opt.get();
         }
      }

      return null;
   }

   @Nullable
   public static VillagerData getVillagerDataFromNbt(@Nonnull CompoundTag nbt) {
      if (nbt.contains("VillagerData", 10)) {
         Optional<VillagerData> opt = VillagerData.CODEC.parse(new Dynamic(NbtOps.INSTANCE, nbt.get("VillagerData"))).resultOrPartial();
         if (opt.isPresent()) {
            return opt.get();
         }
      }

      return null;
   }

   public static Pair<Integer, UUID> getZombieConversionTimerFromNbt(@Nonnull CompoundTag nbt) {
      int timer = -1;
      UUID player = Util.NIL_UUID;
      if (nbt.contains("ConversionTime", 99)) {
         timer = nbt.getInt("ConversionTime");
      }

      if (nbt.hasUUID("ConversionPlayer")) {
         player = nbt.getUUID("ConversionPlayer");
      }

      return Pair.of(timer, player);
   }

   public static Pair<Integer, Integer> getDrownedConversionTimerFromNbt(@Nonnull CompoundTag nbt) {
      int drowning = -1;
      int inWater = -1;
      if (nbt.contains("DrownedConversionTime", 99)) {
         drowning = nbt.getInt("DrownedConversionTime");
      }

      if (nbt.contains("InWaterTime", 3)) {
         inWater = nbt.getInt("InWaterTime");
      }

      return Pair.of(drowning, inWater);
   }

   public static int getStrayConversionTimeFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("StrayConversionTime", 99) ? nbt.getInt("StrayConversionTime") : -1;
   }

   public static Reference<EntityType<?>> getEntityTypeEntry(ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return registry.registry(BuiltInRegistries.ENTITY_TYPE.key()).flatMap(optional -> optional.getHolder(id)).orElse(null);
      } catch (Exception e) {
         return null;
      }
   }

   @Nullable
   public static EntityUtils.FakeLeashData getLeashDataFromNbt(@Nonnull CompoundTag nbt) {
      EntityUtils.FakeLeashData data = null;
      if (nbt.contains("leash", 10)) {
         data = new EntityUtils.FakeLeashData(-1, null, Either.left(nbt.getCompound("leash").getUUID("UUID")));
      } else if (nbt.contains("leash", 11)) {
         Either<UUID, BlockPos> either = net.minecraft.nbt.NbtUtils.readBlockPos(nbt, "leash").<Either<UUID, BlockPos>>map(Either::right).orElse(null);
         if (either != null) {
            return new EntityUtils.FakeLeashData(-1, null, either);
         }
      }

      return data;
   }

   public static Pair<Gene, Gene> getPandaGenesFromNbt(@Nonnull CompoundTag nbt) {
      Gene mainGene = null;
      Gene hiddenGene = null;
      if (nbt.contains("MainGene", 8)) {
         mainGene = Gene.byName(nbt.getString("MainGene"));
      }

      if (nbt.contains("HiddenGene", 8)) {
         hiddenGene = Gene.byName(nbt.getString("HiddenGene"));
      }

      return Pair.of(mainGene, hiddenGene);
   }

   public static Pair<Direction, Direction> getItemFrameDirectionsFromNbt(@Nonnull CompoundTag nbt) {
      Direction facing = null;
      Direction rotation = null;
      if (nbt.contains("Facing", 1)) {
         facing = Direction.from3DDataValue(nbt.getByte("Facing"));
      }

      if (nbt.contains("ItemRotation", 1)) {
         rotation = Direction.from3DDataValue(nbt.getByte("ItemRotation"));
      }

      return Pair.of(facing, rotation);
   }

   public static Pair<Direction, PaintingVariant> getPaintingDataFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry) {
      Direction facing = null;
      Holder<PaintingVariant> variant = null;
      if (nbt.contains("facing", 1)) {
         facing = Direction.from2DDataValue(nbt.getByte("facing"));
      }

      if (nbt.contains("variant", 10)) {
         variant = (Holder<PaintingVariant>)Painting.VARIANT_CODEC
            .parse(registry.createSerializationContext(NbtOps.INSTANCE), nbt)
            .resultOrPartial()
            .orElse(null);
      }

      return Pair.of(facing, variant != null ? (PaintingVariant)variant.value() : null);
   }

   @Nullable
   public static Variant getAxolotlVariantFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("Variant", 3) ? Variant.byId(nbt.getInt("Variant")) : null;
   }

   public static Pair<ResourceKey<CatVariant>, DyeColor> getCatVariantFromNbt(@Nonnull CompoundTag nbt) {
      ResourceKey<CatVariant> variantKey = null;
      DyeColor collar = null;
      if (nbt.contains("variant", 8)) {
         variantKey = ResourceKey.create(Registries.CAT_VARIANT, ResourceLocation.tryParse(nbt.getString("variant")));
      }

      if (nbt.contains("CollarColor", 99)) {
         collar = DyeColor.byId(nbt.getInt("CollarColor"));
      }

      if (variantKey == null) {
         variantKey = CatVariant.ALL_BLACK;
      }

      if (collar == null) {
         collar = DyeColor.RED;
      }

      return Pair.of(variantKey, collar);
   }

   @Nullable
   public static ResourceKey<FrogVariant> getFrogVariantFromNbt(@Nonnull CompoundTag nbt) {
      if (nbt.contains("variant", 8)) {
         ResourceKey<FrogVariant> variantKey = ResourceKey.create(Registries.FROG_VARIANT, ResourceLocation.tryParse(nbt.getString("variant")));
         if (variantKey == null) {
            variantKey = FrogVariant.TEMPERATE;
         }

         return variantKey;
      } else {
         return null;
      }
   }

   public static Pair<net.minecraft.world.entity.animal.horse.Variant, Markings> getHorseVariantFromNbt(@Nonnull CompoundTag nbt) {
      net.minecraft.world.entity.animal.horse.Variant color = null;
      Markings marking = null;
      if (nbt.contains("Variant", 3)) {
         int variant = nbt.getInt("Variant");
         color = net.minecraft.world.entity.animal.horse.Variant.byId(variant & 0xFF);
         marking = Markings.byId((variant & 0xFF00) >> 8);
      }

      return Pair.of(color, marking);
   }

   @Nullable
   public static net.minecraft.world.entity.animal.Parrot.Variant getParrotVariantFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("Variant", 3) ? net.minecraft.world.entity.animal.Parrot.Variant.byId(nbt.getInt("Variant")) : null;
   }

   @Nullable
   public static Pattern getFishVariantFromNbt(@Nonnull CompoundTag nbt) {
      if (nbt.contains("Variant", 3)) {
         return Pattern.byId(nbt.getInt("Variant") & 65535);
      } else {
         return nbt.contains("BucketVariantTag", 3) ? Pattern.byId(nbt.getInt("BucketVariantTag") & 65535) : null;
      }
   }

   public static Pair<ResourceKey<WolfVariant>, DyeColor> getWolfVariantFromNbt(@Nonnull CompoundTag nbt) {
      ResourceKey<WolfVariant> variantKey = null;
      DyeColor collar = null;
      if (nbt.contains("variant", 8)) {
         variantKey = ResourceKey.create(Registries.WOLF_VARIANT, ResourceLocation.tryParse(nbt.getString("variant")));
      }

      if (nbt.contains("CollarColor", 99)) {
         collar = DyeColor.byId(nbt.getInt("CollarColor"));
      }

      if (variantKey == null) {
         variantKey = WolfVariants.DEFAULT;
      }

      if (collar == null) {
         collar = DyeColor.RED;
      }

      return Pair.of(variantKey, collar);
   }

   @Nullable
   public static DyeColor getSheepColorFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("Color", 1) ? DyeColor.byId(nbt.getByte("Color")) : null;
   }

   @Nullable
   public static net.minecraft.world.entity.animal.Rabbit.Variant getRabbitTypeFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("RabbitType", 3) ? net.minecraft.world.entity.animal.Rabbit.Variant.byId(nbt.getInt("RabbitType")) : null;
   }

   public static Pair<net.minecraft.world.entity.animal.horse.Llama.Variant, Integer> getLlamaTypeFromNbt(@Nonnull CompoundTag nbt) {
      net.minecraft.world.entity.animal.horse.Llama.Variant variant = null;
      int strength = -1;
      if (nbt.contains("Variant", 3)) {
         variant = net.minecraft.world.entity.animal.horse.Llama.Variant.byId(nbt.getInt("Variant"));
      }

      if (nbt.contains("Strength", 3)) {
         strength = nbt.getInt("Strength");
      }

      return Pair.of(variant, strength);
   }

   @Nullable
   public static Type getFoxVariantFromNbt(@Nonnull CompoundTag nbt) {
      return nbt.contains("Type", 8) ? Type.byName(nbt.getString("Type")) : null;
   }

   public static Triple<BlockPos, Integer, Boolean> getDolphinDataFromNbt(@Nonnull CompoundTag nbt) {
      BlockPos treasure = BlockPos.ZERO;
      int moist = -1;
      boolean hasFish = false;
      if (nbt.contains("TreasurePosX", 3) && nbt.contains("TreasurePosY", 3) && nbt.contains("TreasurePosZ", 3)) {
         treasure = new BlockPos(nbt.getInt("TreasurePosX"), nbt.getInt("TreasurePosY"), nbt.getInt("TreasurePosZ"));
      }

      if (nbt.contains("Moistness", 3)) {
         moist = nbt.getInt("Moistness");
      }

      if (nbt.contains("GotFish")) {
         hasFish = nbt.getBoolean("GotFish");
      }

      return Triple.of(treasure, moist, hasFish);
   }

   public static Triple<Integer, Integer, Float> getPlayerExpFromNbt(@Nonnull CompoundTag nbt) {
      int level = -1;
      int total = -1;
      float progress = 0.0F;
      if (nbt.contains("XpLevel", 3)) {
         level = nbt.getInt("XpLevel");
      }

      if (nbt.contains("XpTotal", 3)) {
         total = nbt.getInt("XpTotal");
      }

      if (nbt.contains("XpP", 5)) {
         progress = nbt.getFloat("XpP");
      }

      return Triple.of(level, total, progress);
   }

   @Nullable
   public static FoodData getPlayerHungerFromNbt(@Nonnull CompoundTag nbt) {
      FoodData hunger = null;
      if (nbt.contains("foodLevel", 99)) {
         hunger = new FoodData();
         hunger.readAdditionalSaveData(nbt);
      }

      return hunger;
   }
}
