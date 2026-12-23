package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.animal.Cow
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

@SourceDebugExtension(["SMAP\nBiogasGeneratorBlockEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BiogasGeneratorBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,90:1\n1869#2,2:91\n*S KotlinDebug\n*F\n+ 1 BiogasGeneratorBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity\n*L\n34#1:91,2\n*E\n"])
public open class BiogasGeneratorBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
      ModBlockEntities.BIOGAS_GENERATOR.get() as BlockEntityType, pos, state
   ) {
   public final var power: Float
      internal set

   public fun checkAndGetPowerLevel(): Float {
      if (this.level == null) {
         return 0.0F
      } else {
         val above: BlockPos = this.getBlockPos().above()
         var var10000: Level = this.level
         if (!var10000.getBlockState(above).is(Blocks.COMPOSTER)) {
            return 0.0F
         } else {
            var10000 = this.level
            val list: java.util.List = var10000.getEntities(null, AABB(above), { p0: Any ->
               `$tmp0`(p0)
            })
            if (list.isEmpty()) {
               return 0.0F
            } else {
               var count: Float = 0.0F

               for (`element$iv` in list) {
                  count += (if (`element$iv` as Entity is SenpaiEntity) 2.0F else (if (`element$iv` as Entity is Cow) 1.5F else 1.0F))
                     * (float)(`element$iv` as Entity).getBoundingBox().getSize()
                  }

               count = RangesKt.coerceAtMost(count, 48.0F)
               return count - count * (count - 1) / 2.0F / 48.0F
            }
         }
      }
   }

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      tag.putFloat("Power", this.power)
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      this.power = tag.getFloat("Power")
   }

   @SourceDebugExtension(["SMAP\nBiogasGeneratorBlockEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BiogasGeneratorBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,90:1\n1869#2,2:91\n*S KotlinDebug\n*F\n+ 1 BiogasGeneratorBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/BiogasGeneratorBlockEntity$Companion\n*L\n87#1:91,2\n*E\n"])
   public companion object {
      public const val ENERGY_RATE: Int = 64

      public fun serverTick(level: Level, pos: BlockPos, state: BlockState, entity: BiogasGeneratorBlockEntity) {
         if (level.getGameTime() % 20 == 0L) {
            entity.power = entity.checkAndGetPowerLevel()
            entity.setChanged()
         }

         val list: java.util.List = ArrayList()

         for (`$i$f$forEach` in BiogasGeneratorBlockEntity.Companion.EntriesMappings.entries$0) {
            if (`$i$f$forEach` != Direction.UP) {
               val var10000: IEnergyStorage = level.getCapability(EnergyStorage.BLOCK, pos.relative(`$i$f$forEach`), `$i$f$forEach`) as IEnergyStorage
               if (var10000 != null) {
                  if (var10000.canReceive() && var10000.getEnergyStored() < var10000.getMaxEnergyStored()) {
                     list.add(var10000)
                  }
               }
            }
         }

         for (`element$iv` in list) {
            (`element$iv` as IEnergyStorage).receiveEnergy((int)(entity.power * (float)64 / (float)list.size()), false)
         }
      }
   }
}
