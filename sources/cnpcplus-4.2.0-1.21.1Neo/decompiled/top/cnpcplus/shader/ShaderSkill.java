package top.cnpcplus.shader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.entity.EntityNPCInterface;

final class ShaderSkill {
   final ServerPlayer caster;
   final ShaderController controller;
   final boolean shield;
   final boolean hurtPlayers;
   final boolean hurtMobs;
   final boolean excludeCaster;
   final boolean blockProjectiles;
   final float damage;
   final float reduction;
   final float radius;
   final int cooldown;
   final Set<Integer> factions;
   final List<ShaderInstance> effects = new ArrayList<>();
   final Map<UUID, Long> contacts = new HashMap<>();
   final Vec3 origin;
   int age;
   int slot;

   ShaderSkill(ShaderController controller, ServerPlayer caster, boolean shield, Map<?, ?> options) {
      this.controller = controller;
      this.caster = caster;
      this.shield = shield;
      this.damage = number(options, "damage", shield ? 8.0F : 200.0F, 0.0F, 1000000.0F);
      this.radius = number(options, "radius", 2.2F, 0.5F, 16.0F);
      this.reduction = number(options, "reduction", 0.65F, 0.0F, 1.0F);
      this.cooldown = (int)number(options, "cooldown", 20.0F, 1.0F, 1200.0F);
      this.hurtPlayers = !Boolean.FALSE.equals(options.get("hurtPlayers"));
      this.hurtMobs = !Boolean.FALSE.equals(options.get("hurtMobs"));
      this.excludeCaster = Boolean.TRUE.equals(options.get("excludeCaster"));
      this.blockProjectiles = !Boolean.FALSE.equals(options.get("blockProjectiles"));
      this.factions = options.containsKey("npcFactions") ? new HashSet<>() : null;
      if (this.factions != null) {
         Object values = options.get("npcFactions");
         Object[] ids = values instanceof Map<?, ?> map ? map.values().toArray() : (values instanceof Collection<?> list ? list.toArray() : (Object[])values);

         for (Object value : ids) {
            double id = ((Number)value).doubleValue();
            if (!Double.isFinite(id) || id < 0.0 || id > 2.147483647E9 || id != Math.rint(id)) {
               throw new IllegalArgumentException("NPC faction IDs must be nonnegative integers");
            }

            this.factions.add((int)id);
         }
      }

      float distance = number(options, "distance", 8.0F, 0.0F, 128.0F);
      double yaw = Math.toRadians(caster.getYRot());
      this.origin = caster.position().add(-Math.sin(yaw) * distance, 0.0, Math.cos(yaw) * distance);
      if (shield) {
         this.effects
            .add(
               controller.playBuiltin(
                  "cnpcplus:post/plasma_shield",
                  Map.of("duration", 400, "fadeIn", 15, "fadeOut", 20, "uniforms", Map.<String, Float>of("Radius", this.radius, "Distortion", 1.2F))
               )
            );
      } else {
         this.layer(0);
      }
   }

   private static float number(Map<?, ?> options, String key, float fallback, float min, float max) {
      float value = options.containsKey(key) ? ((Number)options.get(key)).floatValue() : fallback;
      if (Float.isFinite(value) && !(value < min) && !(value > max)) {
         return value;
      } else {
         throw new IllegalArgumentException("Invalid skill option: " + key);
      }
   }

   boolean running() {
      return this.caster.isAlive() && this.caster.level() == this.controller.level() && this.effects.get(0).isActive() && this.effects.get(0).stopping < 0;
   }

   void stop() {
      this.effects.forEach(ShaderInstance::stop);
   }

   private boolean canHurt(Entity entity) {
      if (entity.isAlive() && (!this.excludeCaster || entity != this.caster)) {
         if (!(entity instanceof EntityNPCInterface npc)) {
            return entity instanceof Player ? this.hurtPlayers : this.hurtMobs;
         } else {
            return this.factions == null || this.factions.contains(npc.getFaction().getId());
         }
      } else {
         return false;
      }
   }

   Vec3 center() {
      return this.caster.position().add(0.0, 0.9, 0.0);
   }

   void impact(Vec3 point) {
      Vec3 direction = point.subtract(this.center()).normalize();
      if (direction.lengthSqr() < 0.001) {
         direction = new Vec3(1.0, 0.0, 0.0);
      }

      ShaderInstance effect = this.effects.get(0);
      effect.setVec4("Hit" + this.slot, (float)direction.x, (float)direction.y, (float)direction.z, effect.time / 20.0F);
      this.slot = (this.slot + 1) % 4;
   }

   boolean intercept(Projectile projectile, Vec3 from, Vec3 to) {
      Vec3 start = from.subtract(this.center());
      Vec3 segment = to.subtract(from);
      double b = start.dot(segment);
      double a = segment.lengthSqr();
      double c = start.lengthSqr() - this.radius * this.radius;
      double discriminant = b * b - a * c;
      if (c > 0.0 && a > 1.0E-6 && discriminant >= 0.0) {
         double t = (-b - Math.sqrt(discriminant)) / a;
         if (t >= 0.0 && t <= 1.0) {
            this.impact(from.add(segment.scale(t)));
            projectile.discard();
            return true;
         }
      }

      return false;
   }

