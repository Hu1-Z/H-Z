package traben.entity_texture_features.mixin.mixins.entity.misc;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import traben.entity_texture_features.features.property_reading.properties.optifine_properties.NBTProperty;
import traben.entity_texture_features.features.state.ETFEntityRenderState;
import traben.entity_texture_features.features.state.ETFState;
import traben.entity_texture_features.utils.ETFEntity;
import traben.entity_texture_features.utils.ETFUtils2;

@Mixin(Entity.class)
public abstract class MixinEntity implements ETFEntity {
   @Unique
   private CompoundTag etf$cachedNbt = null;
   @Unique
   private long etf$cachedNbtTime = Long.MIN_VALUE;
   @Unique
   private long etf$cachedNbtExpiry = Long.MIN_VALUE;
   @Unique
   private static final Set<EntityType<?>> NBT_FAILURE_LOGGED = new HashSet<>();

   @Shadow
   public abstract EntityType<?> getType();

   @Shadow
   public abstract int getBlockY();

   @Shadow
   public abstract boolean hasCustomName();

   @Shadow
   @Nullable
   public abstract Component getCustomName();

   @Shadow
   public abstract float distanceTo(Entity var1);

   @Shadow
   public abstract Pose getPose();

   @Shadow
   public abstract UUID getUUID();

   @Shadow
   public abstract Level level();

   @Shadow
   public abstract BlockPos blockPosition();

   @Shadow
   @Nullable
   public abstract PlayerTeam getTeam();

   @Shadow
   public abstract Vec3 getDeltaMovement();

   @Shadow
   @Nullable
   public abstract Entity getVehicle();

   @Override
   public EntityType<?> etf$getType() {
      return this.getType();
   }

   @Override
   public UUID etf$getUuid() {
      return this.getUUID();
   }

   @Override
   public int etf$getOptifineId() {
      return (int)(this.etf$getUuid().getLeastSignificantBits() & 2147483647L);
   }

   @Override
   public int etf$getOptifineVehicleId() {
      return this.getVehicle() == null ? this.etf$getOptifineId() : ((ETFEntity)this.getVehicle()).etf$getOptifineId();
   }

   @Override
   public Level etf$getWorld() {
      return this.level();
   }

   @Override
   public BlockPos etf$getBlockPos() {
      return this.blockPosition();
   }

   @Override
   public int etf$getBlockY() {
      return this.getBlockY();
   }

   @Override
   public CompoundTag etf$getNbt() {
      ETFEntityRenderState state = ETFState.state();
      return state == null ? NBTProperty.INTENTIONAL_FAILURE : state.cacheEntityNBTForState(this.etf$getUuid(), this::etf$getNbtThisTick);
   }

   @Unique
   private CompoundTag etf$getNbtThisTick() {
      long time = this.level().getGameTime();
      if (this.etf$cachedNbt == null || time < this.etf$cachedNbtTime || time >= this.etf$cachedNbtExpiry) {
         this.etf$cachedNbtTime = time;

         try {
            this.etf$cachedNbt = this.etf$computeNbt();
            this.etf$cachedNbtExpiry = time + 1L;
         } catch (Exception e) {
            this.etf$cachedNbt = NBTProperty.INTENTIONAL_FAILURE;
            this.etf$cachedNbtExpiry = time + 100L;
            if (NBT_FAILURE_LOGGED.add(this.getType())) {
               ETFUtils2.logError(
                  "nbt property could not read the entity NBT of ["
                     + EntityType.getKey(this.getType())
                     + "], nbt rules will fail for it. Further errors for this entity type will not be logged: "
                     + e
               );
            }
         }
      }

      return this.etf$cachedNbt;
   }

   @Unique
   private CompoundTag etf$computeNbt() {
      CompoundTag tag = NbtPredicate.getEntityTagToCompare((Entity)this);
      if (!tag.contains("id")) {
         try {
            tag.putString("id", EntityType.getKey(this.getType()).toString());
         } catch (Exception var3) {
         }
      }

      return tag;
   }

   @Override
   public boolean etf$hasCustomName() {
      return this.hasCustomName();
   }

   @Override
   public Component etf$getCustomName() {
      return this.getCustomName();
   }

   @Override
   public Team etf$getScoreboardTeam() {
      return this.getTeam();
   }

   @Override
   public Iterable<ItemStack> etf$getItemsEquipped() {
      LivingEntity alive = this.etf$getLivingOrNull();
      return alive != null ? alive.getAllSlots() : null;
   }

   @Override
   public Iterable<ItemStack> etf$getHandItems() {
      LivingEntity alive = this.etf$getLivingOrNull();
      return alive != null ? alive.getHandSlots() : null;
   }

   @Override
   public Iterable<ItemStack> etf$getArmorItems() {
      LivingEntity alive = this.etf$getLivingOrNull();
      return alive != null ? alive.getArmorSlots() : null;
   }

   @Unique
   private LivingEntity etf$getLivingOrNull() {
      return this instanceof LivingEntity alive ? alive : null;
   }

   @Override
   public float etf$distanceTo(Entity entity) {
      return this.distanceTo(entity);
   }

   @Override
   public Vec3 etf$getVelocity() {
      return this.getDeltaMovement();
   }

   @Override
   public Pose etf$getPose() {
      return this.getPose();
   }

   @Override
   public boolean etf$canBeBright() {
      Object self = this;
      return self instanceof Player;
   }

   @Override
   public boolean etf$isBlockEntity() {
      return false;
   }

   @Override
   public String etf$getEntityKey() {
      return this.getType().getDescriptionId();
   }
}
