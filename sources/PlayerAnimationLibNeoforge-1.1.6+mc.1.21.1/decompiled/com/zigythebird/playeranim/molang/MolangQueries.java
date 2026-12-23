package com.zigythebird.playeranim.molang;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.molang.MolangLoader;
import com.zigythebird.playeranimcore.molang.QueryBinding;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentUser;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

public final class MolangQueries {
   public static final String ACTOR_COUNT = "actor_count";
   public static final String BLOCKING = "blocking";
   public static final String BODY_X_ROTATION = "body_x_rotation";
   public static final String BODY_Y_ROTATION = "body_y_rotation";
   public static final String CARDINAL_FACING = "cardinal_facing";
   public static final String CARDINAL_FACING_2D = "cardinal_facing_2d";
   public static final String CARDINAL_PLAYER_FACING = "cardinal_player_facing";
   public static final String DAY = "day";
   public static final String DEATH_TICKS = "death_ticks";
   public static final String DISTANCE_FROM_CAMERA = "distance_from_camera";
   public static final String EQUIPMENT_COUNT = "equipment_count";
   public static final String FRAME_ALPHA = "frame_alpha";
   public static final String GET_ACTOR_INFO_ID = "get_actor_info_id";
   public static final String GROUND_SPEED = "ground_speed";
   public static final String HAS_CAPE = "has_cape";
   public static final String HAS_COLLISION = "has_collision";
   public static final String HAS_GRAVITY = "has_gravity";
   public static final String HAS_HEAD_GEAR = "has_head_gear";
   public static final String HAS_OWNER = "has_owner";
   public static final String HAS_PLAYER_RIDER = "has_player_rider";
   public static final String HAS_RIDER = "has_rider";
   public static final String HEAD_X_ROTATION = "head_x_rotation";
   public static final String HEAD_Y_ROTATION = "head_y_rotation";
   public static final String HEALTH = "health";
   public static final String HURT_TIME = "hurt_time";
   public static final String INVULNERABLE_TICKS = "invulnerable_ticks";
   public static final String IS_ALIVE = "is_alive";
   public static final String IS_ANGRY = "is_angry";
   public static final String IS_BABY = "is_baby";
   public static final String IS_BREATHING = "is_breathing";
   public static final String IS_FIRE_IMMUNE = "is_fire_immune";
   public static final String IS_FIRST_PERSON = "is_first_person";
   public static final String IS_IN_CONTACT_WITH_WATER = "is_in_contact_with_water";
   public static final String IS_IN_LAVA = "is_in_lava";
   public static final String IS_IN_WATER = "is_in_water";
   public static final String IS_IN_WATER_OR_RAIN = "is_in_water_or_rain";
   public static final String IS_INVISIBLE = "is_invisible";
   public static final String IS_LEASHED = "is_leashed";
   public static final String IS_MOVING = "is_moving";
   public static final String IS_ON_FIRE = "is_on_fire";
   public static final String IS_ON_GROUND = "is_on_ground";
   public static final String IS_RIDING = "is_riding";
   public static final String IS_SADDLED = "is_saddled";
   public static final String IS_SILENT = "is_silent";
   public static final String IS_SLEEPING = "is_sleeping";
   public static final String IS_SNEAKING = "is_sneaking";
   public static final String IS_SPRINTING = "is_sprinting";
   public static final String IS_SWIMMING = "is_swimming";
   public static final String IS_USING_ITEM = "is_using_item";
   public static final String IS_WALL_CLIMBING = "is_wall_climbing";
   public static final String LIFE_TIME = "life_time";
   public static final String LIMB_SWING = "limb_swing";
   public static final String LIMB_SWING_AMOUNT = "limb_swing_amount";
   public static final String MAIN_HAND_ITEM_MAX_DURATION = "main_hand_item_max_duration";
   public static final String MAIN_HAND_ITEM_USE_DURATION = "main_hand_item_use_duration";
   public static final String MAX_HEALTH = "max_health";
   public static final String MOON_BRIGHTNESS = "moon_brightness";
   public static final String MOON_PHASE = "moon_phase";
   public static final String MOVEMENT_DIRECTION = "movement_direction";
   public static final String PLAYER_LEVEL = "player_level";
   public static final String RIDER_BODY_X_ROTATION = "rider_body_x_rotation";
   public static final String RIDER_BODY_Y_ROTATION = "rider_body_y_rotation";
   public static final String RIDER_HEAD_X_ROTATION = "rider_head_x_rotation";
   public static final String RIDER_HEAD_Y_ROTATION = "rider_head_y_rotation";
   public static final String SCALE = "scale";
   public static final String SLEEP_ROTATION = "sleep_rotation";
   public static final String TIME_OF_DAY = "time_of_day";
   public static final String TIME_STAMP = "time_stamp";
   public static final String VERTICAL_SPEED = "vertical_speed";
   public static final String YAW_SPEED = "yaw_speed";

