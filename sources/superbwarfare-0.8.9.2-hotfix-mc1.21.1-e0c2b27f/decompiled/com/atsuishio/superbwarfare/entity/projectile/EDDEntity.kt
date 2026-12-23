package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Optional
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Direction.Axis
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerEntity
import net.minecraft.server.players.OldUsersConverter
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.decoration.HangingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.DiodeBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.CollisionContext
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull
import org.joml.Vector3f

@SourceDebugExtension(["SMAP\nEDDEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EDDEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/EDDEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,370:1\n295#2,2:371\n*S KotlinDebug\n*F\n+ 1 EDDEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/EDDEntity\n*L\n340#1:371,2\n*E\n"])
public open class EDDEntity : HangingEntity, OwnableEntity {
   public final var corner: Int
      internal set

   public open val modelInstance: BakedModelInstance?

   @JvmOverloads
   public constructor(type: EntityType<out EDDEntity> = ModEntities.EDD.get() as EntityType, level: Level, corner: Int = 0) : super(type, level) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.corner = corner
   }

   @JvmOverloads
   public constructor(type: EntityType<out EDDEntity> = ModEntities.EDD.get() as EntityType, owner: LivingEntity?, level: Level, corner: Int = 0) : super(
         type, level
      ) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.corner = corner
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID())
      }
   }

   @JvmOverloads
   public constructor(type: EntityType<out EDDEntity> = ModEntities.EDD.get() as EntityType,
      owner: LivingEntity?,
      level: Level,
      pos: BlockPos,
      direction: Direction,
      corner: Int = 0
   ) : super(type, level, pos) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.corner = corner
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID())
      }

      this.setDirection(direction)
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      return source.getDirectEntity() !is EDDEntity && super.hurt(source, amount)
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(OWNER_UUID, Optional.empty()).define(LAST_ATTACKER_UUID, "undefined")
   }

   public open fun addAdditionalSaveData(tag: CompoundTag) {
      super.addAdditionalSaveData(tag)
      tag.putInt("Corner", this.corner)
      tag.putString("LastAttacker", this.entityData.get(LAST_ATTACKER_UUID) as java.lang.String)
      if (this.getOwnerUUID() != null) {
         val var10002: UUID = this.getOwnerUUID()
         tag.putUUID("Owner", var10002)
      }

      tag.putByte("Facing", (byte)this.direction.get3DDataValue())
   }

   public open fun readAdditionalSaveData(tag: CompoundTag) {
      super.readAdditionalSaveData(tag)
      if (tag.contains("LastAttacker")) {
         this.entityData.set(LAST_ATTACKER_UUID, tag.getString("LastAttacker"))
      }

      if (tag.contains("Corner")) {
         this.corner = tag.getInt("Corner")
      }

      val var9: UUID
      if (tag.hasUUID("Owner")) {
         var9 = tag.getUUID("Owner")
      } else {
         val s: java.lang.String = tag.getString("Owner")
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

      val var10001: Direction = Direction.from3DDataValue(tag.getByte("Facing"))
      this.setDirection(var10001)
   }

   protected open fun setDirection(direction: Direction) {
      this.direction = direction
      if (direction.getAxis().isHorizontal()) {
         this.setXRot(0.0F)
         this.setYRot((float)(this.direction.get2DDataValue() * 90))
      } else {
         this.setXRot((float)(-90 * direction.getAxisDirection().getStep()))
         this.setYRot(0.0F)
      }

      this.xRotO = this.getXRot()
      this.yRotO = this.getYRot()
      this.recalculateBoundingBox()
   }

   protected open fun calculateBoundingBox(pos: BlockPos, direction: Direction): AABB {
      val centerX: Double = this.pos.getX() + 0.5 - direction.getStepX() * 0.46875
val centerY: Double = this.pos.getY() + 0.5 - direction.getStepY() * 0.46875
val centerZ: Double = this.pos.getZ() + 0.5 - direction.getStepZ() * 0.46875
val cornerOffset: Vec3 = this.calculateCornerOffset(direction, this.corner, 0.25, 0.25)
val finalX: Double = centerX + cornerOffset.x
val finalY: Double = centerY + cornerOffset.y
val finalZ: Double = centerZ + cornerOffset.z
this.setPosRaw(finalX, finalY, centerZ + cornerOffset.z)
var dx: Double = 0.25
var dy: Double = 0.25
var dz: Double = 0.25
val var10000: Axis = direction.getAxis()
      when (if (var10000 == null) -1 else EDDEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         1 -> dx = 0.03125
         2 -> dy = 0.03125
         3 -> dz = 0.03125
         else -> throw NoWhenBranchMatchedException()
      }

      return AABB(finalX - dx, finalY - dy, finalZ - dz, finalX + dx, finalY + dy, finalZ + dz)
   }

   private fun calculateCornerOffset(direction: Direction, corner: Int, width: Double, height: Double): Vec3 {
      if (0 > corner || corner >= 4) {
         val var16: Vec3 = Vec3.ZERO
         return var16
      } else {
         val left: Boolean = corner == 0 || corner == 1
val signY: Double = if (corner == 0 || corner == 3) 1.0 else -1.0
var var10000: Vec3
         when (EDDEntity.WhenMappings.$EnumSwitchMapping$1[direction.ordinal()]) {
            1 -> var10000 = Vec3((if (left) 1.0 else -1.0) * width, signY * height, 0.0)
            2 -> var10000 = Vec3((if (left) -1.0 else 1.0) * width, signY * height, 0.0)
            3 -> var10000 = Vec3(0.0, signY * height, (if (left) -1.0 else 1.0) * width)
            4 -> var10000 = Vec3(0.0, signY * height, (if (left) 1.0 else -1.0) * width)
            else -> var10000 = Vec3.ZERO
         }

         return var10000
      }
   }

   public open fun dropItem(pBrokenEntity: Entity?) {
   }

   public open fun playPlacementSound() {
      this.playSound(SoundEvents.ITEM_FRAME_PLACE, 1.0F, 1.0F)
   }

   public open fun survives(): Boolean {
      if (!this.level().noCollision(this as Entity)) {
         return false
      } else {
         val blockstate: BlockState = this.level().getBlockState(this.pos.relative(this.direction.getOpposite()))
         return (blockstate.isSolid() || this.direction.getAxis().isHorizontal() && DiodeBlock.isDiode(blockstate))
            && this.level().getEntities(this as Entity, this.getBoundingBox(), HangingEntity.HANGING_ENTITY).isEmpty()
         }
   }

   public open fun getAddEntityPacket(entity: ServerEntity): Packet<ClientGamePacketListener> {
      return ClientboundAddEntityPacket(this as Entity, this.corner * 10 + this.direction.get3DDataValue(), this.getPos()) as Packet<ClientGamePacketListener>
   }

   public open fun recreateFromPacket(packet: ClientboundAddEntityPacket) {
      super.recreateFromPacket(packet)
      this.corner = packet.getData() / 10
      val var10001: Direction = Direction.from3DDataValue(packet.getData() % 10)
      this.setDirection(var10001)
   }

   public fun setOwnerUUID(pUuid: UUID?) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid))
   }

   public open fun getOwnerUUID(): UUID? {
      return (this.entityData.get(OWNER_UUID) as Optional).orElse(null) as UUID
   }

   public fun isOwnedBy(pEntity: LivingEntity?): Boolean {
      return pEntity === this.getOwner()
   }

   public fun isFacingLeft(): Boolean {
      return this.corner == 0 || this.corner == 1
   }

   public fun getFacingDirection(): Direction {
      var var10000: Direction
      when (if (this.direction == null) -1 else EDDEntity.WhenMappings.$EnumSwitchMapping$1[this.direction.ordinal()]) {
         1 -> var10000 = if (this.isFacingLeft()) Direction.EAST else Direction.WEST
         2 -> var10000 = if (this.isFacingLeft()) Direction.WEST else Direction.EAST
         3 -> var10000 = if (this.isFacingLeft()) Direction.NORTH else Direction.SOUTH
         4 -> var10000 = if (this.isFacingLeft()) Direction.SOUTH else Direction.NORTH
         else -> var10000 = if (this.isFacingLeft()) Direction.NORTH else Direction.SOUTH
      }

      return var10000
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   private fun triggerExplode(pos: Vec3) {
      CustomExplosion.Builder(this as Entity)
         .position(pos)
         .attacker(this.getOwner() as Entity)
         .damage((float)(ExplosionConfig.EDD_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         .radius((float)(ExplosionConfig.EDD_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         .keepBlock()
         .explode()
         this.discard()
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (this.isOwnedBy(player as LivingEntity) && player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard()
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.EDD.get() as ItemLike))
         }
      }

      val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
      return var10000
   }

   public open fun tick() {
      super.tick()
      val var10000: AABB = this.getBoundingBox().expandTowards(this.getLookAngle().normalize().scale(0.5))
      val var10001: Vector3f = this.getFacingDirection().step()
      val `$this$firstOrNull$iv`: java.util.List = this.level()
         .getEntitiesOfClass(
            Entity.class,
            var10000.expandTowards(VectorToolKt.toVec3(var10001).scale((double)(ExplosionConfig.EDD_TRACE_RANGE.get() as java.lang.Number).intValue())),
            { p0: Any ->
               `$tmp0`(p0)
            }
         )
         val var6: java.util.Iterator = SequencesKt.toList(
            SequencesKt.filter(
               CollectionsKt.asSequence(`$this$firstOrNull$iv`),
               lambda_2@{ it: Entity ->
                  if (it !is EDDEntity
                     && it !is TargetEntity
                     && !it.getType().is(ModTags.EntityTypes.DECOY)
                     && !(it == `this$0`.getOwner())
                     && (it !is Player || !(it as Player).isCreative() && !(it as Player).isSpectator())) {
                     var var3: Boolean
                     if (ExplosionConfig.FRIENDLY_MINES.get() as java.lang.Boolean) {
                        if (`this$0`.getOwner() == null) {
                           var3 = true
                        } else {
                           run label72@{
                              if (!(`this$0`.getOwner() == it)) {
                                 val var4: LivingEntity = `this$0`.getOwner()
                                 if (!var4.isAlliedTo(it)) {
                                    var3 = true
                                    return@label72
                                 }
                              }

                              var3 = false
                           }
                        }
                     } else {
                        run label79@{
                           run label78@{
                              if (`this$0`.getOwner() != null && !(`this$0`.getOwner() == it)) {
                                 val var10000: LivingEntity = `this$0`.getOwner()
                                 if (!var10000.isAlliedTo(it)) {
                                    return@label78
                                 }
                              }

                              if (it.getTeam() != null) {
                                 val var2: TDMSavedData.Companion = TDMSavedData.Companion
                                 if (!var2.enabledTDM(it)) {
                                    var3 = false
                                    return@label79
                                 }
                              }
                           }

                           var3 = true
                        }
                     }

                     if (var3) {
                        return@lambda_2 true
                     }
                  }

                  return@lambda_2 false
               }
            )
         )
         .iterator()

      while (true) {
         if (var6.hasNext()) {
            val `element$iv`: Any = var6.next()
            if (this.level()
               .clip(ClipContext(this.position(), (`element$iv` as Entity).position(), Block.COLLIDER, Fluid.NONE, CollisionContext.empty()))
               .getType() === Type.BLOCK) {
               continue
            }

            var11 = `element$iv`
            break
         }

         var11 = null
         break
      }

      val entity: Entity = var11 as Entity
      if (var11 as Entity != null) {
         val var13: Vec3 = entity.position()
         this.triggerExplode(var13)
         val var12: Level = this.level()
         val var14: Vec3 = entity.position()
         ParticleTool.spawnMiniExplosionParticles(var12, var14)
         this.discard()
      }
   }

   @JvmOverloads
   open fun EDDEntity(type: EntityType<out EDDEntity>, level: Level) {
      this(type, level, 0, 4, null)
   }

   @JvmOverloads
   open fun EDDEntity(level: Level) {
      this(null, level, 0, 5, null)
   }

   @JvmOverloads
   open fun EDDEntity(type: EntityType<out EDDEntity>, owner: LivingEntity?, level: Level) {
      this(type, owner, level, 0, 8, null)
   }

   @JvmOverloads
   open fun EDDEntity(owner: LivingEntity?, level: Level) {
      this(null, owner, level, 0, 9, null)
   }

   @JvmOverloads
   open fun EDDEntity(type: EntityType<out EDDEntity>, owner: LivingEntity?, level: Level, pos: BlockPos, direction: Direction) {
      this(type, owner, level, pos, direction, 0, 32, null)
   }

   @JvmOverloads
   open fun EDDEntity(owner: LivingEntity?, level: Level, pos: BlockPos, direction: Direction) {
      this(null, owner, level, pos, direction, 0, 33, null)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(EDDEntity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(EDDEntity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
   }

   public companion object {
      public final val MODEL: ResourceLocation

      @JvmField
      @NotNull
      public final val OWNER_UUID: EntityDataAccessor<Optional<UUID>>

      @JvmField
      @NotNull
      public final val LAST_ATTACKER_UUID: EntityDataAccessor<String>
   }
}
