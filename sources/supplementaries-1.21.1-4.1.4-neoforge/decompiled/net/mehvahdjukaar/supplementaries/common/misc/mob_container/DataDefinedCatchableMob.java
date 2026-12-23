package net.mehvahdjukaar.supplementaries.common.misc.mob_container;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.util.codec.BiggerStreamCodecs;
import net.mehvahdjukaar.moonlight.api.util.codec.CodecUtils;
import net.mehvahdjukaar.supplementaries.api.CapturedMobInstance;
import net.mehvahdjukaar.supplementaries.api.ICatchableMob;
import net.mehvahdjukaar.supplementaries.common.items.JarItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public final class DataDefinedCatchableMob implements ICatchableMob {
   public static final Codec<DataDefinedCatchableMob> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            ResourceLocation.CODEC.listOf().fieldOf("owners").forGetter(p -> p.owners),
            Codec.FLOAT.fieldOf("width_increment").forGetter(p -> p.widthIncrement),
            Codec.FLOAT.fieldOf("height_increment").forGetter(p -> p.heightIncrement),
            Codec.intRange(0, 15).optionalFieldOf("light_level", 0).forGetter(p -> p.lightLevel),
            DataDefinedCatchableMob.CaptureSettings.CODEC.optionalFieldOf("allowed_in").forGetter(p -> p.captureSettings),
            Codec.INT.optionalFieldOf("fish_index", 0).forGetter(p -> p.fishIndex),
            BuiltinAnimation.Type.CODEC.optionalFieldOf("animation", BuiltinAnimation.Type.NONE).forGetter(b -> b.builtinAnimation),
            DataDefinedCatchableMob.TickMode.CODEC.optionalFieldOf("tick_mode", DataDefinedCatchableMob.TickMode.NONE).forGetter(p -> p.tickMode),
            SoftFluid.HOLDER_CODEC.optionalFieldOf("render_fluid").forGetter(p -> p.renderFluid),
            DataDefinedCatchableMob.LootParam.CODEC.optionalFieldOf("loot").forGetter(p -> p.loot)
         )
         .apply(instance, DataDefinedCatchableMob::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, DataDefinedCatchableMob> STREAM_CODEC = BiggerStreamCodecs.composite(
      ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()),
      p -> p.owners,
      ByteBufCodecs.FLOAT,
      p -> p.widthIncrement,
      ByteBufCodecs.FLOAT,
      p -> p.heightIncrement,
      ByteBufCodecs.INT,
      p -> p.lightLevel,
      DataDefinedCatchableMob.CaptureSettings.STREAM_CODEC.apply(ByteBufCodecs::optional),
      p -> p.captureSettings,
      ByteBufCodecs.INT,
      p -> p.fishIndex,
      BuiltinAnimation.Type.STREAM_CODEC,
      p -> p.builtinAnimation,
      DataDefinedCatchableMob.TickMode.STREAM_CODEC,
      p -> p.tickMode,
      SoftFluid.STREAM_CODEC.apply(ByteBufCodecs::optional),
      p -> p.renderFluid,
      (r, w, h, l, s, f, a, t, sf) -> new DataDefinedCatchableMob(r, w, h, l, s, f, a, t, sf, Optional.empty())
   );
   final float widthIncrement;
   final float heightIncrement;
   final int lightLevel;
   final Optional<DataDefinedCatchableMob.CaptureSettings> captureSettings;
   final int fishIndex;
   final BuiltinAnimation.Type builtinAnimation;
   final DataDefinedCatchableMob.TickMode tickMode;
   final Optional<DataDefinedCatchableMob.LootParam> loot;
   final Optional<Holder<SoftFluid>> renderFluid;
   private final List<ResourceLocation> owners;

   private DataDefinedCatchableMob(
      List<ResourceLocation> owners,
      float widthIncrement,
      float heightIncrement,
      int lightLevel,
      Optional<DataDefinedCatchableMob.CaptureSettings> captureSettings,
      int fishIndex,
      BuiltinAnimation.Type builtinAnimation,
      DataDefinedCatchableMob.TickMode tickMode,
      Optional<Holder<SoftFluid>> forceFluidID,
      Optional<DataDefinedCatchableMob.LootParam> loot
   ) {
      this.widthIncrement = widthIncrement;
      this.heightIncrement = heightIncrement;
      this.lightLevel = lightLevel;
      this.captureSettings = captureSettings;
      this.fishIndex = fishIndex;
      this.builtinAnimation = builtinAnimation;
      this.renderFluid = forceFluidID;
      this.loot = loot;
      this.tickMode = tickMode;
      this.owners = owners;
   }

   List<ResourceLocation> getOwners() {
      return this.owners;
   }

   @Override
   public <T extends Entity> CapturedMobInstance<T> createCapturedMobInstance(T self, float containerWidth, float containerHeight) {
      return new DataCapturedMobInstance<>(self, this);
   }

   @Override
   public boolean canBeCaughtWithItem(Entity entity, Item item, Player player) {
      return this.captureSettings
         .<Boolean>map(settings -> settings.canCapture(entity, item))
         .orElseGet(() -> ICatchableMob.super.canBeCaughtWithItem(entity, item, player));
   }

   @Override
   public int getLightLevel(Level world, BlockPos pos) {
      return this.lightLevel;
   }

   @Override
   public boolean shouldHover(Entity self, boolean waterlogged) {
      BuiltinAnimation.Type cat = this.builtinAnimation;
      return cat.isLand() ? false : cat.isFlying() || ICatchableMob.super.shouldHover(self, waterlogged);
   }

   @Override
   public Optional<Holder<SoftFluid>> getForceFluid() {
      return this.renderFluid;
   }

   @Override
   public int getFishTextureIndex() {
      return this.fishIndex;
   }

   @Override
   public float getHitBoxWidthIncrement(Entity entity) {
      return this.widthIncrement;
   }

   @Override
   public float getHitBoxHeightIncrement(Entity entity) {
      return this.heightIncrement;
   }

   protected record CaptureSettings(DataDefinedCatchableMob.CatchMode jarMode, DataDefinedCatchableMob.CatchMode cageMode) {
      private static final Codec<DataDefinedCatchableMob.CaptureSettings> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               DataDefinedCatchableMob.CatchMode.CODEC.fieldOf("jar").forGetter(DataDefinedCatchableMob.CaptureSettings::jarMode),
               DataDefinedCatchableMob.CatchMode.CODEC.fieldOf("cage").forGetter(DataDefinedCatchableMob.CaptureSettings::cageMode)
            )
            .apply(instance, DataDefinedCatchableMob.CaptureSettings::new)
      );
      private static final StreamCodec<FriendlyByteBuf, DataDefinedCatchableMob.CaptureSettings> STREAM_CODEC = StreamCodec.composite(
         DataDefinedCatchableMob.CatchMode.STREAM_CODEC,
         DataDefinedCatchableMob.CaptureSettings::jarMode,
         DataDefinedCatchableMob.CatchMode.STREAM_CODEC,
         DataDefinedCatchableMob.CaptureSettings::cageMode,
         DataDefinedCatchableMob.CaptureSettings::new
      );

      public boolean canCapture(Entity entity, Item item) {
         return item instanceof JarItem
            ? this.jarMode.on && (!(this.jarMode.onlyBaby && entity instanceof LivingEntity le) || le.isBaby())
            : this.cageMode.on && (!(this.cageMode.onlyBaby && entity instanceof LivingEntity le) || le.isBaby());
      }
   }

   protected record CatchMode(boolean on, boolean onlyBaby) {
      private static final Codec<DataDefinedCatchableMob.CatchMode> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.BOOL.fieldOf("allow").forGetter(DataDefinedCatchableMob.CatchMode::on),
               Codec.BOOL.optionalFieldOf("only_baby", false).forGetter(DataDefinedCatchableMob.CatchMode::onlyBaby)
            )
            .apply(instance, DataDefinedCatchableMob.CatchMode::new)
      );
      private static final StreamCodec<FriendlyByteBuf, DataDefinedCatchableMob.CatchMode> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.BOOL,
         DataDefinedCatchableMob.CatchMode::on,
         ByteBufCodecs.BOOL,
         DataDefinedCatchableMob.CatchMode::onlyBaby,
         DataDefinedCatchableMob.CatchMode::new
      );
   }

   protected record LootParam(ResourceKey<LootTable> tableId, float chance) {
      private static final Codec<DataDefinedCatchableMob.LootParam> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ResourceLocation.CODEC
                  .xmap(i -> ResourceKey.create(Registries.LOOT_TABLE, i), ResourceKey::location)
                  .fieldOf("loot_table")
                  .forGetter(DataDefinedCatchableMob.LootParam::tableId),
               Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(DataDefinedCatchableMob.LootParam::chance)
            )
            .apply(instance, DataDefinedCatchableMob.LootParam::new)
      );

      public void tryDropping(ServerLevel serverLevel, BlockPos pos, Entity entity) {
         if (serverLevel.random.nextFloat() < this.chance) {
            LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(this.tableId);
            Builder builder = new Builder(serverLevel)
               .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
               .withParameter(LootContextParams.BLOCK_STATE, serverLevel.getBlockState(pos))
               .withOptionalParameter(LootContextParams.THIS_ENTITY, entity);
            ObjectArrayList<ItemStack> l = lootTable.getRandomItems(builder.create(LootContextParamSets.GIFT));
            ObjectListIterator var7 = l.iterator();

            while (var7.hasNext()) {
               ItemStack o = (ItemStack)var7.next();
               entity.spawnAtLocation(o);
            }
         }
      }
   }

   enum TickMode implements StringRepresentable {
      NONE,
      SERVER,
      CLIENT,
      BOTH;

      public static final Codec<DataDefinedCatchableMob.TickMode> CODEC = StringRepresentable.fromEnum(DataDefinedCatchableMob.TickMode::values);
      public static final StreamCodec<FriendlyByteBuf, DataDefinedCatchableMob.TickMode> STREAM_CODEC = CodecUtils.enumStreamCodec(
         DataDefinedCatchableMob.TickMode.class
      );

      boolean isValid(Level level) {
         return switch (this) {
            case NONE -> false;
            case SERVER -> !level.isClientSide;
            case CLIENT -> level.isClientSide;
            case BOTH -> true;
         };
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
