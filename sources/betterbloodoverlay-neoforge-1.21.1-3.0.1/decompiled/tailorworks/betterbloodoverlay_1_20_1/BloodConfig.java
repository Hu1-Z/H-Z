package tailorworks.betterbloodoverlay_1_20_1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import org.apache.commons.lang3.tuple.Pair;

public class BloodConfig {
   public static final BloodConfig.Client CLIENT;
   public static final ModConfigSpec CLIENT_SPEC;
   public static final BloodConfig.Server SERVER;
   public static final ModConfigSpec SERVER_SPEC;
   private static volatile Set<String> extraWoundMobsCache = Set.of();
   private static volatile Set<String> mobBloodBlacklistCache = Set.of();

   public static float dryTimeTicks() {
      try {
         return ((Integer)SERVER.dryTimeSeconds.get()).intValue() * 20.0F;
      } catch (IllegalStateException e) {
         return 600.0F;
      }
   }

   public static int naturalDrySeconds() {
      try {
         return (Integer)SERVER.naturalDrySeconds.get();
      } catch (IllegalStateException e) {
         return 240;
      }
   }

   public static float bruiseAgeTicks() {
      try {
         return ((Integer)SERVER.bruiseAgeSeconds.get()).intValue() * 20.0F;
      } catch (IllegalStateException e) {
         return 2400.0F;
      }
   }

   public static int maxWoundsPlayer() {
      try {
         return (Integer)SERVER.maxWoundsPlayer.get();
      } catch (IllegalStateException e) {
         return 40;
      }
   }

   public static int maxWoundsMob() {
      try {
         return (Integer)SERVER.maxWoundsMob.get();
      } catch (IllegalStateException e) {
         return 12;
      }
   }

   public static boolean mobWounds() {
      try {
         return (Boolean)SERVER.mobWounds.get();
      } catch (IllegalStateException e) {
         return true;
      }
   }

   public static int fireBurnIntervalTicks() {
      try {
         return (Integer)SERVER.fireBurnIntervalTicks.get();
      } catch (IllegalStateException e) {
         return 40;
      }
   }

   public static boolean weaponSpecificWounds() {
      try {
         return (Boolean)SERVER.weaponSpecificWounds.get();
      } catch (IllegalStateException e) {
         return true;
      }
   }

   public static boolean deathBlood() {
      try {
         return (Boolean)SERVER.deathBlood.get();
      } catch (IllegalStateException e) {
         return true;
      }
   }

   public static Set<String> extraWoundMobs() {
      return extraWoundMobsCache;
   }

   public static Set<String> mobBloodBlacklist() {
      return mobBloodBlacklistCache;
   }

   public static boolean bruises() {
      try {
         return (Boolean)SERVER.bruises.get();
      } catch (IllegalStateException e) {
         return true;
      }
   }

   public static boolean universalMobBlood() {
      try {
         return (Boolean)SERVER.universalMobBlood.get();
      } catch (IllegalStateException e) {
         return true;
      }
   }

   public static void refreshCache() {
      try {
         extraWoundMobsCache = Set.copyOf((Collection<? extends String>)SERVER.extraWoundMobs.get());
      } catch (Exception e) {
         extraWoundMobsCache = Set.of();
      }

      try {
         mobBloodBlacklistCache = Set.copyOf((Collection<? extends String>)SERVER.mobBloodBlacklist.get());
      } catch (Exception e) {
         mobBloodBlacklistCache = Set.of();
      }

      if (FMLEnvironment.dist.isClient()) {
         BloodTypeRegistry.refresh();
      }
   }

   static {
      Pair<BloodConfig.Client, ModConfigSpec> c = new Builder().configure(BloodConfig.Client::new);
      CLIENT = (BloodConfig.Client)c.getLeft();
      CLIENT_SPEC = (ModConfigSpec)c.getRight();
      Pair<BloodConfig.Server, ModConfigSpec> s = new Builder().configure(BloodConfig.Server::new);
      SERVER = (BloodConfig.Server)s.getLeft();
      SERVER_SPEC = (ModConfigSpec)s.getRight();
   }

