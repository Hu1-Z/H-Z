package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.projectile.MediumRocketItem
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.ParticleTool
import it.unimi.dsi.fastutil.ints.IntArrayList
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nSodayoPickUpRocketEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SodayoPickUpRocketEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/SodayoPickUpRocketEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,311:1\n774#2:312\n865#2,2:313\n*S KotlinDebug\n*F\n+ 1 SodayoPickUpRocketEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/SodayoPickUpRocketEntity\n*L\n40#1:312\n40#1:313,2\n*E\n"])
public open class SodayoPickUpRocketEntity(type: EntityType<SodayoPickUpRocketEntity>, level: Level) : ArtilleryEntity(type, level) {
   public final var cooldown: Int
      internal set

   public open var maxStackSize: Int = 1
      internal final set

   public final val barrelObbs: List<OBB>
      public final get() {
         val `$this$filterTo$iv$iv`: java.lang.Iterable = this.getOBBs()
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
            if ((`element$iv$iv` as OBB).part === OBB.Part.INTERACTIVE) {
               `destination$iv$iv`.add(`element$iv$iv`)
            }
         }

         return `destination$iv$iv` as MutableList<OBB>
      }


   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      val list: IntArrayList = IntArrayList()
      val var3: Int = this.getContainerSize()

      repeat(var3) { var4 ->
         list.add(-1)
      }

      builder.define(LOADED_AMMO, list)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.setChanged()
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val stack: ItemStack = player.getMainHandItem()
      val lookingObb: OBB = OBB.Companion.getLookingObb(player, MinecraftUtil.getEntityReach(player))
      val level: Level = this.level()
      if (stack.isEmpty()) {
         player.swing(InteractionHand.MAIN_HAND)
         if (level is ServerLevel && this.cooldown == 0) {
            var i: Int = 0

            for (var7 in this.barrelObbs.size()..i) {
               if (lookingObb === this.barrelObbs.get(i)) {
                  if ((this.getItems().get(i) as ItemStack).isEmpty()) {
                     return super.interact(player, hand)
                  }

                  player.addItem((this.getItems().get(i) as ItemStack).copyWithCount(1))
                  val vec3: Vec3 = OBB.Companion.vector3dToVec3(this.barrelObbs.get(i).center)
                  (level as ServerLevel)
                     .playSound(
                        null,
                        vec3.x,
                        vec3.y,
                        vec3.z,
                        ModSounds.TYPE_63_RELOAD.get() as SoundEvent,
                        SoundSource.PLAYERS,
                        1.0F,
                        this.random.nextFloat() * 0.1F + 0.9F
                     )
                     this.cooldown = 5
                  this.getItems().set(i, ItemStack.EMPTY)
                  this.setChanged()
                  return InteractionResult.SUCCESS
               }
            }
         }
      }

      if (stack.getItem() is MediumRocketItem) {
         var var11: Int = 0

         for (var13 in this.barrelObbs.size()..var11) {
            if (lookingObb === this.barrelObbs.get(var11) && (this.getItems().get(var11) as ItemStack).isEmpty() && level is ServerLevel && this.cooldown == 0) {
               val var10002: ItemStack = stack.copyWithCount(1)
               this.setItem(var11, var10002)
               if (!player.isCreative()) {
                  stack.shrink(1)
               }

               val var14: Vec3 = OBB.Companion.vector3dToVec3(this.barrelObbs.get(var11).center)
               (level as ServerLevel)
                  .playSound(
                     null,
                     var14.x,
                     var14.y,
                     var14.z,
                     ModSounds.TYPE_63_RELOAD.get() as SoundEvent,
                     SoundSource.PLAYERS,
                     1.0F,
                     this.random.nextFloat() * 0.1F + 0.9F
                  )
                  this.cooldown = 5
               this.setChanged()
            }

            player.swing(InteractionHand.MAIN_HAND)
         }

         return InteractionResult.SUCCESS
      } else {
         if (this.cooldown == 0 && !player.isShiftKeyDown() && (stack.is(ModTags.Items.TOOLS_CROWBAR) || stack.is(Items.FLINT_AND_STEEL))) {
            if (this.lookingAtBarrel(player)) {
               var var10: Int = 0

               for (var12 in this.barrelObbs.size()..var10) {
                  if (lookingObb === this.barrelObbs.get(var10) && (this.getItems().get(var10) as ItemStack).getItem() is MediumRocketItem) {
                     this.cooldown = 10
                     this.shoot(player, var10)
                     this.getItems().set(var10, ItemStack.EMPTY)
                     this.setChanged()
                  }
               }

               player.swing(InteractionHand.MAIN_HAND)
               return InteractionResult.SUCCESS
            }

            repeat(11) { var9 ->
               if ((this.getItems().get(var9) as ItemStack).getItem() is MediumRocketItem) {
                  this.cooldown = 10
                  this.shoot(player, var9)
                  this.getItems().set(var9, ItemStack.EMPTY)
                  this.setChanged()
                  player.swing(InteractionHand.MAIN_HAND)
                  return InteractionResult.SUCCESS
               }
            }
         }

         return super.interact(player, hand)
      }
   }

   public fun lookingAtBarrel(player: Player): Boolean {
      val lookingObb: OBB = OBB.Companion.getLookingObb(player, MinecraftUtil.getEntityReach(player))

      repeat(11) { i ->
         if (lookingObb === this.barrelObbs.get(i)) {
            return true
         }
      }

      return false
   }

   public override fun canBind(): Boolean {
      return true
   }

   public override fun vehicleShoot(living: LivingEntity?, weaponName: String, targetPos: Vec3?) {
      if (!this.isWreck()) {
         repeat(11) { i ->
            if ((this.getItems().get(i) as ItemStack).getItem() is MediumRocketItem && living is Player && this.cooldown == 0) {
               this.shoot(living as Player, i)
               this.cooldown = 3
               this.getItems().set(i, ItemStack.EMPTY)
               this.setChanged()
            }
         }
      }
   }

   public fun shoot(player: Player?, i: Int) {
      val var10000: Any = this.getItems().get(i)
      val item: Item = (var10000 as ItemStack).getItem()
      val level: Level = this.level()
      if (item is MediumRocketItem) {
         val var20: GunData = this.getGunData((item as MediumRocketItem).type.toString())
         if (var20 != null) {
            val shootVelocity: Float = this.getProjectileVelocity(var20)
            val shootSpread: Float = this.getProjectileSpread(var20)
            val shootGravity: Float = this.getProjectileGravity(var20)
            val shootPos: Vec3 = OBB.Companion.vector3dToVec3(this.barrelObbs.get(i).center)
            var var10002: EntityType = (EntityType)ModEntities.MEDIUM_ROCKET.get()
            var10002 = var10002
            val var10003: Double = shootPos.x
            val var10004: Double = shootPos.y
            val var10005: Double = shootPos.z
            val var10006: Level = this.level()
            val entityToSpawn: MediumRocketEntity = MediumRocketEntity(
               var10002,
               var10003,
               var10004,
               var10005,
               var10006,
               (float)var20.get(GunProp.DAMAGE).doubleValue(),
               (float)var20.get(GunProp.EXPLOSION_RADIUS).doubleValue(),
               (float)var20.get(GunProp.EXPLOSION_DAMAGE).doubleValue(),
               0.0F,
               0,
               (item as MediumRocketItem).type,
               var20.get(GunProp.SPREAD_AMOUNT).intValue(),
               var20.get(GunProp.SPREAD_ANGLE).intValue()
            )
            entityToSpawn.durability(var20.get(GunProp.AP_DURABILITY).intValue())
            entityToSpawn.setCustomGravity(shootGravity)
            entityToSpawn.setOwner(player as Entity)
            val barrelVector: Vec3 = this.getBarrelVector(1.0F)
            entityToSpawn.shoot(barrelVector.x, barrelVector.y, barrelVector.z, shootVelocity, shootSpread)
            this.level().addFreshEntity(entityToSpawn as Entity)
            val sound: SoundEvent = var20.get(GunProp.SOUND_INFO).fire3P
            if (sound != null) {
               this.level()
                  .playSound(
                     null,
                     shootPos.x,
                     shootPos.y,
                     shootPos.z,
                     sound,
                     SoundSource.PLAYERS,
                     (float)var20.get(GunProp.SOUND_RADIUS).doubleValue(),
                     this.random.nextFloat() * 0.1F + 0.95F
                  )
               }

            for (entity in level.getEntities(
               EntityTypeTest.forClass(Entity.class),
               AABB(this.getBoundingBox().getCenter(), this.getBoundingBox().getCenter())
                  .inflate(0.75)
                  .move(barrelVector.scale(-2.0))
                  .expandTowards(barrelVector.scale(-5.0)),
               { p0: Any ->
                  `$tmp0`(p0)
               }
            )) {
               val var10001: RegistryAccess = entity.level().registryAccess()
               entity.hurt(ModDamageTypes.causeBurnDamage(var10001, player as Entity), (float)30 - (float)2 * entity.distanceTo(this))
               val force: Double = 4 - 0.7 * entity.distanceTo(this)
               entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z)
            }

            if (level is ServerLevel) {
               val var21: Vec3 = barrelVector.scale(-1.0)
               var var23: Vec3 = shootPos.add(barrelVector.scale(-0.5))
               ParticleTool.spawnMediumCannonMuzzleParticles(var21, var23, level as ServerLevel, this)
               val var22: Vec3 = barrelVector.scale(-1.0)
               var23 = shootPos.add(barrelVector.scale(-1.5))
               ParticleTool.spawnMediumCannonMuzzleParticles(var22, var23, level as ServerLevel, this)
               var23 = shootPos.add(barrelVector.scale(1.5))
               ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, var23, level as ServerLevel, this)
            }

            var20.shakePlayers(this)
         }
      }
   }

   public override fun baseTick() {
      super.baseTick()
      if (this.decoyInputDown()) {
         this.horn()
      }

      if (this.cooldown > 0) {
         this.cooldown += -1
      }

      this.refreshDimensions()
   }

   public override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
      return false
   }

   public override fun setChanged() {
      super.setChanged()
      val list: ArrayList = ArrayList()
      val var10000: java.util.Iterator = this.getItems().iterator()
      val var2: java.util.Iterator = var10000

      while (var2.hasNext()) {
         val i: Item = (var2.next() as ItemStack).getItem()
         if (i is MediumRocketItem) {
            list.add((i as MediumRocketItem).type.ordinal())
         } else {
            list.add(-1)
         }
      }

      this.entityData.set(LOADED_AMMO, list)
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(
         SodayoPickUpRocketEntity.class, ModSerializers.INT_LIST_SERIALIZER.get() as EntityDataSerializer
      )
      LOADED_AMMO = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val LOADED_AMMO: EntityDataAccessor<List<Int>>
   }
}