   public static void setDefaultQueryValues(QueryBinding<AnimationController> binding) {
      MolangLoader.setDoubleQuery(binding, "actor_count", actor -> Minecraft.getInstance().levelRenderer.renderedEntities);
      MolangLoader.setDoubleQuery(binding, "cardinal_player_facing", actor -> ((PlayerAnimationController)actor).getPlayer().getDirection().ordinal());
      MolangLoader.setDoubleQuery(binding, "day", actor -> ((PlayerAnimationController)actor).getPlayer().level().getGameTime() / 24000.0);
      MolangLoader.setDoubleQuery(binding, "frame_alpha", actor -> actor.getAnimationData().getPartialTick());
      MolangLoader.setBoolQuery(binding, "has_cape", actor -> ((PlayerAnimationController)actor).getPlayer().getSkin().capeTexture() != null);
      MolangLoader.setBoolQuery(
         binding,
         "is_first_person",
         actor -> ((PlayerAnimationController)actor).getPlayer().isLocalPlayer() && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
      );
      MolangLoader.setDoubleQuery(binding, "life_time", actor -> actor.isActive() ? actor.getAnimationTime() : 0.0);
      MolangLoader.setDoubleQuery(binding, "moon_brightness", actor -> ((PlayerAnimationController)actor).getPlayer().level().getMoonBrightness());
      MolangLoader.setDoubleQuery(binding, "moon_phase", actor -> ((PlayerAnimationController)actor).getPlayer().level().getMoonPhase());
      MolangLoader.setDoubleQuery(binding, "player_level", actor -> ((PlayerAnimationController)actor).getPlayer().experienceLevel);
      MolangLoader.setDoubleQuery(binding, "time_of_day", actor -> ((PlayerAnimationController)actor).getPlayer().level().getDayTime() / 24000.0);
      MolangLoader.setDoubleQuery(binding, "time_stamp", actor -> ((PlayerAnimationController)actor).getPlayer().level().getGameTime());
      setDefaultEntityQueryValues(binding);
      setDefaultLivingEntityQueryValues(binding);
   }

