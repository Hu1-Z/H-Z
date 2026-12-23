package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.LuckyContainerBlock
import com.atsuishio.superbwarfare.client.animation.block.LuckyContainerBlockAnimationInstance
import com.atsuishio.superbwarfare.data.container.ContainerDataManager
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import org.joml.Math

public open class LuckyContainerBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
      ModBlockEntities.LUCKY_CONTAINER.get() as BlockEntityType, pos, state
   ) {
   public open val modelInstance: BakedModelInstance?

   public final var location: ResourceLocation?
      internal set

   public final var icon: ResourceLocation?
      internal set

   public final var tick: Int
      internal set

   public final var opened: Boolean
      internal set

   public final var animationInstance: LuckyContainerBlockAnimationInstance?
      internal set

   init {
      val var10001: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   public fun unpackEntities(): EntityType<*>? {
      if (this.location != null && this.level != null) {
         var var10000: Level = this.level
         if (var10000.getServer() != null) {
            val dataManager: ContainerDataManager = ContainerDataManager.INSTANCE
            val var10001: ResourceLocation = this.location
            val list: java.util.List = dataManager.getEntityTypes(var10001)
            if (!list.isEmpty()) {
               val sum: Int = list.stream().mapToInt({ p0: Any ->
                  (`$tmp0`(p0) as java.lang.Number).intValue()
               }).sum()
               if (sum <= 0) {
                  return null
               }

               var10000 = this.level
               val rand: Int = var10000.random.nextInt(sum)
               var cumulativeWeight: Int = 0

               for (entry in list) {
                  val var9: Any = entry.second()
                  cumulativeWeight += (var9 as java.lang.Number).intValue()
                  if (rand < cumulativeWeight) {
                     return EntityType.byString(entry.first() as java.lang.String).orElse(null) as EntityType<*>
                  }
               }
            }
         }
      }

      return null
   }

   private fun saveToTag(): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      tag.putString("id", "superbwarfare:lucky_container")
      this.saveDataToTag(tag)
      return tag
   }

   private fun loadFromTag(tag: CompoundTag) {
      if (tag.contains("Location", 8)) {
         this.location = ResourceLocation.parse(tag.getString("Location"))
      }

      if (tag.contains("Icon", 8)) {
         this.icon = ResourceLocation.parse(tag.getString("Icon"))
      }

      this.tick = tag.getInt("Tick")
      this.opened = tag.getBoolean("Opened")
   }

   private fun saveDataToTag(tag: CompoundTag) {
      if (this.location != null) {
         tag.putString("Location", java.lang.String.valueOf(this.location))
      }

      if (this.icon != null) {
         tag.putString("Icon", java.lang.String.valueOf(this.icon))
      }

      tag.putInt("Tick", this.tick)
      tag.putBoolean("Opened", this.opened)
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      if (tag.contains("Location", 8)) {
         this.location = ResourceLocation.parse(tag.getString("Location"))
      }
   }

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      this.saveDataToTag(tag)
   }

   public open fun getUpdatePacket(): ClientboundBlockEntityDataPacket? {
      return ClientboundBlockEntityDataPacket.create(this)
   }

   public open fun getUpdateTag(registries: Provider): CompoundTag {
      val var10000: CompoundTag = this.saveWithFullMetadata(registries)
      return var10000
   }

   public open fun saveToItem(stack: ItemStack, registries: Provider) {
      val tag: CompoundTag = CompoundTag()
      if (this.location != null) {
         tag.putString("Location", java.lang.String.valueOf(this.location))
      }

      if (this.icon != null) {
         tag.putString("Icon", java.lang.String.valueOf(this.icon))
      }

      BlockItem.setBlockEntityData(stack, this.getType(), tag)
   }

   public companion object {
      public final val MODEL: ResourceLocation

      public fun serverTick(pLevel: Level, pPos: BlockPos, pState: BlockState, blockEntity: LuckyContainerBlockEntity) {
         if (pState.getValue(LuckyContainerBlock.OPENED as Property) as java.lang.Boolean) {
            if (blockEntity.tick < 20) {
               blockEntity.tick = blockEntity.tick + 1
               blockEntity.setChanged()
               if (blockEntity.tick == 18) {
                  val var10000: ServerLevel = pLevel as ServerLevel
                  val var10001: SimpleParticleType = ParticleTypes.EXPLOSION
                  ParticleTool.sendParticle(
                     var10000, var10001 as ParticleOptions, (double)pPos.getX(), (double)(pPos.getY() + 1), (double)pPos.getZ(), 40, 1.5, 1.5, 1.5, 1.0, false
                  )
                  (pLevel as ServerLevel)
                     .playSound(
                        null,
                        pPos,
                        SoundEvents.GENERIC_EXPLODE.value() as SoundEvent,
                        SoundSource.BLOCKS,
                        4.0F,
                        ((float)1 + (pLevel.random.nextFloat() - pLevel.random.nextFloat()) * 0.2F) * 0.7F
                     )
                  }
            } else {
               if (blockEntity.opened) {
                  return
               }

               val var8: Direction = pState.getValue(LuckyContainerBlock.FACING as Property) as Direction
               val type: EntityType = blockEntity.unpackEntities()
               blockEntity.opened = true
               blockEntity.setChanged()
               if (type != null) {
                  val entity: Entity = type.create(pLevel)
                  if (entity != null) {
                     entity.setPos(
                        (double)pPos.getX() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F,
                        (double)pPos.getY() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F,
                        (double)pPos.getZ() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F
                     )
                     entity.setYRot(var8.toYRot())
                     if (entity is VehicleEntity) {
                        (entity as VehicleEntity).serverYaw = var8.toYRot()
                     }

                     pLevel.addFreshEntity(entity)
                  }
               }

               pLevel.setBlockAndUpdate(pPos, Blocks.AIR.defaultBlockState())
            }
         }
      }
   }
}