   public static class Client {
      public final BooleanValue dripParticles;
      public final BooleanValue vignette;
      public final BooleanValue screenSplats;
      public final BooleanValue bloodScreen;
      public final BooleanValue bloodWriting;
      public final BooleanValue groundPools;
      public final BooleanValue wallSplats;
      public final BooleanValue bloodyWeapons;
      public final BooleanValue overlayLayerBlood;
      public final BooleanValue bloodTrails;
      public final DoubleValue vignetteMaxAlpha;
      public final DoubleValue bloodIntensity;
      public final DoubleValue bloodAmount;
      public final DoubleValue bloodLifetime;
      public final BooleanValue epicFightWounds;
      public final BooleanValue healSmoke;
      public final BooleanValue meleeKillFeedback;
      public final DoubleValue limbHead;
      public final DoubleValue limbTorso;
      public final DoubleValue limbLeftArm;
      public final DoubleValue limbRightArm;
      public final DoubleValue limbLeftLeg;
      public final DoubleValue limbRightLeg;
      public final DoubleValue dripParticleScale;
      public final IntValue woundRenderDistance;
      public final BooleanValue bulletHoles;
      public final ConfigValue<String> bulletHoleTexture;
      public final IntValue maxGroundPools;
      public final IntValue maxWallSplats;
      public final ConfigValue<List<? extends String>> entityBloodColors;
      public final BooleanValue setupDone;
      public final ConfigValue<String> defaultPreset;
      public final DoubleValue clotSeconds;
      public final DoubleValue oxidizeSeconds;
      public final DoubleValue stainLifetimeSeconds;
      public final DoubleValue viscosity;
      public final DoubleValue spatterVelocity;
      public final DoubleValue dropletCount;
      public final DoubleValue gravity;
      public final BooleanValue surfaceFlow;
      public final BooleanValue arterialSpurts;
      public final BooleanValue castOff;
      public final BooleanValue shockEffects;
      public final BooleanValue selfSpatter;
      public final IntValue maxStainedFaces;
      public final IntValue maxFlyingDrops;

