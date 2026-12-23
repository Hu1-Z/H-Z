package com.atsuishio.superbwarfare.init

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Type
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.KeyMapping
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.settings.IKeyConflictContext
import net.neoforged.neoforge.client.settings.KeyConflictContext
import net.neoforged.neoforge.client.settings.KeyModifier
import org.jetbrains.annotations.NotNull

@EventBusSubscriber([Dist.CLIENT])
@SourceDebugExtension(["SMAP\nModKeyMappings.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModKeyMappings.kt\ncom/atsuishio/superbwarfare/init/ModKeyMappings\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,152:1\n1869#2,2:153\n*S KotlinDebug\n*F\n+ 1 ModKeyMappings.kt\ncom/atsuishio/superbwarfare/init/ModKeyMappings\n*L\n149#1:153,2\n*E\n"])
public object ModKeyMappings {
   public const val CATEGORY: String = "key.categories.superbwarfare"
   private final val KEYS: MutableList<KeyMapping> = ArrayList() as java.util.List

   @JvmField
   @NotNull
   public final val MOVE_FORWARD: KeyMapping = registerKey$default(INSTANCE, "move_forward", 87, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MOVE_BACKWARD: KeyMapping = registerKey$default(INSTANCE, "move_backward", 83, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MOVE_LEFT: KeyMapping = registerKey$default(INSTANCE, "move_left", 65, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MOVE_RIGHT: KeyMapping = registerKey$default(INSTANCE, "move_right", 68, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MOVE_SPACE: KeyMapping = registerKey$default(INSTANCE, "move_space", 32, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MOVE_SHIFT: KeyMapping = registerKey$default(INSTANCE, "move_shift", 340, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MOVE_CTRL: KeyMapping = registerKey$default(INSTANCE, "move_ctrl", 341, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val RELOAD: KeyMapping = registerKey$default(INSTANCE, "reload", 82, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val FIRE_MODE: KeyMapping = registerKey$default(INSTANCE, "fire_mode", 78, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val SENSITIVITY_INCREASE: KeyMapping = registerKey$default(INSTANCE, "sensitivity_increase", 266, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val SENSITIVITY_REDUCE: KeyMapping = registerKey$default(INSTANCE, "sensitivity_reduce", 267, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val INTERACT: KeyMapping = registerKey$default(INSTANCE, "interact", 88, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val DISMOUNT: KeyMapping = registerKey$default(INSTANCE, "dismount", 342, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val BREATH: KeyMapping = registerKey$default(INSTANCE, "breath", 341, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val CHANGE_SEAT: KeyMapping = registerKey$default(INSTANCE, "change_seat", 340, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val CONFIG: KeyMapping = registerKey$default(INSTANCE, "config", 79, KeyConflictContext.IN_GAME, KeyModifier.ALT, null, 16, null)

   @JvmField
   @NotNull
   public final val EDIT_MODE: KeyMapping = registerKey$default(INSTANCE, "edit_mode", 72, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val CHANGE_AMMO_FORWARD: KeyMapping = registerKey$default(INSTANCE, "change_ammo_forward", 263, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val CHANGE_AMMO_BACKWARD: KeyMapping = registerKey$default(INSTANCE, "change_ammo_backward", 262, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val CHANGE_FIRE_MODE_FORWARD: KeyMapping = registerKey$default(INSTANCE, "change_fire_mode_forward", 265, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val CHANGE_FIRE_MODE_BACKWARD: KeyMapping = registerKey$default(INSTANCE, "change_fire_mode_backward", 264, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val UNLOAD: KeyMapping = registerKey$default(INSTANCE, "unload", InputConstants.UNKNOWN.getValue(), null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val UNLOAD_PASSENGERS: KeyMapping = registerKey$default(INSTANCE, "unload_passengers", 85, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val DISCONNECT_TOWING: KeyMapping = registerKey$default(INSTANCE, "disconnect_towing", 89, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val FIRE: KeyMapping = registerKey$default(INSTANCE, "fire", 0, null, null, Type.MOUSE, 12, null)

   @JvmField
   @NotNull
   public final val HOLD_ZOOM: KeyMapping = registerKey$default(INSTANCE, "hold_zoom", 1, null, null, Type.MOUSE, 12, null)

   @JvmField
   @NotNull
   public final val SWITCH_ZOOM: KeyMapping = registerKey$default(INSTANCE, "switch_zoom", -1, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val RELEASE_DECOY: KeyMapping = registerKey$default(INSTANCE, "release_decoy", 86, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val FREE_CAMERA: KeyMapping = registerKey$default(INSTANCE, "free_camera", 67, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MELEE: KeyMapping = registerKey$default(INSTANCE, "melee", 86, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val VEHICLE_SEEK: KeyMapping = registerKey$default(INSTANCE, "vehicle_seek", 88, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val MARK: KeyMapping = registerKey$default(INSTANCE, "mark", 2, null, null, Type.MOUSE, 12, null)

   @JvmField
   @NotNull
   public final val ACTIVE_THERMAL_IMAGING: KeyMapping = registerKey$default(INSTANCE, "active_thermal_imaging", 75, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val LOITER_CONFIG: KeyMapping = registerKey$default(INSTANCE, "loiter_config", 74, null, null, null, 28, null)

   @JvmField
   @NotNull
   public final val TOGGLE_TACTICAL_MAP: KeyMapping = registerKey$default(INSTANCE, "toggle_tactical_map", 77, null, null, null, 28, null)

   private fun registerKey(
      name: String,
      code: Int,
      conflictContext: KeyConflictContext = KeyConflictContext.IN_GAME,
      modifier: KeyModifier = KeyModifier.NONE,
      type: Type = Type.KEYSYM
   ): KeyMapping {
      val key: KeyMapping = KeyMapping("key.superbwarfare.$name", conflictContext as IKeyConflictContext, modifier, type, code, "key.categories.superbwarfare")
      KEYS.add(key)
      return key
   }

   @SubscribeEvent
   public fun registerKeyMappings(event: RegisterKeyMappingsEvent) {
      for (`element$iv` in KEYS) {
         event.register(`element$iv` as KeyMapping)
      }
   }
}
