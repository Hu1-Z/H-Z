package tailorworks.betterbloodoverlay_1_20_1;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.EntityType;

public class MobWoundProfiles {
   private static final int[][] HUM_HEAD = new int[][]{{8, 8, 8, 8}, {24, 8, 8, 8}, {0, 8, 8, 8}, {16, 8, 8, 8}};
   private static final int[][] HUM_BODY = new int[][]{{20, 20, 8, 12}, {32, 20, 8, 12}, {16, 20, 4, 12}, {28, 20, 4, 12}};
   private static final int[][] HUM_ARM = new int[][]{{44, 20, 4, 12}, {52, 20, 4, 12}, {40, 20, 4, 12}, {48, 20, 4, 12}};
   private static final int[][] HUM_LEG = new int[][]{{4, 20, 4, 12}, {12, 20, 4, 12}, {0, 20, 4, 12}, {8, 20, 4, 12}};
   private static final int[][] PLR_LARM = new int[][]{{36, 52, 4, 12}, {44, 52, 4, 12}, {32, 52, 4, 12}, {40, 52, 4, 12}};
   private static final int[][] PLR_LLEG = new int[][]{{20, 52, 4, 12}, {28, 52, 4, 12}, {16, 52, 4, 12}, {24, 52, 4, 12}};
   private static final int[][] PIG_HEAD = new int[][]{{8, 8, 10, 8}, {26, 8, 10, 8}, {0, 8, 8, 8}, {18, 8, 8, 8}};
   private static final int[][] VIL_HEAD = new int[][]{{8, 8, 8, 10}, {24, 8, 8, 10}, {0, 8, 8, 10}, {16, 8, 8, 10}};
   private static final int[][] VIL_BODY = new int[][]{{22, 26, 8, 12}, {36, 26, 8, 12}, {16, 26, 6, 12}, {30, 26, 6, 12}};
   private static final int[][] VIL_LEG = new int[][]{{4, 26, 4, 12}, {12, 26, 4, 12}, {0, 26, 4, 12}, {8, 26, 4, 12}};
   private static final int[][] VIL_ARMS = new int[][]{{48, 26, 4, 8}, {56, 26, 4, 8}, {44, 26, 4, 8}, {52, 26, 4, 8}};
   private static final int[][] ZVIL_ARM = new int[][]{{48, 26, 4, 12}, {56, 26, 4, 12}, {44, 26, 4, 12}, {52, 26, 4, 12}};
   private static final int[][] ILL_ARM = new int[][]{{44, 50, 4, 12}, {52, 50, 4, 12}, {40, 50, 4, 12}, {48, 50, 4, 12}};
   private static final int[][] END_BODY = new int[][]{{36, 20, 8, 12}, {48, 20, 8, 12}, {32, 20, 4, 12}, {44, 20, 4, 12}};
   private static final int[][] END_LIMB = new int[][]{{58, 2, 2, 30}, {62, 2, 2, 30}, {56, 2, 2, 30}, {60, 2, 2, 30}};
   private static final int[][] OVL_HAT = new int[][]{{40, 8, 8, 8}, {56, 8, 8, 8}, {32, 8, 8, 8}, {48, 8, 8, 8}};
   private static final int[][] OVL_JACKET = new int[][]{{20, 36, 8, 12}, {32, 36, 8, 12}, {16, 36, 4, 12}, {28, 36, 4, 12}};
   private static final int[][] OVL_RSLEEVE = new int[][]{{44, 36, 4, 12}, {52, 36, 4, 12}, {40, 36, 4, 12}, {48, 36, 4, 12}};
   private static final int[][] OVL_LSLEEVE = new int[][]{{52, 52, 4, 12}, {60, 52, 4, 12}, {48, 52, 4, 12}, {56, 52, 4, 12}};
   private static final int[][] OVL_RPANTS = new int[][]{{4, 36, 4, 12}, {12, 36, 4, 12}, {0, 36, 4, 12}, {8, 36, 4, 12}};
   private static final int[][] OVL_LPANTS = new int[][]{{4, 52, 4, 12}, {12, 52, 4, 12}, {0, 52, 4, 12}, {8, 52, 4, 12}};
   public static final MobWoundProfiles.MobProfile PLAYER = new MobWoundProfiles.MobProfile(64, 64, playerSites(), 1.0F, 1.0F, 1.0F);
   private static final Map<EntityType<?>, MobWoundProfiles.MobProfile> PROFILES = new HashMap<>();

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> endermanSites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", HUM_HEAD)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", END_BODY)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("right_arm", END_LIMB)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("left_arm", END_LIMB)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", END_LIMB)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", END_LIMB))
      );
   }

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> humanoidLegacySites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", HUM_HEAD)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", HUM_BODY)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("right_arm", HUM_ARM)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("left_arm", HUM_ARM)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", HUM_LEG)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", HUM_LEG))
      );
   }

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> piglinSites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", PIG_HEAD)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", HUM_BODY)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("right_arm", HUM_ARM)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("left_arm", PLR_LARM)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", HUM_LEG)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", PLR_LLEG))
      );
   }

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> zombieVillagerSites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", VIL_HEAD)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", VIL_BODY)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("right_arm", ZVIL_ARM)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("left_arm", ZVIL_ARM)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", VIL_LEG)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", VIL_LEG))
      );
   }

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> villagerSites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", VIL_HEAD)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", VIL_BODY)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("arms", VIL_ARMS)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("arms", VIL_ARMS)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", VIL_LEG)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", VIL_LEG))
      );
   }

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> illagerSites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", VIL_HEAD)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", VIL_BODY)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("arms", VIL_ARMS), new MobWoundProfiles.WoundSite("right_arm", ILL_ARM)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("arms", VIL_ARMS), new MobWoundProfiles.WoundSite("left_arm", ILL_ARM)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", VIL_LEG)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", VIL_LEG))
      );
   }

   private static Map<Limb, List<MobWoundProfiles.WoundSite>> playerSites() {
      return Map.of(
         Limb.HEAD,
         List.of(new MobWoundProfiles.WoundSite("head", Limb.FACE_UVS[0]), new MobWoundProfiles.WoundSite("hat", OVL_HAT)),
         Limb.TORSO,
         List.of(new MobWoundProfiles.WoundSite("body", Limb.FACE_UVS[1]), new MobWoundProfiles.WoundSite("jacket", OVL_JACKET)),
         Limb.RIGHT_ARM,
         List.of(new MobWoundProfiles.WoundSite("right_arm", Limb.FACE_UVS[2]), new MobWoundProfiles.WoundSite("right_sleeve", OVL_RSLEEVE)),
         Limb.LEFT_ARM,
         List.of(new MobWoundProfiles.WoundSite("left_arm", Limb.FACE_UVS[3]), new MobWoundProfiles.WoundSite("left_sleeve", OVL_LSLEEVE)),
         Limb.RIGHT_LEG,
         List.of(new MobWoundProfiles.WoundSite("right_leg", Limb.FACE_UVS[4]), new MobWoundProfiles.WoundSite("right_pants", OVL_RPANTS)),
         Limb.LEFT_LEG,
         List.of(new MobWoundProfiles.WoundSite("left_leg", Limb.FACE_UVS[5]), new MobWoundProfiles.WoundSite("left_pants", OVL_LPANTS))
      );
   }

   public static MobWoundProfiles.MobProfile get(EntityType<?> type) {
      return PROFILES.get(type);
   }

   public static boolean supports(EntityType<?> type) {
      return PROFILES.containsKey(type);
   }

   public static Set<EntityType<?>> supportedTypes() {
      return PROFILES.keySet();
   }

   static {
      MobWoundProfiles.MobProfile zombie = new MobWoundProfiles.MobProfile(64, 64, humanoidLegacySites(), 0.62F, 0.8F, 0.8F);
      PROFILES.put(EntityType.ZOMBIE, zombie);
      PROFILES.put(EntityType.HUSK, zombie);
      PROFILES.put(EntityType.DROWNED, zombie);
      MobWoundProfiles.MobProfile zombieVillager = new MobWoundProfiles.MobProfile(64, 64, zombieVillagerSites(), 0.62F, 0.8F, 0.8F);
      PROFILES.put(EntityType.ZOMBIE_VILLAGER, zombieVillager);
      MobWoundProfiles.MobProfile piglin = new MobWoundProfiles.MobProfile(64, 64, piglinSites(), 1.0F, 1.0F, 1.0F);
      PROFILES.put(EntityType.PIGLIN, piglin);
      PROFILES.put(EntityType.PIGLIN_BRUTE, piglin);
      MobWoundProfiles.MobProfile zombifiedPiglin = new MobWoundProfiles.MobProfile(64, 64, piglinSites(), 0.62F, 0.8F, 0.8F);
      PROFILES.put(EntityType.ZOMBIFIED_PIGLIN, zombifiedPiglin);
      MobWoundProfiles.MobProfile villager = new MobWoundProfiles.MobProfile(64, 64, villagerSites(), 1.0F, 1.0F, 1.0F);
      PROFILES.put(EntityType.VILLAGER, villager);
      PROFILES.put(EntityType.WANDERING_TRADER, villager);
      PROFILES.put(EntityType.WITCH, new MobWoundProfiles.MobProfile(64, 128, villagerSites(), 1.0F, 1.0F, 1.0F));
      MobWoundProfiles.MobProfile illager = new MobWoundProfiles.MobProfile(64, 64, illagerSites(), 1.0F, 1.0F, 1.0F);
      PROFILES.put(EntityType.VINDICATOR, illager);
      PROFILES.put(EntityType.PILLAGER, illager);
      PROFILES.put(EntityType.EVOKER, illager);
      PROFILES.put(EntityType.ILLUSIONER, illager);
      PROFILES.put(EntityType.ENDERMAN, new MobWoundProfiles.MobProfile(64, 32, endermanSites(), 1.0F, 1.0F, 1.0F));
   }

   public record MobProfile(int texW, int texH, Map<Limb, List<MobWoundProfiles.WoundSite>> sites, float tintR, float tintG, float tintB) {
   }

   public record WoundSite(String part, int[][] faceUvs) {
   }
}
