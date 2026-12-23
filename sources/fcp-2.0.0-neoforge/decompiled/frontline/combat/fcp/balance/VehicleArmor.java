package frontline.combat.fcp.balance;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModTags.DamageTypes;
import com.atsuishio.superbwarfare.tools.OBB.Part;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.FcpWorldSettings;
import frontline.combat.fcp.compat.vpb.VpbIntegration;
import frontline.combat.fcp.entity.projectile.FcpMineEntity;
import frontline.combat.fcp.entity.vehicle.RoofCover;
import frontline.combat.fcp.entity.vehicle.Stugna.StugnaRemote;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "fcp")
public final class VehicleArmor {
   public static final String TAG = "fcp_round";
   private static final float HEAT_NON_PEN = 0.1F;
   private static final float SMALL_ARMS_PEN = 7.0F;
   private static final float FRAG_PEN = 5.0F;
   private static final float MINE_PEN = 150.0F;
   private static final float COOK_OFF_PEN = 50.0F;
   private static final double TOP_HIT = 0.6;
   private static final float FRAG_BLOCK = 0.35F;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static Map<String, VehicleArmor.Profile> profiles = Map.of();
   private static final VehicleArmor.Round AIR_DEFENCE = new VehicleArmor.Round("explosive", 100.0F);
   private static final float AA_HIT = 13.0F;
   private static final float AA_BLAST = 40.0F;
   private static final float AA_RADIUS = 8.0F;
   private static final Map<String, VehicleArmor.Round> BY_PROJECTILE = Map.of(
      "superbwarfare:fim_92_missile",
      AIR_DEFENCE,
      "superbwarfare:igla_9k38_missile",
      AIR_DEFENCE,
      "superbwarfare:ru_9m336_missile",
      AIR_DEFENCE,
      "superbwarfare:ru_9m100_missile",
      AIR_DEFENCE
   );

   private VehicleArmor() {
   }

