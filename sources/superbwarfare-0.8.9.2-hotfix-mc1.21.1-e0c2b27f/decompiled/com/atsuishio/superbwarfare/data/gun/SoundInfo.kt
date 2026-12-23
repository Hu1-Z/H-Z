package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.data.ObjectToList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.sounds.SoundEvent

@Serializable
public class SoundInfo {
   @SerialName("Fire1P")
   public final var fire1P: SoundEvent?

   @SerialName("Fire3P")
   public final var fire3P: SoundEvent?
      private set

   @SerialName("Fire3PFar")
   public final var fire3PFar: SoundEvent?
      private set

   @SerialName("Fire3PVeryFar")
   public final var fire3PVeryFar: SoundEvent?

   @SerialName("Fire1PSilent")
   public final var fire1PSilent: SoundEvent?

   @SerialName("Fire3PSilent")
   public final var fire3PSilent: SoundEvent?

   @SerialName("Fire3PFarSilent")
   public final var fire3PFarSilent: SoundEvent?

   @SerialName("Fire3PVeryFarSilent")
   public final var fire3PVeryFarSilent: SoundEvent?

   @SerialName("ReloadNormal")
   public final var reloadNormal: SoundEvent?

   @SerialName("ReloadEmpty")
   public final var reloadEmpty: SoundEvent?

   @SerialName("VehicleReload")
   public final var vehicleReload: SoundEvent
      private set

   @SerialName("VehicleReload3p")
   public final var vehicleReload3p: SoundEvent

   @SerialName("VehicleReloadSoundTime")
   public final var vehicleReloadSoundTime: Int

   @SerialName("ReloadPrepare")
   public final var reloadPrepare: SoundEvent?

   @SerialName("ReloadPrepareEmpty")
   public final var reloadPrepareEmpty: SoundEvent?

   @SerialName("ReloadPrepareLoad")
   public final var reloadPrepareLoad: SoundEvent?

   @SerialName("ReloadLoop")
   public final var reloadLoop: SoundEvent?

   @SerialName("ReloadEnd")
   public final var reloadEnd: SoundEvent?

   @SerialName("Bolt")
   public final var bolt: SoundEvent?

   @SerialName("Change")
   public final var change: SoundEvent?

   @SerialName("Locking")
   public final var locking: SoundEvent

   @SerialName("Locked")
   public final var locked: SoundEvent

   @SerialName("FireSoundInstances")
   public final var fireSoundInstances: SoundEvent?

   @SerialName("CancellableSounds")
   public final var cancellableSounds: ObjectToList<String>

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/gun/SoundInfo##Lambda_0_342())
   );

   public companion object {
      public fun serializer(): KSerializer<SoundInfo> {
         return SoundInfo.$serializer.INSTANCE as KSerializer<SoundInfo>
      }
   }
}
