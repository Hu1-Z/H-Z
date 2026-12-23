package starlight_lnk.tacz_x_guns_lights_addon.api.builder;

import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import starlight_lnk.tacz_x_guns_lights_addon.api.GunsLightsAPI;
import starlight_lnk.tacz_x_guns_lights_addon.api.builtin.SimpleLightSource;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.ILightSource;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightColor;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightHandle;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightSourceType;

public final class LightSourceBuilder {
   private LightSourceType type = LightSourceType.CUSTOM;
   private Vec3 position = Vec3.ZERO;
   private int level = 10;
   private LightColor color = LightColor.WHITE;
   private int lifetimeTicks = 2;
   private float radius = -1.0F;
   @Nullable
   private Integer attachedEntityId = null;

   public LightSourceBuilder type(LightSourceType type) {
      this.type = type;
      return this;
   }

   public LightSourceBuilder at(Vec3 position) {
      this.position = position;
      return this;
   }

   public LightSourceBuilder at(double x, double y, double z) {
      this.position = new Vec3(x, y, z);
      return this;
   }

   public LightSourceBuilder level(int level) {
      this.level = Math.max(0, Math.min(15, level));
      return this;
   }

   public LightSourceBuilder color(LightColor color) {
      this.color = color;
      return this;
   }

   public LightSourceBuilder duration(int ticks) {
      this.lifetimeTicks = ticks;
      return this;
   }

   public LightSourceBuilder radius(float radius) {
      this.radius = radius;
      return this;
   }

   public LightSourceBuilder attachedTo(int entityId) {
      this.attachedEntityId = entityId;
      return this;
   }

   public LightSourceBuilder detached() {
      this.attachedEntityId = null;
      return this;
   }

   public LightHandle spawn() {
      return GunsLightsAPI.spawn(this.build());
   }

   public ILightSource build() {
      return new SimpleLightSource(UUID.randomUUID(), this.type, this.position, this.level, this.color, this.lifetimeTicks, this.radius, this.attachedEntityId);
   }
}
