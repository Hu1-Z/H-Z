package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.FuMO25Block
import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.atsuishio.superbwarfare.tools.RadarScanner
import com.atsuishio.superbwarfare.tools.SeekTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.UUID
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.MenuProvider
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.energy.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

@SourceDebugExtension(["SMAP\nFuMO25BlockEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 FuMO25BlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/FuMO25BlockEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,355:1\n1869#2,2:356\n1#3:358\n*S KotlinDebug\n*F\n+ 1 FuMO25BlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/FuMO25BlockEntity\n*L\n86#1:356,2\n*E\n"])
public open class FuMO25BlockEntity(pPos: BlockPos, pBlockState: BlockState) : BlockEntity(ModBlockEntities.FUMO_25.get() as BlockEntityType, pPos, pBlockState),
   MenuProvider {
   private final val energyStorage: IEnergyStorage = EnergyStorage(1000000) as IEnergyStorage
   public open val modelInstance: BakedModelInstance?

   public final var type: com.atsuishio.superbwarfare.block.entity.FuMO25BlockEntity.FuncType
      internal set

   public final var powered: Boolean
      internal set

   public final var tickO: Int
      internal set

   public final var tick: Int
      internal set

   public final var ownerUUID: UUID?
      internal set

   protected final val dataAccess: ContainerEnergyData

   init {
      val var10001: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.type = FuMO25BlockEntity.FuncType.NORMAL
      this.dataAccess = object : ContainerEnergyData {
         public override operator fun get(index: Int): Long {
            var var10000: Int
            when (index) {
               0 -> var10000 = FuMO25BlockEntity.this.energyStorage.getEnergyStored()
               1 -> var10000 = FuMO25BlockEntity.this.type.ordinal()
               2 -> var10000 = if (FuMO25BlockEntity.this.powered) 1 else 0
               3 -> var10000 = FuMO25BlockEntity.this.tick
               4 -> var10000 = FuMO25BlockEntity.this.tickO
               else -> var10000 = 0
            }

            return var10000
         }

         public override operator fun set(index: Int, value: Long) {
            when (index) {
               0 -> FuMO25BlockEntity.this.energyStorage.receiveEnergy((int)value, false)
               1 -> FuMO25BlockEntity.this.type = FuMO25BlockEntity.FuncType.getEntries().get((int)value) as FuMO25BlockEntity.FuncType
               2 -> FuMO25BlockEntity.this.powered = value == 1L
               3 -> FuMO25BlockEntity.this.tick = (int)value
               4 -> FuMO25BlockEntity.this.tickO = (int)value
               else -> {}
            }
         }

         public override fun getCount(): Int {
            return 5
         }
      }
   }

   private fun setGlowEffect() {
      if (this.type === FuMO25BlockEntity.FuncType.GLOW) {
         if (this.level != null) {
            val level: Level = this.level

            for (`element$iv` in SeekTool.getEntitiesWithinRange(this.getBlockPos(), level, 64.0)) {
               val it: Entity = `element$iv` as Entity
               if (`element$iv` as Entity is LivingEntity) {
                  (it as LivingEntity).addEffect(MobEffectInstance(MobEffects.GLOWING, 110, 0, true, false))
               }
            }
         }
      }
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      val energyTag: Tag = tag.get("Energy")
      if (energyTag != null) {
         val var10000: IEnergyStorage = this.energyStorage
         (var10000 as EnergyStorage).deserializeNBT(registries, energyTag)
      }

      this.type = FuMO25BlockEntity.FuncType.getEntries().get(RangesKt.coerceIn(tag.getInt("Type"), 0, 3)) as FuMO25BlockEntity.FuncType
      this.powered = tag.getBoolean("Powered")
      this.tick = tag.getInt("Tick")
      this.tickO = tag.getInt("TickO")
      if (tag.contains("OwnerUUID")) {
         this.ownerUUID = tag.getUUID("OwnerUUID")
      }
   }

   @ParametersAreNonnullByDefault
   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      val var10002: IEnergyStorage = this.energyStorage
      tag.put("Energy", (var10002 as EnergyStorage).serializeNBT(registries))
      tag.putInt("Type", this.type.ordinal())
      tag.putBoolean("Powered", this.powered)
      tag.putInt("Tick", this.tick)
      tag.putInt("TickO", this.tickO)
      if (this.ownerUUID != null) {
         tag.putUUID("OwnerUUID", this.ownerUUID)
      }
   }

   public open fun getDisplayName(): Component {
      val var10000: MutableComponent = Component.empty()
      return var10000 as Component
   }

   public open fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu? {
      if (this.level == null) {
         return null
      } else {
         val var10004: ContainerLevelAccess = ContainerLevelAccess.create(this.level, this.getBlockPos())
         return FuMO25Menu(pContainerId, pPlayerInventory, var10004, this.dataAccess)
      }
   }

   public fun sync() {
      if (this.level != null) {
         val level: Level = this.level
         if (!this.level.isClientSide) {
            this.setChanged()
            level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3)
         }
      }
   }

   public open fun getUpdateTag(registries: Provider): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      this.saveAdditional(tag, registries)
      return tag
   }

   public open fun getUpdatePacket(): Packet<ClientGamePacketListener> {
      val var10000: ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
      return var10000 as Packet<ClientGamePacketListener>
   }

   public open fun handleUpdateTag(tag: CompoundTag, lookupProvider: Provider) {
      this.loadAdditional(tag, lookupProvider)
   }

   public open fun onDataPacket(net: Connection, pkt: ClientboundBlockEntityDataPacket, lookupProvider: Provider) {
      val var10001: CompoundTag = pkt.getTag()
      this.handleUpdateTag(var10001, lookupProvider)
   }

   public fun getEnergyStorage(): IEnergyStorage {
      return this.energyStorage
   }

   public companion object {
      public final val MODEL: ResourceLocation
      public const val MAX_ENERGY: Int = 1000000
      public const val DEFAULT_RANGE: Int = 96
      public const val MAX_RANGE: Int = 128
      public const val GLOW_RANGE: Int = 64
      public const val DEFAULT_ENERGY_COST: Int = 256
      public const val MAX_ENERGY_COST: Int = 1024
      public const val DEFAULT_MIN_ENERGY: Int = 64000
      public const val MAX_DATA_COUNT: Int = 5

      public fun serverTick(level: Level, pos: BlockPos, state: BlockState, blockEntity: FuMO25BlockEntity) {
         if (SyncConfig.SYNC_ENTITY_OVER_RANGE.get() as java.lang.Boolean) {
            val energyStorage: IEnergyStorage = blockEntity.getEnergyStorage()
            val energy: Int = energyStorage.getEnergyStored()
            blockEntity.tickO = blockEntity.tick
            if (state.getValue(FuMO25Block.POWERED as Property) as java.lang.Boolean) {
               blockEntity.tick = blockEntity.tick + 1
               blockEntity.sync()
            }

            val energyCost: Int = if (blockEntity.type === FuMO25BlockEntity.FuncType.WIDER) 1024 else 256
            if (energy < energyCost) {
               if (state.getValue(FuMO25Block.POWERED as Property) as java.lang.Boolean) {
                  level.setBlockAndUpdate(pos, state.setValue(FuMO25Block.POWERED as Property, false) as BlockState)
                  level.playSound(null, pos, ModSounds.RADAR_SEARCH_END.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
                  blockEntity.powered = false
                  BlockEntity.setChanged(level, pos, state)
               }
            } else if (!state.getValue(FuMO25Block.POWERED as Property) as java.lang.Boolean) {
               if (energy >= 64000) {
                  level.setBlockAndUpdate(pos, state.setValue(FuMO25Block.POWERED as Property, true) as BlockState)
                  level.playSound(null, pos, ModSounds.RADAR_SEARCH_START.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
                  blockEntity.powered = true
                  BlockEntity.setChanged(level, pos, state)
               }
            } else {
               energyStorage.extractEnergy(energyCost, false)
               if (blockEntity.tick == 360) {
                  level.playSound(null, pos, ModSounds.RADAR_SEARCH_IDLE.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
               }

               if (blockEntity.tick % 100 == 0) {
                  blockEntity.setGlowEffect()
               }

               val deltaT: UUID = blockEntity.ownerUUID
               if (deltaT != null) {
                  val owner: Player = level.getPlayerByUUID(deltaT)
                  if (owner != null && level is ServerLevel) {
                     val range: Int = if (blockEntity.type === FuMO25BlockEntity.FuncType.WIDER) 2048 else 1024
                     RadarScanner.INSTANCE
                        .sendRadarConfig(
                           RadarScanner.RadarConfig(
                              owner,
                              Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 2.5, (double)pos.getZ() + 0.5),
                              (double)range,
                              120.0,
                              (double)blockEntity.tick,
                              0.0,
                              RadarScanner.SearchType.VEHICLES,
                              null,
                              null,
                              false,
                              false,
                              "block_${pos.getX()}_${pos.getY()}_${pos.getZ()}",
                              false,
                              6048,
                              null
                           ),
                           level as ServerLevel
                        )
                        this.scanEntities(level as ServerLevel, pos, blockEntity, owner)
                  }
               }
            }

            val var14: Int = Math.abs(blockEntity.tick - blockEntity.tickO)

            while (blockEntity.tick > 360) {
               blockEntity.tick = blockEntity.tick - 360
               blockEntity.tickO = blockEntity.tick - var14
            }

            while (blockEntity.tick <= 0) {
               blockEntity.tick = blockEntity.tick + 360
               blockEntity.tickO = var14 + blockEntity.tick
            }
         }
      }

      public fun scanEntities(level: ServerLevel, pos: BlockPos, blockEntity: FuMO25BlockEntity, player: Player) {
         val range: Int = if (blockEntity.type === FuMO25BlockEntity.FuncType.WIDER) 2048 else 1024
         val radarPos: Vec3 = Vec3(pos.getX() + 0.5, pos.getY() + 2.5, pos.getZ() + 0.5)
         val sourceId: java.lang.String = "block_${pos.getX()}_${pos.getY()}_${pos.getZ()}"
         val config: RadarScanner.RadarConfig = RadarScanner.RadarConfig(
            player, radarPos, range, 120.0, blockEntity.tick, 0.0, RadarScanner.SearchType.VEHICLES, null, null, false, false, sourceId, true, 1952, null
         )
         RadarScanner.INSTANCE.scan(level, config).sendToClients(player, level, config.shareWithTeammates)
         val configLiving: RadarScanner.RadarConfig = RadarScanner.RadarConfig(
            player,
            radarPos,
            if (blockEntity.type === FuMO25BlockEntity.FuncType.WIDER) 96 else 128,
            120.0,
            blockEntity.tick,
            0.0,
            RadarScanner.SearchType.LIVING,
            null,
            null,
            false,
            false,
            sourceId,
            false,
            6048,
            null
         )
         RadarScanner.INSTANCE.scan(level, configLiving).sendToClients(player, level, configLiving.shareWithTeammates)
      }
   }

   public enum class FuncType {
      NORMAL,
      WIDER,
      GLOW,
      GUIDE;

      @JvmStatic
      fun getEntries(): EnumEntries<FuMO25BlockEntity.FuncType> {
         $ENTRIES
      }
   }
}
