package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.client.animation.block.ContainerBlockAnimationInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponents
import net.minecraft.core.component.DataComponentMap.Builder
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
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
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import org.jetbrains.annotations.Nullable
import org.joml.Math

public open class ContainerBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(ModBlockEntities.CONTAINER.get() as BlockEntityType, pos, state) {
   public open val modelInstance: BakedModelInstance?

   public final var animationInstance: ContainerBlockAnimationInstance?
      internal set

   @JvmField
   @Nullable
   public final var entityType: EntityType<*>?
      private set

   @JvmField
   @Nullable
   public final var entityTag: CompoundTag?
      private set

   public final var tick: Int
      internal set

   public final var opened: Boolean
      internal set

   init {
      val var10001: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      this.loadFromTag(tag)
   }

   protected open fun collectImplicitComponents(components: Builder) {
      super.collectImplicitComponents(components)
      components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(this.saveToTag()))
   }

   private fun saveToTag(): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      tag.putString("id", "superbwarfare:container")
      this.saveDataToTag(tag)
      return tag
   }

   private fun loadFromTag(tag: CompoundTag) {
      if (tag.contains("EntityType")) {
         this.entityType = EntityType.byString(tag.getString("EntityType")).orElse(null) as EntityType<*>
      }

      if (tag.contains("Entity") && this.entityTag == null && this.entityType != null) {
         this.entityTag = tag.getCompound("Entity")
      }

      this.tick = tag.getInt("Tick")
      this.opened = tag.getBoolean("Opened")
   }

   private fun saveDataToTag(tag: CompoundTag) {
      if (this.entityType != null) {
         tag.putString("EntityType", EntityType.getKey(this.entityType).toString())
      }

      if (this.entityTag != null) {
         tag.put("Entity", this.entityTag as Tag)
      }

      tag.putInt("Tick", this.tick)
      tag.putBoolean("Opened", this.opened)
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
      super.saveToItem(stack, registries)
      val tag: CompoundTag = CompoundTag()
      if (this.entityType != null) {
         tag.putString("EntityType", EntityType.getKey(this.entityType).toString())
      }

      BlockItem.setBlockEntityData(stack, this.getType(), tag)
   }

   public companion object {
      public final val MODEL: ResourceLocation

      public fun serverTick(pLevel: Level, pPos: BlockPos, pState: BlockState, blockEntity: ContainerBlockEntity) {
         if (pState.getValue(ContainerBlock.OPENED as Property) as java.lang.Boolean) {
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

               val var8: Direction = pState.getValue(ContainerBlock.FACING as Property) as Direction
               val var9: EntityType = blockEntity.entityType
               val var10: Entity = var9.create(pLevel)
               if (var10 == null) {
                  return
               }

               if (blockEntity.entityTag != null) {
                  var10.load(blockEntity.entityTag)
               }

               blockEntity.opened = true
               blockEntity.setChanged()
               var10.setPos(
                  (double)pPos.getX() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F,
                  (double)pPos.getY() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F,
                  (double)pPos.getZ() + 0.5 + ((double)2 * Math.random() - (double)1) * (double)0.1F
               )
               var10.setYRot(var8.toYRot())
               if (var10 is VehicleEntity) {
                  (var10 as VehicleEntity).serverYaw = var8.toYRot()
               }

               pLevel.addFreshEntity(var10)
               pLevel.setBlockAndUpdate(pPos, Blocks.AIR.defaultBlockState())
            }
         }
      }
   }
}
