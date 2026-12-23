package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Objects
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.AreaEffectCloud
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nMortarShellEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MortarShellEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/MortarShellEntity\n+ 2 _Sequences.kt\nkotlin/sequences/SequencesKt___SequencesKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,308:1\n1321#2,2:309\n1869#3,2:311\n*S KotlinDebug\n*F\n+ 1 MortarShellEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/MortarShellEntity\n*L\n200#1:309,2\n288#1:311,2\n*E\n"])
public open class MortarShellEntity : FastThrowableProjectile, BasicGeoProjectileEntity {
   private final var type: com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity.Type? = MortarShellEntity.Type.NORMAL
   private final var smokeCount: Int = 12
   private final var potion: Potion? = Potions.WATER.value() as Potion

   public final var red: Float = 1.0F
      private set

   public final var green: Float = 1.0F
      private set

   public final var blue: Float = 1.0F
      private set

   public constructor(type: EntityType<out MortarShellEntity>, level: Level) : super(type, level) {
      this.setDamageValue(60.0F)
      this.setExplosionDamageValue(100.0F)
      this.setExplosionRadiusValue(8.0F)
      this.setGravityValue(0.13F)
   }

   public constructor(type: EntityType<out MortarShellEntity>, x: Double, y: Double, z: Double, level: Level, gravity: Float) : super(type, x, y, z, level) {
      this.setDamageValue(60.0F)
      this.setExplosionDamageValue(100.0F)
      this.setExplosionRadiusValue(8.0F)
      this.setGravityValue(0.13F)
      this.setGravityValue(gravity)
   }

   public constructor(entity: LivingEntity?, level: Level, damage: Float, explosionDamage: Float, explosionRadius: Float)  {
      val var10001: Any = ModEntities.MORTAR_SHELL.get()
      super(var10001 as EntityType<out ThrowableItemProjectile>, entity as Entity, level)
      this.type = MortarShellEntity.Type.NORMAL
      this.smokeCount = 12
      this.potion = Potions.WATER.value() as Potion
      this.red = 1.0F
      this.green = 1.0F
      this.blue = 1.0F
      this.setDamageValue(60.0F)
      this.setExplosionDamageValue(100.0F)
      this.setExplosionRadiusValue(8.0F)
      this.setGravityValue(0.13F)
      this.setDamageValue(damage)
      this.setExplosionDamageValue(explosionDamage)
      this.setExplosionRadiusValue(explosionRadius)
      this.setGravityValue(0.13F)
   }

   public override fun setRGB(rgb: FloatArray) {
      this.red = rgb[0] / 255.0F
      this.green = rgb[1] / 255.0F
      this.blue = rgb[2] / 255.0F
   }

