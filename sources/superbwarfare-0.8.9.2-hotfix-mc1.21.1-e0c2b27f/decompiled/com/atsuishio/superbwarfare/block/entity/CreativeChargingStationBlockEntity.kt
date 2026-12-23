package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.capability.energy.InfinityEnergyStorage
import com.atsuishio.superbwarfare.init.ModBlockEntities
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.Connection
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

@SourceDebugExtension(["SMAP\nCreativeChargingStationBlockEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CreativeChargingStationBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/CreativeChargingStationBlockEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,113:1\n1869#2,2:114\n*S KotlinDebug\n*F\n+ 1 CreativeChargingStationBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/CreativeChargingStationBlockEntity\n*L\n56#1:114,2\n*E\n"])
public open class CreativeChargingStationBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
      ModBlockEntities.CREATIVE_CHARGING_STATION.get() as BlockEntityType, pos, state
   ) {
   public final var showRange: Boolean
      internal set

   private final val energyStorage: IEnergyStorage = InfinityEnergyStorage() as IEnergyStorage

   public open fun getUpdateTag(registries: Provider): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      tag.putBoolean("ShowRange", this.showRange)
      return tag
   }

   public open fun getUpdatePacket(): Packet<ClientGamePacketListener?>? {
      return ClientboundBlockEntityDataPacket.create(this) as Packet<ClientGamePacketListener>
   }

   public open fun onDataPacket(connection: Connection, packet: ClientboundBlockEntityDataPacket, registries: Provider) {
      super.onDataPacket(connection, packet, registries)
      this.showRange = packet.getTag().getBoolean("ShowRange")
   }

   private fun chargeEntity() {
      if (this.level != null) {
         val level: Level = this.level
         if (this.level.getGameTime() % 20 == 0L) {
            val entities: java.util.List = level.getEntitiesOfClass(Entity.class, AABB(this.getBlockPos()).inflate(8.0))

            for (`element$iv` in entities) {
               val cap: IEnergyStorage = if (`element$iv` as Entity != null)
                  (`element$iv` as Entity).getCapability(EnergyStorage.ENTITY, null) as IEnergyStorage
                  else
                  null
                  if (cap != null && cap.canReceive()) {
                  cap.receiveEnergy(Integer.MAX_VALUE, false)
               }
            }
         }
      }
   }

   private fun chargeBlock() {
      if (this.level != null) {
         val level: Level = this.level

         for (direction in CreativeChargingStationBlockEntity.EntriesMappings.entries$0) {
            val var10000: BlockEntity = level.getBlockEntity(this.getBlockPos().relative(direction))
            if (var10000 != null) {
               val energy: IEnergyStorage = level.getCapability(EnergyStorage.BLOCK, var10000.getBlockPos(), direction) as IEnergyStorage
               if (energy != null
                  && var10000 !is CreativeChargingStationBlockEntity
                  && energy.canReceive()
                  && energy.getEnergyStored() < energy.getMaxEnergyStored()) {
                  energy.receiveEnergy(Integer.MAX_VALUE, false)
                  var10000.setChanged()
               }
            }
         }
      }
   }

   public fun getEnergyStorage(side: Direction?): IEnergyStorage {
      return this.energyStorage
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      this.showRange = tag.getBoolean("ShowRange")
   }

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      tag.putBoolean("ShowRange", this.showRange)
   }

   public companion object {
      public const val CHARGE_RADIUS: Int = 8

      public fun serverTick(pLevel: Level, pPos: BlockPos, pState: BlockState, blockEntity: CreativeChargingStationBlockEntity) {
         blockEntity.chargeEntity()
         blockEntity.chargeBlock()
      }
   }
}
