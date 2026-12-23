package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.SmallContainerBlock
import com.atsuishio.superbwarfare.client.animation.block.SmallContainerBlockAnimationInstance
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.ArrayList
import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.core.component.DataComponentMap.Builder
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.SeededContainerLoot
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.phys.Vec3

public open class SmallContainerBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
      ModBlockEntities.SMALL_CONTAINER.get() as BlockEntityType, pos, state
   ) {
   public open val modelInstance: BakedModelInstance?

   public final var lootTable: ResourceKey<LootTable>?
      internal set

   public final var lootTableSeed: Long
      internal set

   public final var tick: Int
      internal set

   public final var player: Player?
      internal set

   public final var opened: Boolean
      internal set

   public final var animationInstance: SmallContainerBlockAnimationInstance?
      internal set

   init {
      val var10001: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   protected open fun applyImplicitComponents(componentInput: DataComponentInput) {
      super.applyImplicitComponents(componentInput)
      val loot: SeededContainerLoot = componentInput.get(DataComponents.CONTAINER_LOOT) as SeededContainerLoot
      if (loot != null) {
         this.lootTable = loot.lootTable()
         this.lootTableSeed = loot.seed()
      }
   }

   protected open fun collectImplicitComponents(components: Builder) {
      super.collectImplicitComponents(components)
      if (this.lootTable != null) {
         val var10001: DataComponentType = DataComponents.CONTAINER_LOOT
         val var10004: ResourceKey = this.lootTable
         components.set(var10001, SeededContainerLoot(var10004, this.lootTableSeed))
      }
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      if (tag.contains("LootTable", 8)) {
         this.lootTable = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(tag.getString("LootTable")))
         this.lootTableSeed = tag.getLong("LootTableSeed")
      }

      this.tick = tag.getInt("Tick")
      this.opened = tag.getBoolean("Opened")
   }

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      if (this.lootTable != null) {
         tag.putString("LootTable", this.lootTable.location().toString())
         if (this.lootTableSeed != 0L) {
            tag.putLong("LootTableSeed", this.lootTableSeed)
         }
      }

      tag.putInt("Tick", this.tick)
      tag.putBoolean("Opened", this.opened)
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
      if (this.lootTable != null) {
         tag.putString("LootTable", java.lang.String.valueOf(this.lootTable))
         if (this.lootTableSeed != 0L) {
            tag.putLong("LootTableSeed", this.lootTableSeed)
         }
      }

      BlockItem.setBlockEntityData(stack, this.getType(), tag)
   }

   public fun setLootTable(pLootTable: ResourceKey<LootTable>, pLootTableSeed: Long) {
      this.lootTable = pLootTable
      this.lootTableSeed = pLootTableSeed
   }

   public fun unpackLootTable(pPlayer: Player?): MutableList<ItemStack> {
      val level: Level = this.level
      val lootTable: ResourceKey = this.lootTable
      val serverLevel: MinecraftServer = if (this.level != null) this.level.getServer() else null
      if (this.lootTable != null && this.level != null && serverLevel != null) {
         val table: LootTable = serverLevel.reloadableRegistries().getLootTable(lootTable)
         if (pPlayer is ServerPlayer) {
            CriteriaTriggers.GENERATE_LOOT.trigger(pPlayer as ServerPlayer, lootTable)
         }

         this.lootTable = null
         val builder: net.minecraft.world.level.storage.loot.LootParams.Builder = net.minecraft.world.level.storage.loot.LootParams.Builder(
               level as ServerLevel
            )
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition as Vec3i))
            if (pPlayer != null) {
            builder.withLuck(pPlayer.getLuck()).withParameter(LootContextParams.THIS_ENTITY, pPlayer)
         }

         val var10000: java.util.List = table.getRandomItems(builder.create(LootContextParamSets.CHEST), this.lootTableSeed).stream().toList()
         return var10000
      } else {
         return ArrayList<>()
      }
   }

   public companion object {
      public final val MODEL: ResourceLocation

      public fun serverTick(pLevel: Level, pPos: BlockPos, pState: BlockState, blockEntity: SmallContainerBlockEntity) {
         if (pState.getValue(SmallContainerBlock.OPENED as Property) as java.lang.Boolean) {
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
                        (1.0F + (pLevel.random.nextFloat() - pLevel.random.nextFloat()) * 0.2F) * 0.7F
                     )
                  }
            } else {
               if (blockEntity.opened) {
                  return
               }

               val var9: java.util.List = blockEntity.unpackLootTable(blockEntity.player)
               if (!var9.isEmpty()) {
                  for (item in var9) {
                     val entity: ItemEntity = ItemEntity(pLevel, pPos.getX() + 0.5, pPos.getY() + 0.85, pPos.getZ() + 0.5, item)
                     entity.setDeltaMovement(Vec3(pLevel.random.nextDouble() * 0.1, 0.1, pLevel.random.nextDouble() * 0.1))
                     pLevel.addFreshEntity(entity as Entity)
                  }
               }

               blockEntity.opened = true
               blockEntity.setChanged()
               pLevel.setBlockAndUpdate(pPos, Blocks.AIR.defaultBlockState())
            }
         }
      }
   }
}
