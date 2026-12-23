package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.drone_attachment.DroneAttachmentData
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.misc.MonitorItem
import com.atsuishio.superbwarfare.tools.CameraTool
import com.atsuishio.superbwarfare.tools.DamageHandler
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.TagDataParser
import java.util.ArrayList
import java.util.Locale
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.core.NonNullList
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.AreaEffectCloud
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.Level.ExplosionInteraction
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull
import org.joml.Matrix4d
import org.joml.Vector3f

@SourceDebugExtension(["SMAP\nDroneEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DroneEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/DroneEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,896:1\n1563#2:897\n1634#2,3:898\n774#2:901\n865#2,2:902\n1869#2,2:904\n774#2:906\n865#2,2:907\n1869#2,2:909\n774#2:911\n865#2,2:912\n1869#2,2:914\n*S KotlinDebug\n*F\n+ 1 DroneEntity.kt\ncom/atsuishio/superbwarfare/entity/vehicle/DroneEntity\n*L\n166#1:897\n166#1:898,3\n205#1:901\n205#1:902,2\n206#1:904,2\n371#1:906\n371#1:907,2\n372#1:909,2\n749#1:911\n749#1:912,2\n749#1:914,2\n*E\n"])
public open class DroneEntity(type: EntityType<out DroneEntity>, world: Level) : GeoVehicleEntity(type, world) {
   public final var fire: Boolean
      internal set

   public open var collisionCoolDown: Int
      internal final set

   public open var lastTickSpeed: Double
      internal final set

   public open var lastTickVerticalSpeed: Double
      internal final set

   public final var currentItem: ItemStack
      internal set

   public final var bodyPitch: Float
      internal set

   public final var pitchO: Float
      internal set

   public final var holdTickX: Int
      internal set

   public final var holdTickY: Int
      internal set

   public final var holdTickZ: Int
      internal set

   init {
      val var10001: ItemStack = ItemStack.EMPTY
      this.currentItem = var10001
   }

