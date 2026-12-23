package net.mehvahdjukaar.supplementaries.common.misc.mob_container;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.api.CapturedMobInstance;
import net.mehvahdjukaar.supplementaries.api.ICatchableMob;
import net.mehvahdjukaar.supplementaries.client.renderers.CapturedMobCache;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MobContainer {
   private final float width;
   private final float height;
   private final boolean isAquarium;
   @Nullable
   private MobContainer.MobData data;
   @Nullable
   private CapturedMobInstance<?> mobInstance;
   private ICatchableMob mobProperties;
   private boolean needsInitialization = false;

   public MobContainer(float width, float height, boolean isAquarium) {
      this.width = width;
      this.height = height;
      this.isAquarium = isAquarium;
   }

   @Nullable
   public static Entity createStaticMob(MobContainer.MobData.Entity data, @NotNull Level world, BlockPos pos) {
      net.minecraft.world.entity.Entity entity = null;
      if (data != null) {
         entity = CapturedMobCache.createEntityFromNBT(data.mobTag, data.uuid, world);
         if (entity == null) {
            return null;
         }

         double px = pos.getX() + entity.getX();
         double py = pos.getY() + entity.getY();
         double pz = pos.getZ() + entity.getZ();
         entity.setPos(px, py, pz);
         entity.xOld = px;
         entity.yOld = py;
         entity.zOld = pz;
         entity.xo = px;
         entity.yo = py;
         entity.zo = pz;
      }

      return entity;
   }

   @Nullable
   private static CompoundTag prepareMobTagForContainer(net.minecraft.world.entity.Entity entity, double yOffset) {
      double px = 0.5;
      double py = yOffset + 1.0E-4;
      double pz = 0.5;
      entity.setPos(px, py, pz);
      entity.xOld = px;
      entity.yOld = py;
      entity.zOld = pz;
      if (entity.isPassenger()) {
         entity.getVehicle().ejectPassengers();
      }

      if (entity instanceof Mob mob && !(mob instanceof Allay) && entity instanceof Bucketable) {
         mob.setPersistenceRequired();
      }

      if (entity instanceof Bucketable bucketable) {
         bucketable.setFromBucket(true);
      }

      if (entity instanceof LivingEntity le) {
         le.yHeadRotO = 0.0F;
         le.yHeadRot = 0.0F;
         le.walkAnimation.setSpeed(0.0F);
         le.walkAnimation.update(-le.walkAnimation.position(), 1.0F);
         le.walkAnimation.setSpeed(0.0F);
         le.hurtDuration = 0;
         le.hurtTime = 0;
         le.attackAnim = 0.0F;
      }

      entity.setYRot(0.0F);
      entity.yRotO = 0.0F;
      entity.xRotO = 0.0F;
      entity.setXRot(0.0F);
      entity.clearFire();
      entity.invulnerableTime = 0;
      if (entity instanceof Bat bat) {
         bat.setResting(true);
      }

      if (entity instanceof Fox fox) {
         fox.setSleeping(true);
      }

      if (entity instanceof AbstractFish abstractFish) {
         abstractFish.setFromBucket(true);
      }

      CompoundTag mobTag = new CompoundTag();
      entity.save(mobTag);
      if (mobTag.isEmpty()) {
         Supplementaries.LOGGER.error("Failed to capture entity {}. Something went wrong :/", entity);
         return null;
      }

      mobTag.remove("Passengers");
      mobTag.remove("Leash");
      mobTag.remove("UUID");
      if (mobTag.contains("FromBucket")) {
         mobTag.putBoolean("FromBucket", true);
      }

      if (mobTag.contains("FromPot")) {
         mobTag.putBoolean("FromPot", true);
      }

      return mobTag;
   }

   public static Pair<Float, Float> calculateMobDimensionsForContainer(net.minecraft.world.entity.Entity mob, float blockW, float blockH, boolean waterlogged) {
      ICatchableMob cap = CapturedMobHandler.getInstance(mob.level()).getCatchableMobCapOrDefault(mob);
      float babyScale = 1.0F;
      if (mob instanceof LivingEntity livingEntity && livingEntity.isBaby()) {
         if (mob instanceof Villager) {
            babyScale = 1.125F;
         } else if (mob instanceof AgeableMob) {
            babyScale = 2.0F;
         } else {
            babyScale = 1.125F;
         }
      }

      float scale = 1.0F;
      float w = mob.getBbWidth() * babyScale;
      float h = mob.getBbHeight() * babyScale;
      boolean isAir = cap.shouldHover(mob, waterlogged);
      float aW = w + cap.getHitBoxWidthIncrement(mob);
      float aH = h + cap.getHitBoxHeightIncrement(mob);
      float margin = 0.125F;
      float yMargin = 0.0625F;
      float maxH = blockH - 2.0F * (isAir ? margin : yMargin);
      float maxW = blockW - 2.0F * margin;
      if (aW > maxW || aH > maxH) {
         if (aW - maxW > aH - maxH) {
            scale = maxW / aW;
         } else {
            scale = maxH / aH;
         }
      }

      String name = Utils.getID(mob.getType()).toString();
      if (name.equals("iceandfire:fire_dragon") || name.equals("iceandfire:ice_dragon") || name.equals("iceandfire:lightning_dragon")) {
         scale *= 0.45F;
      }

      float yOffset = isAir ? blockH / 2.0F - aH * scale / 2.0F : yMargin;
      if (mob instanceof Bat) {
         yOffset *= 1.5F;
      }

      return new ImmutablePair(scale, yOffset);
   }

   public MobContainer makeCopy() {
      MobContainer container = new MobContainer(this.width, this.height, this.isAquarium);
      container.setData(this.data);
      return container;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      if (this.data != null) {
         RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
         RecordBuilder<Tag> mapBuilder = ops.mapBuilder();
         MobContainer.MobData.CODEC.encode(this.data, ops, mapBuilder);
         DataResult<Tag> newTag = mapBuilder.build(tag);
         if (newTag.isSuccess() && newTag.getOrThrow() instanceof CompoundTag ct) {
            tag.merge(ct);
         }
      }

      return tag;
   }

   public void load(CompoundTag tag, Provider registries) {
      RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
      ops.getMap(tag).ifSuccess(map -> MobContainer.MobData.CODEC.decode(ops, map).ifSuccess(this::setData));
   }

   public float getWidth() {
      return this.width;
   }

   public float getHeight() {
      return this.height;
   }

   public boolean isAquarium() {
      return this.isAquarium;
   }

   private void initializeEntity(Level level, @Nullable BlockPos pos) {
      this.needsInitialization = false;
      if (this.data != null) {
         if (this.data instanceof MobContainer.MobData.Bucket bucketData) {
            EntityType<?> type = BucketHelper.getEntityTypeFromBucket(bucketData.filledBucket.getItem());
            this.mobProperties = CapturedMobHandler.getInstance(level.registryAccess()).getDataCap(type, true);
         } else if (this.data instanceof MobContainer.MobData.Entity entityData) {
            net.minecraft.world.entity.Entity entity = createStaticMob(entityData, level, pos == null ? BlockPos.ZERO : pos);
            if (entity != null) {
               this.mobProperties = CapturedMobHandler.getInstance(level).getCatchableMobCapOrDefault(entity);
               this.mobInstance = this.mobProperties.createCapturedMobInstance(entity, this.width, this.height);
               if (pos != null) {
                  this.mobInstance.onContainerWaterlogged(level.getFluidState(pos).getType() != Fluids.EMPTY, this.width, this.height);
                  if (!level.isClientSide) {
                     this.updateLightLevel(level, pos);
                  }
               }
            }
         }
      }
   }

   public void updateLightLevel(Level level, BlockPos pos) {
      int light = 0;
      if (level != null && !level.isClientSide && this.data != null) {
         if (this.mobProperties != null) {
            light = this.mobProperties.getLightLevel(level, pos);
         }

         BlockState state = level.getBlockState(pos);
         if ((Integer)state.getValue(ModBlockProperties.LIGHT_LEVEL_0_15) != light) {
            level.setBlock(pos, (BlockState)state.setValue(ModBlockProperties.LIGHT_LEVEL_0_15, light), 22);
         }
      }
   }

   public boolean interactWithBucket(ItemStack stack, Level world, BlockPos pos, @Nullable Player player, InteractionHand hand) {
      Item item = stack.getItem();
      ItemStack returnStack = ItemStack.EMPTY;
      if (this.isEmpty()) {
         if (BucketHelper.isFishBucket(item)) {
            world.playSound(null, pos, SoundEvents.BUCKET_EMPTY_FISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            returnStack = new ItemStack(Items.BUCKET);
            EntityType<?> type = BucketHelper.getEntityTypeFromBucket(stack.getItem());
            ICatchableMob cap = CapturedMobHandler.getInstance(world).getDataCap(type, true);
            Optional<Holder<SoftFluid>> f = cap.getForceFluid();
            if (stack.isEmpty()) {
               Supplementaries.LOGGER.error("Bucket error 3: name none, bucket {}", stack);
            }

            MobContainer.MobData data = new MobContainer.MobData.Bucket(Optional.empty(), stack.copy(), cap.getFishTextureIndex(), f);
            this.setData(data);
         }
      } else if (item == Items.BUCKET) {
         if (this.data instanceof MobContainer.MobData.Bucket bucketData) {
            world.playSound(null, pos, SoundEvents.BUCKET_FILL_FISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            returnStack = bucketData.filledBucket.copy();
            this.setData(null);
         } else if (this.data instanceof MobContainer.MobData.Entity && this.mobInstance != null) {
            net.minecraft.world.entity.Entity temp = this.mobInstance.getEntityForRenderer();
            if (temp != null) {
               ItemStack bucket = BucketHelper.getBucketFromEntity(temp);
               if (!bucket.isEmpty()) {
                  world.playSound(null, pos, SoundEvents.BUCKET_FILL_FISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                  returnStack = bucket.copy();
                  this.setData(null);
               }
            }
         }
      }

      if (!returnStack.isEmpty()) {
         if (player != null) {
            player.awardStat(Stats.ITEM_USED.get(item));
            if (!player.isCreative()) {
               Utils.swapItem(player, hand, returnStack);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isEmpty() {
      return this.data == null;
   }

   public void tick(Level pLevel, BlockPos pPos) {
      if (this.needsInitialization) {
         this.initializeEntity(pLevel, pPos);
      }

      if (this.mobInstance != null && this.data instanceof MobContainer.MobData.Entity entityData) {
         this.mobInstance.containerTick(pLevel, pPos, entityData.scale, entityData.mobTag);
      }
   }

   public ItemInteractionResult onInteract(Level world, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
      return this.mobInstance != null && this.data instanceof MobContainer.MobData.Entity entityData
         ? this.mobInstance.onPlayerInteract(world, pos, player, hand, stack, entityData.mobTag)
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   @Nullable
   public MobContainer.MobData getData() {
      return this.data;
   }

   public void setData(@Nullable MobContainer.MobData data) {
      this.data = data;
      this.needsInitialization = true;
   }

   @Nullable
   public Entity getDisplayedMob(Level level, @Nullable BlockPos pos) {
      if (this.needsInitialization) {
         this.initializeEntity(level, pos);
      }

      return this.mobInstance != null ? this.mobInstance.getEntityForRenderer() : null;
   }

   public Optional<Holder<SoftFluid>> shouldRenderWithFluid() {
      return this.data != null && this.isAquarium && this.mobProperties != null ? this.mobProperties.getForceFluid() : Optional.empty();
   }

   public boolean captureEntity(net.minecraft.world.entity.Entity mob, ItemStack bucketStack) {
      String name = mob.getName().getString();
      ICatchableMob cap = CapturedMobHandler.getInstance(mob.level()).getCatchableMobCapOrDefault(mob);
      MobContainer.MobData newData;
      if (this.isAquarium && !bucketStack.isEmpty() && cap.renderAs2DFish()) {
         Optional<Holder<SoftFluid>> f = cap.getForceFluid();
         if (bucketStack.isEmpty()) {
            Supplementaries.LOGGER.error("Bucket error 2: name {}, bucket {}", name, bucketStack);
         }

         newData = new MobContainer.MobData.Bucket(Optional.of(name), bucketStack, cap.getFishTextureIndex(), f);
      } else {
         Pair<Float, Float> dimensions = calculateMobDimensionsForContainer(mob, this.width, this.height, this.isAquarium);
         float scale = (Float)dimensions.getLeft();
         float yOffset = (Float)dimensions.getRight();
         CompoundTag mobTag = prepareMobTagForContainer(mob, yOffset);
         if (mobTag == null) {
            return false;
         }

         UUID id = mob.getUUID();
         newData = new MobContainer.MobData.Entity(name, mobTag, scale, id);
      }

      this.setData(newData);
      return true;
   }

   public void clear() {
      this.setData(null);
   }

   public abstract static class MobData {
      public static final MapCodec<MobContainer.MobData> CODEC = MapCodec.recursive(
         "mobData",
         s -> Codec.mapEither(MobContainer.MobData.Bucket.CODEC.fieldOf("MobHolder"), MobContainer.MobData.Entity.CODEC.fieldOf("BucketHolder"))
            .xmap(
               Either::unwrap,
               e -> e instanceof MobContainer.MobData.Bucket ? Either.left((MobContainer.MobData.Bucket)e) : Either.right((MobContainer.MobData.Entity)e)
            )
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, MobContainer.MobData> STREAM_CODEC = StreamCodec.recursive(
         s -> ByteBufCodecs.either(MobContainer.MobData.Bucket.STREAM_CODEC, MobContainer.MobData.Entity.STREAM_CODEC)
            .map(Either::unwrap, e -> e instanceof MobContainer.MobData.Bucket b ? Either.left(b) : Either.right((MobContainer.MobData.Entity)e))
      );
      protected final String name;
      protected final int fishTexture;
      @Nullable
      protected final Holder<SoftFluid> visualFluid;

      private MobData(String name, int fishTexture, @Nullable Holder<SoftFluid> fluidID) {
         this.name = name;
         this.fishTexture = fishTexture;
         this.visualFluid = fluidID;
      }

      public boolean is2DFish() {
         return this.fishTexture != 0;
      }

      public int getFishTexture() {
         return this.fishTexture;
      }

      @Nullable
      public String getName() {
         return this.name;
      }

      @Nullable
      public Holder<SoftFluid> getVisualFluid() {
         return this.visualFluid;
      }

      public static class Bucket extends MobContainer.MobData {
         public static final Codec<MobContainer.MobData.Bucket> CODEC = RecordCodecBuilder.create(
               instance -> instance.group(
                     Codec.STRING.optionalFieldOf("Name").forGetter(b -> Optional.ofNullable(b.name)),
                     ItemStack.CODEC.fieldOf("Bucket").forGetter(b -> b.filledBucket),
                     ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("FishTexture", 0).forGetter(MobContainer.MobData::getFishTexture),
                     SoftFluid.HOLDER_CODEC.optionalFieldOf("Fluid").forGetter(b -> Optional.ofNullable(b.visualFluid))
                  )
                  .apply(instance, MobContainer.MobData.Bucket::new)
            )
            .validate(b -> b.filledBucket.isEmpty() ? DataResult.error(() -> "Bucket item cannot be empty") : DataResult.success(b));
         public static final StreamCodec<RegistryFriendlyByteBuf, MobContainer.MobData.Bucket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
            b -> Optional.ofNullable(b.name),
            ItemStack.STREAM_CODEC,
            b -> b.filledBucket,
            ByteBufCodecs.VAR_INT,
            MobContainer.MobData::getFishTexture,
            ByteBufCodecs.optional(SoftFluid.STREAM_CODEC),
            b -> Optional.ofNullable(b.visualFluid),
            MobContainer.MobData.Bucket::new
         );
         private final ItemStack filledBucket;

         protected Bucket(Optional<String> name, ItemStack filledBucket, int fishTexture, Optional<Holder<SoftFluid>> fluidId) {
            super(getDefaultName(name, filledBucket), fishTexture, fluidId.orElse(null));
            this.filledBucket = filledBucket;
         }

         private static String getDefaultName(Optional<String> name, ItemStack filledBucket) {
            if (name.isEmpty()) {
               EntityType<?> type = BucketHelper.getEntityTypeFromBucket(filledBucket.getItem());
               return type == null ? "Mob" : type.getDescriptionId();
            } else {
               return name.get();
            }
         }

         public ItemStack getBucket() {
            return this.filledBucket;
         }

         @Override
         public boolean equals(Object o) {
            if (this == o) {
               return true;
            } else if (o != null && this.getClass() == o.getClass()) {
               MobContainer.MobData.Bucket bucket = (MobContainer.MobData.Bucket)o;
               return Objects.equals(this.filledBucket, bucket.filledBucket);
            } else {
               return false;
            }
         }

         @Override
         public int hashCode() {
            return Objects.hashCode(this.filledBucket);
         }
      }

      public static class Entity extends MobContainer.MobData {
         public static final Codec<MobContainer.MobData.Entity> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                  Codec.STRING.fieldOf("Name").forGetter(MobContainer.MobData::getName),
                  ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("FishTexture", 0).forGetter(MobContainer.MobData::getFishTexture),
                  SoftFluid.HOLDER_CODEC.optionalFieldOf("Fluid").forGetter(e -> Optional.ofNullable(e.visualFluid)),
                  CompoundTag.CODEC.fieldOf("EntityData").forGetter(e -> e.mobTag),
                  Codec.FLOAT.fieldOf("Scale").forGetter(MobContainer.MobData.Entity::getScale),
                  UUIDUtil.CODEC.fieldOf("UUID").forGetter(e -> e.uuid)
               )
               .apply(instance, MobContainer.MobData.Entity::new)
         );
         public static final StreamCodec<RegistryFriendlyByteBuf, MobContainer.MobData.Entity> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            MobContainer.MobData::getName,
            ByteBufCodecs.VAR_INT,
            MobContainer.MobData::getFishTexture,
            ByteBufCodecs.optional(SoftFluid.STREAM_CODEC),
            e -> Optional.ofNullable(e.visualFluid),
            ByteBufCodecs.COMPOUND_TAG,
            e -> e.mobTag,
            ByteBufCodecs.FLOAT,
            MobContainer.MobData.Entity::getScale,
            UUIDUtil.STREAM_CODEC,
            e -> e.uuid,
            MobContainer.MobData.Entity::new
         );
         private final CompoundTag mobTag;
         private final float scale;
         @Nullable
         private final UUID uuid;

         protected Entity(String name, CompoundTag tag, float scale, UUID uuid) {
            this(name, 0, Optional.empty(), tag, scale, uuid);
         }

         protected Entity(String name, int fishTexture, Optional<Holder<SoftFluid>> visualFluid, CompoundTag tag, float scale, UUID uuid) {
            super(name, fishTexture, visualFluid.orElse(null));
            this.mobTag = tag;
            this.scale = scale;
            this.uuid = uuid;
         }

         public MobContainer.MobData copyWithNewUUID(UUID newUUID) {
            return new MobContainer.MobData.Entity(this.name, this.fishTexture, Optional.ofNullable(this.visualFluid), this.mobTag, this.scale, newUUID);
         }

         public float getScale() {
            return this.scale;
         }

         public CompoundTag getTag() {
            return this.mobTag;
         }

         @Nullable
         public UUID getUuid() {
            return this.uuid;
         }

         @Override
         public boolean equals(Object o) {
            if (this == o) {
               return true;
            } else if (o != null && this.getClass() == o.getClass()) {
               MobContainer.MobData.Entity entity = (MobContainer.MobData.Entity)o;
               return Float.compare(this.scale, entity.scale) == 0 && Objects.equals(this.mobTag, entity.mobTag) && Objects.equals(this.uuid, entity.uuid);
            } else {
               return false;
            }
         }

         @Override
         public int hashCode() {
            return Objects.hash(this.mobTag, this.scale, this.uuid);
         }
      }
   }
}
