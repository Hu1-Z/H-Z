package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeekInfo
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.projectile.DestroyableProjectile
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.ai.TowerAI
import com.atsuishio.superbwarfare.entity.vehicle.ai.TowerAI.ThreatConfig
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.VectorTool
import java.util.Locale
import java.util.Optional
import java.util.UUID
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.OldUsersConverter
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.scores.PlayerTeam
import org.jetbrains.annotations.NotNull
import org.joml.Math

public open class AutoAimableEntity(type: EntityType<*>, world: Level) : VehicleEntity(type, world), OwnableEntity {
   public open var changeTargetTimer: Int
      internal final set

   public open val towerAI: TowerAI
      public open get() {
         return this.towerAI$delegate.getValue() as TowerAI
      }


   init {
      this.noCulling = true
      this.towerAI$delegate = LazyKt.lazy({ 
         TowerAI(`this$0`)
      })
   }

   public open var targetUUID: String
      public open get() {
         return EntityUtilKt.getValue(TARGET_UUID, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(TARGET_UUID, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getTargetUUID$delegate`(var0: AutoAimableEntity) {
      TARGET_UUID
   }

   public open var optionalOwnerUUID: Optional<UUID>
      public open get() {
         return EntityUtilKt.getValue(OWNER_UUID, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(OWNER_UUID, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getOptionalOwnerUUID$delegate`(var0: AutoAimableEntity) {
      OWNER_UUID
   }

   public open var active: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(ACTIVE, this, $$delegatedProperties[2])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(ACTIVE, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getActive$delegate`(var0: AutoAimableEntity) {
      ACTIVE
   }

   public open val threatConfig: ThreatConfig
      public open get() {
         return TowerAI.ThreatConfig(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 511, null)
      }


   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (player.isCrouching() && !this.isWreck() && !this.getLocked() && !player.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR)) {
         if (this.optionalOwnerUUID.isEmpty()) {
            this.setOwnerUUID(player.getUUID())
         }

         if (this.getOwner() === player) {
            this.active = !this.active
            if (player is ServerPlayer) {
               player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
            }

            val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
            return var10000
         } else {
            return InteractionResult.PASS
         }
      } else {
         this.targetUUID = ""
         return super.interact(player, hand)
      }
   }

   public override fun onCrowbarInteract(stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (player.isShiftKeyDown() && !this.isWreck()) {
         if (this.getOwnerUUID() != null && !(player.getUUID() == this.getOwnerUUID())) {
            return null
         } else if (player.level().isClientSide) {
            return null
         } else {
            val container: ItemStack = ContainerBlockItem.Companion.createInstance(this)
            if (!player.addItem(container)) {
               player.drop(container, false)
            }

            this.remove(RemovalReason.DISCARDED)
            this.discard()
            return InteractionResult.SUCCESS
         }
      } else {
         return null
      }
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(TARGET_UUID, "")
      builder.define(OWNER_UUID, Optional.empty())
      builder.define(ACTIVE, false)
   }

   public open fun setOwnerUUID(pUuid: UUID?) {
      val var10001: Optional = Optional.ofNullable(pUuid)
      this.optionalOwnerUUID = var10001
   }

   public open fun getOwnerUUID(): UUID? {
      return this.optionalOwnerUUID.orElse(null)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("Active", this.active)
      if (this.optionalOwnerUUID.isPresent()) {
         compound.putUUID("Owner", this.optionalOwnerUUID.get())
      }
   }

   protected override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.active = compound.getBoolean("Active")
      val var9: UUID
      if (compound.hasUUID("Owner")) {
         var9 = compound.getUUID("Owner")
      } else {
         val s: java.lang.String = compound.getString("Owner")
         val server: MinecraftServer = this.getServer()
         val var10000: UUID
         if (server == null) {
            var var5: UUID
            try {
               var5 = UUID.fromString(s)
            } catch (var8: Exception) {
               var5 = null
            }

            var10000 = var5
         } else {
            var10000 = OldUsersConverter.convertMobOwnerIfNecessary(server, s)
         }

         var9 = var10000
      }

      if (var9 != null) {
         try {
            this.setOwnerUUID(var9)
         } catch (var7: java.lang.Throwable) {
         }
      }
   }

   public override fun baseTick() {
      super.baseTick()
      this.autoAim()
      val var10000: LivingEntity = this.getOwner()
      val pTeam: PlayerTeam = if (var10000 != null) var10000.getTeam() else null
      if (pTeam != null && this.level() is ServerLevel) {
         this.level().getScoreboard().addPlayerToTeam(this.getStringUUID(), pTeam)
      }
   }

   public open fun autoAim() {
      if (!this.isWreck()) {
         if (this.getFirstPassenger() == null && this.active) {
            val var10000: GunData = this.getGunData("Main")
            if (var10000 != null) {
               val var24: SeekInfo = this.data().compute().seekInfo
               if (var24 != null) {
                  val maxSeekRange: Double = var24.maxSeekRange
                  val minSeekRange: Double = var24.minSeekRange
                  val changeTargetTime: Int = var24.changeTargetTime
                  val seekIterative: Int = Math.max(1, var24.seekIterative)
                  val minTargetSize: Double = var24.minTargetSize
                  if (this.getEnergy() >= var24.seekEnergyCost) {
                     val var25: java.lang.String = StringsKt.trim((var10000.get(GunProp.PROJECTILE) as ProjectileInfo).itemId)
                        .toString()
                        .toLowerCase(Locale.ROOT)
                        val rpm: Int = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm("Main") / (float)60))
                     if (var25 == "ray" && this.getChargeProgress() < 1.0F && this.getEnergy() > var10000.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
                        this.setChargeProgress(Mth.clamp(this.getChargeProgress() + 1.0F / (float)rpm, 0.0F, 1.0F))
                     }

                     val var23: Vec3 = this.getShootPos("Main", 1.0F)
                     if (!this.towerAI.tracker.validateCurrentTarget(var23) || this.targetUUID.length() == 0) {
                        this.towerAI.tracker
                           .acquireTarget(
                              var23,
                              (double)this.getTurretMinPitch(),
                              (double)this.getTurretMaxPitch(),
                              minSeekRange,
                              maxSeekRange,
                              minTargetSize,
                              seekIterative
                           )
                        } else if (this.tickCount % seekIterative == 0) {
                        this.towerAI.tracker
                           .acquireTarget(
                              var23,
                              (double)this.getTurretMinPitch(),
                              (double)this.getTurretMaxPitch(),
                              minSeekRange,
                              maxSeekRange,
                              minTargetSize,
                              seekIterative
                           )
                        }

                     val var26: Level = this.level()
                     val target: Entity = EntityFindUtil.findEntity(var26, this.targetUUID)
                     if (target == null || !target.isAlive()) {
                        this.targetUUID = ""
                     } else if (!SeekTool.NOT_IN_SMOKE.test(target)) {
                        this.targetUUID = ""
                     } else {
                        val targetVehicle: Entity = target.getVehicle()
                        if (targetVehicle != null) {
                           val var10001: java.lang.String = targetVehicle.getStringUUID()
                           this.targetUUID = var10001
                        }

                        val targetPos: Vec3 = target.getBoundingBox().getCenter()
                        val targetVel: Vec3 = target.getDeltaMovement()
                        val var27: Vec3
                        if (var25 == "ray") {
                           var27 = var23.vectorTo(targetPos).normalize()
                        } else {
                           val var10002: Vec3 = targetVel.scale(1.1 + (double)(this.random.nextFloat() * 0.2F))
                           var27 = RangeTool.calculateFiringSolution(
                              var23, targetPos, var10002, (double)this.getProjectileVelocity("Main"), (double)this.getProjectileGravity("Main")
                           )
                        }

                        if (this.getLaserScale() == 0.0F) {
                           this.turretAutoAimFromVector(var27)
                           if (VectorTool.calculateAngle(this.getShootVec("Main", 1.0F), var27) < 1.0) {
                              if (!this.checkNoClip(target, var23) || var10000.overHeat.get()) {
                                 this.towerAI.tracker.clearTarget()
                              } else if (this.level() is ServerLevel) {
                                 if (var25 == "ray" && this.getChargeProgress() == 1.0F) {
                                    this.rayShoot(this.getOwner(), target, var10000)
                                    this.changeTargetTimer = 0
                                 } else if (this.getAmmoCount("Main") > 0 && this.tickCount % rpm == 0) {
                                    this.vehicleShoot(this.getOwner(), "Main", targetPos)
                                    this.changeTargetTimer = 0
                                 }
                              }
                           }
                        }

                        if (this.changeTargetTimer > changeTargetTime) {
                           this.towerAI.tracker.clearTarget()
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Deprecated(message = "Use TowerAI.TeamResolver.isHostile() instead", replaceWith = @ReplaceWith(expression = "TowerAI.TeamResolver.isHostile(this, entity)", imports = []))
   public open fun basicEnemyFilter(entity: Entity): Boolean {
      return TowerAI.TeamResolver.isHostile(this, entity)
   }

   @Deprecated(message = "Use TowerAI.TeamResolver.isHostileProjectile() instead", replaceWith = @ReplaceWith(expression = "TowerAI.TeamResolver.isHostileProjectile(this, projectile)", imports = []))
   public open fun basicEnemyProjectileFilter(projectile: Projectile): Boolean {
      return TowerAI.TeamResolver.isHostileProjectile(this, projectile)
   }

   @Deprecated(message = "Use TowerAI.TargetValidator.isValidProjectileTarget() instead", replaceWith = @ReplaceWith(expression = "TowerAI.TargetValidator.isValidProjectileTarget(this, target as Projectile, pos)", imports = []))
   public open fun isThreateningEntity(target: Entity, size: Double, pos: Vec3): Boolean {
      return target !is SmallCannonShellEntity
         && !target.onGround()
         && target is Projectile
         && ((target as Projectile).getBbWidth() >= size || (target as Projectile).getBbHeight() >= size)
         && this.checkNoClip(target, pos)
         && this.basicEnemyProjectileFilter(target as Projectile)
      }

   public open fun checkNoClip(target: Entity, pos: Vec3): Boolean {
      return this.level().clip(ClipContext(pos, target.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.ANY, this)).getType() != Type.BLOCK
   }

   public open fun rayShoot(living: LivingEntity?, target: Entity, gunData: GunData) {
      val var10000: Level = this.level()
      val serverLevel: ServerLevel = var10000 as ServerLevel
      var var10001: SimpleParticleType = ParticleTypes.END_ROD
      ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, target.getX(), target.getEyeY(), target.getZ(), 12, 0.0, 0.0, 0.0, 0.05, true)
      var10001 = ParticleTypes.LAVA
      ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, target.getX(), target.getEyeY(), target.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true)
      val pos: Vec3 = target.getBoundingBox().getCenter()
      this.setLaserLength((float)this.getShootPos("Main", 1.0F).distanceTo(pos))
      val var7: RegistryAccess = this.level().registryAccess()
      DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserStaticDamage(var7, this, living as Entity), (float)gunData.get(GunProp.DAMAGE).doubleValue())
      target.invulnerableTime = 0
      if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
         this.findNearEntity(pos, gunData, living as Entity)
      }

      if (Math.random() < 0.25 && target is LivingEntity) {
         (target as LivingEntity).setRemainingFireTicks(40)
      }

      if (target is Projectile && target !is DestroyableProjectile) {
         this.causeAirExplode(pos)
         target.discard()
      }

      if (!target.isAlive()) {
         this.targetUUID = ""
      }

      this.setLaserScale((float)gunData.get(GunProp.SHOOT_ANIMATION_TIME).intValue())
      this.setChargeProgress(0.0F)
      this.playShootSound3p(living, "Main")
      this.consumeEnergy(gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
   }

   public fun findNearEntity(vec: Vec3, gunData: GunData, shooter: Entity?) {
      val var6: Level = this.level()
      val var10000: ServerLevel = var6 as? ServerLevel
      if ((var6 as? ServerLevel) != null) {
         val serverLevel: ServerLevel = var10000
         val aoeDamage: Double = gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue()
         val range: Double = gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue()

         for (e in SeekTool.Builder(this, false, 2, null).withinRange(vec, range).notItsVehicle().baseFilter().noVehicle().notFriendly().isNotMyOwner().build()) {
            val dis: Double = vec.distanceTo(e.getEyePosition())

            // $VF: Unable to resugar Kotlin loop from Java for loop
            var i: Float = 0.0F
            while (true) {
               if (i < dis) break
               val pos: Vec3 = vec.add(vec.vectorTo(e.getEyePosition()).normalize().scale((double)i))
               val var10001: SimpleParticleType = ParticleTypes.END_ROD
               ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true)

               i += 0.1F
            }

            val var18: SimpleParticleType = ParticleTypes.LAVA
            ParticleTool.sendParticle(serverLevel, var18 as ParticleOptions, e.getX(), e.getEyeY(), e.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true)
            val var19: RegistryAccess = this.level().registryAccess()
            DamageHandlerKt.forceHurt(
               e, ModDamageTypes.causeLaserDamage(var19, this, shooter), (float)(aoeDamage - Mth.clamp(dis / range, 0.0, 0.75) * aoeDamage)
            )
            if (shooter is ServerPlayer) {
               (shooter as ServerPlayer)
                  .connection
                  .send(
                     ClientboundSoundPacket(
                        Holder.direct(ModSounds.INDICATION.get()),
                        SoundSource.PLAYERS,
                        (shooter as ServerPlayer).getX(),
                        (shooter as ServerPlayer).getY(),
                        (shooter as ServerPlayer).getZ(),
                        1.0F,
                        1.0F,
                        (shooter as ServerPlayer).level().random.nextLong()
                     ) as Packet
                  )
                  MinecraftUtil.sendPacket(shooter as Player, ClientIndicatorMessage(0, 5))
            }
         }
      }
   }

   private fun causeLaserExplode(vec3: Vec3, gunData: GunData, living: Entity?) {
      this.createCustomExplosion()
         .damage((float)gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue())
         .radius((float)gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue())
         .attacker(living)
         .position(vec3)
         .explode()
      }

   private fun causeAirExplode(vec3: Vec3) {
      this.createCustomExplosion().damage(5.0F).radius(1.0F).keepBlock().attacker(this.getOwner() as Entity).position(vec3).explode()
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.BOOLEAN)
      ACTIVE = var10000
      var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(AutoAimableEntity.class, EntityDataSerializers.STRING)
      TARGET_UUID = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val ACTIVE: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val OWNER_UUID: EntityDataAccessor<Optional<UUID>>

      @JvmField
      @NotNull
      public final val TARGET_UUID: EntityDataAccessor<String>

      public fun canAim(pos: Vec3, target: Entity, minAngle: Double, maxAngle: Double): Boolean {
         val toVec: Vec3 = pos.vectorTo(target.getBoundingBox().getCenter()).normalize()
         val targetAngle: Double = VehicleVecUtils.getXRotFromVector(toVec)
         return minAngle < targetAngle && targetAngle < maxAngle
      }
   }
}
