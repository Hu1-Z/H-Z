package com.atsuishio.superbwarfare.data.gun.subdata

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.value.IntValue
import com.atsuishio.superbwarfare.data.gun.value.ReloadState
import com.atsuishio.superbwarfare.data.gun.value.Starter
import com.atsuishio.superbwarfare.data.gun.value.Timer
import net.minecraft.nbt.CompoundTag
import org.jetbrains.annotations.NotNull

public class Reload(data: GunData) {
   private final val data: CompoundTag

   @JvmField
   @NotNull
   public final val reloadTimer: Timer

   @JvmField
   @NotNull
   public final val prepareTimer: Timer

   @JvmField
   @NotNull
   public final val prepareLoadTimer: Timer

   @JvmField
   @NotNull
   public final val iterativeLoadTimer: Timer

   @JvmField
   @NotNull
   public final val finishTimer: Timer

   @JvmField
   @NotNull
   public final val reloadStarter: Starter

   @JvmField
   @NotNull
   public final val singleReloadStarter: Starter

   @JvmField
   @NotNull
   public final val stage3Starter: Starter

   public final val stage: IntValue

   init {
      this.data = data.data()
      this.reloadTimer = Timer(this.data, "Reload")
      this.prepareTimer = Timer(this.data, "Prepare")
      this.prepareLoadTimer = Timer(this.data, "PrepareLoad")
      this.iterativeLoadTimer = Timer(this.data, "IterativeLoad")
      this.finishTimer = Timer(this.data, "Finish")
      this.reloadStarter = Starter(this.data, "Reload")
      this.singleReloadStarter = Starter(this.data, "SingleReload")
      this.stage3Starter = Starter(this.data, "Stage3Forcefully")
      this.stage = IntValue(this.data, "ReloadStage", 0, null, 8, null)
   }

   public fun state(): ReloadState {
      var var10000: ReloadState
      when (this.data.getInt("ReloadState")) {
         1 -> var10000 = ReloadState.NORMAL_RELOADING
         2 -> var10000 = ReloadState.EMPTY_RELOADING
         else -> var10000 = ReloadState.NOT_RELOADING
      }

      return var10000
   }

   public fun normal(): Boolean {
      return this.state() === ReloadState.NORMAL_RELOADING
   }

   public fun empty(): Boolean {
      return this.state() === ReloadState.EMPTY_RELOADING
   }

   public fun setState(state: ReloadState) {
      if (state === ReloadState.NOT_RELOADING) {
         this.data.remove("ReloadState")
      } else {
         this.data.putInt("ReloadState", state.ordinal())
      }
   }

   public fun stage(): Int {
      return this.stage.get()
   }

   public fun setStage(stage: Int) {
      this.stage.set(stage)
   }

   public fun time(): Int {
      return this.reloadTimer.get()
   }

   public fun setTime(time: Int) {
      this.reloadTimer.set(time)
   }

   public fun reduce() {
      this.reloadTimer.reduce()
   }
}
