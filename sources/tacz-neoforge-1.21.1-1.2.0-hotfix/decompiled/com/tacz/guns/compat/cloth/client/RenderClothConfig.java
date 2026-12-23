package com.tacz.guns.compat.cloth.client;

import com.tacz.guns.client.renderer.crosshair.CrosshairType;
import com.tacz.guns.compat.cloth.widget.CrosshairDropdown;
import com.tacz.guns.config.client.RenderConfig;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class RenderClothConfig {
   public static void init(ConfigBuilder root, ConfigEntryBuilder entryBuilder) {
      ConfigCategory render = root.getOrCreateCategory(Component.translatable("config.tacz.client.render"));
      render.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.render.laser_fadeout"), (Boolean)RenderConfig.ENABLE_LASER_FADE_OUT.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.laser_fadeout.desc")})
            .setSaveConsumer(RenderConfig.ENABLE_LASER_FADE_OUT::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.render.muzzle_smoke"), (Boolean)RenderConfig.RENDER_MUZZLE_SMOKE.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.muzzle_smoke.desc")})
            .setSaveConsumer(RenderConfig.RENDER_MUZZLE_SMOKE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.disable_third_person_offhand_and_hotbar_gun_render"),
               (Boolean)RenderConfig.DISABLE_THIRD_PERSON_OFFHAND_AND_HOTBAR_GUN_RENDER.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.disable_third_person_offhand_and_hotbar_gun_render.desc")})
            .setSaveConsumer(RenderConfig.DISABLE_THIRD_PERSON_OFFHAND_AND_HOTBAR_GUN_RENDER::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.client.render.gun_lod_render_distance"), (Integer)RenderConfig.GUN_LOD_RENDER_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(0)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.gun_lod_render_distance.desc")})
            .setSaveConsumer(RenderConfig.GUN_LOD_RENDER_DISTANCE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.client.render.bullet_hole_particle_life"), (Integer)RenderConfig.BULLET_HOLE_PARTICLE_LIFE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(400)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.bullet_hole_particle_life.desc")})
            .setSaveConsumer(RenderConfig.BULLET_HOLE_PARTICLE_LIFE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startDoubleField(
               Component.translatable("config.tacz.client.render.bullet_hole_particle_fade_threshold"),
               (Double)RenderConfig.BULLET_HOLE_PARTICLE_FADE_THRESHOLD.get()
            )
            .setMin(0.0)
            .setMax(1.0)
            .setDefaultValue(0.98)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.bullet_hole_particle_fade_threshold.desc")})
            .setSaveConsumer(RenderConfig.BULLET_HOLE_PARTICLE_FADE_THRESHOLD::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.hit_particle_enable"), (Boolean)RenderConfig.HIT_PARTICLE_ENABLE.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.hit_particle_enable.desc")})
            .setSaveConsumer(RenderConfig.HIT_PARTICLE_ENABLE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.hit_extra_particle_enable"), (Boolean)RenderConfig.HIT_EXTRA_PARTICLE_ENABLE.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.hit_extra_particle_enable.desc")})
            .setSaveConsumer(RenderConfig.HIT_EXTRA_PARTICLE_ENABLE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.client.render.hit_particle_max_distance"), (Integer)RenderConfig.HIT_PARTICLE_MAX_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(64)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.hit_particle_max_distance.desc")})
            .setSaveConsumer(RenderConfig.HIT_PARTICLE_MAX_DISTANCE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startDropdownMenu(
               Component.translatable("config.tacz.client.render.crosshair_type"),
               CrosshairDropdown.of((CrosshairType)RenderConfig.CROSSHAIR_TYPE.get()),
               CrosshairDropdown.of()
            )
            .setSelections(
               Arrays.stream(CrosshairType.values()).sorted().sorted(Comparator.comparing(Enum::name)).collect(Collectors.toCollection(LinkedHashSet::new))
            )
            .setDefaultValue(CrosshairType.DOT_1)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.crosshair_type.desc")})
            .setSaveConsumer(RenderConfig.CROSSHAIR_TYPE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startDoubleField(
               Component.translatable("config.tacz.client.render.hit_market_start_position"), (Double)RenderConfig.HIT_MARKET_START_POSITION.get()
            )
            .setMin(-1024.0)
            .setMax(1024.0)
            .setDefaultValue(4.0)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.hit_market_start_position.desc")})
            .setSaveConsumer(RenderConfig.HIT_MARKET_START_POSITION::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.head_shot_debug_hitbox"), (Boolean)RenderConfig.HEAD_SHOT_DEBUG_HITBOX.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.head_shot_debug_hitbox.desc")})
            .setSaveConsumer(RenderConfig.HEAD_SHOT_DEBUG_HITBOX::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.render.gun_hud_enable"), (Boolean)RenderConfig.GUN_HUD_ENABLE.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.gun_hud_enable.desc")})
            .setSaveConsumer(RenderConfig.GUN_HUD_ENABLE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.render.kill_amount_enable"), (Boolean)RenderConfig.KILL_AMOUNT_ENABLE.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.kill_amount_enable.desc")})
            .setSaveConsumer(RenderConfig.KILL_AMOUNT_ENABLE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startDoubleField(
               Component.translatable("config.tacz.client.render.kill_amount_duration_second"), (Double)RenderConfig.KILL_AMOUNT_DURATION_SECOND.get()
            )
            .setMin(0.0)
            .setMax(Double.MAX_VALUE)
            .setDefaultValue(3.0)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.kill_amount_duration_second.desc")})
            .setSaveConsumer(RenderConfig.KILL_AMOUNT_DURATION_SECOND::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.client.render.target_render_distance"), (Integer)RenderConfig.TARGET_RENDER_DISTANCE.get()
            )
            .setMin(0)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(128)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.target_render_distance.desc")})
            .setSaveConsumer(RenderConfig.TARGET_RENDER_DISTANCE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.first_person_bullet_tracer_enable"),
               (Boolean)RenderConfig.FIRST_PERSON_BULLET_TRACER_ENABLE.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.first_person_bullet_tracer_enable.desc")})
            .setSaveConsumer(RenderConfig.FIRST_PERSON_BULLET_TRACER_ENABLE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.disable_interact_hud_text"), (Boolean)RenderConfig.DISABLE_INTERACT_HUD_TEXT.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.disable_interact_hud_text.desc")})
            .setSaveConsumer(RenderConfig.DISABLE_INTERACT_HUD_TEXT::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.auto_select_gun_smith_table_filter"),
               (Boolean)RenderConfig.AUTO_SELECT_GUN_SMITH_TABLE_FILTER.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.auto_select_gun_smith_table_filter.desc")})
            .setSaveConsumer(RenderConfig.AUTO_SELECT_GUN_SMITH_TABLE_FILTER::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.creative_pack_sidebar"), (Boolean)RenderConfig.RENDER_CREATIVE_PACK_SIDEBAR.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.creative_pack_sidebar.desc")})
            .setSaveConsumer(RenderConfig.RENDER_CREATIVE_PACK_SIDEBAR::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startIntField(
               Component.translatable("config.tacz.client.render.damage_counter_reset_time"), (Integer)RenderConfig.DAMAGE_COUNTER_RESET_TIME.get()
            )
            .setMin(10)
            .setMax(Integer.MAX_VALUE)
            .setDefaultValue(2000)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.damage_counter_reset_time.desc")})
            .setSaveConsumer(RenderConfig.DAMAGE_COUNTER_RESET_TIME::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.disable_movement_fov"), (Boolean)RenderConfig.DISABLE_MOVEMENT_ATTRIBUTE_FOV.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.disable_movement_fov.desc")})
            .setSaveConsumer(RenderConfig.DISABLE_MOVEMENT_ATTRIBUTE_FOV::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startDoubleField(
               Component.translatable("config.tacz.client.render.gun_hurt_bob_multiplier"), (Double)RenderConfig.GUN_HURT_BOB_MULTIPLIER.get()
            )
            .setMin(0.0)
            .setMax(1.0)
            .setDefaultValue(0.1)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.gun_hurt_bob_multiplier.desc")})
            .setSaveConsumer(RenderConfig.GUN_HURT_BOB_MULTIPLIER::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.enable_tooltip_id"), (Boolean)RenderConfig.ENABLE_TACZ_ID_IN_TOOLTIP.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.enable_tooltip_id.desc")})
            .setSaveConsumer(RenderConfig.ENABLE_TACZ_ID_IN_TOOLTIP::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.enable_translucent"), (Boolean)RenderConfig.BLOCK_ENTITY_TRANSLUCENT.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.enable_translucent.desc")})
            .setSaveConsumer(RenderConfig.BLOCK_ENTITY_TRANSLUCENT::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("config.tacz.client.render.display_gun_vbo"), (Boolean)RenderConfig.DISPLAY_GUN_VBO.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.display_gun_vbo.desc")})
            .setSaveConsumer(RenderConfig.DISPLAY_GUN_VBO::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.static_item_gun_vbo"), (Boolean)RenderConfig.STATIC_ITEM_GUN_VBO.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.static_item_gun_vbo.desc")})
            .setSaveConsumer(RenderConfig.STATIC_ITEM_GUN_VBO::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.scope_lens_enable"), (Boolean)RenderConfig.EXPERIMENTAL_SCOPE_LENS.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.scope_lens_enable.desc")})
            .setSaveConsumer(RenderConfig.EXPERIMENTAL_SCOPE_LENS::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.scope_thermal_enable"), (Boolean)RenderConfig.SCOPE_THERMAL_ENABLE.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.scope_thermal_enable.desc")})
            .setSaveConsumer(RenderConfig.SCOPE_THERMAL_ENABLE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("config.tacz.client.render.ocular_inflate_enable"), (Boolean)RenderConfig.ENABLE_OCULAR_INFLATE.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.ocular_inflate_enable.desc")})
            .setSaveConsumer(RenderConfig.ENABLE_OCULAR_INFLATE::set)
            .build()
      );
      render.addEntry(
         entryBuilder.startDoubleField(Component.translatable("config.tacz.client.render.ocular_inflate"), (Double)RenderConfig.OCULAR_INFLATE.get())
            .setMin(0.0)
            .setMax(Float.MAX_VALUE)
            .setDefaultValue(5.0E-4)
            .setTooltip(new Component[]{Component.translatable("config.tacz.client.render.ocular_inflate.desc")})
            .setSaveConsumer(RenderConfig.OCULAR_INFLATE::set)
            .build()
      );
   }
}
