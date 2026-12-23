package starlight_lnk.tacz_x_guns_lights_addon.integration.tacz;

import com.mojang.logging.LogUtils;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.ILightSource;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightColor;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightHandle;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightSourceType;
import starlight_lnk.tacz_x_guns_lights_addon.core.LightPositionRegistry;

public final class BulletTrailEmitter implements ILightSource {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final double MIN_STEP = 0.25;
   private static final int MAX_SPARKS_PER_TICK = 64;
   private final UUID id = UUID.randomUUID();
   private final Entity bullet;
   private final int sparkLightLevel;
   private final int sparkTtlTicks;
   private final double stepBlocks;
   private final LightColor color;
   @Nullable
   private Vec3 prevPos;
   private boolean firstTick = true;
   @Nullable
   private LightHandle handle;
   private boolean dead = false;

   public BulletTrailEmitter(Entity bullet, int sparkLightLevel, int sparkTtlTicks, double stepBlocks, LightColor color) {
      this.bullet = bullet;
      this.sparkLightLevel = Math.max(1, Math.min(15, sparkLightLevel));
      this.sparkTtlTicks = Math.max(1, sparkTtlTicks);
      this.stepBlocks = Math.max(0.25, stepBlocks);
      this.color = color;
   }

   @Override
   public UUID getId() {
      return this.id;
   }

   @Override
   public LightSourceType getType() {
      return LightSourceType.TRACER;
   }

   @Override
   public Vec3 getPosition() {
      if (this.bullet.isAlive() && !this.bullet.isRemoved()) {
         return this.bullet.position();
      } else {
         return this.prevPos != null ? this.prevPos : Vec3.ZERO;
      }
   }

   @Override
   public int getLightLevel() {
      return 0;
   }

   @Override
   public LightColor getColor() {
      return this.color;
   }

   @Override
   public int getRemainingTicks() {
      return this.dead ? 0 : -1;
   }

   @Override
   public void onSpawn(LightHandle handle) {
      this.handle = handle;
      LOGGER.debug("[GunLights] BulletTrailEmitter spawn id={} bullet entityId={}", handle.getId(), this.bullet.getId());
   }

   @Override
   public boolean tick() {
      if (this.dead) {
         return true;
      }

      if (this.bullet.isAlive() && !this.bullet.isRemoved()) {
         Vec3 cur = this.bullet.position();
         if (!this.firstTick && this.prevPos != null) {
            this.spawnSparksAlong(this.prevPos, cur);
            this.prevPos = cur;
            return false;
         } else {
            this.prevPos = cur;
            this.firstTick = false;
            return false;
         }
      } else {
         this.dead = true;
         return true;
      }
   }

   @Override
   public void onRemoved() {
      LOGGER.debug(
         "[GunLights] BulletTrailEmitter removed id={} (bullet entityId={})", this.handle != null ? this.handle.getId() : "<none>", this.bullet.getId()
      );
   }

   @Nullable
   @Override
   public Integer getAttachedEntityId() {
      return this.bullet.getId();
   }

   private void spawnSparksAlong(Vec3 from, Vec3 to) {
      double dist = from.distanceTo(to);
      if (!(dist < 0.25)) {
         int steps = (int)Math.ceil(dist / this.stepBlocks);
         if (steps < 1) {
            steps = 1;
         }

         if (steps > 64) {
            steps = 64;
         }

         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (level != null) {
            LevelLightEngine engine = level.getLightEngine();
            long lastPacked = Long.MIN_VALUE;

            for (int i = 1; i <= steps; i++) {
               double t = (double)i / steps;
               double x = from.x + (to.x - from.x) * t;
               double y = from.y + (to.y - from.y) * t;
               double z = from.z + (to.z - from.z) * t;
               long packed = BlockPos.asLong((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));
               if (packed != lastPacked) {
                  boolean changed = LightPositionRegistry.putSpark(packed, this.sparkLightLevel, this.sparkTtlTicks);
                  if (changed) {
                     engine.checkBlock(BlockPos.of(packed));
                  }

                  lastPacked = packed;
               }
            }
         }
      }
   }

   public Entity getBullet() {
      return this.bullet;
   }

   public int getSparkLightLevel() {
      return this.sparkLightLevel;
   }
}