      Client(Builder b) {
         b.comment("Visual effects — all purely cosmetic, none affect gameplay").push("visuals");
         this.dripParticles = b.comment("Falling blood-drip particles below fresh heavy wounds").define("dripParticles", true);
         this.vignette = b.comment("Red screen-edge vignette scaling with your wound severity").define("vignette", true);
         this.screenSplats = b.comment("Short blood splatters on the screen when taking heavy hits").define("screenSplats", true);
         this.bloodScreen = b.comment("Blood briefly flushes across your view after a close, bloody melee kill").define("bloodScreen", true);
         this.bloodWriting = b.comment(
               new String[]{
                  "Hold attack with a still-bloody weapon and aim at a wall to smear/\"write\" blood on it",
                  "(purely visual). Note: in survival, attacking also breaks the block."
               }
            )
            .define("bloodWriting", true);
         this.groundPools = b.comment("Blood pools forming on the ground under heavily bleeding entities").define("groundPools", true);
         this.wallSplats = b.comment("Blood splatter decals on nearby blocks for heavy hits").define("wallSplats", true);
         this.bloodyWeapons = b.comment("Weapons look bloody for a while after melee hits (experimental)").define("bloodyWeapons", true);
         this.overlayLayerBlood = b.comment("Render blood on the skin's outer overlay layer (hat/jacket/sleeves/pants)").define("bloodOnSkinOverlay", true);
         this.bloodTrails = b.comment("Heavily bleeding entities leave fading blood trails on the ground while moving").define("bloodTrails", true);
         this.vignetteMaxAlpha = b.comment("Maximum opacity of the vignette at full wound load").defineInRange("vignetteMaxAlpha", 0.45, 0.0, 1.0);
         this.bloodIntensity = b.comment("Scales how intense wounds look (amount/size of generated blood). 1.0 = normal")
            .defineInRange("bloodIntensity", 1.0, 0.1, 2.0);
         this.bloodAmount = b.comment(
               new String[]{
                  "How MUCH blood the world gets: scales splatter count, pool size, death bursts and",
                  "weapon puddles. 0 = none, 1.0 = realistic, up to 3.0 = very gory. Set in the setup screen too."
               }
            )
            .defineInRange("bloodAmount", 1.0, 0.0, 3.0);
         this.bloodLifetime = b.comment(
               new String[]{
                  "How long blood/decals stay before fading (pools, splatter, trails, drips, scars).",
                  "1.0 = normal, lower = clears faster (0.1 = very fast, e.g. regeneration-themed",
                  "packs), higher = lingers. Set in the setup screen too."
               }
            )
            .defineInRange("bloodLifetime", 1.0, 0.1, 4.0);
         this.epicFightWounds = b.comment(
               new String[]{
                  "Render body wounds on Epic Fight's animated combat models (only used when",
                  "Epic Fight is installed). Turn off if wounds look distorted in battle mode —",
                  "world blood (pools, splatter, drips) is unaffected."
               }
            )
            .define("epicFightWounds", true);
         this.healSmoke = b.comment(
               new String[]{"A small red mist puff when a wound closes from healing (potions/regeneration),", "as if the blood evaporates. Off by default."}
            )
            .define("healSmoke", false);
         this.meleeKillFeedback = b.comment(
               new String[]{
                  "First-person feedback after YOUR close melee kill: a brief blood flush on the",
                  "screen and a smear on your hand. The victim's own death blood is unaffected.",
                  "Turn off if it looks like the player themselves is bleeding."
               }
            )
            .define("meleeKillFeedback", true);
         b.comment(
               new String[]{
                  "Per-limb chance (%) that a body wound overlay actually shows on that limb.",
                  "100 = always (default), 0 = never (that limb never shows skin blood).",
                  "Decided once per wound, so it stays stable. Only affects the on-skin overlay."
               }
            )
            .push("limbBlood");
         this.limbHead = b.comment("Head wound overlay chance %").defineInRange("head", 100.0, 0.0, 100.0);
         this.limbTorso = b.comment("Torso wound overlay chance %").defineInRange("torso", 100.0, 0.0, 100.0);
         this.limbLeftArm = b.comment("Left arm wound overlay chance %").defineInRange("leftArm", 100.0, 0.0, 100.0);
         this.limbRightArm = b.comment("Right arm wound overlay chance %").defineInRange("rightArm", 100.0, 0.0, 100.0);
         this.limbLeftLeg = b.comment("Left leg wound overlay chance %").defineInRange("leftLeg", 100.0, 0.0, 100.0);
         this.limbRightLeg = b.comment("Right leg wound overlay chance %").defineInRange("rightLeg", 100.0, 0.0, 100.0);
         b.pop();
         this.dripParticleScale = b.comment("Blood-drip particle amount. 1.0 = the classic single drop, higher = bigger/chunkier clusters")
            .defineInRange("dripParticleScale", 1.0, 0.5, 3.0);
         this.woundRenderDistance = b.comment("Max distance (blocks) at which wounds and decals are drawn. Lower = better performance with many wounded mobs")
            .defineInRange("woundRenderDistance", 24, 8, 64);
         this.bulletHoles = b.comment("Bullet-hole decals on blocks shot with TACZ guns (only when TACZ is installed)").define("bulletHoles", true);
         this.bulletHoleTexture = b.comment(
               new String[]{
                  "Optional custom bullet-hole texture as a full resource location, e.g.",
                  "\"mypack:textures/misc/bullet_hole.png\". Empty = the built-in generated texture.",
                  "If the texture is missing/invalid the built-in one is used automatically (no crash)."
               }
            )
            .define("bulletHoleTexture", "");
         this.maxGroundPools = b.comment("Maximum number of blood pools rendered at once").defineInRange("maxGroundPools", 64, 0, 512);
         this.maxWallSplats = b.comment("Maximum number of wall splatter decals rendered at once").defineInRange("maxWallSplats", 128, 0, 1024);
         this.entityBloodColors = b.comment(
               new String[]{
                  "Per-entity blood colour: entries \"namespace:id=RRGGBB\" (hex).",
                  "Only recolours blood wounds (bruises/burns keep their look). Anything",
                  "not listed bleeds classic red. Example: [\"minecraft:enderman=8A2BE2\"]."
               }
            )
            .defineListAllowEmpty(
               List.of("entityBloodColors"),
               () -> new ArrayList<>(List.of("minecraft:enderman=8A2BE2")),
               o -> o instanceof String s && s.contains("=") && s.contains(":")
            );
         b.pop();
         b.push("setup");
         this.setupDone = b.comment("True once the first-launch preset screen was completed (reopen anytime with /bloodsetup)").define("setupDone", false);
         this.defaultPreset = b.comment(
               new String[]{
                  "FOR MODPACK CREATORS: ship a preset share code here (e.g. \"BBO1:255:45:100:100:24\")",
                  "to pre-configure the blood look for your players. On first launch — while",
                  "setupDone is still false — it is applied automatically and the setup screen is",
                  "skipped. Players can still change everything later via /bloodsetup. Leave empty",
                  "to show the normal first-launch chooser. Create codes via /bloodsetup -> Create your own."
               }
            )
            .define("defaultPreset", "");
         b.pop();
         b.comment("Blood physics — flying droplets, surface flow, clotting and oxidation").push("physics");
         this.clotSeconds = b.comment(
               new String[]{"Seconds until blood on a surface clots (stops flowing, gel-like).", "Real blood: ~3-5 min; default is compressed for gameplay."}
            )
            .defineInRange("clotSeconds", 45.0, 3.0, 900.0);
         this.oxidizeSeconds = b.comment(
               new String[]{"Seconds until surface blood has oxidised from red to dark brown", "(haemoglobin → methaemoglobin → hemichrome). Real: hours."}
            )
            .defineInRange("oxidizeSeconds", 240.0, 10.0, 7200.0);
         this.stainLifetimeSeconds = b.comment(new String[]{"Seconds a dried stain stays before it fades away completely", "(also scaled by bloodLifetime)."})
            .defineInRange("stainLifetimeSeconds", 900.0, 30.0, 36000.0);
         this.viscosity = b.comment(
               new String[]{
                  "Blood viscosity multiplier. Real blood ≈ 3-4× water. Higher = flows",
                  "slower and forms thicker pools/rivulets; lower = runs more like water."
               }
            )
            .defineInRange("viscosity", 1.0, 0.2, 5.0);
         this.spatterVelocity = b.comment("Launch speed multiplier for spatter droplets (how far blood flies).")
            .defineInRange("spatterVelocity", 1.0, 0.2, 3.0);
         this.dropletCount = b.comment("Number-of-droplets multiplier for spatter (performance vs. detail).").defineInRange("dropletCount", 1.0, 0.1, 4.0);
         this.gravity = b.comment("Gravity multiplier for flying blood (1.0 = real 9.81 m/s²).").defineInRange("gravity", 1.0, 0.2, 3.0);
         this.surfaceFlow = b.comment(
               new String[]{"Liquid blood flows on surfaces: spreads into pools, runs over edges,", "down walls in rivulets and beads/drips from ceilings."}
            )
            .define("surfaceFlow", true);
         this.arterialSpurts = b.comment("Severe fresh wounds spurt blood in heartbeat pulses (arterial jets).").define("arterialSpurts", true);
         this.castOff = b.comment(
               new String[]{
                  "Swinging a bloody weapon flings drops off the blade in an arc (cast-off", "pattern) — the classic source of blood on ceilings and walls."
               }
            )
            .define("castOff", true);
         this.shockEffects = b.comment(
               new String[]{
                  "Blood loss: heavy bleeding slowly greys and narrows your vision and", "speeds up the heartbeat; it recovers once the bleeding stops."
               }
            )
            .define("shockEffects", true);
         this.selfSpatter = b.comment(
               new String[]{"Blood drops that fly into YOU land on your view as pixel splats that", "run down (instead of flying through the camera)."}
            )
            .define("selfSpatter", true);
         this.maxStainedFaces = b.comment("Maximum number of block faces carrying blood at once (memory/perf).")
            .defineInRange("maxStainedFaces", 2048, 64, 4096);
         this.maxFlyingDrops = b.comment("Maximum simultaneous flying blood droplets.").defineInRange("maxFlyingDrops", 600, 50, 4000);
         b.pop();
      }
   }

