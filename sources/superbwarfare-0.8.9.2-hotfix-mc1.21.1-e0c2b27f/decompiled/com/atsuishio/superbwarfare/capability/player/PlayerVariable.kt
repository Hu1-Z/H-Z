package com.atsuishio.superbwarfare.capability.player

import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.network.message.receive.PlayerVariablesSyncMessage
import java.util.EnumMap
import java.util.HashMap
import java.util.function.Consumer
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.util.INBTSerializable
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent
import net.neoforged.neoforge.network.PacketDistributor
import org.jetbrains.annotations.NotNull

public class PlayerVariable : INBTSerializable<CompoundTag> {
   private final var old: PlayerVariable?

   @JvmField
   @NotNull
   public final var ammo: MutableMap<Ammo, Int> = EnumMap(Ammo::class.java) as java.util.Map
      private set

   public final var activeThermalImaging: Boolean
      internal set

   public fun sync(entity: Entity) {
      if (entity.hasData(ModAttachments.PLAYER_VARIABLE)) {
         if (this.old == null || !(this.old == entity.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable)) {
            if (entity is ServerPlayer) {
               PacketDistributor.sendToPlayer(
                  entity as ServerPlayer, PlayerVariablesSyncMessage((entity as ServerPlayer).getId(), this.compareAndUpdate()), arrayOfNulls(0)
               )
            }
         }
      }
   }

   public fun watch(): PlayerVariable {
      this.old = this.copy()
      return this
   }

   public fun forceUpdate(): MutableMap<Byte, Int> {
      val map: HashMap = HashMap()

      for (type in PlayerVariable.EntriesMappings.entries$0) {
         map.put((byte)type.ordinal(), type.get(this))
      }

      map.put((byte)-1, if (this.activeThermalImaging) 1 else 0)
      return map
   }

   public fun compareAndUpdate(): MutableMap<Byte, Int> {
      val map: HashMap = HashMap()
      val var10000: PlayerVariable = if (this.old == null) PlayerVariable() else this.old
      val old: PlayerVariable = var10000

      for (type in PlayerVariable.EntriesMappings.entries$0) {
         val oldCount: Int = old.ammo.getOrDefault(type, 0).intValue()
         val newCount: Int = type.get(this)
         if (oldCount != newCount) {
            map.put((byte)type.ordinal(), newCount)
         }
      }

      if (old.activeThermalImaging != this.activeThermalImaging) {
         map.put((byte)-1, if (this.activeThermalImaging) 1 else 0)
      }

      return map
   }

   public fun writeToNBT(): CompoundTag {
      val nbt: CompoundTag = CompoundTag()

      for (type in PlayerVariable.EntriesMappings.entries$0) {
         type.set(nbt, type.get(this))
      }

      nbt.putBoolean("ActiveThermalImaging", this.activeThermalImaging)
      return nbt
   }

   public fun readFromNBT(tag: CompoundTag) {
      for (type in PlayerVariable.EntriesMappings.entries$0) {
         type.set(this, type.get(tag))
      }

      this.activeThermalImaging = tag.getBoolean("ActiveThermalImaging")
   }

   public fun copy(): PlayerVariable {
      val clone: PlayerVariable = PlayerVariable()

      for (type in PlayerVariable.EntriesMappings.entries$0) {
         type.set(clone, type.get(this))
      }

      clone.activeThermalImaging = this.activeThermalImaging
      return clone
   }

   public override operator fun equals(other: Any?): Boolean {
      if (other !is PlayerVariable) {
         return false
      } else {
         for (type in PlayerVariable.EntriesMappings.entries$0) {
            if (type.get(this) != type.get(other as PlayerVariable)) {
               return false
            }
         }

         return this.activeThermalImaging == (other as PlayerVariable).activeThermalImaging
      }
   }

   public open fun serializeNBT(provider: Provider): CompoundTag {
      return this.writeToNBT()
   }

   public open fun deserializeNBT(provider: Provider, nbt: CompoundTag) {
      this.readFromNBT(nbt)
   }

   public override fun hashCode(): Int {
      return 31 * (31 * java.lang.Boolean.hashCode(this.activeThermalImaging) + (if (this.old != null) this.old.hashCode() else 0)) + this.ammo.hashCode()
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      public fun modify(player: Player, consumer: Consumer<PlayerVariable>) {
         val cap: PlayerVariable = (player.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable).watch()
         consumer.accept(cap)
         cap.sync(player as Entity)
      }

      public fun getOrDefault(entity: Entity): PlayerVariable {
         val var10000: Any = entity.getData(ModAttachments.PLAYER_VARIABLE)
         return var10000 as PlayerVariable
      }

      @SubscribeEvent
      public fun onPlayerLoggedIn(event: PlayerLoggedInEvent) {
         val player: Player = event.getEntity()
         if (player is ServerPlayer) {
            PacketDistributor.sendToPlayer(
               player as ServerPlayer,
               PlayerVariablesSyncMessage((player as ServerPlayer).getId(), this.getOrDefault(player as Entity).compareAndUpdate()),
               arrayOfNulls(0)
            )
         }
      }

      @SubscribeEvent
      public fun onPlayerRespawn(event: PlayerRespawnEvent) {
         val player: Player = event.getEntity()
         if (player is ServerPlayer) {
            PacketDistributor.sendToPlayer(
               player as ServerPlayer,
               PlayerVariablesSyncMessage((player as ServerPlayer).getId(), this.getOrDefault(player as Entity).compareAndUpdate()),
               arrayOfNulls(0)
            )
         }
      }

      @SubscribeEvent
      public fun onPlayerChangeDimension(event: PlayerChangedDimensionEvent) {
         val player: Player = event.getEntity()
         if (player is ServerPlayer) {
            PacketDistributor.sendToPlayer(
               player as ServerPlayer,
               PlayerVariablesSyncMessage((player as ServerPlayer).getId(), this.getOrDefault(player as Entity).forceUpdate()),
               arrayOfNulls(0)
            )
         }
      }

      @SubscribeEvent
      public fun clonePlayer(event: Clone) {
         event.getOriginal().revive()
         val original: PlayerVariable = event.getOriginal().getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable
         if (!event.getEntity().level().isClientSide()) {
            event.getEntity().setData(ModAttachments.PLAYER_VARIABLE, original.copy())
         }
      }
   }
}
