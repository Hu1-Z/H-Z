package net.mehvahdjukaar.supplementaries.common.entities;

import com.google.common.base.Suppliers;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.entity.ImprovedProjectileEntity;
import net.mehvahdjukaar.moonlight.api.entity.ParticleTrailEmitter;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.FakePlayerManager;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.TntBehavior;
import net.mehvahdjukaar.supplementaries.common.items.BombItem;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModDamageSources;
import net.mehvahdjukaar.supplementaries.reg.ModEnchantments;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SlingshotProjectileEntity extends ImprovedProjectileEntity {
   protected static final int MAX_AGE = 700;
   private static final EntityDataAccessor<Byte> LOYALTY = SynchedEntityData.defineId(SlingshotProjectileEntity.class, EntityDataSerializers.BYTE);
   private final ParticleTrailEmitter trailEmitter = ParticleTrailEmitter.builder().spacing(3.0).maxParticlesPerTick(5).build();
   private final Supplier<Integer> lightEmission = Suppliers.memoize(() -> {
      if (this.getItem().getItem() instanceof BlockItem blockItem) {
         Block b = blockItem.getBlock();
         return b.defaultBlockState().getLightEmission();
      } else {
         return 0;
      }
   });
   private float xRotInc;
   private float yRotInc;

   public SlingshotProjectileEntity(Level world, ItemStack item, ItemStack throwerStack, @Nullable LivingEntity thrower) {
      this(world, item, throwerStack);
      if (thrower != null) {
         this.setPos(thrower.getX(), thrower.getEyeY() - 0.1, thrower.getZ());
         this.setOwner(thrower);
      }
   }

   public SlingshotProjectileEntity(Level world, ItemStack item, ItemStack throwerStack) {
      super(ModEntities.SLINGSHOT_PROJECTILE.get(), world);
      this.maxAge = 700;
      this.setItem(item);
      this.setLoyalty(this.getLoyaltyFromItem(item));
      this.setNoGravity(EnchantmentHelper.has(throwerStack, ModEnchantments.PROJECTILE_NO_GRAVITY.get()));
      this.yRotInc = (this.random.nextBoolean() ? 1 : -1) * (float)(4.0 * this.random.nextGaussian() + 7.0);
      this.xRotInc = (this.random.nextBoolean() ? 1 : -1) * (float)(4.0 * this.random.nextGaussian() + 7.0);
      this.setXRot(this.random.nextFloat() * 360.0F);
      this.setYRot(this.random.nextFloat() * 360.0F);
      this.xRotO = this.getXRot();
      this.yRotO = this.getYRot();
      this.maxStuckTime = 0;
   }

   public SlingshotProjectileEntity(EntityType<SlingshotProjectileEntity> type, Level world) {
      super(type, world);
      this.maxAge = 700;
      this.maxStuckTime = 0;
   }

   private byte getLoyaltyFromItem(ItemStack itemStack) {
      return this.level() instanceof ServerLevel serverLevel
         ? (byte)Mth.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, itemStack, this), 0, 127)
         : 0;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return PlatHelper.getEntitySpawnPacket(this, serverEntity);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(LOYALTY, (byte)0);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setLoyalty(tag.getByte("Loyalty"));
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putByte("Loyalty", this.getLoyalty());
   }

   public byte getLoyalty() {
      return (Byte)this.entityData.get(LOYALTY);
   }

   private void setLoyalty(byte loyalty) {
      this.entityData.set(LOYALTY, loyalty);
   }

   protected Item getDefaultItem() {
      return Items.STONE;
   }

   protected void onHitEntity(EntityHitResult entityRayTraceResult) {
      super.onHitEntity(entityRayTraceResult);
      ItemStack stack = this.getItem();
      if (!this.tryDeployingProjectiles() && entityRayTraceResult.getEntity() instanceof EnderMan enderman && stack.getItem() instanceof BlockItem bi) {
         Block block = bi.getBlock();
         if ((block.builtInRegistryHolder().is(BlockTags.ENDERMAN_HOLDABLE) || CommonConfigs.Tools.UNRESTRICTED_SLINGSHOT.get())
            && enderman.getCarriedBlock() == null) {
            enderman.setCarriedBlock(block.defaultBlockState());
            this.remove(RemovalReason.DISCARDED);
         }
      }

      if (stack.is(ModTags.SLINGSHOT_DAMAGEABLE)) {
         float speed = (float)this.getDeltaMovement().length();
         double baseDamage = CommonConfigs.Tools.SLINGSHOT_DAMAGEABLE_DAMAGE.get();
         int damage = Mth.ceil(Mth.clamp(speed * baseDamage, 0.0, 2.147483647E9));
         entityRayTraceResult.getEntity().hurt(ModDamageSources.slingshot(this.level(), this, this.getOwner()), damage);
         this.kill();
      }
   }

   protected void onHitBlock(BlockHitResult hit) {
      super.onHitBlock(hit);
      Level level = this.level();
      ItemStack stack = this.getItem();
      Item item = stack.getItem();
      Player player;
      if (this.getOwner() instanceof Player p) {
         player = p;
      } else {
         player = FakePlayerManager.getDefault(this, this);
      }

      ItemStack oldItemInHand = player.getItemInHand(InteractionHand.MAIN_HAND);
      player.setItemInHand(InteractionHand.MAIN_HAND, stack);
      boolean success = this.tryDeployingProjectiles();
      if (!success && item instanceof DispensibleContainerItem dc && item.hasCraftingRemainingItem()) {
         Item craftingRemainingItem = stack.getItem().getCraftingRemainingItem();
         SuppPlatformStuff.dispenseContent(dc, stack, hit, level, player);
         dc.checkExtraContent(player, level, stack, hit.getBlockPos());
         if (craftingRemainingItem != null) {
            player.setItemInHand(InteractionHand.MAIN_HAND, craftingRemainingItem.getDefaultInstance());
         } else {
            success = true;
         }
      }

      if (!success) {
         BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
         success = ItemsUtil.place(item, context).consumesAction();
         if (success && CommonConfigs.Functional.CANNON_EXPLODE_TNT.get() == CommonConfigs.TNTMode.IGNITE_ON_IMPACT && level instanceof ServerLevel sl) {
            BlockPos pos = context.getClickedPos();
            BlockState placed = level.getBlockState(pos);
            TntBehavior.igniteTntHack(placed, sl, pos);
            level.removeBlock(pos, false);
         }

         this.isStuck = true;
      }

      ItemStack returnedItem = player.getItemInHand(InteractionHand.MAIN_HAND);
      this.setItem(returnedItem);
      player.setItemInHand(InteractionHand.MAIN_HAND, oldItemInHand);
      if (success) {
         if (returnedItem != stack) {
            this.dropMyItemOnGround();
         }

         this.remove(RemovalReason.DISCARDED);
      }
   }

   private boolean tryDeployingProjectiles() {
      if (this.getOwner() instanceof LivingEntity le) {
         Projectile ent = null;
         Item item = this.getItem().getItem();
         Level level = this.level();
         if (item instanceof ThrowablePotionItem) {
            ThrownPotion p = new ThrownPotion(level, le);
            p.setPos(this.getX(), this.getY(), this.getZ());
            p.setItem(this.getItem());
            ent = p;
         } else if (item == Items.FIRE_CHARGE) {
            SmallFireball p = new SmallFireball(level, le, Vec3.ZERO);
            p.setPos(this.getX(), this.getY(), this.getZ());
            p.setItem(this.getItem());
            ent = p;
         } else if (item instanceof SnowballItem) {
            Snowball s = new Snowball(level, le);
            s.setPos(this.getX(), this.getY(), this.getZ());
            s.setItem(this.getItem());
            ent = s;
         } else if (item instanceof BombItem bi) {
            BombEntity s = new BombEntity(level, le, bi.getType());
            s.setPos(this.getX(), this.getY(), this.getZ());
            s.setItem(this.getItem());
            ent = s;
         } else if (item instanceof EnderpearlItem) {
            ThrownEnderpearl s = new ThrownEnderpearl(level, le);
            s.setPos(this.getX(), this.getY(), this.getZ());
            s.setItem(this.getItem());
            ent = s;
         }

         if (ent != null) {
            level.addFreshEntity(ent);
            ent.tick();
            return true;
         }
      }

      return false;
   }

   public void tick() {
      if (this.isNoPhysics()) {
         int loyaltyLevel = this.getLoyalty();
         Entity owner = this.getOwner();
         if (loyaltyLevel > 0 && this.isAcceptableReturnOwner(owner)) {
            Vec3 force = new Vec3(owner.getX() - this.getX(), owner.getEyeY() - this.getY(), owner.getZ() - this.getZ());
            this.setPosRaw(this.getX(), this.getY() + force.y * 0.015 * loyaltyLevel, this.getZ());
            if (this.level().isClientSide) {
               this.yOld = this.getY();
            }

            double d0 = 0.05 * loyaltyLevel;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(force.normalize().scale(d0)));
         }
      }

      super.tick();
   }

   private boolean isAcceptableReturnOwner(Entity owner) {
      return owner != null && owner.isAlive() ? !(owner instanceof ServerPlayer) || !owner.isSpectator() : false;
   }

   public void playerTouch(Player playerEntity) {
      if (!this.level().isClientSide && this.hasLeftOwner() && (this.isNoPhysics() || this.isStuck)) {
         boolean success = playerEntity.getAbilities().instabuild || playerEntity.getInventory().add(this.getItem());
         Level level = this.level();
         if (!success) {
            this.dropMyItemOnGround();
         } else {
            level.playSound(
               null, playerEntity, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 1.4F + 2.0F
            );
         }

         this.remove(RemovalReason.DISCARDED);
      }
   }

   public boolean hasReachedEndOfLife() {
      return this.isNoGravity() && this.getDeltaMovement().lengthSqr() < 0.005 ? true : super.hasReachedEndOfLife();
   }

   public void reachedEndOfLife() {
      if (this.getLoyalty() != 0 && this.isAcceptableReturnOwner(this.getOwner())) {
         this.setNoPhysics(true);
         this.stuckTime = 0;
      } else {
         this.dropMyItemOnGround();
         super.reachedEndOfLife();
      }
   }

   private void dropMyItemOnGround() {
      this.spawnAtLocation(this.getItem(), 0.1F);
   }

   protected void updateRotation() {
      if (!this.isNoGravity()) {
         this.xRotO = this.getXRot();
         this.yRotO = this.getYRot();
         this.setXRot(this.getXRot() + this.xRotInc);
         this.setYRot(this.getYRot() + this.yRotInc);
      } else {
         super.updateRotation();
      }
   }

   public void spawnTrailParticles() {
      super.spawnTrailParticles();
      if (!this.isNoPhysics()) {
         double speed = this.getDeltaMovement().length();
         if (this.tickCount > 1 && speed * this.tickCount > 1.5) {
            if (this.isNoGravity()) {
               Vec3 rot = new Vec3(0.325, 0.0, 0.0).yRot(this.tickCount * 0.32F);
               Vec3 movement = this.getDeltaMovement();
               Vec3 offset = MthUtils.changeBasisN(movement, rot);
               double px = this.getX() + offset.x;
               double py = this.getEyeY() + offset.y;
               double pz = this.getZ() + offset.z;
               movement = movement.scale(0.25);
               this.level().addParticle((ParticleOptions)ModParticles.STASIS_PARTICLE.get(), px, py, pz, movement.x, movement.y, movement.z);
            } else {
               this.trailEmitter
                  .tick(this, (p, v) -> this.level().addParticle((ParticleOptions)ModParticles.SLINGSHOT_PARTICLE.get(), p.x, p.y, p.z, 0.0, 0.01, 0.0));
            }
         }
      }
   }

   protected float getInertia() {
      return this.isNoGravity() ? (float)CommonConfigs.Tools.SLINGSHOT_DECELERATION.get().doubleValue() : super.getInertia();
   }

   public int getLightEmission() {
      return this.lightEmission.get();
   }
}