   private final var ammoCount: Int
      private final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AMMO, this, $$delegatedProperties[0]).intValue()
      }

      private final set(<set-?>) {
         EntityUtilKt.setValue(AMMO, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getAmmoCount$delegate`(var0: DroneEntity) {
      AMMO
   }

   public fun setBodyXRot(rot: Float) {
      this.bodyPitch = rot
   }

   public fun getBodyPitch(tickDelta: Float): Float {
      return Mth.lerp(0.6F * tickDelta, this.pitchO, this.bodyPitch)
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      val data: DroneAttachmentData = DroneAttachmentData()
      builder.define(DELTA_X_ROT, 0.0F)
      builder.define(CONTROLLER, "undefined")
      builder.define(LINKED, false)
      builder.define(IS_KAMIKAZE, false)
      builder.define(DISPLAY_ENTITY, "")
      builder.define(
         DISPLAY_DATA,
         CollectionsKt.listOf(
            arrayOf(
               data.scale()[0],
               data.scale()[1],
               data.scale()[2],
               data.offset()[0],
               data.offset()[1],
               data.offset()[2],
               data.rotation()[0],
               data.rotation()[1],
               data.rotation()[2],
               data.xLength,
               data.zLength,
               (float)data.tickCount
            )
         )
      )
      builder.define(DISPLAY_ENTITY_TAG, CompoundTag())
      builder.define(AMMO, 0)
      builder.define(MAX_AMMO, 1)
   }

   public open fun causeFallDamage(l: Float, d: Float, source: DamageSource): Boolean {
      return false
   }

   public override fun shouldSendHitSounds(): Boolean {
      return false
   }

   public open fun setAmmo(count: Int) {
      this.ammoCount = count
   }

   public open fun getAmmo(): Int {
      return this.ammoCount
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      var var10002: Any = this.entityData.get(LINKED)
      compound.putBoolean("Linked", var10002 as java.lang.Boolean)
      compound.putString("Controller", this.entityData.get(CONTROLLER) as java.lang.String)
      compound.putInt("Ammo", this.ammoCount)
      var10002 = this.entityData.get(IS_KAMIKAZE)
      compound.putBoolean("KamikazeMode", var10002 as java.lang.Boolean)
      var10002 = this.entityData.get(MAX_AMMO)
      compound.putInt("MaxAmmo", (var10002 as java.lang.Number).intValue())
      compound.putString("DisplayEntity", this.entityData.get(DISPLAY_ENTITY) as java.lang.String)
      compound.putString("DisplayEntityTag", (this.entityData.get(DISPLAY_ENTITY_TAG) as CompoundTag).toString())
      var10002 = this.entityData.get(DISPLAY_DATA)
      compound.putString("DisplayData", CollectionsKt.joinToString$default(var10002 as java.lang.Iterable, ",", null, null, 0, null, null, 62, null))
      val item: CompoundTag = CompoundTag()
      if (!item.isEmpty()) {
         this.currentItem.save(this.level().registryAccess() as Provider, item as Tag)
      }

      compound.put("Item", item as Tag)
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("Linked")) {
         this.entityData.set(LINKED, compound.getBoolean("Linked"))
      }

      if (compound.contains("Controller")) {
         this.entityData.set(CONTROLLER, compound.getString("Controller"))
      }

      if (compound.contains("Ammo")) {
         this.ammoCount = compound.getInt("Ammo")
      }

      if (compound.contains("KamikazeMode")) {
         this.entityData.set(IS_KAMIKAZE, compound.getBoolean("KamikazeMode"))
      }

      if (compound.contains("Item")) {
         val var10001: Any = ItemStack.parse(this.level().registryAccess() as Provider, compound.getCompound("Item") as Tag).orElseGet({ 
            ItemStack.EMPTY
         })
         this.currentItem = var10001 as ItemStack
      }

      if (compound.contains("MaxAmmo")) {
         this.entityData.set(MAX_AMMO, compound.getInt("MaxAmmo"))
      }

      if (compound.contains("DisplayEntity")) {
         this.entityData.set(DISPLAY_ENTITY, compound.getString("DisplayEntity"))
      }

      if (compound.contains("DisplayEntityTag")) {
         this.entityData.set(DISPLAY_ENTITY_TAG, compound.getCompound("DisplayEntityTag"))
      }

      if (compound.contains("DisplayData")) {
         val var10000: SynchedEntityData = this.entityData
         val var16: EntityDataAccessor = DISPLAY_DATA
         val var10002: java.lang.String = compound.getString("DisplayData")
         val var14: java.lang.Iterable = StringsKt.split$default(var10002, arrayOf(","), false, 0, 6, null)
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var14, 10))

         for (`item$iv$iv` in var14) {
            `destination$iv$iv`.add(java.lang.Float.parseFloat(`item$iv$iv` as java.lang.String))
         }

         var10000.set(var16, `destination$iv$iv` as java.util.List)
      }
   }

   public override fun maxRepairCoolDown(): Int {
      return -1
   }

   public override fun baseTick() {
      this.pitchO = this.bodyPitch
      this.setBodyXRot(this.bodyPitch * 0.9F)
      super.baseTick()
      this.setZRot(this.getRoll() * 0.9F)
      this.lastTickSpeed = this.getDeltaMovement().length()
      this.lastTickVerticalSpeed = this.getDeltaMovement().y
      if (this.collisionCoolDown > 0) {
         this.collisionCoolDown = this.collisionCoolDown + -1
      }

      val var10000: Level = this.level()
      val var10001: Any = this.entityData.get(CONTROLLER)
      val var12: Player = EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
      if (!this.onGround() && var12 != null) {
         run label87@{
            val stack: ItemStack = var12.getMainHandItem()
            if (stack.is(ModItems.MONITOR.get() as Item)) {
               if (MinecraftUtil.getOrCreateTag(stack).getBoolean("Using")) {
                  return@label87
               }
            }

            this.setLeftInputDown(false)
            this.setRightInputDown(false)
            this.setForwardInputDown(false)
            this.setBackInputDown(false)
            this.setUpInputDown(false)
            this.setDownInputDown(false)
         }

         if (this.tickCount % 5 == 0) {
            val var21: NonNullList = var12.getInventory().items
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var21 as java.lang.Iterable
            val `element$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
               if ((`element$iv$iv` as ItemStack).getItem() === ModItems.MONITOR.get()) {
                  `element$iv`.add(`element$iv$iv`)
               }
            }

            for (var18 in `element$iv` as java.util.List) {
               val var19: ItemStack = var18 as ItemStack
               if (MinecraftUtil.getOrCreateTag(var19).getString("LinkedDrone") == this.getStringUUID()) {
                  val var22: MonitorItem.Companion = MonitorItem.Companion
                  val var10002: Vec3 = this.position()
                  var22.getDronePos(var19, var10002)
               }
            }
         }
      }

      if (this.isInWater()) {
         this.hurt(
            DamageSource(
               this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION) as Holder, var12 as Entity
            ),
            0.25F + (float)((double)2 * this.lastTickSpeed)
         )
      }

      if (this.fire && this.ammoCount > 0) {
         if (!this.entityData.get(IS_KAMIKAZE) as java.lang.Boolean) {
            this.ammoCount = this.ammoCount - 1
            if (var12 != null && this.level() is ServerLevel) {
               this.droneDrop(var12)
            }
         } else if (var12 != null) {
            val var13: ItemStack = var12.getMainHandItem()
            if (var13.is(ModItems.MONITOR.get() as Item)) {
               val var15: CompoundTag = NBTTool.getTag(var13)
               MonitorItem.Companion.disLink(var15, var12)
               NBTTool.saveTag(var13, var15)
            }

            this.hurt(
               DamageSource(
                  this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION) as Holder, var12 as Entity
               ),
               10000.0F
            )
         }

         this.fire = false
      }

      this.refreshDimensions()
   }

   private fun droneDrop(player: Player?) {
      val var10000: DroneAttachmentData = CustomData.DRONE_ATTACHMENT.get(Companion.getItemId(this.currentItem))
      if (var10000 != null) {
         val var9: Entity = EntityType.byString(var10000.dropEntity()).map({ p0: Any ->
            `$tmp0`(p0) as Entity
         }).orElse(null)
         if (var9 != null) {
            if (player != null && var9 is Projectile) {
               (var9 as Projectile).setOwner(player as Entity)
            }

            var9.load(TagDataParser.parseObject(var10000.dropData(), lambda_7@{ it: java.lang.String ->
               if (`$player` == null) {
                  return@lambda_7 StringTag.valueOf(it) as Tag
               } else {
                  val uuid: UUID = `$player`.getUUID()
                  when (it.hashCode()) {
                     1552841809 -> {
                        if (it.equals("@sbw:owner_string_lower")) {
                           var var9: java.lang.String = uuid.toString()
                           val var5: java.lang.String = StringsKt.replace$default(var9, "-", "", false, 4, null)
                           val var10: Locale = Locale.ROOT
                           var9 = var5.toLowerCase(var10)
                           return@lambda_7 StringTag.valueOf(var9) as Tag
                        }
                     }
                     1561176562 -> {
                        if (it.equals("@sbw:owner_string_upper")) {
                           var var6: java.lang.String = uuid.toString()
                           val var4: java.lang.String = StringsKt.replace$default(var6, "-", "", false, 4, null)
                           val var7: Locale = Locale.ROOT
                           var6 = var4.toUpperCase(var7)
                           return@lambda_7 StringTag.valueOf(var6) as Tag
                        }
                     }
                     1906304129 -> {
                        if (it.equals("@sbw:owner")) {
                           return@lambda_7 NbtUtils.createUUID(uuid) as Tag
                        }
                     }
                     else -> {}
                  }

                  return@lambda_7 StringTag.valueOf(it) as Tag
               }
            }))
            val dropPos: FloatArray = var10000.dropPosition()
            var9.setPos(this.getX() + (double)dropPos[0], this.getY() + (double)dropPos[1], this.getZ() + (double)dropPos[2])
            val vec3: Vec3 = Vec3(0.2 * this.getDeltaMovement().x, 0.2 * this.getDeltaMovement().y, 0.2 * this.getDeltaMovement().z)
            var9.setDeltaMovement(vec3)
            val d0: Double = vec3.horizontalDistance()
            var9.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
            var9.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
            var9.yRotO = var9.getYRot()
            var9.xRotO = var9.getXRot()
            this.level().addFreshEntity(var9)
         }
      }
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() === ModItems.MONITOR.get()) {
         val itemID: CompoundTag = NBTTool.getTag(stack)
         if (!player.isShiftKeyDown()) {
            if (!this.entityData.get(LINKED) as java.lang.Boolean) {
               if (itemID.getBoolean("Linked")) {
                  player.displayClientMessage(
                     Component.translatable("tips.superbwarfare.monitor.already_linked").withStyle(ChatFormatting.RED) as Component, true
                  )
                  val var31: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
                  return var31
               }

               this.entityData.set(LINKED, true)
               this.entityData.set(CONTROLLER, player.getStringUUID())
               val var10000: MonitorItem.Companion = MonitorItem.Companion
               val var10002: java.lang.String = this.getStringUUID()
               var10000.link(itemID, var10002)
               NBTTool.saveTag(stack, itemID)
               player.displayClientMessage(Component.translatable("tips.superbwarfare.monitor.linked").withStyle(ChatFormatting.GREEN) as Component, true)
               if (player is ServerPlayer) {
                  player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
               }
            } else {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.drone.already_linked").withStyle(ChatFormatting.RED) as Component, true)
            }
         } else if (this.entityData.get(LINKED) as java.lang.Boolean) {
            if (!itemID.getBoolean("Linked")) {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.drone.already_linked").withStyle(ChatFormatting.RED) as Component, true)
               val var32: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
               return var32
            }

            this.entityData.set(CONTROLLER, "none")
            this.entityData.set(LINKED, false)
            MonitorItem.Companion.disLink(itemID, player)
            NBTTool.saveTag(stack, itemID)
            player.displayClientMessage(Component.translatable("tips.superbwarfare.monitor.unlinked").withStyle(ChatFormatting.RED) as Component, true)
            if (player is ServerPlayer) {
               player.level().playSound(null, (player as ServerPlayer).getOnPos(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F)
            }
         }
      } else if (player.isShiftKeyDown()) {
         if (stack.isEmpty() || stack.is(ModTags.Items.TOOLS_CROWBAR)) {
            ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.DRONE.get() as ItemLike))
            val var13: Int = this.ammoCount

            repeat(var13) { attachmentData ->
               ItemHandlerHelper.giveItemToPlayer(player, this.currentItem.copy())
            }

            val var33: NonNullList = player.getInventory().items
            val scale: java.lang.Iterable = var33 as java.lang.Iterable
            val var23: java.util.Collection = ArrayList()

            for (tag in scale) {
               if ((tag as ItemStack).getItem() === ModItems.MONITOR.get()) {
                  var23.add(tag)
               }
            }

            for (var24 in var23 as java.util.List) {
               val var26: ItemStack = var24 as ItemStack
               val var30: CompoundTag = NBTTool.getTag(var26)
               if (var30.getString("LinkedDrone") == this.getStringUUID()) {
                  MonitorItem.Companion.disLink(var30, player)
                  NBTTool.saveTag(var26, var30)
               }
            }

            if (!this.level().isClientSide()) {
               this.discard()
            }
         }
      } else if (stack.isEmpty()) {
         val var16: Int = this.ammoCount
         if (var16 > 0) {
            ItemHandlerHelper.giveItemToPlayer(player, this.currentItem.copy())
            this.ammoCount = var16 - 1
            if (var16 == 1) {
               this.entityData.set(DISPLAY_ENTITY, "")
               this.entityData.set(MAX_AMMO, 1)
               this.entityData.set(IS_KAMIKAZE, false)
               val var10001: ItemStack = ItemStack.EMPTY
               this.currentItem = var10001
            }
         }
      } else {
         val var34: DroneEntity.Companion = Companion
         val var20: DroneAttachmentData = CustomData.DRONE_ATTACHMENT.get(var34.getItemId(stack))
         if (var20 != null && this.ammoCount < var20.count()) {
            if (this.entityData.get(DISPLAY_ENTITY) == var20.displayEntity() && ItemStack.matches(this.currentItem, stack.copyWithCount(1))) {
               this.ammoCount = this.ammoCount + 1
               if (!player.isCreative()) {
                  stack.shrink(1)
               }

               if (player is ServerPlayer) {
                  player.level()
                     .playSound(null, (player as ServerPlayer).getOnPos(), ModSounds.BULLET_SUPPLY.get() as SoundEvent, SoundSource.PLAYERS, 0.5F, 1.0F)
                  }
            } else if (this.ammoCount == 0) {
               val var37: ItemStack = stack.copyWithCount(1)
               this.currentItem = var37
               this.entityData.set(DISPLAY_ENTITY, var20.displayEntity())
               this.ammoCount = this.ammoCount + 1
               this.entityData.set(IS_KAMIKAZE, var20.isKamikaze)
               this.entityData.set(MAX_AMMO, var20.count())
               if (!player.isCreative()) {
                  stack.shrink(1)
               }

               if (player is ServerPlayer) {
                  player.level()
                     .playSound(null, (player as ServerPlayer).getOnPos(), ModSounds.BULLET_SUPPLY.get() as SoundEvent, SoundSource.PLAYERS, 0.5F, 1.0F)
                  }

               val var22: FloatArray = var20.scale()
               val var25: FloatArray = var20.offset()
               val var27: FloatArray = var20.rotation()
               if (var20.displayData() != null) {
                  this.entityData.set(DISPLAY_ENTITY_TAG, TagDataParser.parseObject(var20.displayData(), lambda_11@{ it: java.lang.String ->
                     val uuid: UUID = `$player`.getUUID()
                     when (it.hashCode()) {
                        1552841809 -> {
                           if (it.equals("@sbw:owner_string_lower")) {
                              var var9: java.lang.String = uuid.toString()
                              val var5: java.lang.String = StringsKt.replace$default(var9, "-", "", false, 4, null)
                              val var10: Locale = Locale.ROOT
                              var9 = var5.toLowerCase(var10)
                              return@lambda_11 StringTag.valueOf(var9) as Tag
                           }
                        }
                        1561176562 -> {
                           if (it.equals("@sbw:owner_string_upper")) {
                              var var6: java.lang.String = uuid.toString()
                              val var4: java.lang.String = StringsKt.replace$default(var6, "-", "", false, 4, null)
                              val var7: Locale = Locale.ROOT
                              var6 = var4.toUpperCase(var7)
                              return@lambda_11 StringTag.valueOf(var6) as Tag
                           }
                        }
                        1906304129 -> {
                           if (it.equals("@sbw:owner")) {
                              return@lambda_11 NbtUtils.createUUID(uuid) as Tag
                           }
                        }
                        else -> {}
                     }

                     return@lambda_11 StringTag.valueOf(it) as Tag
                  }))
               }

               this.entityData
                  .set(
                     DISPLAY_DATA,
                     CollectionsKt.listOf(
                        arrayOf(
                           var22[0],
                           var22[1],
                           var22[2],
                           var25[0],
                           var25[1],
                           var25[2],
                           var27[0],
                           var27[1],
                           var27[2],
                           var20.xLength,
                           var20.zLength,
                           (float)var20.tickCount
                        )
                     )
                  )
               }
         }
      }

      val var36: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
      return var36
   }

   public override fun travel() {
      if (!this.onGround()) {
         if (this.rightInputDown()) {
            val up: Int = this.holdTickX++
            this.setDeltaRot(this.getDeltaRot() - 0.3F * (float)org.joml.Math.min(this.holdTickX, 5))
         } else if (this.leftInputDown()) {
            val var11: Int = this.holdTickX++
            this.setDeltaRot(this.getDeltaRot() + 0.3F * (float)org.joml.Math.min(this.holdTickX, 5))
         } else {
            this.holdTickX = 0
         }

         if (this.forwardInputDown()) {
            val var12: Int = this.holdTickZ++
            this.entityData
               .set(DELTA_X_ROT, (this.entityData.get(DELTA_X_ROT) as java.lang.Number).floatValue() - 0.3F * (float)org.joml.Math.min(this.holdTickZ, 5))
            } else if (this.backInputDown()) {
            val var13: Int = this.holdTickZ++
            this.entityData
               .set(DELTA_X_ROT, (this.entityData.get(DELTA_X_ROT) as java.lang.Number).floatValue() + 0.3F * (float)org.joml.Math.min(this.holdTickZ, 5))
            } else {
            this.holdTickZ = 0
         }

         val var10001: Vec3 = this.getDeltaMovement().multiply(0.965, 0.7, 0.965)
         this.setDeltaMovement(var10001)
      } else {
         val var18: Vec3 = this.getDeltaMovement().multiply(0.8, 1.0, 0.8)
         this.setDeltaMovement(var18)
         this.setZRot(this.getRoll() * 0.7F)
         this.setXRot(this.getXRot() * 0.7F)
         this.setBodyXRot(this.bodyPitch * 0.7F)
      }

      if (this.isInWater() && this.tickCount % 4 == 0) {
         val var19: Vec3 = this.getDeltaMovement().multiply(0.6, 0.6, 0.6)
         this.setDeltaMovement(var19)
         val var20: RegistryAccess = this.level().registryAccess()
         this.hurt(
            ModDamageTypes.causeVehicleStrikeDamage(var20, this, if (this.getFirstPassenger() == null) this else this.getFirstPassenger()),
            (float)26 + (float)((double)60 * ((this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4)))
         )
      }

      val var14: Boolean = this.upInputDown()
      val down: Boolean = this.downInputDown()
      if (var14) {
         val direction: Int = this.holdTickY++
         this.setPower(org.joml.Math.min(this.getPower() + 0.01F * (float)org.joml.Math.min(this.holdTickY, 5), 0.2F))
         this.setDeltaMovement(Vec3(this.getDeltaMovement().x, 0.05 * (double)this.holdTickY, this.getDeltaMovement().z))
      } else if (down) {
         val var15: Int = this.holdTickY++
         this.setPower(org.joml.Math.max(this.getPower() - 0.02F * (float)org.joml.Math.min(this.holdTickY, 5), if (this.onGround()) 0.0F else 0.06F))
         this.setDeltaMovement(Vec3(this.getDeltaMovement().x, -0.05 * (double)this.holdTickY, this.getDeltaMovement().z))
      } else {
         this.holdTickY = 0
      }

      if (!var14 && !down) {
         this.setPower(
            if (this.getDeltaMovement().y() < 0.0)
               org.joml.Math.min(this.getPower() + 0.005F, 0.2F)
               else
               org.joml.Math.max(this.getPower() - (if (this.onGround()) 5.0E-4F else 0.005F), 0.02F)
         )
      }

      this.setDeltaRot(this.getDeltaRot() * 0.7F)
      this.entityData.set(DELTA_X_ROT, (this.entityData.get(DELTA_X_ROT) as java.lang.Number).floatValue() * 0.7F)
      this.setZRot(Mth.clamp(this.getRoll() - this.getDeltaRot(), -30.0F, 30.0F))
      val var21: Float = this.bodyPitch
      val var10002: Any = this.entityData.get(DELTA_X_ROT)
      this.setBodyXRot(Mth.clamp(var21 - (var10002 as java.lang.Number).floatValue(), -30.0F, 30.0F))
      val var22: Vec3 = this.getDeltaMovement().add(0.0, (double)this.getPower() * 0.6, 0.0)
      this.setDeltaMovement(var22)
      val var16: Vector3f = this.getRightDirection().mul(this.getDeltaRot())
      val var23: Vec3 = this.getDeltaMovement().add(Vec3((double)var16.x, (double)var16.y, (double)var16.z).scale(0.017))
      this.setDeltaMovement(var23)
      val directionZ: Vector3f = this.getForwardDirection().mul(-(this.entityData.get(DELTA_X_ROT) as java.lang.Number).floatValue())
      val var24: Vec3 = this.getDeltaMovement().add(Vec3((double)directionZ.x, (double)directionZ.y, (double)directionZ.z).scale(0.017))
      this.setDeltaMovement(var24)
      val var10000: Level = this.level()
      val var25: Any = this.entityData.get(CONTROLLER)
      val controller: Player = EntityFindUtil.findPlayer(var10000, var25 as java.lang.String)
      if (controller != null) {
         val f: ItemStack = controller.getMainHandItem()
         if (f.is(ModItems.MONITOR.get() as Item)) {
            if (MinecraftUtil.getOrCreateTag(f).getBoolean("Using")) {
               this.setYRot(this.getYRot() + 0.5F * this.getMouseMoveSpeedX())
               this.setXRot(RangesKt.coerceIn(this.getXRot() + 0.5F * this.getMouseMoveSpeedY(), -10.0F, 90.0F))
            }
         }
      }

      for (target in this.level().getEntitiesOfClass(Entity::class.java, AABB.ofSize(this.getEyePosition(), (double)0.7F, 0.3, (double)0.7F), { p0: Any ->
         `$tmp0`(p0)
      })) {
         if (this != target
            && target != null
            && target !is ItemEntity
            && target !is Projectile
            && !target.getType().is(ModTags.EntityTypes.DECOY)
            && target !is AreaEffectCloud
            && target !is C4Entity) {
            this.hitEntityCrash(controller, target)
         }
      }
   }

   public open fun hitEntityCrash(player: Player?, target: Entity) {
      if (this.lastTickSpeed > 0.05) {
         val attachedEntity: java.lang.String = this.entityData.get(DISPLAY_ENTITY) as java.lang.String
         if (attachedEntity.length() != 0 && 50 * this.lastTickSpeed > this.getHealth()) {
            val data: DroneAttachmentData = CustomData.DRONE_ATTACHMENT.get(Companion.getItemId(this.currentItem))
            if (data != null) {
               if (data.isKamikaze) {
                  EntityType.byString(attachedEntity).ifPresent({ p0: Any ->
                     `$tmp0`(p0)
                  })
               } else {
                  val var10001: RegistryAccess = this.level().registryAccess()
                  DamageHandler.doDamage(target, ModDamageTypes.causeDroneHitDamage(var10001, this, player as Entity), (float)((double)5 * this.lastTickSpeed))
               }
            }

            if (player != null && player.getMainHandItem().is(ModItems.MONITOR.get() as Item)) {
               val item: ItemStack = player.getMainHandItem()
               val tag: CompoundTag = NBTTool.getTag(item)
               MonitorItem.Companion.disLink(tag, player)
               NBTTool.saveTag(item, tag)
            }
         }

         val var7: DamageSource = DamageSource(
            this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION) as Holder,
            if (player != null) player as Entity else this
         )
         val var10002: Any = this.entityData.get(DISPLAY_ENTITY)
         this.hurt(var7, (float)((double)(if ((var10002 as java.lang.CharSequence).length() != 0) 50 else 4) * this.lastTickSpeed))
      }
   }

   public override fun engineRunning(): Boolean {
      return Math.abs(this.getPower()) > 0.05
   }

   public override fun getEngineSoundVolume(): Float {
      if (Math.abs(this.getPower()) <= 0.05) {
         return 0.0F
      } else {
         val var10000: Level = this.level()
         val var10001: Any = this.entityData.get(CONTROLLER)
         val var3: Player = EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
         if (var3 == null) {
            return this.getPower()
         } else {
            val stack: ItemStack = var3.getMainHandItem()
            if (stack.is(ModItems.MONITOR.get() as Item)) {
               if (MinecraftUtil.getOrCreateTag(stack).getBoolean("Using") && MinecraftUtil.getOrCreateTag(stack).getBoolean("Linked")) {
                  return this.getPower() * 0.5F
               }
            }

            return this.getPower() * 2.0F
         }
      }
   }

   public override fun move(movementType: MoverType, movement: Vec3) {
      super.move(movementType, movement)
      val var10000: Level = this.level()
      val var10001: Any = this.entityData.get(CONTROLLER)
      val controller: Player = EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
      if (!(this.lastTickSpeed < 0.2) && this.collisionCoolDown <= 0) {
         if (this.verticalCollision && Math.abs((float)this.lastTickVerticalSpeed) > 1.0F) {
            val var4: RegistryAccess = this.level().registryAccess()
            this.hurt(
               ModDamageTypes.causeCustomExplosionDamage(var4, this, if (controller != null) controller as Entity else this),
               (float)(
                  (double)20 * ((double)(Math.abs((float)this.lastTickVerticalSpeed) - (float)1) * (this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2))
               )
            )
            this.collisionCoolDown = 4
         }

         if (this.horizontalCollision) {
            val var5: RegistryAccess = this.level().registryAccess()
            this.hurt(
               ModDamageTypes.causeCustomExplosionDamage(var5, this, if (controller != null) controller as Entity else this),
               (float)((double)10 * ((this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2)))
            )
            this.collisionCoolDown = 4
         }
      }
   }

   public override fun getPickResult(): ItemStack? {
      return ItemStack(ModItems.DRONE.get() as ItemLike)
   }

   public override fun destroy() {
      val var10000: Level = this.level()
      val var10001: Any = this.entityData.get(CONTROLLER)
      val controller: Player = EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
      if (controller != null && controller.getMainHandItem().is(ModItems.MONITOR.get() as Item)) {
         val data: ItemStack = controller.getMainHandItem()
         val id: CompoundTag = NBTTool.getTag(data)
         MonitorItem.Companion.disLink(id, controller)
         NBTTool.saveTag(data, id)
      }

      if (this.level() is ServerLevel) {
         this.level().explode(null, this.getX(), this.getY(), this.getZ(), 0.0F, ExplosionInteraction.NONE)
      }

      val var17: DroneAttachmentData = CustomData.DRONE_ATTACHMENT.get(Companion.getItemId(this.currentItem))
      if (var17 != null) {
         if (var17.isKamikaze) {
            this.kamikazeExplosion()
         } else if (this.level() is ServerLevel) {
            val var18: Int = this.ammoCount

            repeat(var18) { uuid ->
               this.droneDrop(controller)
            }
         }
      }

      val var19: java.lang.String = this.entityData.get(CONTROLLER) as java.lang.String

      var var21: UUID
      try {
         var21 = UUID.fromString(var19)
      } catch (var16: IllegalArgumentException) {
         this.discard()
         return
      }

      val player: Player = this.level().getPlayerByUUID(var21)
      if (player != null) {
         val var29: Inventory = player.getInventory()
         if (var29 != null && var29.items != null) {
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var29.items as java.lang.Iterable
            val `element$iv`: java.util.Collection = ArrayList()

            for (tag in `$this$filterTo$iv$iv`) {
               if ((tag as ItemStack).getItem() === ModItems.MONITOR.get()) {
                  `element$iv`.add(tag)
               }
            }

            for (var25 in `element$iv` as java.util.List) {
               val var26: ItemStack = var25 as ItemStack
               val var28: CompoundTag = NBTTool.getTag(var26)
               if (var28.getString("LinkedDrone") == this.getStringUUID()) {
                  MonitorItem.Companion.disLink(var28, player)
                  NBTTool.saveTag(var26, var28)
               }
            }
         }
      }

      super.destroy()
      this.discard()
   }

   private fun kamikazeExplosion() {
      var var10000: Level = this.level()
      val attacker: Entity = EntityFindUtil.findEntity(var10000, this.getLastAttackerUUID())
      var10000 = this.level()
      val var10001: Any = this.entityData.get(CONTROLLER)
      if (EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String) != null) {
         val attachedEntity: java.lang.String = this.entityData.get(DISPLAY_ENTITY) as java.lang.String
         if (attachedEntity.length() != 0) {
            val var7: DroneAttachmentData = CustomData.DRONE_ATTACHMENT.get(Companion.getItemId(this.currentItem))
            if (var7 != null) {
               val var8: Entity = EntityType.byString(attachedEntity).map({ p0: Any ->
                  `$tmp0`(p0) as Entity
               }).orElse(null)
               if (var8 != null) {
                  val radius: Float = var7.explosionRadius
                  this.createCustomExplosion().source(var8).attacker(attacker).damage(var7.explosionDamage).radius(radius).explode()
               }
            }
         }
      }
   }

   private fun createAreaCloud(potion: PotionContents?, level: Level, duration: Int, radius: Float) {
      if (potion != null && !potion.potion().map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })) {
         val cloud: AreaEffectCloud = AreaEffectCloud(
            level,
            this.getX() + 0.75 * this.getDeltaMovement().x,
            this.getY() + 0.5 * this.getBbHeight() + 0.75 * this.getDeltaMovement().y,
            this.getZ() + 0.75 * this.getDeltaMovement().z
         )

         for (effect in potion.potion().map({ p0: Any ->
            `$tmp0`(p0) as java.util.List
         }).orElseGet({ 
            ArrayList() as java.util.List
         })) {
            cloud.addEffect(effect)
         }

         cloud.setDuration(duration)
         cloud.setRadius(radius)
         val var10000: Level = this.level()
         val var10001: Any = this.entityData.get(CONTROLLER)
         val var8: Player = EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
         if (var8 != null) {
            cloud.setOwner(var8 as LivingEntity)
         }

         level.addFreshEntity(cloud as Entity)
      }
   }

   public override fun canCrushEntities(): Boolean {
      return false
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getCameraRotation(partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec2? {
      return Vec2(
         (float)(this.getYaw(partialTicks) - ClientMouseHandler.freeCameraYaw), (float)(this.getPitch(partialTicks) + ClientMouseHandler.freeCameraPitch)
      )
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getCameraPosition(partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec3? {
      val transform: Matrix4d = this.getClientVehicleTransform(partialTicks)
      return CameraTool.getMaxZoom(transform, this.transformPosition(transform, 0.0, 0.75, (double)-2 - 0.2 * ClientMouseHandler.custom3pDistanceLerp))
   }

   public open fun getController(): Player? {
      val var10000: Level = this.level()
      val var10001: Any = this.entityData.get(CONTROLLER)
      return EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN)
      LINKED = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.STRING)
      CONTROLLER = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN)
      IS_KAMIKAZE = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.FLOAT)
      DELTA_X_ROT = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.STRING)
      DISPLAY_ENTITY = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.COMPOUND_TAG)
      DISPLAY_ENTITY_TAG = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, ModSerializers.FLOAT_LIST_SERIALIZER.get() as EntityDataSerializer)
      DISPLAY_DATA = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.INT)
      AMMO = var10000
      var10000 = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.INT)
      MAX_AMMO = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val LINKED: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val CONTROLLER: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val IS_KAMIKAZE: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val DELTA_X_ROT: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val DISPLAY_ENTITY: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val DISPLAY_ENTITY_TAG: EntityDataAccessor<CompoundTag>

      @JvmField
      @NotNull
      public final val DISPLAY_DATA: EntityDataAccessor<List<Float>>

      @JvmField
      @NotNull
      public final val AMMO: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val MAX_AMMO: EntityDataAccessor<Int>

      public fun getItemId(stack: ItemStack): String {
         val var10000: java.lang.String = stack.getItem().toString()
         return var10000
      }
   }
}
