package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.sounds.SoundEvent
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModSounds {
   public final val REGISTRY: DeferredRegister<SoundEvent>

   @JvmField
   @NotNull
   public final val SHOCK: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("shock")

   @JvmField
   @NotNull
   public final val ELECTRIC: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("electric")

   @JvmField
   @NotNull
   public final val MELEE_HIT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("melee_hit")

   @JvmField
   @NotNull
   public final val TRIGGER_CLICK: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("trigger_click")

   @JvmField
   @NotNull
   public final val HIT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("hit")

   @JvmField
   @NotNull
   public final val TARGET_DOWN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("targetdown")

   @JvmField
   @NotNull
   public final val INDICATION: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("indication")

   @JvmField
   @NotNull
   public final val INDICATION_VEHICLE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("indication_vehicle")

   @JvmField
   @NotNull
   public final val JUMP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("jump")

   @JvmField
   @NotNull
   public final val DOUBLE_JUMP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("doublejump")

   @JvmField
   @NotNull
   public final val MINI_EXPLOSION: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("mini_explosion")

   @JvmField
   @NotNull
   public final val EXPLOSION_CLOSE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("explosion_close")

   @JvmField
   @NotNull
   public final val EXPLOSION_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("explosion_far")

   @JvmField
   @NotNull
   public final val EXPLOSION_VERY_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("explosion_very_far")

   @JvmField
   @NotNull
   public final val HUGE_EXPLOSION_CLOSE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("huge_explosion_close")

   @JvmField
   @NotNull
   public final val HUGE_EXPLOSION_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("huge_explosion_far")

   @JvmField
   @NotNull
   public final val HUGE_EXPLOSION_VERY_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("huge_explosion_very_far")

   @JvmField
   @NotNull
   public final val EPIC_EXPLOSION_CLOSE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("epic_explosion_close")

   @JvmField
   @NotNull
   public final val EPIC_EXPLOSION_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("epic_explosion_far")

   @JvmField
   @NotNull
   public final val EPIC_EXPLOSION_VERY_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("epic_explosion_very_far")

   @JvmField
   @NotNull
   public final val EXPLOSION_WATER: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("explosion_water")

   @JvmField
   @NotNull
   public final val EXPLOSION_AIR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("explosion_air")

   @JvmField
   @NotNull
   public final val OUCH: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("ouch")

   @JvmField
   @NotNull
   public final val STEP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("step")

   @JvmField
   @NotNull
   public final val GROWL: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("growl")

   @JvmField
   @NotNull
   public final val IDLE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("idle")

   @JvmField
   @NotNull
   public final val HENG: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("heng")

   @JvmField
   @NotNull
   public final val STEEL_COIL_MOVE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("steel_coil_move")

   @JvmField
   @NotNull
   public final val LAND: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("land")

   @JvmField
   @NotNull
   public final val HIT_WATER: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("hit_water")

   @JvmField
   @NotNull
   public final val HEADSHOT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("headshot")

   @JvmField
   @NotNull
   public final val MORTAR_FIRE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("mortar_fire")

   @JvmField
   @NotNull
   public final val FIRE_RATE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("firerate")

   @JvmField
   @NotNull
   public final val CANNON_ZOOM_IN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("cannon_zoom_in")

   @JvmField
   @NotNull
   public final val CANNON_ZOOM_OUT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("cannon_zoom_out")

   @JvmField
   @NotNull
   public final val BULLET_SUPPLY: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bullet_supply")

   @JvmField
   @NotNull
   public final val ADJUST_FOV: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("adjust_fov")

   @JvmField
   @NotNull
   public final val GRENADE_PULL: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("grenade_pull")

   @JvmField
   @NotNull
   public final val GRENADE_THROW: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("grenade_throw")

   @JvmField
   @NotNull
   public final val EDIT_MODE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("edit_mode")

   @JvmField
   @NotNull
   public final val EDIT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("edit")

   @JvmField
   @NotNull
   public final val SHELL_CASING_NORMAL: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("shell_casing_normal")

   @JvmField
   @NotNull
   public final val SHELL_CASING_SHOTGUN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("shell_casing_shotgun")

   @JvmField
   @NotNull
   public final val SHELL_CASING_50CAL: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("shell_casing_50cal")

   @JvmField
   @NotNull
   public final val OPEN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("open")

   @JvmField
   @NotNull
   public final val ANNIHILATOR_RELOAD: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("annihilator_reload")

   @JvmField
   @NotNull
   public final val RADAR_SEARCH_START: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("radar_search_start")

   @JvmField
   @NotNull
   public final val RADAR_SEARCH_IDLE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("radar_search_idle")

   @JvmField
   @NotNull
   public final val RADAR_SEARCH_END: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("radar_search_end")

   @JvmField
   @NotNull
   public final val INTO_CANNON: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("into_cannon")

   @JvmField
   @NotNull
   public final val LOW_HEALTH: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("low_health")

   @JvmField
   @NotNull
   public final val NO_HEALTH: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("no_health")

   @JvmField
   @NotNull
   public final val LOCKING_WARNING: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("locking_warning")

   @JvmField
   @NotNull
   public final val LOCKED_WARNING: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("locked_warning")

   @JvmField
   @NotNull
   public final val MISSILE_WARNING: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("missile_warning")

   @JvmField
   @NotNull
   public final val LUNGE_MINE_GROWL: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("lunge_mine_growl")

   @JvmField
   @NotNull
   public final val TURRET_TURN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("turret_turn")

   @JvmField
   @NotNull
   public final val C4_BEEP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("c4_beep")

   @JvmField
   @NotNull
   public final val C4_FINAL: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("c4_final")

   @JvmField
   @NotNull
   public final val C4_THROW: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("c4_throw")

   @JvmField
   @NotNull
   public final val C4_DETONATOR_CLICK: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("c4_detonator_click")

   @JvmField
   @NotNull
   public final val SMOKE_FIRE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("smoke_fire")

   @JvmField
   @NotNull
   public final val ROCKET_FLY: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("rocket_fly")

   @JvmField
   @NotNull
   public final val SHELL_FLY: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("shell_fly")

   @JvmField
   @NotNull
   public final val ROCKET_ENGINE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("rocket_engine")

   @JvmField
   @NotNull
   public final val BOMB_RELEASE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bomb_release")

   @JvmField
   @NotNull
   public final val MISSILE_START: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("missile_start")

   @JvmField
   @NotNull
   public final val OVERHEAT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("overheat")

   @JvmField
   @NotNull
   public final val BOCEK_ZOOM_FIRE_1P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bocek_zoom_fire_1p")

   @JvmField
   @NotNull
   public final val BOCEK_ZOOM_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bocek_zoom_fire_3p")

   @JvmField
   @NotNull
   public final val BOCEK_SHATTER_CAP_FIRE_1P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bocek_shatter_cap_fire_1p")

   @JvmField
   @NotNull
   public final val BOCEK_SHATTER_CAP_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bocek_shatter_cap_fire_3p")

   @JvmField
   @NotNull
   public final val BOCEK_PULL_1P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bocek_pull_1p")

   @JvmField
   @NotNull
   public final val BOCEK_PULL_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("bocek_pull_3p")

   @JvmField
   @NotNull
   public final val IGLA_FIRE_1P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("igla_9k38_fire_1p")

   @JvmField
   @NotNull
   public final val IGLA_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("igla_9k38_fire_3p")

   @JvmField
   @NotNull
   public final val IGLA_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("igla_9k38_far")

   @JvmField
   @NotNull
   public final val JAVELIN_FIRE_1P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("javelin_fire_1p")

   @JvmField
   @NotNull
   public final val JAVELIN_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("javelin_fire_3p")

   @JvmField
   @NotNull
   public final val JAVELIN_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("javelin_far")

   @JvmField
   @NotNull
   public final val MINIGUN_ROTATE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("minigun_rotate")

   @JvmField
   @NotNull
   public final val QL_1031_CHARGE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("ql_1031_charge")

   @JvmField
   @NotNull
   public final val REPAIRING: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("repairing")

   @JvmField
   @NotNull
   public final val RPG_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("rpg_fire_3p")

   @JvmField
   @NotNull
   public final val SECONDARY_CATACLYSM_FIRE_1P_CHARGE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("secondary_cataclysm_fire_1p_charge")

   @JvmField
   @NotNull
   public final val SECONDARY_CATACLYSM_FIRE_3P_CHARGE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("secondary_cataclysm_fire_3p_charge")

   @JvmField
   @NotNull
   public final val SECONDARY_CATACLYSM_FAR_CHARGE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("secondary_cataclysm_far_charge")

   @JvmField
   @NotNull
   public final val SECONDARY_CATACLYSM_VERYFAR_CHARGE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("secondary_cataclysm_veryfar_charge")

   @JvmField
   @NotNull
   public final val SENTINEL_CHARGE_FIRE_1P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("sentinel_charge_fire_1p")

   @JvmField
   @NotNull
   public final val SENTINEL_CHARGE_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("sentinel_charge_fire_3p")

   @JvmField
   @NotNull
   public final val SENTINEL_CHARGE_FAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("sentinel_charge_far")

   @JvmField
   @NotNull
   public final val SENTINEL_CHARGE_VERYFAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("sentinel_charge_veryfar")

   @JvmField
   @NotNull
   public final val SENTINEL_CHARGE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("sentinel_charge")

   @JvmField
   @NotNull
   public final val STAR_RECOVER: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("star_recover")

   @JvmField
   @NotNull
   public final val MISSILE_LOCKING: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("missile_locking")

   @JvmField
   @NotNull
   public final val MISSILE_LOCKED: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("missile_locked")

   @JvmField
   @NotNull
   public final val SMALL_ROCKET_FIRE_3P: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("small_rocket_fire_3p")

   @JvmField
   @NotNull
   public final val DECOY_RELEASE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("decoy_release")

   @JvmField
   @NotNull
   public final val DECOY_RELEASE_FIRST: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("decoy_release_first")

   @JvmField
   @NotNull
   public final val DECOY_RELOAD: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("decoy_reload")

   @JvmField
   @NotNull
   public final val WHEEL_VEHICLE_STEP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("wheel_vehicle_step")

   @JvmField
   @NotNull
   public final val WHEEL_VEHICLE_SKIP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("wheel_vehicle_skip")

   @JvmField
   @NotNull
   public final val TRACK_VEHICLE_STEP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("track_vehicle_step")

   @JvmField
   @NotNull
   public final val TRACK_VEHICLE_SKIP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("track_vehicle_skip")

   @JvmField
   @NotNull
   public final val VEHICLE_SWIM: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("vehicle_swim")

   @JvmField
   @NotNull
   public final val VEHICLE_STRIKE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("vehicle_strike")

   @JvmField
   @NotNull
   public final val TURRET_BURN_START: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("turret_burn_start")

   @JvmField
   @NotNull
   public final val TURRET_BURN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("turret_burn")

   @JvmField
   @NotNull
   public final val HELI_CRASH: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("heli_crash")

   @JvmField
   @NotNull
   public final val DRONE_ENGINE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("drone_engine")

   @JvmField
   @NotNull
   public final val WHEEL_CHAIR_JUMP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("wheel_chair_jump")

   @JvmField
   @NotNull
   public final val DPS_GENERATOR_EVOLVE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("dps_generator_evolve")

   @JvmField
   @NotNull
   public final val STEEL_PIPE_HIT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("steel_pipe_hit")

   @JvmField
   @NotNull
   public final val STEEL_PIPE_DROP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("steel_pipe_drop")

   @JvmField
   @NotNull
   public final val SM0KE_GRENADE_RELEASE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("smoke_grenade_release")

   @JvmField
   @NotNull
   public final val HAND_WHEEL_ROT: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("hand_wheel_rot")

   @JvmField
   @NotNull
   public final val MEDIUM_ROCKET_FIRE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("medium_rocket_fire")

   @JvmField
   @NotNull
   public final val TYPE_63_RELOAD: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("ty63_reload")

   @JvmField
   @NotNull
   public final val PARACHUTE_OPEN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("parachute_open")

   @JvmField
   @NotNull
   public final val PARACHUTE_CLOSE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("parachute_close")

   @JvmField
   @NotNull
   public final val PTKM_1R_DEPLOY: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("ptkm_1r_deploy")

   @JvmField
   @NotNull
   public final val KNIFE_FLESH: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("knife_flesh")

   @JvmField
   @NotNull
   public final val NIGHT_VISION_ACTIVATE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("night_vision_activate")

   @JvmField
   @NotNull
   public final val STUKA: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("stuka")

   @JvmField
   @NotNull
   public final val GPWS_PULL_UP: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("pull_up")

   @JvmField
   @NotNull
   public final val GPWS_SINK_RATE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("sink_rate")

   @JvmField
   @NotNull
   public final val GPWS_TERRAIN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("terrain")

   @JvmField
   @NotNull
   public final val GPWS_TERRAIN_AHEAD: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("terrain_ahead")

   @JvmField
   @NotNull
   public final val GPWS_TOO_LOW_GEAR: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("too_low_gear")

   @JvmField
   @NotNull
   public final val GPWS_TOO_LOW_TERRAIN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("too_low_terrain")

   @JvmField
   @NotNull
   public final val HAPPIEST_GHAST_DOOR_OPEN: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("happiest_ghast_door_open")

   @JvmField
   @NotNull
   public final val HAPPIEST_GHAST_DOOR_CLOSE: DeferredHolder<SoundEvent, SoundEvent> = INSTANCE.register("happiest_ghast_door_close")

   public fun register(name: String): DeferredHolder<SoundEvent, SoundEvent> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         SoundEvent.createVariableRangeEvent(Mod.Companion.loc(`$name`))
      })
      return var10000
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, "superbwarfare")
      REGISTRY = var10000
   }
}
