package fi.dy.masa.malilib.util.data;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.ListData;
import fi.dy.masa.malilib.util.data.tag.converter.DataConverterNbt;
import fi.dy.masa.malilib.util.data.tag.util.DataOps;
import fi.dy.masa.malilib.util.data.tag.util.DataTypeUtils;
import java.util.Map;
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
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceKey;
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
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class DataEntityUtils {
   @Nullable
   public static EntityType<?> getEntityType(@Nonnull CompoundData data) {
      return data.contains("id", 8)
         ? (EntityType)BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.tryParse(data.getString("id")))
         : null;
   }

   public CompoundData setEntityType(EntityType<?> type, @Nullable CompoundData dataIn) {
      CompoundData data = new CompoundData();
      net.minecraft.resources.ResourceLocation id = EntityType.getKey(type);
      if (id != null) {
         if (dataIn != null) {
            dataIn.putString("id", id.toString());
            return dataIn;
         }

         data.putString("id", id.toString());
      }

      return data;
   }

   public static Reference<EntityType<?>> getEntityTypeEntry(net.minecraft.resources.ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Reference<EntityType<?>>)registry.registryOrThrow(BuiltInRegistries.ENTITY_TYPE.key()).getHolder(id).orElseThrow();
      } catch (Exception e) {
         return null;
      }
   }

   @Nullable
   public static AttributeMap getAttributes(@Nonnull CompoundData data) {
      EntityType<?> type = getEntityType(data);
      if (type != null && data.contains("attributes", 9)) {
         AttributeMap container = new AttributeMap(DefaultAttributes.getSupplier(type));
         container.load(DataConverterNbt.toVanillaList(data.getList("attributes")));
         return container;
      } else {
         return null;
      }
   }

   public static double getAttributeBaseValue(@Nonnull CompoundData data, Holder<Attribute> attribute) {
      AttributeMap attributes = getAttributes(data);
      return attributes != null ? attributes.getBaseValue(attribute) : -1.0;
   }

   public static double getAttributeValue(@Nonnull CompoundData data, Holder<Attribute> attribute) {
      AttributeMap attributes = getAttributes(data);
      return attributes != null ? attributes.getValue(attribute) : -1.0;
   }

   public static Pair<Double, Double> getHealth(@Nonnull CompoundData data) {
      double health = 0.0;
      if (data.contains("Health", 5)) {
         health = data.getFloat("Health");
      }

      double maxHealth = getAttributeValue(data, Attributes.MAX_HEALTH);
      if (maxHealth < 0.0) {
         maxHealth = 20.0;
      }

      return Pair.of(health, maxHealth);
   }

   public static Pair<Double, Double> getSpeedAndJumpStrength(@Nonnull CompoundData data) {
      AttributeMap container = getAttributes(data);
      double moveSpeed = 0.0;
      double jumpStrength = 0.0;
      if (container != null) {
         moveSpeed = container.getValue(Attributes.MOVEMENT_SPEED);
         jumpStrength = container.getValue(Attributes.JUMP_STRENGTH);
      }

      return Pair.of(moveSpeed, jumpStrength);
   }

   @Nullable
   public static UUID getUUIDFromNbt(@Nonnull CompoundData data) {
      CompoundTag nbt = DataConverterNbt.toVanillaCompound(data);
      return nbt.hasUUID("UUID") ? nbt.getUUID("UUID") : null;
   }

   @Nullable
   public static Component getCustomName(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      if (data.contains("CustomName", 8)) {
         String string = data.getString("CustomName");

         try {
            return Serializer.fromJson(string, registry);
         } catch (Exception var4) {
         }
      }

      return null;
   }

   public static CompoundData setCustomNameToDataTag(@Nonnull Component name, @Nonnull RegistryAccess registry, @Nullable CompoundData dataIn, String key) {
      CompoundData data = dataIn != null ? dataIn.copy() : new CompoundData();

      try {
         if (dataIn != null) {
            dataIn.putString("CustomName", Serializer.toJson(name, registry));
            return dataIn;
         }

         data.putString("CustomName", Serializer.toJson(name, registry));
      } catch (Exception var6) {
      }

      return data;
   }

   public static Map<Holder<MobEffect>, MobEffectInstance> getActiveStatusEffects(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      Map<Holder<MobEffect>, MobEffectInstance> statusEffects = Maps.newHashMap();
      if (data.contains("active_effects", 9)) {
         ListData list = data.getList("active_effects");

         for (int i = 0; i < list.size(); i++) {
            MobEffectInstance instance = MobEffectInstance.load(DataConverterNbt.toVanillaCompound(list.getCompoundAt(i)));
            if (instance != null) {
               statusEffects.put(instance.getEffect(), instance);
            }
         }
      }

      return statusEffects;
   }

   public static NonNullList<ItemStack> getHandItemsFromNbt(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      NonNullList<ItemStack> list = NonNullList.withSize(2, ItemStack.EMPTY);
      if (data.contains("HandItems", 9)) {
         ListData nbtList = data.getList("HandItems");

         for (int i = 0; i < list.size(); i++) {
            list.set(i, ItemStack.parseOptional(registry, DataConverterNbt.toVanillaCompound(nbtList.getCompoundAt(i))));
         }
      }

      return list;
   }

   public static NonNullList<ItemStack> getArmorItemsFromNbt(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      NonNullList<ItemStack> list = NonNullList.withSize(4, ItemStack.EMPTY);
      if (data.contains("ArmorItems", 9)) {
         ListData nbtList = data.getList("ArmorItems");

         for (int i = 0; i < list.size(); i++) {
            list.set(i, ItemStack.parseOptional(registry, DataConverterNbt.toVanillaCompound(nbtList.getCompoundAt(i))));
         }
      }

      return list;
   }

   public static ItemStack getBodyArmorFromNbt(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      return data.contains("body_armor_item", 10)
         ? ItemStack.parseOptional(registry, DataConverterNbt.toVanillaCompound(data.getCompound("body_armor_item")))
         : ItemStack.EMPTY;
   }

   public static Pair<UUID, ItemStack> getOwnerAndSaddle(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      UUID owner = Util.NIL_UUID;
      ItemStack saddle = ItemStack.EMPTY;
      CompoundTag nbt = DataConverterNbt.toVanillaCompound(data);
      if (nbt.hasUUID("Owner")) {
         owner = nbt.getUUID("Owner");
      }

      if (data.contains("SaddleItem", 10)) {
         saddle = ItemStack.parseOptional(registry, nbt.getCompound("SaddleItem"));
      }

      return Pair.of(owner, saddle);
   }

   public static Pair<Integer, Integer> getAge(@Nonnull CompoundData data) {
      int breedingAge = 0;
      int forcedAge = 0;
      if (data.contains("Age", 3)) {
         breedingAge = data.getInt("Age");
      }

      if (data.contains("ForcedAge", 3)) {
         forcedAge = data.getInt("ForcedAge");
      }

      return Pair.of(breedingAge, forcedAge);
   }

   @Nullable
   public static MerchantOffers getTradeOffers(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      return data.contains("Offers", 9)
         ? data.<MerchantOffers>getCodec("Offers", MerchantOffers.CODEC, registry.createSerializationContext(DataOps.INSTANCE)).orElse(null)
         : null;
   }

   @Nullable
   public static VillagerData getVillagerData(@Nonnull CompoundData data) {
      return data.contains("VillagerData", 10) ? data.<VillagerData>getCodec("VillagerData", VillagerData.CODEC).orElse(null) : null;
   }

   public static Pair<Integer, UUID> getZombieConversionTimer(@Nonnull CompoundData data) {
      int timer = -1;
      UUID player = Util.NIL_UUID;
      if (data.contains("ConversionTime", 3)) {
         timer = data.getInt("ConversionTime");
      }

      if (data.contains("ConversionPlayer", 11)) {
         player = DataTypeUtils.getUUIDCodec(data, "ConversionPlayer");
      }

      return Pair.of(timer, player);
   }

   public static Pair<Integer, Integer> getDrownedConversionTimer(@Nonnull CompoundData data) {
      int drowning = -1;
      int inWater = -1;
      if (data.contains("DrownedConversionTime", 3)) {
         drowning = data.getInt("DrownedConversionTime");
      }

      if (data.contains("InWaterTime", 3)) {
         inWater = data.getInt("InWaterTime");
      }

      return Pair.of(drowning, inWater);
   }

   public static int getStrayConversionTime(@Nonnull CompoundData data) {
      return data.contains("StrayConversionTime", 3) ? data.getInt("StrayConversionTime") : -1;
   }

   @Nullable
   public static EntityUtils.FakeLeashData getLeashData(@Nonnull CompoundData data) {
      EntityUtils.FakeLeashData leashData = null;
      if (data.contains("leash", 10)) {
         leashData = new EntityUtils.FakeLeashData(-1, null, Either.left(DataConverterNbt.toVanillaCompound(data.getCompound("leash")).getUUID("UUID")));
      } else if (data.contains("leash", 11)) {
         Either<UUID, BlockPos> either = NbtUtils.readBlockPos(DataConverterNbt.toVanillaCompound(data), "leash")
            .<Either<UUID, BlockPos>>map(Either::right)
            .orElse(null);
         if (either != null) {
            return new EntityUtils.FakeLeashData(-1, null, either);
         }
      }

      return leashData;
   }

   public static Pair<Gene, Gene> getPandaGenes(@Nonnull CompoundData data) {
      Gene mainGene = null;
      Gene hiddenGene = null;
      if (data.contains("MainGene", 8)) {
         mainGene = data.<Gene>getCodec("MainGene", Gene.CODEC).orElse(Gene.NORMAL);
      }

      if (data.contains("HiddenGene", 8)) {
         hiddenGene = data.<Gene>getCodec("HiddenGene", Gene.CODEC).orElse(Gene.NORMAL);
      }

      return Pair.of(mainGene, hiddenGene);
   }

   public static Pair<Direction, Direction> getItemFrameDirections(@Nonnull CompoundData data) {
      Direction facing = DataTypeUtils.readDirectionFromTag(data, "Facing");
      Direction rotation = null;
      if (data.contains("ItemRotation", 1)) {
         rotation = Direction.from3DDataValue(data.getByte("ItemRotation"));
      }

      return Pair.of(facing, rotation);
   }

   public static Pair<Direction, PaintingVariant> getPaintingData(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      Direction facing = DataTypeUtils.readDirectionFromTag(data, "facing");
      Holder<PaintingVariant> variant = null;
      if (data.contains("variant", 10)) {
         variant = (Holder<PaintingVariant>)Painting.VARIANT_CODEC
            .parse(registry.createSerializationContext(DataOps.INSTANCE), data)
            .resultOrPartial()
            .orElse(null);
      }

      return Pair.of(facing, variant != null ? (PaintingVariant)variant.value() : null);
   }

   @Nullable
   public static Variant getAxolotlVariant(@Nonnull CompoundData data) {
      return data.contains("Variant", 3) ? Variant.byId(data.getInt("Variant")) : null;
   }

   public static Pair<ResourceKey<CatVariant>, DyeColor> getCatVariant(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      ResourceKey<CatVariant> variantKey = null;
      DyeColor collar = null;
      if (data.contains("variant", 8)) {
         variantKey = ResourceKey.create(Registries.CAT_VARIANT, net.minecraft.resources.ResourceLocation.tryParse(data.getString("variant")));
         if (variantKey == null) {
            variantKey = CatVariant.ALL_BLACK;
         }
      }

      if (data.contains("CollarColor", 99)) {
         collar = DyeColor.byId(data.getInt("CollarColor"));
      }

      return Pair.of(variantKey, collar);
   }

   @Nullable
   public static ResourceKey<FrogVariant> getFrogVariant(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      if (data.contains("variant", 8)) {
         ResourceKey<FrogVariant> variantKey = ResourceKey.create(
            Registries.FROG_VARIANT, net.minecraft.resources.ResourceLocation.tryParse(data.getString("variant"))
         );
         if (variantKey == null) {
            variantKey = FrogVariant.TEMPERATE;
         }

         return variantKey;
      } else {
         return null;
      }
   }

   public static Pair<net.minecraft.world.entity.animal.horse.Variant, Markings> getHorseVariant(@Nonnull CompoundData data) {
      net.minecraft.world.entity.animal.horse.Variant color = null;
      Markings marking = null;
      if (data.contains("Variant", 3)) {
         int variant = data.getInt("Variant");
         color = net.minecraft.world.entity.animal.horse.Variant.byId(variant & 0xFF);
         marking = Markings.byId((variant & 0xFF00) >> 8);
      }

      return Pair.of(color, marking);
   }

   @Nullable
   public static net.minecraft.world.entity.animal.Parrot.Variant getParrotVariant(@Nonnull CompoundData data) {
      return data.contains("Variant", 3) ? net.minecraft.world.entity.animal.Parrot.Variant.byId(data.getInt("Variant")) : null;
   }

   @Nullable
   public static Pattern getFishVariantFromNbt(@Nonnull CompoundData data) {
      if (data.contains("Variant", 3)) {
         return Pattern.byId(data.getInt("Variant") & 65535);
      } else {
         return data.contains("BucketVariantTag", 3) ? Pattern.byId(data.getInt("BucketVariantTag") & 65535) : null;
      }
   }

   public static Pair<ResourceKey<WolfVariant>, DyeColor> getWolfVariant(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      ResourceKey<WolfVariant> variantKey = null;
      DyeColor collar = null;
      if (data.contains("variant", 8)) {
         variantKey = ResourceKey.create(Registries.WOLF_VARIANT, net.minecraft.resources.ResourceLocation.tryParse(data.getString("variant")));
      }

      if (data.contains("CollarColor", 99)) {
         collar = DyeColor.byId(data.getInt("CollarColor"));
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
   public static DyeColor getSheepColor(@Nonnull CompoundData data) {
      return data.contains("Color", 1) ? DyeColor.byId(data.getByte("Color")) : null;
   }

   @Nullable
   public static net.minecraft.world.entity.animal.Rabbit.Variant getRabbitType(@Nonnull CompoundData data) {
      return data.contains("RabbitType", 3) ? net.minecraft.world.entity.animal.Rabbit.Variant.byId(data.getInt("RabbitType")) : null;
   }

   public static Pair<net.minecraft.world.entity.animal.horse.Llama.Variant, Integer> getLlamaType(@Nonnull CompoundData data) {
      net.minecraft.world.entity.animal.horse.Llama.Variant variant = null;
      int strength = -1;
      if (data.contains("Variant", 3)) {
         variant = net.minecraft.world.entity.animal.horse.Llama.Variant.byId(data.getInt("Variant"));
      }

      if (data.contains("Strength", 3)) {
         strength = data.getInt("Strength");
      }

      return Pair.of(variant, strength);
   }

   @Nullable
   public static Type getFoxVariant(@Nonnull CompoundData data) {
      return data.contains("Type", 8) ? Type.byName(data.getString("Type")) : null;
   }

   public static Triple<BlockPos, Integer, Boolean> getDolphinDataFromNbt(@Nonnull CompoundData data) {
      BlockPos treasure = BlockPos.ZERO;
      int moist = -1;
      boolean hasFish = false;
      if (data.contains("TreasurePosX", 3) && data.contains("TreasurePosY", 3) && data.contains("TreasurePosZ", 3)) {
         treasure = new BlockPos(data.getInt("TreasurePosX"), data.getInt("TreasurePosY"), data.getInt("TreasurePosZ"));
      }

      if (data.contains("Moistness", 3)) {
         moist = data.getInt("Moistness");
      }

      if (data.contains("GotFish", 1)) {
         hasFish = data.getBoolean("GotFish");
      }

      return Triple.of(treasure, moist, hasFish);
   }

   public static Triple<Integer, Integer, Float> getPlayerExp(@Nonnull CompoundData data) {
      int level = -1;
      int total = -1;
      float progress = 0.0F;
      if (data.contains("XpLevel", 3)) {
         level = data.getInt("XpLevel");
      }

      if (data.contains("XpTotal", 3)) {
         total = data.getInt("XpTotal");
      }

      if (data.contains("XpP", 5)) {
         progress = data.getFloat("XpP");
      }

      return Triple.of(level, total, progress);
   }

   @Nullable
   public static FoodData getPlayerHunger(@Nonnull CompoundData data, @Nonnull RegistryAccess registry) {
      FoodData hunger = null;
      if (data.containsLenient("foodLevel")) {
         hunger = new FoodData();
         hunger.readAdditionalSaveData(DataConverterNbt.toVanillaCompound(data));
      }

      return hunger;
   }
}
