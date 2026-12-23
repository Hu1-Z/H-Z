package tailorworks.betterbloodoverlay_1_20_1;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class WoundStore {
   static volatile boolean serverHasMod = false;
   private static final Map<UUID, List<WoundStore.ClientWound>> wounds = new ConcurrentHashMap<>();
   private static final Map<UUID, List<WoundStore.ClientWound>> corpseWounds = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> regenActive = new ConcurrentHashMap<>();
   private static final Map<UUID, Float> poisonAmount = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> poisonStart = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> bloodyUntil = new ConcurrentHashMap<>();
   private static final Map<UUID, float[]> bloodyWeaponColor = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> lastPuffByEntity = new HashMap<>();
   private static final DustParticleOptions HEAL_MIST = new DustParticleOptions(new Vector3f(0.55F, 0.04F, 0.04F), 0.9F);
   private static final Random SMEAR_RNG = new Random();
   private static int smearCounter = 0;
   private static final Map<UUID, long[]> lastSplash = new ConcurrentHashMap<>();

   public static void applyPacket(WoundPacket msg, long gameTime) {
      serverHasMod = true;
      UUID uuid = msg.playerUUID;
      switch (msg.type) {
         case ADD: {
            List<WoundStore.ClientWound> list = wounds.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>());
            list.removeIf(cwxx -> {
               if (cwxx.data.woundId() == msg.wound.woundId()) {
                  WoundTextureManager.release(cwxx);
                  return true;
               } else {
                  return false;
               }
            });
            WoundRecord wound = applyIntensity(msg.wound);
            WoundStore.ClientWound cw = isMeshEntity(uuid)
               ? WoundTextureManager.createTextureless(wound)
               : WoundTextureManager.create(uuid, wound, resolveProfile(uuid));
            cw.createdAt = gameTime;
            cw.onArmor = armorSlotWorn(uuid, wound.limb());
            list.add(cw);
            HudBloodOverlay.notifyWound(uuid, wound);
            break;
         }
         case REMOVE: {
            List<WoundStore.ClientWound> list = wounds.get(uuid);
            if (list != null) {
               for (WoundStore.ClientWound cwx : list) {
                  if (cwx.data.woundId() == msg.woundId && cwx.scarAt < 0L && !cwx.released) {
                     WoundTextureManager.applyDryScar(cwx);
                     cwx.scarAt = gameTime;
                     healPuff(uuid, cwx.data.limb());
                     break;
                  }
               }

               capScars(list);
            }
            break;
         }
         case WASH: {
            List<WoundStore.ClientWound> list = wounds.get(uuid);
            if (list != null) {
               for (WoundStore.ClientWound cwx : list) {
                  if (cwx.data.woundId() == msg.woundId) {
                     WoundTextureManager.applyDryScar(cwx);
                     cwx.washed = true;
                     if (cwx.scarAt < 0L) {
                        cwx.scarAt = gameTime;
                     }
                     break;
                  }
               }
            }
            break;
         }
         case CORPSE_ADD: {
            List<WoundStore.ClientWound> list = corpseWounds.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>());
            list.removeIf(cwxx -> {
               if (cwxx.data.woundId() == msg.wound.woundId()) {
                  WoundTextureManager.release(cwxx);
                  return true;
               } else {
                  return false;
               }
            });
            WoundStore.ClientWound cw = WoundTextureManager.createForCorpse(uuid, applyIntensity(msg.wound));
            cw.createdAt = gameTime;
            WoundTextureManager.revealAll(cw);
            list.add(cw);
            break;
         }
         case CORPSE_CLEAR:
            List<WoundStore.ClientWound> old = corpseWounds.remove(uuid);
            if (old != null) {
               old.forEach(WoundTextureManager::release);
            }
            break;
         case CLEAR:
            List<WoundStore.ClientWound> old = wounds.remove(uuid);
            if (old != null) {
               old.forEach(WoundTextureManager::release);
            }

            regenActive.remove(uuid);
            poisonAmount.remove(uuid);
            poisonStart.remove(uuid);
            break;
         case REGEN:
            regenActive.put(uuid, msg.regenActive);
            break;
         case BLOODY_WEAPON:
            bloodyUntil.put(uuid, gameTime + msg.woundId);
            if (msg.entityId != null && !msg.entityId.isEmpty()) {
               bloodyWeaponColor.put(uuid, BloodTypeRegistry.colorForId(msg.entityId));
            } else {
               bloodyWeaponColor.remove(uuid);
            }
            break;
         case PRESET:
            BloodPreset p = BloodPreset.decode(msg.preset);
            if (p != null) {
               BloodVisuals.setOverride(p);
            }
            break;
         case POISON:
            float prev = poisonAmount.getOrDefault(uuid, 0.0F);
            poisonAmount.put(uuid, msg.poisonAmount);
            if (msg.poisonAmount > 0.01F && prev <= 0.01F) {
               poisonStart.put(uuid, gameTime);
            }
      }
   }

   public static void tickAnimations(long now) {
      long scarFade = scarFadeTicks();
      long smearFade = smearLifeTicks();
      wounds.forEach((u, list) -> {
         list.removeIf(cwx -> {
            if (cwx.scarAt >= 0L && now - cwx.scarAt > scarFade) {
               WoundTextureManager.release(cwx);
               return true;
            } else if (cwx.smear && now - cwx.createdAt > smearFade) {
               WoundTextureManager.release(cwx);
               return true;
            } else {
               return false;
            }
         });

         for (WoundStore.ClientWound cw : list) {
            WoundTextureManager.advanceAnimation(cw, now);
            WoundTextureManager.updateDryness(cw, now);
         }
      });
      corpseWounds.forEach((u, list) -> {
         for (WoundStore.ClientWound cw : list) {
            WoundTextureManager.updateDryness(cw, now);
         }
      });
   }

   private static void healPuff(UUID uuid, Limb limb) {
      if (BloodVisuals.healSmoke()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            long now = mc.level.getGameTime();
            Long last = lastPuffByEntity.get(uuid);
            if (last == null || now - last >= 2L) {
               Entity e = null;

               for (Entity cand : mc.level.entitiesForRendering()) {
                  if (cand.getUUID().equals(uuid)) {
                     e = cand;
                     break;
                  }
               }

               if (e != null && !(e.distanceToSqr(mc.player) > 1024.0)) {
                  lastPuffByEntity.put(uuid, now);

                  double yOff = e.getBbHeight() * switch (limb) {
                     case HEAD -> 0.85;
                     case TORSO -> 0.55;
                     case RIGHT_ARM, LEFT_ARM -> 0.58;
                     default -> 0.25;
                  };

                  for (int i = 0; i < 12; i++) {
                     mc.level
                        .addParticle(
                           HEAL_MIST,
                           e.getX() + (Math.random() - 0.5) * 0.55,
                           e.getY() + yOff + (Math.random() - 0.5) * 0.35,
                           e.getZ() + (Math.random() - 0.5) * 0.55,
                           (Math.random() - 0.5) * 0.01,
                           0.03 + Math.random() * 0.03,
                           (Math.random() - 0.5) * 0.01
                        );
                  }
               }
            }
         }
      }
   }

   static long scarFadeTicks() {
      return (long)(6000.0F * Math.max(0.1F, BloodVisuals.bloodLifetime()));
   }

   static long smearLifeTicks() {
      return (long)(220.0F * Math.max(0.1F, BloodVisuals.bloodLifetime()));
   }

   public static void addHandSmear(boolean leftHand, float strength) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         UUID uuid = mc.player.getUUID();
         Limb arm = leftHand ? Limb.LEFT_ARM : Limb.RIGHT_ARM;
         int id = 32768 + (smearCounter++ & 32767);
         WoundRecord w = new WoundRecord(
            id,
            arm,
            SMEAR_RNG.nextInt(4),
            0.2F + SMEAR_RNG.nextFloat() * 0.6F,
            0.62F + SMEAR_RNG.nextFloat() * 0.3F,
            DamageCategory.BLOOD,
            0.35F + strength * 0.3F,
            SMEAR_RNG.nextInt(),
            WoundShape.SLASH
         );
         List<WoundStore.ClientWound> list = wounds.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>());
         WoundStore.ClientWound cw = WoundTextureManager.create(uuid, w, resolveProfile(uuid));
         cw.createdAt = mc.level.getGameTime();
         cw.smear = true;
         WoundTextureManager.revealAll(cw);
         list.add(cw);
      }
   }

   public static void addSplashMark(LivingEntity target, Vec3 at, Vec3 vel, float vol, float[] color) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && !(target.getBbHeight() <= 0.0F)) {
         long now = mc.level.getGameTime();
         UUID uuid = target.getUUID();
         List<WoundStore.ClientWound> list = wounds.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>());
         int splashes = 0;

         for (WoundStore.ClientWound cw : list) {
            if (cw.smear) {
               splashes++;
            }
         }

         if (splashes < 12) {
            double relY = Math.max(0.0, Math.min(1.0, (at.y - target.getY()) / target.getBbHeight()));
            double yaw = Math.toRadians(target.yBodyRot);
            double rx = -Math.cos(yaw);
            double rz = -Math.sin(yaw);
            double fx = -Math.sin(yaw);
            double fz = Math.cos(yaw);
            double tx = -vel.x;
            double tz = -vel.z;
            if (tx * tx + tz * tz < 1.0E-6) {
               tx = at.x - target.getX();
               tz = at.z - target.getZ();
            }

            double tl = Math.sqrt(tx * tx + tz * tz);
            double lat = tl < 1.0E-6 ? 0.0 : (tx * rx + tz * rz) / tl;
            double fwd = tl < 1.0E-6 ? 1.0 : (tx * fx + tz * fz) / tl;
            int face = fwd > 0.5 ? 0 : (fwd < -0.5 ? 1 : (lat > 0.0 ? 2 : 3));
            double w = Math.max(0.3, target.getBbWidth());
            double ox = at.x - target.getX();
            double oz = at.z - target.getZ();
            double aR = (ox * rx + oz * rz) / w;
            double aF = (ox * fx + oz * fz) / w;

            double u = switch (face) {
               case 0 -> 0.5 + aR;
               case 1 -> 0.5 - aR;
               case 2 -> 0.5 + aF;
               default -> 0.5 - aF;
            };
            boolean rightSide = aR > 0.0;
            Limb limb = relY > 0.833
               ? Limb.HEAD
               : (relY > 0.417 ? (face >= 2 ? (rightSide ? Limb.RIGHT_ARM : Limb.LEFT_ARM) : Limb.TORSO) : (rightSide ? Limb.RIGHT_LEG : Limb.LEFT_LEG));

            double v = switch (limb) {
               case HEAD -> 1.0 - (relY - 0.833) / 0.167;
               case TORSO, RIGHT_ARM, LEFT_ARM -> 1.0 - (relY - 0.417) / 0.416;
               default -> 1.0 - relY / 0.417;
            };
            long[] last = lastSplash.computeIfAbsent(uuid, k -> new long[7]);
            int slot = limb.ordinal() % 7;
            if (now - last[slot] >= 6L) {
               last[slot] = now;
               int id = 32768 + (smearCounter++ & 32767);
               WoundRecord rec = new WoundRecord(
                  id,
                  limb,
                  face,
                  (float)Math.max(0.05, Math.min(0.95, u)),
                  (float)Math.max(0.05, Math.min(0.95, v)),
                  DamageCategory.BLOOD,
                  Math.max(0.12F, Math.min(0.4F, 0.1F + vol * 0.07F)),
                  SMEAR_RNG.nextInt(),
                  WoundShape.PUNCTURE
               );
               WoundStore.ClientWound cw = isMeshEntity(uuid)
                  ? WoundTextureManager.createTextureless(rec)
                  : WoundTextureManager.createColored(uuid, rec, resolveProfile(uuid), color);
               cw.bloodColor = color;
               cw.createdAt = now;
               cw.smear = true;
               cw.onArmor = armorSlotWorn(uuid, limb);
               WoundTextureManager.revealAll(cw);
               list.add(cw);
            }
         }
      }
   }

   private static boolean armorSlotWorn(UUID uuid, Limb limb) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return false;
      }

      for (Entity e : mc.level.entitiesForRendering()) {
         if (e.getUUID().equals(uuid) && e instanceof LivingEntity le) {
            return !le.getItemBySlot(armorSlot(limb)).isEmpty();
         }
      }

      return false;
   }

   static EquipmentSlot armorSlot(Limb limb) {
      return switch (limb) {
         case HEAD -> EquipmentSlot.HEAD;
         case TORSO, RIGHT_ARM, LEFT_ARM -> EquipmentSlot.CHEST;
         case RIGHT_LEG, LEFT_LEG -> EquipmentSlot.LEGS;
      };
   }

   public static void clearSmears(UUID uuid) {
      List<WoundStore.ClientWound> list = wounds.get(uuid);
      if (list != null) {
         for (WoundStore.ClientWound cw : list) {
            if (cw.smear) {
               WoundTextureManager.release(cw);
               list.remove(cw);
            }
         }
      }
   }

   private static void capScars(List<WoundStore.ClientWound> list) {
      int SCAR_CAP = 24;
      int scars = 0;

      for (WoundStore.ClientWound cw : list) {
         if (cw.scarAt >= 0L) {
            scars++;
         }
      }

      while (scars > 24) {
         WoundStore.ClientWound oldest = null;

         for (WoundStore.ClientWound cw : list) {
            if (cw.scarAt >= 0L && (oldest == null || cw.scarAt < oldest.scarAt)) {
               oldest = cw;
            }
         }

         if (oldest == null) {
            break;
         }

         WoundTextureManager.release(oldest);
         list.remove(oldest);
         scars--;
      }
   }

   private static WoundRecord applyIntensity(WoundRecord w) {
      float k = BloodVisuals.bloodIntensity();
      if (Math.abs(k - 1.0F) < 0.01F) {
         return w;
      }

      float sev = Math.max(0.02F, Math.min(1.0F, w.severity() * k));
      return new WoundRecord(w.woundId(), w.limb(), w.faceIndex(), w.normU(), w.normV(), w.category(), sev, w.seed(), w.shape());
   }

   private static boolean isMeshEntity(UUID uuid) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return false;
      }

      for (Entity e : mc.level.entitiesForRendering()) {
         if (e.getUUID().equals(uuid)) {
            return BloodOverlayRenderer.MESH_TYPES.contains(e.getType());
         }
      }

      return false;
   }

   private static MobWoundProfiles.MobProfile resolveProfile(UUID uuid) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         for (Entity e : mc.level.entitiesForRendering()) {
            if (e.getUUID().equals(uuid)) {
               if (!(e instanceof Player)) {
                  MobWoundProfiles.MobProfile p = MobWoundProfiles.get(e.getType());
                  return p != null ? p : MobWoundProfiles.PLAYER;
               }
               break;
            }
         }
      }

      return MobWoundProfiles.PLAYER;
   }

   public static List<WoundStore.ClientWound> getWounds(UUID uuid) {
      List<WoundStore.ClientWound> list = wounds.get(uuid);
      return list != null ? list : Collections.emptyList();
   }

   public static List<WoundStore.ClientWound> getCorpseWounds(UUID uuid) {
      List<WoundStore.ClientWound> list = corpseWounds.get(uuid);
      return list != null ? list : Collections.emptyList();
   }

   public static boolean hasServerMod() {
      return serverHasMod;
   }

   public static boolean isRegenActive(UUID uuid) {
      Boolean v = regenActive.get(uuid);
      return v != null && v;
   }

   public static float getPoisonAmount(UUID uuid) {
      return poisonAmount.getOrDefault(uuid, 0.0F);
   }

   public static long getPoisonStart(UUID uuid) {
      Long t = poisonStart.get(uuid);
      return t != null ? t : -1L;
   }

   public static boolean isWeaponBloody(UUID uuid, long now) {
      Long until = bloodyUntil.get(uuid);
      if (until == null) {
         return false;
      } else if (now >= until) {
         bloodyUntil.remove(uuid);
         return false;
      } else {
         return true;
      }
   }

   public static long bloodyUntil(UUID uuid) {
      Long u = bloodyUntil.get(uuid);
      return u != null ? u : -1L;
   }

   public static void clearBloodyWeapon(UUID uuid) {
      bloodyUntil.remove(uuid);
      bloodyWeaponColor.remove(uuid);
   }

   public static float[] bloodyWeaponColor(UUID uuid) {
      return bloodyWeaponColor.getOrDefault(uuid, BloodTypeRegistry.RED);
   }

   public static void remove(UUID uuid) {
      List<WoundStore.ClientWound> list = wounds.remove(uuid);
      if (list != null) {
         list.forEach(WoundTextureManager::release);
      }

      regenActive.remove(uuid);
      poisonAmount.remove(uuid);
      poisonStart.remove(uuid);
      bloodyUntil.remove(uuid);
      bloodyWeaponColor.remove(uuid);
      lastPuffByEntity.remove(uuid);
   }

   public static void clear() {
      wounds.forEach((u, list) -> list.forEach(WoundTextureManager::release));
      wounds.clear();
      corpseWounds.forEach((u, list) -> list.forEach(WoundTextureManager::release));
      corpseWounds.clear();
      regenActive.clear();
      poisonAmount.clear();
      poisonStart.clear();
      bloodyUntil.clear();
      bloodyWeaponColor.clear();
      lastPuffByEntity.clear();
      serverHasMod = false;
   }

   static class ClientWound {
      final WoundRecord data;
      final DynamicTexture texture;
      final ResourceLocation texLocation;
      final List<int[]> dripPath;
      final MobWoundProfiles.MobProfile profile;
      int revealedPixels;
      boolean animationDone;
      boolean isDry;
      float[] bloodColor = new float[]{1.0F, 0.0F, 0.0F};
      boolean splatterDone;
      long createdAt;
      long scarAt = -1L;
      boolean smear;
      boolean onArmor;
      boolean washed;
      int meshBox = -1;
      int meshBoxCount = -1;
      int meshAxis;
      float meshSign;
      float[] meshP;
      float lastDryness = -1.0F;
      volatile boolean released = false;

      ClientWound(WoundRecord data, DynamicTexture texture, ResourceLocation texLocation, List<int[]> dripPath, MobWoundProfiles.MobProfile profile) {
         this.data = data;
         this.texture = texture;
         this.texLocation = texLocation;
         this.dripPath = dripPath;
         this.profile = profile;
      }
   }
}