   public static class Server {
      public final BooleanValue mobWounds;
      public final IntValue maxWoundsPlayer;
      public final IntValue maxWoundsMob;
      public final IntValue dryTimeSeconds;
      public final IntValue naturalDrySeconds;
      public final IntValue bruiseAgeSeconds;
      public final IntValue fireBurnIntervalTicks;
      public final BooleanValue weaponSpecificWounds;
      public final BooleanValue deathBlood;
      public final BooleanValue bruises;
      public final BooleanValue universalMobBlood;
      public final ConfigValue<List<? extends String>> mobBloodBlacklist;
      public final ConfigValue<List<? extends String>> extraWoundMobs;
      public final ConfigValue<String> sharedPreset;

      Server(Builder b) {
         b.push("wounds");
         this.mobWounds = b.comment("Show wounds on supported mobs (zombies, piglins, villagers, illagers)").define("mobWounds", true);
         this.maxWoundsPlayer = b.comment("Maximum simultaneous wounds per player (oldest evicted)").defineInRange("maxWoundsPlayer", 40, 1, 200);
         this.maxWoundsMob = b.comment("Maximum simultaneous wounds per mob").defineInRange("maxWoundsMob", 12, 1, 100);
         this.dryTimeSeconds = b.comment("Seconds until fresh blood is fully dried/browned (visual tint only)").defineInRange("dryTimeSeconds", 30, 1, 600);
         this.naturalDrySeconds = b.comment(
               new String[]{
                  "Seconds before blood on land crusts into a dry scar on its own (no water needed).",
                  "Scars then fade only very slowly while the entity heals. Set very high to make",
                  "blood effectively stay until washed off with water (the old behaviour)."
               }
            )
            .defineInRange("naturalDrySeconds", 240, 30, 3600);
         this.bruiseAgeSeconds = b.comment("Seconds for a bruise to age from purple to faded yellow").defineInRange("bruiseAgeSeconds", 120, 1, 1200);
         this.fireBurnIntervalTicks = b.comment("Ticks between new burn marks while an entity is on fire").defineInRange("fireBurnIntervalTicks", 40, 5, 400);
         this.weaponSpecificWounds = b.comment("Vary wound shape by weapon (axe=chop, sword=slash, arrow=puncture). False = uniform slashes")
            .define("weaponSpecificWounds", true);
         this.deathBlood = b.comment("On death, entities spray a blood burst (pool + splatter) scaled by how bloody the kill was").define("deathBlood", true);
         this.bruises = b.comment(
               new String[]{
                  "Bruise marks from blunt/unarmed hits. Disable if bruises clash with", "your modpack (e.g. distorted models in Epic Fight combat mode)."
               }
            )
            .define("bruises", true);
         this.universalMobBlood = b.comment(
               new String[]{
                  "Blood (ground pools, drips, splatter, death burst) for ALL living entities,",
                  "not just the fully-supported ones. Body wound overlays still only render on",
                  "supported/humanoid models. Bloodless mobs are excluded via mobBloodBlacklist."
               }
            )
            .define("universalMobBlood", true);
         this.mobBloodBlacklist = b.comment("Entity IDs that never bleed (skeletons, golems, etc). Applies to universalMobBlood.")
            .defineListAllowEmpty(
               List.of("mobBloodBlacklist"),
               () -> new ArrayList<>(
                  List.of(
                     "minecraft:skeleton",
                     "minecraft:stray",
                     "minecraft:wither_skeleton",
                     "minecraft:skeleton_horse",
                     "minecraft:iron_golem",
                     "minecraft:snow_golem",
                     "minecraft:blaze",
                     "minecraft:magma_cube",
                     "minecraft:slime",
                     "minecraft:vex",
                     "minecraft:allay",
                     "minecraft:shulker",
                     "minecraft:ender_dragon",
                     "minecraft:wither"
                  )
               ),
               o -> o instanceof String s && s.contains(":")
            );
         this.extraWoundMobs = b.comment(
               new String[]{
                  "Extra entity IDs (from other mods) that should bleed, e.g. [\"alexsmobs:gorilla\"].",
                  "Works best for humanoid-shaped mobs — others may render blood imperfectly."
               }
            )
            .defineListAllowEmpty(List.of("extraWoundMobs"), () -> new ArrayList(), o -> o instanceof String s && s.contains(":"));
         this.sharedPreset = b.comment(
               new String[]{
                  "Optional preset code (e.g. \"BBO1:63:45\") applied to every player",
                  "joining this server/world for their session. Leave empty to let",
                  "players use their own settings. Create codes via /bloodsetup → Create your own."
               }
            )
            .define("sharedPreset", "");
         b.pop();
      }
   }
}
