package starlight_lnk.tacz_x_guns_lights_addon.api.builtin;

import com.mojang.logging.LogUtils;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.ILightSource;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightColor;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightHandle;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightSourceType;

public class SimpleLightSource implements ILightSource {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int ENTITY_RESOLVE_GRACE_TICKS = 4;
   private final UUID id;
   private final LightSourceType type;
   private final int level;
   private final LightColor color;
   private final int durationTicks;
   private final float radius;
   @Nullable
   private final Integer attachedEntityId;
   private Vec3 pos;
   private int ticksLived = 0;
   private int entityResolveAttempts = 0;
   private boolean dead = false;

   public SimpleLightSource(
      @Nullable UUID id,
      LightSourceType type,
      Vec3 initialPos,
      int level,
      LightColor color,
      int durationTicks,
      float radius,
      @Nullable Integer attachedEntityId
   ) {
      this.id = id != null ? id : UUID.randomUUID();
      this.type = type;
      this.pos = initialPos != null ? initialPos : Vec3.ZERO;
      this.level = Math.max(0, Math.min(15, level));
      this.color = color != null ? color : LightColor.WHITE;
      this.durationTicks = durationTicks;
      this.radius = radius;
      this.attachedEntityId = attachedEntityId;
   }

   public SimpleLightSource(LightSourceType type, Vec3 initialPos, int level, LightColor color, int durationTicks, @Nullable Integer attachedEntityId) {
      this(null, type, initialPos, level, color, durationTicks, -1.0F, attachedEntityId);
   }

   public SimpleLightSource(LightSourceType type, BlockPos initialPos, int level, LightColor color, int durationTicks) {
      this(null, type, initialPos != null ? Vec3.atCenterOf(initialPos) : Vec3.ZERO, level, color, durationTicks, -1.0F, null);
   }

   @Override
   public UUID getId() {
      return this.id;
   }

   @Override
   public LightSourceType getType() {
      return this.type;
   }

   @Override
   public Vec3 getPosition() {
      return this.pos;
   }

   @Override
   public int getLightLevel() {
      return this.level;
   }

   @Override
   public LightColor getColor() {
      return this.color;
   }

   @Override
   public float getRadius() {
      return this.radius < 0.0F ? this.level : this.radius;
   }

   @Override
   public int getRemainingTicks() {
      if (this.durationTicks < 0) {
         return -1;
      }

      int left = this.durationTicks - this.ticksLived;
      return Math.max(0, left);
   }

   @Nullable
   @Override
   public Integer getAttachedEntityId() {
      return this.attachedEntityId;
   }

   @Override
   public void onSpawn(LightHandle handle) {
      LOGGER.debug(
         "[GunLights] SimpleLightSource spawn id={} type={} pos={} level={} ttl={} radius={} entId={}",
         new Object[]{this.id, this.type, this.pos, this.level, this.durationTicks, this.getRadius(), this.attachedEntityId}
      );
   }

   @Override
   public boolean tick() {
      if (this.dead) {
         return true;
      }

      this.ticksLived++;
      if (this.attachedEntityId != null) {
         Vec3 entPos = this.resolveAttachedEntity();
         if (entPos != null) {
            this.pos = entPos;
         }
      }

      if (this.durationTicks > 0 && this.ticksLived >= this.durationTicks) {
         LOGGER.debug("[GunLights] SimpleLightSource expired id={} pos={}", this.id, this.pos);
         this.dead = true;
      }

      return this.dead;
   }

   @Override
   public void onRemoved() {
      LOGGER.debug("[GunLights] SimpleLightSource removed id={} type={} ticksLived={}", new Object[]{this.id, this.type, this.ticksLived});
   }

   @Nullable
   private Vec3 resolveAttachedEntity() {
      if (this.attachedEntityId == null) {
         return null;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return null;
      }

      Entity ent = mc.level.getEntity(this.attachedEntityId);
      if (ent == null) {
         this.entityResolveAttempts++;
         if (this.entityResolveAttempts > 4) {
            LOGGER.debug(
               "[GunLights] SimpleLightSource id={}: attached entity {} not found after {} attempts, marking dead",
               new Object[]{this.id, this.attachedEntityId, this.entityResolveAttempts}
            );
            this.dead = true;
         }

         return null;
      } else {
         this.entityResolveAttempts = 0;
         return ent.getEyePosition();
      }
   }

   public int getTicksLived() {
      return this.ticksLived;
   }

   public int getDurationTicks() {
      return this.durationTicks;
   }

   public boolean isDead() {
      return this.dead;
   }
}