   private static void setDefaultEntityQueryValues(QueryBinding<AnimationController> binding) {
      MolangLoader.setDoubleQuery(
         binding, "body_x_rotation", actor -> ((PlayerAnimationController)actor).getPlayer().getViewXRot(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(
         binding,
         "body_y_rotation",
         actor -> ((PlayerAnimationController)actor).getPlayer() instanceof LivingEntity living
            ? Mth.lerp(actor.getAnimationData().getPartialTick(), living.yBodyRotO, living.yBodyRot)
            : ((PlayerAnimationController)actor).getPlayer().getViewYRot(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(binding, "cardinal_facing", actor -> ((PlayerAnimationController)actor).getPlayer().getDirection().get3DDataValue());
      MolangLoader.setDoubleQuery(binding, "cardinal_facing_2d", actor -> {
         int directionId = ((PlayerAnimationController)actor).getPlayer().getDirection().get3DDataValue();
         return directionId < 2 ? 6.0 : directionId;
      });
      MolangLoader.setDoubleQuery(
         binding,
         "distance_from_camera",
         actor -> Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(((PlayerAnimationController)actor).getPlayer().position())
      );
      MolangLoader.setDoubleQuery(binding, "get_actor_info_id", actor -> ((PlayerAnimationController)actor).getPlayer().getId());
      MolangLoader.setDoubleQuery(
         binding,
         "equipment_count",
         actor -> ((PlayerAnimationController)actor).getPlayer() instanceof EquipmentUser armorable
            ? Arrays.stream(EquipmentSlot.values()).filter(EquipmentSlot::isArmor).filter(slot -> !armorable.getItemBySlot(slot).isEmpty()).count()
            : 0L
      );
      MolangLoader.setBoolQuery(binding, "has_collision", actor -> !((PlayerAnimationController)actor).getPlayer().noPhysics);
      MolangLoader.setBoolQuery(binding, "has_gravity", actor -> !((PlayerAnimationController)actor).getPlayer().isNoGravity());
      MolangLoader.setBoolQuery(
         binding, "has_owner", actor -> ((PlayerAnimationController)actor).getPlayer() instanceof OwnableEntity ownable && ownable.getOwner() != null
      );
      MolangLoader.setBoolQuery(binding, "has_player_rider", actor -> ((PlayerAnimationController)actor).getPlayer().hasPassenger(Player.class::isInstance));
      MolangLoader.setBoolQuery(binding, "has_rider", actor -> ((PlayerAnimationController)actor).getPlayer().isVehicle());
      MolangLoader.setBoolQuery(binding, "is_alive", actor -> ((PlayerAnimationController)actor).getPlayer().isAlive());
      MolangLoader.setBoolQuery(
         binding, "is_angry", actor -> ((PlayerAnimationController)actor).getPlayer() instanceof NeutralMob neutralMob && neutralMob.isAngry()
      );
      MolangLoader.setBoolQuery(
         binding,
         "is_breathing",
         actor -> ((PlayerAnimationController)actor).getPlayer().getAirSupply() >= ((PlayerAnimationController)actor).getPlayer().getMaxAirSupply()
      );
      MolangLoader.setBoolQuery(binding, "is_fire_immune", actor -> ((PlayerAnimationController)actor).getPlayer().getType().fireImmune());
      MolangLoader.setBoolQuery(binding, "is_invisible", actor -> ((PlayerAnimationController)actor).getPlayer().isInvisible());
      MolangLoader.setBoolQuery(binding, "is_in_contact_with_water", actor -> ((PlayerAnimationController)actor).getPlayer().isInWaterOrRain());
      MolangLoader.setBoolQuery(binding, "is_in_lava", actor -> ((PlayerAnimationController)actor).getPlayer().isInLava());
      MolangLoader.setBoolQuery(binding, "is_in_water", actor -> ((PlayerAnimationController)actor).getPlayer().isInWater());
      MolangLoader.setBoolQuery(binding, "is_in_water_or_rain", actor -> ((PlayerAnimationController)actor).getPlayer().isInWaterOrRain());
      MolangLoader.setBoolQuery(
         binding, "is_leashed", actor -> ((PlayerAnimationController)actor).getPlayer() instanceof Leashable leashable && leashable.isLeashed()
      );
      MolangLoader.setBoolQuery(binding, "is_moving", actor -> actor.getAnimationData().isMoving());
      MolangLoader.setBoolQuery(binding, "is_on_fire", actor -> ((PlayerAnimationController)actor).getPlayer().isOnFire());
      MolangLoader.setBoolQuery(binding, "is_on_ground", actor -> ((PlayerAnimationController)actor).getPlayer().onGround());
      MolangLoader.setBoolQuery(binding, "is_riding", actor -> ((PlayerAnimationController)actor).getPlayer().isPassenger());
      MolangLoader.setBoolQuery(binding, "is_silent", actor -> ((PlayerAnimationController)actor).getPlayer().isSilent());
      MolangLoader.setBoolQuery(binding, "is_sneaking", actor -> ((PlayerAnimationController)actor).getPlayer().isCrouching());
      MolangLoader.setBoolQuery(binding, "is_sprinting", actor -> ((PlayerAnimationController)actor).getPlayer().isSprinting());
      MolangLoader.setBoolQuery(binding, "is_swimming", actor -> ((PlayerAnimationController)actor).getPlayer().isSwimming());
      MolangLoader.setDoubleQuery(
         binding,
         "movement_direction",
         actor -> actor.getAnimationData().isMoving()
            ? Direction.getNearest(((PlayerAnimationController)actor).getPlayer().getDeltaMovement()).get3DDataValue()
            : 6.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_body_x_rotation",
         actor -> ((PlayerAnimationController)actor).getPlayer().isVehicle()
            ? (
               ((PlayerAnimationController)actor).getPlayer().getFirstPassenger() instanceof LivingEntity
                  ? 0.0
                  : ((PlayerAnimationController)actor).getPlayer().getFirstPassenger().getViewXRot(actor.getAnimationData().getPartialTick())
            )
            : 0.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_body_y_rotation",
         actor -> ((PlayerAnimationController)actor).getPlayer().isVehicle()
            ? (
               ((PlayerAnimationController)actor).getPlayer().getFirstPassenger() instanceof LivingEntity living
                  ? Mth.lerp(actor.getAnimationData().getPartialTick(), living.yBodyRotO, living.yBodyRot)
                  : ((PlayerAnimationController)actor).getPlayer().getFirstPassenger().getViewYRot(actor.getAnimationData().getPartialTick())
            )
            : 0.0F
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_head_x_rotation",
         actor -> ((PlayerAnimationController)actor).getPlayer().getFirstPassenger() instanceof LivingEntity living
            ? living.getViewXRot(actor.getAnimationData().getPartialTick())
            : 0.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_head_y_rotation",
         actor -> ((PlayerAnimationController)actor).getPlayer().getFirstPassenger() instanceof LivingEntity living
            ? living.getViewYRot(actor.getAnimationData().getPartialTick())
            : 0.0
      );
      MolangLoader.setDoubleQuery(binding, "vertical_speed", actor -> ((PlayerAnimationController)actor).getPlayer().getDeltaMovement().y);
      MolangLoader.setDoubleQuery(
         binding, "yaw_speed", actor -> ((PlayerAnimationController)actor).getPlayer().getYRot() - ((PlayerAnimationController)actor).getPlayer().yRotO
      );
   }

   private static void setDefaultLivingEntityQueryValues(QueryBinding<AnimationController> binding) {
      MolangLoader.setBoolQuery(binding, "blocking", actor -> ((PlayerAnimationController)actor).getPlayer().isBlocking());
      MolangLoader.setDoubleQuery(
         binding,
         "death_ticks",
         actor -> ((PlayerAnimationController)actor).getPlayer().deathTime == 0
            ? 0.0
            : ((PlayerAnimationController)actor).getPlayer().deathTime + actor.getAnimationData().getPartialTick()
      );
      MolangLoader.setDoubleQuery(binding, "ground_speed", actor -> ((PlayerAnimationController)actor).getPlayer().getDeltaMovement().horizontalDistance());
      MolangLoader.setBoolQuery(binding, "has_head_gear", actor -> !((PlayerAnimationController)actor).getPlayer().getItemBySlot(EquipmentSlot.HEAD).isEmpty());
      MolangLoader.setDoubleQuery(
         binding, "head_x_rotation", actor -> ((PlayerAnimationController)actor).getPlayer().getViewXRot(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(
         binding, "head_y_rotation", actor -> ((PlayerAnimationController)actor).getPlayer().getViewYRot(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(binding, "health", actor -> ((PlayerAnimationController)actor).getPlayer().getHealth());
      MolangLoader.setDoubleQuery(
         binding,
         "hurt_time",
         actor -> ((PlayerAnimationController)actor).getPlayer().hurtTime == 0
            ? 0.0
            : ((PlayerAnimationController)actor).getPlayer().hurtTime - actor.getAnimationData().getPartialTick()
      );
      MolangLoader.setDoubleQuery(
         binding,
         "invulnerable_ticks",
         actor -> ((PlayerAnimationController)actor).getPlayer().invulnerableTime == 0
            ? 0.0
            : ((PlayerAnimationController)actor).getPlayer().invulnerableTime - actor.getAnimationData().getPartialTick()
      );
      MolangLoader.setBoolQuery(binding, "is_baby", actor -> ((PlayerAnimationController)actor).getPlayer().isBaby());
      MolangLoader.setBoolQuery(binding, "is_sleeping", actor -> ((PlayerAnimationController)actor).getPlayer().isSleeping());
      MolangLoader.setBoolQuery(binding, "is_using_item", actor -> ((PlayerAnimationController)actor).getPlayer().isUsingItem());
      MolangLoader.setBoolQuery(binding, "is_wall_climbing", actor -> ((PlayerAnimationController)actor).getPlayer().onClimbable());
      MolangLoader.setDoubleQuery(binding, "limb_swing", actor -> ((PlayerAnimationController)actor).getPlayer().walkAnimation.position());
      MolangLoader.setDoubleQuery(
         binding, "limb_swing_amount", actor -> ((PlayerAnimationController)actor).getPlayer().walkAnimation.speed(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(
         binding,
         "main_hand_item_max_duration",
         actor -> ((PlayerAnimationController)actor).getPlayer().getMainHandItem().getUseDuration(((PlayerAnimationController)actor).getPlayer())
      );
      MolangLoader.setDoubleQuery(
         binding,
         "main_hand_item_use_duration",
         actor -> ((PlayerAnimationController)actor).getPlayer().getUsedItemHand() == InteractionHand.MAIN_HAND
            ? ((PlayerAnimationController)actor).getPlayer().getTicksUsingItem() / 20.0 + actor.getAnimationData().getPartialTick()
            : 0.0
      );
      MolangLoader.setDoubleQuery(binding, "max_health", actor -> ((PlayerAnimationController)actor).getPlayer().getMaxHealth());
      MolangLoader.setDoubleQuery(binding, "scale", actor -> ((PlayerAnimationController)actor).getPlayer().getScale());
      MolangLoader.setDoubleQuery(
         binding,
         "sleep_rotation",
         actor -> Optional.ofNullable(((PlayerAnimationController)actor).getPlayer().getBedOrientation())
            .<Float>map(Direction::toYRot)
            .orElse(0.0F)
            .floatValue()
      );
   }
}