   public fun setEffectsFromItem(stack: ItemStack) {
      if (stack.is(ModItems.POTION_MORTAR_SHELL.get() as Item)) {
         val potionContents: PotionContents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY) as PotionContents
         this.potion = potionContents.potion().orElseGet({ 
            Potions.WATER
         }).value() as Potion

         for (instance in potionContents.getAllEffects()) {
            this.getEffectsValue().add(MobEffectInstance(instance))
         }
      } else {
         this.potion = Potions.WATER.value() as Potion
         this.getEffectsValue().clear()
      }
   }

   public open fun setType(type: com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity.Type?) {
      this.type = type
      if (type === MortarShellEntity.Type.SMOKE) {
         this.setDamageValue(this.getDamageValue() / 10.0F)
         this.setExplosionDamageValue(this.getExplosionDamageValue() / 10.0F)
      }
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.MORTAR_SHELL.get()
      return var10000 as Item
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      if (!(this.potion == Potions.WATER.value()) && this.potion != null) {
         val var10002: Registry = BuiltInRegistries.POTION
         val var10003: Potion = this.potion
         compound.putString("Potion", java.lang.String.valueOf(Objects.requireNonNullElse(var10002.getKey(var10003), "empty")))
      }

      compound.putFloat("RColor", this.red)
      compound.putFloat("GColor", this.green)
      compound.putFloat("BColor", this.blue)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("Potion", 8)) {
         this.potion = BuiltInRegistries.POTION.get(ResourceLocation.parse(compound.getString("Potion"))) as Potion
      }

      if (compound.contains("RColor")) {
         this.red = compound.getFloat("RColor")
      }

      if (compound.contains("GColor")) {
         this.green = compound.getFloat("GColor")
      }

      if (compound.contains("BColor")) {
         this.blue = compound.getFloat("BColor")
      }
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (this.tickCount > 1) {
         if (this.getOwner() != null) {
            if (!this.level().isClientSide()) {
               when (if (this.type == null) -1 else MortarShellEntity.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
                  1 -> {
                     val var10001: Vec3 = result.getLocation()
                     val var10002: Entity = this.getOwner()
                     this.causeWPEffect(var10001, var10002)
                  }
                  2 -> this.releaseSmoke()
                  else -> {}
               }

               val var2: Vec3 = result.getLocation()
               this.causeExplode(var2)
               val var3: Level = this.level()
               val var4: Vec3 = result.getLocation()
               this.createAreaCloud(var3, var4)
            }

            this.discard()
         }
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      if (!this.level().isClientSide() && this.getOwner() != null) {
         when (if (this.type == null) -1 else MortarShellEntity.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
            1 -> {
               val var10001: Vec3 = result.getLocation()
               val var10002: Entity = this.getOwner()
               this.causeWPEffect(var10001, var10002)
            }
            2 -> this.releaseSmoke()
            else -> {}
         }
      }

      if (!this.level().isClientSide() && this.tickCount > 1) {
         val var2: Vec3 = result.getLocation()
         this.causeExplode(var2)
         val var3: Level = this.level()
         val var4: Vec3 = this.position()
         this.createAreaCloud(var3, var4)
      }

      this.discard()
   }

   public open fun causeWPEffect(pos: Vec3, shooter: Entity) {
      if (this.level() is ServerLevel) {
         for (`element$iv` in SequencesKt.filter(
            CollectionsKt.asSequence(
               SeekTool.Builder(shooter, false, 2, null)
                  .withinRange(pos, (double)this.getExplosionRadiusValue())
                  .notItsVehicle()
                  .baseFilter()
                  .noVehicle()
                  .build()
            ),
            { it: Entity ->
               it is LivingEntity && (it !is Player || !(it as Player).isCreative())
            }
         )) {
            val it: Entity = `element$iv` as Entity
            val dis: Double = pos.distanceTo((`element$iv` as Entity).position())
            if (this.checkNoClip(it, pos)) {
               (it as LivingEntity)
                  .addEffect(
                     MobEffectInstance(
                        ModMobEffects.PHOSPHORUS_FIRE, (int)((double)300 - (double)30 * dis), (int)Math.max((double)this.getExplosionRadiusValue() - dis, 0.0)
                     ),
                     this.getOwner()
                  )
               }
         }
      }
   }

   public open fun releaseSmoke() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val vec3: Vec3 = Vec3(1.0, 0.05, 0.0)
         var i: Int = 0

         for (var4 in this.smokeCount..i) {
            val var10002: Any = ModEntities.SMOKE_DECOY.get()
            val decoy: SmokeDecoyEntity = SmokeDecoyEntity(var10002 as EntityType<out SmokeDecoyEntity>, level, true).setColor(this.red, this.green, this.blue)
            decoy.setPos(this.getX(), this.getY() + (double)this.getBbHeight(), this.getZ())
            val var10001: Entity = this as Entity
            val var6: Vec3 = vec3.yRot((float)i * (360.0F / (float)this.smokeCount) * (float) (Math.PI / 180.0))
            decoy.decoyShoot(var10001, var6, 2.0F, 5.0F)
            (level as ServerLevel).addFreshEntity(decoy)
         }
      }
   }

   public override fun forceLoadChunk(): Boolean {
      return true
   }

   public override fun tick() {
      val level: Level = this.level()
      if (this.tickCount > this.getLife() && level is ServerLevel) {
         val var10002: Vec3 = this.position()
         this.createAreaCloud(level, var10002)
      }

      super.tick()
      if (this.getDeltaMovement().lengthSqr() > 25.0) {
         this.mediumTrail()
      }

      if (this.type === MortarShellEntity.Type.WP
         && this.level()
            .clip(ClipContext(this.position(), this.position().add(this.getDeltaMovement().scale(8.0)), Block.VISUAL, Fluid.ANY, this as Entity))
            .getType() === net.minecraft.world.phys.HitResult.Type.BLOCK) {
         this.releaseWp(this.getOwner())
      }
   }

   private fun releaseWp(shooter: Entity?) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val var10001: Vec3 = this.position()
         ParticleTool.spawnMediumExplosionParticles(level, var10001)
         val var3: Byte = 31

         repeat(var3) { var4 ->
            val whitePhosphorusProjectileEntity: WhitePhosphorusProjectileEntity = WhitePhosphorusProjectileEntity(shooter, level)
            whitePhosphorusProjectileEntity.setPos(this.position().x, this.position().y, this.position().z)
            whitePhosphorusProjectileEntity.shoot(
               this.getDeltaMovement().x,
               this.getDeltaMovement().y,
               this.getDeltaMovement().z,
               (float)((double)(this.random.nextFloat() * 0.05F) + (double)0.1F * this.getDeltaMovement().length()),
               35.0F
            )
            (level as ServerLevel).addFreshEntity(whitePhosphorusProjectileEntity as Entity)
         }

         this.discard()
      }
   }

   public open fun createAreaCloud(level: Level, pos: Vec3) {
      if (this.potion != Potions.WATER.value() || !this.getEffects().isEmpty()) {
         val cloud: AreaEffectCloud = AreaEffectCloud(level, pos.x, pos.y, pos.z)
         if (!this.getEffects().isEmpty()) {
            for (`element$iv` in this.getEffects()) {
               cloud.addEffect(`element$iv` as MobEffectInstance)
            }
         }

         cloud.setDuration((int)this.getExplosionDamageValue())
         cloud.setRadius(this.getExplosionRadiusValue())
         val var10: Entity = this.getOwner()
         if (var10 is LivingEntity) {
            cloud.setOwner(var10 as LivingEntity)
         }

         level.addFreshEntity(cloud as Entity)
      }
   }

   public override fun getSound(): SoundEvent {
      val var10000: Any = ModSounds.SHELL_FLY.get()
      return var10000 as SoundEvent
   }

   public override fun getVolume(): Float {
      return 0.06F
   }

   /** @deprecated */
   @Deprecated(message = "Model location is auto loaded now")
   override fun getModel(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getModel(this)
   }

   /** @deprecated */
   @Deprecated(message = "Animation location is auto loaded now")
   override fun getAnimation(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getAnimation(this)
   }

   override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this)
   }

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }

   public enum class Type {
      NORMAL,
      WP,
      SMOKE;

      @JvmStatic
      fun getEntries(): EnumEntries<MortarShellEntity.Type> {
         $ENTRIES
      }
   }
}