   void tick() {
      this.age++;
      if (this.shield) {
         if (this.age >= 380) {
            this.stop();
            return;
         }

         Vec3 center = this.center();

         for (Entity entity : this.caster.level().getEntities((Entity)null, new AABB(center, center).inflate(this.radius + 8.0F))) {
            if (this.blockProjectiles && entity instanceof Projectile projectile) {
               Vec3 from = new Vec3(entity.xo, entity.yo, entity.zo);
               Vec3 to = entity.position().add(entity.getDeltaMovement());
               if (this.intercept(projectile, from, to)) {
                  continue;
               }
            }

            if (this.age % 2 == 0 && this.canHurt(entity)) {
               AABB box = entity.getBoundingBox();
               double dx = Math.max(Math.max(box.minX - center.x, center.x - box.maxX), 0.0);
               double dy = Math.max(Math.max(box.minY - center.y, center.y - box.maxY), 0.0);
               double dz = Math.max(Math.max(box.minZ - center.z, center.z - box.maxZ), 0.0);
               double fx = Math.max(Math.abs(box.minX - center.x), Math.abs(box.maxX - center.x));
               double fy = Math.max(Math.abs(box.minY - center.y), Math.abs(box.maxY - center.y));
               double fz = Math.max(Math.abs(box.minZ - center.z), Math.abs(box.maxZ - center.z));
               long now = this.caster.level().getGameTime();
               if (!(dx * dx + dy * dy + dz * dz > this.radius * this.radius)
                  && !(fx * fx + fy * fy + fz * fz < this.radius * this.radius)
                  && this.contacts.getOrDefault(entity.getUUID(), 0L) <= now) {
                  this.contacts.put(entity.getUUID(), now + this.cooldown);
                  this.impact(box.getCenter());
                  NpcAPI.Instance().getIEntity(entity).damage(this.damage, NpcAPI.Instance().getIEntity(this.caster));
               }
            }
         }
      } else {
         if (this.age % 30 == 0 && this.age <= 120) {
            this.layer(this.age / 30);
         }

         if (this.age != 180) {
            return;
         }

         this.effects
            .add(
               this.controller
                  .playBuiltin(
                     "cnpcplus:post/arcane_beam",
                     Map.of(
                        "replace",
                        false,
                        "duration",
                        16,
                        "fadeIn",
                        0,
                        "fadeOut",
                        4,
                        "priority",
                        90,
                        "uniforms",
                        Map.<String, double[]>of(
                           "WorldPosition",
                           new double[]{this.origin.x, this.origin.y, this.origin.z},
                           "Radius",
                           (double[])2.5F,
                           "Height",
                           (double[])27,
                           "Downward",
                           (double[])1,
                           "Intensity",
                           (double[])1.3F
                        )
                     )
                  )
            );

         for (Entity entity : this.caster
            .level()
            .getEntities(
               (Entity)null,
               new AABB(this.origin.x - 3.0, this.origin.y - 2.0, this.origin.z - 3.0, this.origin.x + 3.0, this.origin.y + 27.0, this.origin.z + 3.0)
            )) {
            if (this.canHurt(entity)
               && Math.abs(entity.getX() - this.origin.x) <= 2.5
               && Math.abs(entity.getZ() - this.origin.z) <= 2.5
               && entity.getY() >= this.origin.y
               && entity.getY() <= this.origin.y + 24.0) {
               NpcAPI.Instance().getIEntity(entity).damage(this.damage, NpcAPI.Instance().getIEntity(this.caster));
            }
         }
      }
   }

   private void layer(int index) {
      String[] ids = new String[]{"hexagram", "strange_pattern", "super_strike", "hexagram", "strange_pattern"};
      float[] heights = new float[]{24.0F, 24.65F, 25.3F, 26.1F, 27.0F};
      float[] radii = new float[]{3.6F, 3.2F, 2.8F, 2.4F, 2.0F};
      float[] speeds = new float[]{0.35F, -0.7F, 1.1F, -1.4F, 0.2F};
      ShaderInstance effect = this.controller
         .playBuiltin(
            "cnpcplus:post/" + ids[index],
            Map.of(
               "replace",
               false,
               "duration",
               210 - this.age,
               "fadeIn",
               15,
               "fadeOut",
               8,
               "priority",
               60 + index,
               "uniforms",
               Map.<String, double[]>of(
                  "WorldPosition",
                  new double[]{this.origin.x, this.origin.y + heights[index], this.origin.z},
                  "PlaneNormal",
                  (double[])(new float[]{0.0F, 1.0F, 0.0F}),
                  "Radius",
                  (double[])radii[index],
                  "Color",
                  (double[])(new float[]{0.4F, 0.72F, 1.0F}),
                  "RotationSpeed",
                  (double[])speeds[index]
               )
            )
         );
      this.effects.add(effect);
      effect.animateUniform("Radius", 0.1F, radii[index], 25, "easeOut");
   }
}