   @Nullable
   public static VehicleArmor.Profile profile(Entity vehicle) {
      return profiles.get(EntityType.getKey(vehicle.getType()).toString());
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      event.addListener(new VehicleArmor.Loader());
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && event.getEntity() instanceof Projectile round) {
         if (!round.getPersistentData().contains("fcp_round")) {
            VehicleArmor.Round r = vehicleRound(round);
            if (r == null) {
               r = BY_PROJECTILE.get(EntityType.getKey(round.getType()).toString());
               if (r == AIR_DEFENCE && round instanceof FastThrowableProjectile missile) {
                  missile.setDamage(13.0F);
                  missile.setExplosionDamage(40.0F);
                  missile.setExplosionRadius(8.0F);
               }
            }

            if (r != null) {
               CompoundTag t = new CompoundTag();
               t.putString("type", r.type());
               t.putFloat("pen", r.pen());
               round.getPersistentData().put("fcp_round", t);
            }
         }
      }
   }

   @Nullable
   private static VehicleArmor.Round vehicleRound(Projectile round) {
      Entity shooter = round.getOwner();
      if (shooter == null) {
         return null;
      }

      VehicleEntity vehicle = shooter.getVehicle() instanceof VehicleEntity v ? v : null;
      if (vehicle == null && shooter instanceof ServerPlayer player) {
         vehicle = StugnaRemote.launcherOf(player);
      }

      if (vehicle == null) {
         return null;
      }

      VehicleArmor.Profile p = profile(vehicle);
      if (p == null) {
         return null;
      }

      int seat = vehicle.getSeatIndex(shooter);
      String gun = vehicle.getGunName(seat);
      if (gun == null) {
         return null;
      }

      GunData data = vehicle.getGunData(seat);
      int ammo = data == null ? 0 : data.selectedAmmoType.get();
      return ammo > 0 ? p.weapons().getOrDefault(gun + "#" + ammo, p.weapons().get(gun)) : p.weapons().get(gun);
   }

   public static float blockScale(@Nullable Entity direct) {
      if (direct != null && direct.getPersistentData().contains("fcp_round")) {
         CompoundTag tag = direct.getPersistentData().getCompound("fcp_round");
         if (tag.contains("block")) {
            return tag.getFloat("block");
         } else {
            return tag.getString("type").equals("frag") ? 0.35F : 1.0F;
         }
      } else {
         return 1.0F;
      }
   }

   public static float damage(VehicleEntity vehicle, DamageSource source, float raw, float sbwDamage) {
      float damage = squadDamage(vehicle, source, raw, sbwDamage);
      if (vehicle instanceof RoofCover cover && damage > 0.0F && -incoming(vehicle, source, source.getDirectEntity()).y > 0.6) {
         damage *= cover.roofDamageMultiplier();
      }

      return damage;
   }

   private static float squadDamage(VehicleEntity vehicle, DamageSource source, float raw, float sbwDamage) {
      if (!FcpWorldSettings.current().armorModel()) {
         return sbwDamage;
      }

      VehicleArmor.Profile p = profile(vehicle);
      if (p != null && p.model()) {
         Entity direct = source.getDirectEntity();
         if (direct instanceof FcpMineEntity mine) {
            return mine.squadHit() ? raw * Math.max(0.0F, p.modifier("explosive")) : 0.0F;
         } else {
            CompoundTag tag = direct != null && direct.getPersistentData().contains("fcp_round") ? direct.getPersistentData().getCompound("fcp_round") : null;
            boolean explosion = source.is(DamageTypeTags.IS_EXPLOSION)
               || source.is(ModDamageTypes.CUSTOM_EXPLOSION)
               || source.is(ModDamageTypes.PROJECTILE_EXPLOSION)
               || source.is(ModDamageTypes.MINE)
               || source.is(ModDamageTypes.LUNGE_MINE)
               || source.is(ModDamageTypes.VEHICLE_EXPLOSION);
            String type;
            float pen;
            if (explosion) {
               if (tag != null) {
                  type = tag.getString("type").equals("frag") ? "frag" : "explosive";
                  pen = tag.getFloat("pen");
               } else if (source.is(ModDamageTypes.MINE) || source.is(ModDamageTypes.LUNGE_MINE)) {
                  type = "explosive";
                  pen = 150.0F;
               } else if (source.is(ModDamageTypes.VEHICLE_EXPLOSION)) {
                  type = "explosive";
                  pen = 50.0F;
               } else {
                  type = "frag";
                  pen = 5.0F;
               }
            } else if (tag != null) {
               type = tag.getString("type");
               pen = tag.getFloat("pen");
            } else if (source.is(DamageTypes.GUN_DAMAGE)) {
               type = "small_arms";
               pen = 7.0F;
            } else {
               if (!(VpbIntegration.gunHitPenetration(source) >= 0.0F)) {
                  return sbwDamage;
               }

               type = "small_arms";
               pen = VpbIntegration.gunHitPenetration(source);
            }

            float mod = p.modifier(type);
            if (mod <= 0.0F) {
               return 0.0F;
            } else {
               float armor = p.armor(face(vehicle, source, direct));
               if (!(pen < armor)) {
                  return raw * mod;
               } else {
                  return explosion || !type.equals("heat") && !type.equals("hat") ? 0.0F : raw * 0.1F * mod;
               }
            }
         }
      } else {
         return sbwDamage;
      }
   }

   private static Vec3 incoming(VehicleEntity vehicle, DamageSource source, @Nullable Entity direct) {
      Vec3 incoming = direct != null ? direct.getDeltaMovement() : Vec3.ZERO;
      if (incoming.lengthSqr() < 1.0E-6) {
         Vec3 from = source.getSourcePosition();
         incoming = from == null ? Vec3.ZERO : vehicle.position().subtract(from);
      }

      return incoming.lengthSqr() < 1.0E-6 ? Vec3.ZERO : incoming.normalize();
   }

   private static String face(VehicleEntity vehicle, DamageSource source, @Nullable Entity direct) {
      Vec3 incoming = incoming(vehicle, source, direct);
      if (incoming.lengthSqr() < 1.0E-6) {
         return "side";
      }

      boolean turret = direct instanceof Projectile && OBBHitter.Companion.getInstance(direct).sbw$getCurrentHitPart() == Part.TURRET;
      if (!turret && -incoming.y > 0.6) {
         return "top";
      }

      float facing = turret ? vehicle.getYRot() - vehicle.getTurretYRot() : vehicle.getYRot();
      double fromYaw = Math.toDegrees(Math.atan2(incoming.x, -incoming.z));
      double rel = Mth.wrapDegrees(fromYaw - facing);
      double abs = Math.abs(rel);
      String face = abs <= 45.0 ? "front" : (abs >= 135.0 ? "rear" : "side");
      return turret ? "turret_" + (face.equals("rear") ? "side" : face) : face;
   }

   private static final class Loader extends SimpleJsonResourceReloadListener {
      Loader() {
         super(new Gson(), "fcp_armor");
      }

      protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
         Map<String, VehicleArmor.Profile> out = new HashMap<>();

         for (Entry<ResourceLocation, JsonElement> e : files.entrySet()) {
            JsonObject o = e.getValue().getAsJsonObject();
            Map<String, Float> armor = floats(o.getAsJsonObject("armor"));
            Map<String, Float> mods = floats(o.getAsJsonObject("modifiers"));
            Map<String, VehicleArmor.Round> weapons = new HashMap<>();
            if (o.has("weapons")) {
               for (Entry<String, JsonElement> w : o.getAsJsonObject("weapons").entrySet()) {
                  JsonObject r = w.getValue().getAsJsonObject();
                  weapons.put(w.getKey(), new VehicleArmor.Round(r.get("type").getAsString(), r.has("pen") ? r.get("pen").getAsFloat() : 0.0F));
               }
            }

            String id = e.getKey().getNamespace() + ":" + e.getKey().getPath();
            Map<String, VehicleArmor.Loadout> ammo = new HashMap<>();
            if (o.has("ammo")) {
               for (Entry<String, JsonElement> w : o.getAsJsonObject("ammo").entrySet()) {
                  JsonArray arr = w.getValue().getAsJsonArray();
                  ammo.put(w.getKey(), new VehicleArmor.Loadout(arr.get(0).getAsInt(), arr.get(1).getAsInt()));
               }
            }

            out.put(id, new VehicleArmor.Profile(armor, mods, weapons, !o.has("model") || o.get("model").getAsBoolean(), ammo));
         }

         VehicleArmor.profiles = out;
         VehicleArmor.LOGGER.info("[FCP] Loaded {} vehicle armour profiles", out.size());
      }

      private static Map<String, Float> floats(@Nullable JsonObject o) {
         Map<String, Float> m = new HashMap<>();
         if (o != null) {
            for (Entry<String, JsonElement> e : o.entrySet()) {
               m.put(e.getKey(), e.getValue().getAsFloat());
            }
         }

         return m;
      }
   }

   public record Loadout(int mags, int rounds) {
      public int total() {
         return this.mags * this.rounds;
      }
   }

   public record Profile(
      Map<String, Float> armor, Map<String, Float> modifiers, Map<String, VehicleArmor.Round> weapons, boolean model, Map<String, VehicleArmor.Loadout> ammo
   ) {
      float armor(String face) {
         return this.armor.getOrDefault(face, this.armor.getOrDefault("side", 0.0F));
      }

      float modifier(String type) {
         return this.modifiers.getOrDefault(type, 1.0F);
      }
   }

   public record Round(String type, float pen) {
   }
}
