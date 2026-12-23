package noppes.npcs.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.MovementEmission;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.CustomEntities;
import noppes.npcs.EventHooks;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.constants.ParticleType;
import noppes.npcs.api.constants.PotionEffectType;
import noppes.npcs.api.entity.IProjectile;
import noppes.npcs.api.event.ProjectileEvent;
import noppes.npcs.controllers.ScriptContainer;
import noppes.npcs.entity.data.DataRanged;

public class EntityProjectile extends ThrowableProjectile {
   private static final EntityDataAccessor<Boolean> Gravity = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> Arrow = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> Is3d = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> Glows = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> Rotating = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> Sticks = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<ItemStack> ItemStackThrown = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.ITEM_STACK);
   private static final EntityDataAccessor<Integer> Velocity = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> Size = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> Particle = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.INT);
   private BlockPos tilePos = BlockPos.ZERO;
   private BlockState inBlock;
   protected boolean inGround = false;
   public int throwableShake = 0;
   public int arrowShake = 0;
   public boolean canBePickedUp = false;
   public boolean destroyedOnEntityHit = true;
   private Entity thrower;
   private EntityNPCInterface npc;
   private String throwerName = null;
   private int ticksInGround;
   public int ticksInAir = 0;
   private double accelerationX;
   private double accelerationY;
   private double accelerationZ;
   public float damage = 5.0F;
   public int punch = 0;
   public boolean accelerate = false;
   public boolean explosiveDamage = true;
   public int explosiveRadius = 0;
   public int effect = 0;
   public int duration = 5;
   public int amplify = 0;
   public int accuracy = 60;
   public EntityProjectile.IProjectileCallback callback;
   public List<ScriptContainer> scripts = new ArrayList<>();

   public EntityProjectile(EntityType type, Level par1Level) {
      super(type, par1Level);
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(ItemStackThrown, ItemStack.EMPTY);
      builder.define(Velocity, 10);
      builder.define(Size, 10);
      builder.define(Particle, 0);
      builder.define(Gravity, false);
      builder.define(Glows, false);
      builder.define(Arrow, false);
      builder.define(Is3d, false);
      builder.define(Rotating, false);
      builder.define(Sticks, false);
   }

   @OnlyIn(Dist.CLIENT)
   public boolean shouldRenderAtSqrDistance(double par1) {
      double d1 = this.getBoundingBox().getSize() * 4.0;
      d1 *= 64.0;
      return par1 < d1 * d1;
   }

   public EntityProjectile(Level level, LivingEntity limbSwingAmountEntityLiving, ItemStack item, boolean isNPC) {
      super(CustomEntities.entityProjectile, level);
      this.thrower = limbSwingAmountEntityLiving;
      if (this.thrower != null) {
         this.throwerName = this.thrower.getUUID().toString();
      }

      this.setThrownItem(item);
      this.entityData.set(Arrow, this.getItem() == Items.ARROW);
      this.moveTo(
         limbSwingAmountEntityLiving.getX(),
         limbSwingAmountEntityLiving.getY() + limbSwingAmountEntityLiving.getEyeHeight(),
         limbSwingAmountEntityLiving.getZ(),
         limbSwingAmountEntityLiving.getYRot(),
         limbSwingAmountEntityLiving.getXRot()
      );
      double posX = this.getX() - Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * 0.1F;
      double posY = this.getY() - 0.1F;
      double posZ = this.getZ() - Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * 0.1F;
      this.setPos(posX, posY, posZ);
      if (isNPC) {
         this.npc = (EntityNPCInterface)this.thrower;
         this.getStatProperties(this.npc.stats.ranged);
         this.refreshDimensions();
      }
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> para) {
      if (Size.equals(para)) {
         this.refreshDimensions();
      }
   }

   public void setThrownItem(ItemStack item) {
      this.entityData.set(ItemStackThrown, item);
   }

   public int getSize() {
      return (Integer)this.entityData.get(Size);
   }

   public EntityDimensions getDimensions(Pose pose) {
      return EntityDimensions.scalable(this.getSize() / 10.0F, this.getSize() / 10.0F);
   }

   public void shoot(double par1, double par3, double par5, float par7, float par8) {
      double f2 = Math.sqrt(par1 * par1 + par3 * par3 + par5 * par5);
      double f3 = Math.sqrt(par1 * par1 + par5 * par5);
      float yaw = (float)(Math.atan2(par1, par5) * 180.0 / Math.PI);
      float pitch = this.hasGravity() ? par7 : (float)(Math.atan2(par3, f3) * 180.0 / Math.PI);
      this.yRotO = yaw;
      this.xRotO = pitch;
      this.setYRot(yaw);
      this.setXRot(pitch);
      Vec3 m = new Vec3(
            Mth.sin(yaw / 180.0F * (float) Math.PI) * Mth.cos(pitch / 180.0F * (float) Math.PI),
            Mth.sin((pitch + 1.0F) / 180.0F * (float) Math.PI),
            Mth.cos(yaw / 180.0F * (float) Math.PI) * Mth.cos(pitch / 180.0F * (float) Math.PI)
         )
         .add(this.random.nextGaussian() * 0.0075 * par8, this.random.nextGaussian() * 0.0075 * par8, this.random.nextGaussian() * 0.0075 * par8)
         .scale(this.getSpeed());
      this.setDeltaMovement(m);
      this.accelerationX = par1 / f2 * 0.1;
      this.accelerationY = par3 / f2 * 0.1;
      this.accelerationZ = par5 / f2 * 0.1;
      this.ticksInGround = 0;
   }

   public float getAngleForXYZ(double varX, double varY, double varZ, float horiDist, boolean arc) {
      float g = (float)this.getGravity();
      float var1x = this.getSpeed() * this.getSpeed();
      float var2 = g * horiDist;
      float var3x = (float)(g * horiDist * horiDist + 2.0 * varY * var1x);
      float var4 = var1x * var1x - g * var3x;
      if (var4 < 0.0F) {
         return 30.0F;
      }

      float var6 = arc ? var1x + Mth.sqrt(var4) : var1x - Mth.sqrt(var4);
      return (float)(Math.atan2(var6, var2) * 180.0 / Math.PI);
   }

   public void shoot(float speed) {
      double varX = -Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
      double varZ = Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
      double varY = -Mth.sin(this.getXRot() / 180.0F * (float) Math.PI);
      this.shoot(varX, varY, varZ, -this.getXRot(), speed);
   }

   @OnlyIn(Dist.CLIENT)
   public void lerpTo(double par1, double par3, double par5, float par7, float par8, int par9) {
      if (!this.level().isClientSide || !this.inGround) {
         this.setPos(par1, par3, par5);
         this.setRot(par7, par8);
      }
   }

   public void tick() {
      super.baseTick();
      if (++this.tickCount % 10 == 0) {
         EventHooks.onProjectileTick(this);
      }

      Vec3 motion = this.getDeltaMovement();
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         double f = motion.horizontalDistance();
         this.setYRot((float)(Mth.atan2(motion.x, motion.z) * 180.0F / (float)Math.PI));
         this.setXRot((float)(Mth.atan2(motion.y, f) * 180.0F / (float)Math.PI));
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }

      if (this.effect == 666 && !this.inGround) {
      }

      BlockState state = this.level().getBlockState(this.tilePos);
      if ((this.isArrow() || this.sticksToWalls()) && this.tilePos != BlockPos.ZERO) {
         VoxelShape shape = state.getShape(this.level(), this.tilePos);
         if (!shape.isEmpty()) {
            AABB axisalignedbb = shape.bounds();
            if (axisalignedbb != null && axisalignedbb.contains(this.position())) {
               this.inGround = true;
            }
         }
      }

      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         if (state == this.inBlock) {
            this.ticksInGround++;
            if (this.ticksInGround == 1200) {
               this.remove(RemovalReason.DISCARDED);
            }
         } else {
            this.inGround = false;
            this.setDeltaMovement(
               this.getDeltaMovement().multiply(this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F, this.random.nextFloat() * 0.2F)
            );
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         }
      } else {
         this.ticksInAir++;
         if (this.ticksInAir == 1200) {
            this.remove(RemovalReason.DISCARDED);
         }

         Vec3 pos = this.position();
         Vec3 nextpos = pos.add(motion);
         HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHit);
         if (hitresult != null && hitresult.getType() != Type.MISS) {
            this.entityData.set(Rotating, false);
            this.onHit(hitresult);
         }

         motion = this.getDeltaMovement();
         double f1 = motion.horizontalDistance();
         this.setXRot(lerpRotation(this.xRotO, (float)(Mth.atan2(motion.y, f1) * 180.0F / (float)Math.PI)));
         this.setYRot(lerpRotation(this.yRotO, (float)(Mth.atan2(motion.x, motion.z) * 180.0F / (float)Math.PI)));
         if (this.isRotating()) {
            int spin = this.isBlock() ? 10 : 20;
            this.setXRot(this.getXRot() - spin * this.getSpeed());
         }

         float f2 = this.getMotionFactor();
         float f3 = (float)this.getGravity();
         if (this.isInWater()) {
            for (int j = 0; j < 4; j++) {
               float f4 = 0.25F;
               this.level()
                  .addParticle(
                     ParticleTypes.BUBBLE, nextpos.x - motion.x * 0.25, nextpos.y - motion.y * 0.25, nextpos.z - motion.z * 0.25, motion.x, motion.y, motion.z
                  );
            }

            f2 = 0.6F;
         }

         motion = motion.scale(f2);
         if (this.hasGravity()) {
            motion = motion.subtract(0.0, f3, 0.0);
         }

         if (this.accelerate) {
            motion = motion.add(this.accelerationX, this.accelerationY, this.accelerationZ);
         }

         if (this.level().isClientSide && (Integer)this.entityData.get(Particle) > 0) {
            this.level().addParticle(ParticleType.getMCType((Integer)this.entityData.get(Particle)), this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
         }

         this.setDeltaMovement(motion);
         this.setPos(nextpos.x, nextpos.y, nextpos.z);
         this.checkInsideBlocks();
      }
   }

   protected boolean canHit(Entity entity) {
      return super.canHitEntity(entity) && entity != this.thrower && (this.npc == null || entity != this.npc && !this.npc.isAlliedTo(entity))
         ? !(
            entity instanceof Player entityplayer
               && (entityplayer.getAbilities().invulnerable || this.thrower instanceof Player && !((Player)this.thrower).canHarmPlayer(entityplayer))
         )
         : false;
   }

   public boolean isBlock() {
      ItemStack item = this.getItemDisplay();
      return item.isEmpty() ? false : item.getItem() instanceof BlockItem;
   }

   private Item getItem() {
      ItemStack item = this.getItemDisplay();
      return item.isEmpty() ? Items.AIR : item.getItem();
   }

   protected float getMotionFactor() {
      return this.accelerate ? 0.95F : 1.0F;
   }

   protected void onHit(HitResult movingobjectposition) {
      if (!this.level().isClientSide) {
         BlockPos pos = BlockPos.ZERO;
         Entity e = null;
         ProjectileEvent.ImpactEvent event;
         if (movingobjectposition.getType() == Type.ENTITY) {
            e = ((EntityHitResult)movingobjectposition).getEntity();
            pos = e.blockPosition();
            event = new ProjectileEvent.ImpactEvent((IProjectile)NpcAPI.Instance().getIEntity(this), 0, e);
         } else {
            pos = ((BlockHitResult)movingobjectposition).getBlockPos();
            BlockState state = this.level().getBlockState(pos);
            event = new ProjectileEvent.ImpactEvent((IProjectile)NpcAPI.Instance().getIEntity(this), 1, NpcAPI.Instance().getIBlock(this.level(), pos));
         }

         if (pos == BlockPos.ZERO) {
            pos = new BlockPos((int)movingobjectposition.getLocation().x, (int)movingobjectposition.getLocation().y, (int)movingobjectposition.getLocation().z);
         }

         if (this.callback != null && this.callback.onImpact(this, pos, e)) {
            return;
         }

         EventHooks.onProjectileImpact(this, event);
      }

      if (movingobjectposition.getType() == Type.ENTITY) {
         Entity e = ((EntityHitResult)movingobjectposition).getEntity();
         float damage = this.damage;
         if (damage == 0.0F) {
            damage = 0.001F;
         }

         if (e.hurt(this.damageSources().thrown(this, this.getOwner()), damage)) {
            if (e instanceof LivingEntity entityliving) {
               if (!this.level().isClientSide && (this.isArrow() || this.sticksToWalls())) {
                  entityliving.setArrowCount(entityliving.getArrowCount() + 1);
               }

               if (this.destroyedOnEntityHit && !(e instanceof EnderMan)) {
                  this.remove(RemovalReason.DISCARDED);
               }

               if (this.effect != 0) {
                  if (this.effect != 666) {
                     entityliving.addEffect(new MobEffectInstance((Holder)PotionEffectType.getHolder(this.effect).get(), this.duration * 20, this.amplify));
                  } else {
                     entityliving.setRemainingFireTicks(this.duration * 20);
                  }
               }
            }

            if (this.isBlock()) {
               this.level().levelEvent((Player)null, 2001, e.blockPosition(), Block.getId(((BlockItem)this.getItem()).getBlock().defaultBlockState()));
            } else if (!this.isArrow() && !this.sticksToWalls()) {
               for (int i = 0; i < 8; i++) {
                  this.level()
                     .addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, this.getItemDisplay()),
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        this.random.nextGaussian() * 0.15,
                        this.random.nextGaussian() * 0.2,
                        this.random.nextGaussian() * 0.15
                     );
               }
            }

            if (this.punch > 0) {
               Vec3 m = this.getDeltaMovement();
               double f3 = m.horizontalDistance();
               if (f3 > 0.0) {
                  e.push(m.x() * this.punch * 0.6 / f3, 0.1, m.z() * this.punch * 0.6 / f3);
               }
            }
         } else if (this.hasGravity() && (this.isArrow() || this.sticksToWalls())) {
            this.setDeltaMovement(this.getDeltaMovement().scale(-0.1));
            this.setYRot(this.getYRot() + 180.0F);
            this.yRotO += 180.0F;
            this.ticksInAir = 0;
         }
      } else if (this.isArrow() || this.sticksToWalls()) {
         this.tilePos = ((BlockHitResult)movingobjectposition).getBlockPos();
         this.inBlock = this.level().getBlockState(this.tilePos);
         Vec3 m = movingobjectposition.getLocation().subtract(this.position());
         this.setDeltaMovement(m);
         Vec3 vector3d1 = m.normalize().scale(0.05F);
         this.setPosRaw(this.getX() - vector3d1.x, this.getY() - vector3d1.y, this.getZ() - vector3d1.z);
         this.inGround = true;
         this.arrowShake = 7;
         if (!this.hasGravity()) {
            this.entityData.set(Gravity, true);
         }

         if (this.inBlock != null) {
            this.inBlock.entityInside(this.level(), this.tilePos, this);
         }
      } else if (this.isBlock()) {
         this.level().levelEvent((Player)null, 2001, this.blockPosition(), Block.getId(((BlockItem)this.getItem()).getBlock().defaultBlockState()));
      } else {
         for (int i = 0; i < 8; i++) {
            this.level()
               .addParticle(
                  new ItemParticleOption(ParticleTypes.ITEM, this.getItemDisplay()),
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  this.random.nextGaussian() * 0.15,
                  this.random.nextGaussian() * 0.2,
                  this.random.nextGaussian() * 0.15
               );
         }
      }

      if (this.explosiveRadius > 0) {
         boolean terraindamage = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && this.explosiveDamage;
         this.level()
            .explode(
               (Entity)(this.getOwner() == null ? this : this.getOwner()),
               this.getX(),
               this.getY(),
               this.getZ(),
               this.explosiveRadius,
               this.effect == 666,
               terraindamage ? ExplosionInteraction.TNT : ExplosionInteraction.NONE
            );
         if (this.effect != 0) {
            AABB axisalignedbb = this.getBoundingBox().inflate(this.explosiveRadius * 2, this.explosiveRadius * 2, this.explosiveRadius * 2);
            List<LivingEntity> list1 = this.level().getEntitiesOfClass(LivingEntity.class, axisalignedbb);
            MobEffect p = PotionEffectType.getMCType(this.effect);

            for (LivingEntity entity : list1) {
               if (this.effect != 666) {
                  entity.addEffect(new MobEffectInstance(Holder.direct(p), this.duration * 20, this.amplify));
               } else {
                  entity.setRemainingFireTicks(this.duration * 20);
               }
            }

            this.level().levelEvent((Player)null, 2002, this.blockPosition(), this.getPotionColor(this.effect));
         }

         this.remove(RemovalReason.DISCARDED);
      }

      if (!this.level().isClientSide && !this.isArrow() && !this.sticksToWalls()) {
         this.remove(RemovalReason.DISCARDED);
      }
   }

   private void blockParticles() {
   }

   public void addAdditionalSaveData(CompoundTag par1CompoundTag) {
      par1CompoundTag.putShort("xTile", (short)this.tilePos.getX());
      par1CompoundTag.putShort("yTile", (short)this.tilePos.getY());
      par1CompoundTag.putShort("zTile", (short)this.tilePos.getZ());
      if (this.inBlock != null) {
         par1CompoundTag.put("inBlockState", NbtUtils.writeBlockState(this.inBlock));
      }

      par1CompoundTag.putByte("shake", (byte)this.throwableShake);
      par1CompoundTag.putBoolean("inGround", this.inGround);
      par1CompoundTag.putBoolean("isArrow", this.isArrow());
      Vec3 m = this.getDeltaMovement();
      par1CompoundTag.put("direction", this.newDoubleList(new double[]{m.x, m.y, m.z}));
      par1CompoundTag.putBoolean("canBePickedUp", this.canBePickedUp);
      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof Player) {
         this.throwerName = this.thrower.getUUID().toString();
      }

      par1CompoundTag.putString("ownerName", this.throwerName == null ? "" : this.throwerName);
      par1CompoundTag.put("Item", this.getItemDisplay().save(this.registryAccess()));
      par1CompoundTag.putFloat("damagev2", this.damage);
      par1CompoundTag.putInt("punch", this.punch);
      par1CompoundTag.putInt("size", (Integer)this.entityData.get(Size));
      par1CompoundTag.putInt("velocity", (Integer)this.entityData.get(Velocity));
      par1CompoundTag.putInt("explosiveRadius", this.explosiveRadius);
      par1CompoundTag.putInt("effectDuration", this.duration);
      par1CompoundTag.putBoolean("gravity", this.hasGravity());
      par1CompoundTag.putBoolean("accelerate", this.accelerate);
      par1CompoundTag.putBoolean("glows", (Boolean)this.entityData.get(Glows));
      par1CompoundTag.putInt("PotionEffect", this.effect);
      par1CompoundTag.putInt("trailenum", (Integer)this.entityData.get(Particle));
      par1CompoundTag.putBoolean("Render3D", (Boolean)this.entityData.get(Is3d));
      par1CompoundTag.putBoolean("Spins", (Boolean)this.entityData.get(Rotating));
      par1CompoundTag.putBoolean("Sticks", (Boolean)this.entityData.get(Sticks));
      par1CompoundTag.putInt("accuracy", this.accuracy);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      this.tilePos = new BlockPos(compound.getShort("xTile"), compound.getShort("yTile"), compound.getShort("zTile"));
      if (compound.contains("inBlockState", 10)) {
         this.inBlock = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), compound.getCompound("inBlockState"));
      }

      this.throwableShake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.entityData.set(Arrow, compound.getBoolean("isArrow"));
      this.throwerName = compound.getString("ownerName");
      this.canBePickedUp = compound.getBoolean("canBePickedUp");
      this.damage = compound.getFloat("damagev2");
      this.punch = compound.getInt("punch");
      this.explosiveRadius = compound.getInt("explosiveRadius");
      this.duration = compound.getInt("effectDuration");
      this.accelerate = compound.getBoolean("accelerate");
      this.effect = compound.getInt("PotionEffect");
      this.accuracy = compound.getInt("accuracy");
      this.entityData.set(Particle, compound.getInt("trailenum"));
      this.entityData.set(Size, compound.getInt("size"));
      this.entityData.set(Glows, compound.getBoolean("glows"));
      this.entityData.set(Velocity, compound.getInt("velocity"));
      this.entityData.set(Gravity, compound.getBoolean("gravity"));
      this.entityData.set(Is3d, compound.getBoolean("Render3D"));
      this.entityData.set(Rotating, compound.getBoolean("Spins"));
      this.entityData.set(Sticks, compound.getBoolean("Sticks"));
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }

      if (compound.contains("direction")) {
         ListTag nbttaglist = compound.getList("direction", 6);
         this.setDeltaMovement(new Vec3(nbttaglist.getDouble(0), nbttaglist.getDouble(1), nbttaglist.getDouble(2)));
      }

      CompoundTag var2 = compound.getCompound("Item");
      ItemStack item = ItemStack.parseOptional(this.registryAccess(), var2);
      if (item.isEmpty()) {
         this.discard();
      } else {
         this.entityData.set(ItemStackThrown, item);
      }
   }

   public Entity getOwner() {
      if (this.throwerName != null && !this.throwerName.isEmpty()) {
         try {
            UUID uuid = UUID.fromString(this.throwerName);
            if (this.thrower == null && uuid != null) {
               this.thrower = this.level().getPlayerByUUID(uuid);
            }
         } catch (IllegalArgumentException var2) {
         }

         return this.thrower;
      } else {
         return null;
      }
   }

   private int getPotionColor(int p) {
      switch (p) {
         case 2:
            return 32698;
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 16:
         default:
            return 0;
         case 9:
            return 32732;
         case 15:
            return 15;
         case 17:
            return 32660;
         case 18:
            return 32696;
         case 19:
            return 32660;
         case 20:
            return 32732;
      }
   }

   public void getStatProperties(DataRanged stats) {
      this.damage = stats.getStrength();
      this.punch = stats.getKnockback();
      this.accelerate = stats.getAccelerate();
      this.explosiveRadius = stats.getExplodeSize();
      this.effect = stats.getEffectType();
      this.duration = stats.getEffectTime();
      this.amplify = stats.getEffectStrength();
      this.setParticleEffect(stats.getParticle());
      this.entityData.set(Size, stats.getSize());
      this.entityData.set(Glows, stats.getGlows());
      this.setSpeed(stats.getSpeed());
      this.setHasGravity(stats.getHasGravity());
      this.setIs3D(stats.getRender3D());
      this.setRotating(stats.getSpins());
      this.setStickInWall(stats.getSticks());
   }

   public void setParticleEffect(int type) {
      this.entityData.set(Particle, type);
   }

   public void setHasGravity(boolean bo) {
      this.entityData.set(Gravity, bo);
   }

   public void setIs3D(boolean bo) {
      this.entityData.set(Is3d, bo);
   }

   public void setStickInWall(boolean bo) {
      this.entityData.set(Sticks, bo);
   }

   public ItemStack getItemDisplay() {
      return (ItemStack)this.entityData.get(ItemStackThrown);
   }

   public float getLightLevelDependentMagicValue() {
      return this.entityData.get(Glows) ? 1.0F : super.getLightLevelDependentMagicValue();
   }

   public boolean hasGravity() {
      return (Boolean)this.entityData.get(Gravity);
   }

   public void setSpeed(int speed) {
      this.entityData.set(Velocity, speed);
   }

   public float getSpeed() {
      return ((Integer)this.entityData.get(Velocity)).intValue() / 10.0F;
   }

   public boolean isArrow() {
      return (Boolean)this.entityData.get(Arrow);
   }

   public void setRotating(boolean bo) {
      this.entityData.set(Rotating, bo);
   }

   public boolean isRotating() {
      return (Boolean)this.entityData.get(Rotating);
   }

   public boolean glows() {
      return (Boolean)this.entityData.get(Glows);
   }

   public boolean is3D() {
      return (Boolean)this.entityData.get(Is3d) || this.isBlock();
   }

   public boolean sticksToWalls() {
      return this.is3D() && (Boolean)this.entityData.get(Sticks);
   }

   public void playerTouch(Player par1Player) {
      if (!this.level().isClientSide && this.canBePickedUp && this.inGround && this.arrowShake <= 0) {
         if (par1Player.getInventory().add(this.getItemDisplay())) {
            this.inGround = false;
            this.playSound(SoundEvents.ITEM_PICKUP, 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            par1Player.take(this, 1);
            this.discard();
         }
      }
   }

   protected MovementEmission getMovementEmission() {
      return MovementEmission.NONE;
   }

   public Component getDisplayName() {
      return !this.getItemDisplay().isEmpty() ? this.getItemDisplay().getDisplayName() : super.getDisplayName();
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      Entity entity = this.getOwner();
      return new ClientboundAddEntityPacket(this, serverEntity, entity == null ? 0 : entity.getId());
   }

   public interface IProjectileCallback {
      boolean onImpact(EntityProjectile var1, BlockPos var2, Entity var3);
   }
}
