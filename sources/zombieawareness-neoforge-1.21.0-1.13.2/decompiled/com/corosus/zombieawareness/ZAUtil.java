package com.corosus.zombieawareness;

import com.corosus.coroutil.util.CU;
import com.corosus.coroutil.util.CoroUtilBlock;
import com.corosus.coroutil.util.CoroUtilEntity;
import com.corosus.coroutil.util.CoroUtilPath;
import com.corosus.coroutil.util.CoroUtilWorldTime;
import com.corosus.zombieawareness.client.SoundProfileEntry;
import com.corosus.zombieawareness.client.SoundRegistry;
import com.corosus.zombieawareness.config.ZAConfigFeatures;
import com.corosus.zombieawareness.config.ZAConfigGeneral;
import com.corosus.zombieawareness.config.ZAConfigPlayerLists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3d;

public class ZAUtil {
   public static Random rand = new Random();
   public static HashMap<String, Integer> lastHealths = new HashMap<>();
   public static HashMap<String, Long> lastBleedTimes = new HashMap<>();
   public static List<SoundProfileEntry> listSoundProfiles = new ArrayList<>();
   public static HashMap<String, SoundProfileEntry> lookupSoundNameToProfileCache = new HashMap<>();
   public static HashMap<Integer, SoundProfileEntry> lookupSoundIntToProfile = new HashMap<>();
   public static WeakHashMap<Entity, Long> lookupLastAlertTime = new WeakHashMap<>();
   public static long alertDelay = 1200L;
   public static WeakHashMap<Entity, Long> lookupLastInvestigateTime = new WeakHashMap<>();
   public static long investigateDelay = 1200L;
   public static HashMap<String, Long> lookupLastWaypointTime = new HashMap<>();
   public static HashMap<EntityType, Boolean> lookupTickableEntitiesCache = new HashMap<>();
   public static String SPEED_BOOST_TAG = "za_speedbosted";
   public static String ZA_LAST_ACTION = "za_last_action";
   public static boolean debug = false;

   public static void initSoundHookDataIfEmpty() {
      if (listSoundProfiles.size() == 0) {
         addSoundHooks();
      }
   }

   public static void addSoundHooks() {
      int noisyInteractRange = 30;
      double noisyInteractBuff = 1.3;
      listSoundProfiles.clear();
      lookupSoundIntToProfile.clear();
      lookupSoundNameToProfileCache.clear();
      listSoundProfiles.add(new SoundProfileEntry(SoundEvents.ARROW_HIT_PLAYER, 1.1));
      listSoundProfiles.add(new SoundProfileEntry(SoundEvents.ARROW_HIT, 1.1));
      listSoundProfiles.add(new SoundProfileEntry(SoundEvents.CROSSBOW_HIT, 1.1));
      listSoundProfiles.add(new SoundProfileEntry(SoundEvents.CHEST_CLOSE, noisyInteractBuff).setMaxDistToSpawnFromPlayer(noisyInteractRange));
      List<Integer> listDoorSoundEvents = new ArrayList<>();
      listDoorSoundEvents.add(1037);
      listDoorSoundEvents.add(1007);
      listDoorSoundEvents.add(1036);
      listDoorSoundEvents.add(1013);
      listDoorSoundEvents.add(1011);
      listDoorSoundEvents.add(1012);
      listDoorSoundEvents.add(1005);
      listDoorSoundEvents.add(1006);
      listDoorSoundEvents.add(1008);
      listDoorSoundEvents.add(1014);
      addSoundIntegerEntry(new SoundProfileEntry("debug-doors", noisyInteractBuff).setListSoundEventTypes(listDoorSoundEvents));
      List<Integer> list = new ArrayList<>();
      list.add(1010);
      addSoundIntegerEntry(new SoundProfileEntry("debug-records", 300.0).setListSoundEventTypes(list));
      listSoundProfiles.add(new SoundProfileEntry(".place", noisyInteractBuff));
      listSoundProfiles.add(new SoundProfileEntry("player.burp", 1.1));
      listSoundProfiles.add(new SoundProfileEntry("block.note", noisyInteractBuff).setMaxDistToSpawnFromPlayer(64.0));
      listSoundProfiles.add(new SoundProfileEntry("lever.click", noisyInteractBuff).setMaxDistToSpawnFromPlayer(noisyInteractRange));
      listSoundProfiles.add(new SoundProfileEntry("pressure_plate", noisyInteractBuff).setMaxDistToSpawnFromPlayer(noisyInteractRange));
      listSoundProfiles.add(new SoundProfileEntry("button.click", noisyInteractBuff).setMaxDistToSpawnFromPlayer(noisyInteractRange));
      listSoundProfiles.add(new SoundProfileEntry("tripwire", noisyInteractBuff).setMaxDistToSpawnFromPlayer(noisyInteractRange));
      listSoundProfiles.add(new SoundProfileEntry("block.barrel", noisyInteractBuff).setMaxDistToSpawnFromPlayer(noisyInteractRange));
      if (ZAConfigFeatures.noisyZombies) {
         listSoundProfiles.add(
            new SoundProfileEntry(SoundEvents.ZOMBIE_AMBIENT, 0.8, ZAConfigGeneral.noisyZombiesReinforceOddsTo1).setMaxDistToSpawnFromPlayer(18.0)
         );
      }

      if (ZAConfigFeatures.noisyPistons) {
         listSoundProfiles.add(new SoundProfileEntry(SoundEvents.PISTON_EXTEND, 2.0, 5).setMaxDistToSpawnFromPlayer(24.0));
      }

      listSoundProfiles.add(new SoundProfileEntry((SoundEvent)SoundEvents.GENERIC_EXPLODE.value(), 10.0).setMaxDistToSpawnFromPlayer(24.0));
   }

   public static void addSoundIntegerEntry(SoundProfileEntry entry) {
      for (int soundID : entry.getListSoundEventTypes()) {
         lookupSoundIntToProfile.put(soundID, entry);
      }

      listSoundProfiles.add(entry);
   }

   public static SoundProfileEntry getSoundIDEntry(int soundType) {
      return lookupSoundIntToProfile.get(soundType);
   }

   public static SoundProfileEntry getSoundIDEntry(String sound) {
      if (lookupSoundNameToProfileCache.containsKey(sound)) {
         return lookupSoundNameToProfileCache.get(sound);
      }

      for (SoundProfileEntry entry : listSoundProfiles) {
         if (entry.getSoundName().equals(sound)) {
            lookupSoundNameToProfileCache.put(sound, entry);
            return entry;
         }

         if (entry.isPartialMatchOnly() && sound.contains(entry.getSoundName())) {
            lookupSoundNameToProfileCache.put(sound, entry);
            return entry;
         }
      }

      return null;
   }

   public static void tickPlayer(Player player) {
      if (ZAConfigFeatures.wanderingHordes) {
         long lastWaypoint = lookupLastWaypointTime.containsKey(CoroUtilEntity.getName(player))
            ? lookupLastWaypointTime.get(CoroUtilEntity.getName(player))
            : 0L;
         if (lastWaypoint < System.currentTimeMillis()) {
            lastWaypoint = System.currentTimeMillis() + ZAConfigFeatures.frequencyOfWanderingHordesPerPlayer * 1000L;
            lookupLastWaypointTime.put(CoroUtilEntity.getName(player), lastWaypoint);
            spawnWaypoint(player);
         }
      }

      if (ZAConfigFeatures.awareness_Scent && !player.isCreative()) {
         int lastHealth = lastHealths.containsKey(CoroUtilEntity.getName(player)) ? lastHealths.get(CoroUtilEntity.getName(player)) : 0;
         Long lastBleedTime = lastBleedTimes.containsKey(CoroUtilEntity.getName(player)) ? lastBleedTimes.get(CoroUtilEntity.getName(player)) : 0L;
         Vector3d pos = new Vector3d(player.getX(), player.getY(), player.getZ());
         if ((int)player.getHealth() != lastHealth) {
            if (player.getHealth() < lastHealth) {
               EntityScent scent = spawnOrBuffSenseAtPos(player.level(), pos, EnumSenseType.SCENT_BLOOD, ZAConfigGeneral.scentStrength);
               ZombieAwareness.dbg("spawned or buffed scent sense from damage: " + scent.getStrengthPeak());
            }

            lastHealth = (int)player.getHealth();
         }

         lastHealths.put(CoroUtilEntity.getName(player), lastHealth);
         if (player.getHealth() / player.getMaxHealth() < 0.6F && lastBleedTime < System.currentTimeMillis()) {
            lastBleedTime = System.currentTimeMillis() + 30000L;
            lastBleedTimes.put(CoroUtilEntity.getName(player), lastBleedTime);
            EntityScent scent = spawnOrBuffSenseAtPos(player.level(), pos, EnumSenseType.SCENT_BLOOD, ZAConfigGeneral.scentStrength);
            ZombieAwareness.dbg("spawned or buffed scent sense from bleeding: " + scent.getStrengthPeak());
         }
      }
   }

   public static void processMobSpawn(LivingEntity ent) {
      if (ZAConfigGeneral.zombieRandSpeedBoost > 0.0 && ent instanceof Zombie && !isMobSpeedBosted((Mob)ent)) {
         giveRandomSpeedBoost((Mob)ent);
      }
   }

   public static boolean isMobSpeedBosted(Mob ent) {
      return ZombieAwareness.instance().getPersistentData(ent).getBoolean(SPEED_BOOST_TAG);
   }

   public static void giveRandomSpeedBoost(Mob ent) {
      if (ZAConfigGeneral.zombieRandSpeedBoost > 0.0) {
         double randBoost = CU.rand().nextDouble() * ZAConfigGeneral.zombieRandSpeedBoost;
         if (ent.isBaby()) {
            randBoost *= -1.0;
         }

         ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath("zombieawareness", "speed_boost");
         AttributeModifier speedBoostModifier = new AttributeModifier(resourceLocation, randBoost, Operation.ADD_MULTIPLIED_BASE);
         if (!ent.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(speedBoostModifier.id())) {
            ZombieAwareness.dbg("boosting zombie speed to " + randBoost);
            ent.getAttribute(Attributes.MOVEMENT_SPEED).addPermanentModifier(speedBoostModifier);
            ZombieAwareness.instance().getPersistentData(ent).putBoolean(SPEED_BOOST_TAG, true);
         }
      }
   }

   public static void huntTarget(Mob ent, LivingEntity targ, int pri) {
      CoroUtilPath.tryMoveToEntityLivingLongDist(ent, targ, 1.0);
      if (ent instanceof Mob) {
         ent.setTarget(targ);
      }
   }

   public static void huntTarget(Mob ent, LivingEntity targ) {
      huntTarget(ent, targ, 0);
   }

   public static boolean isEnemy(Entity ent, Entity targ) {
      return isEnemy(ent, targ, false);
   }

   public static boolean isEnemy(Entity ent, Entity targ, boolean omniTarget) {
      if (targ instanceof LivingEntity) {
         if (targ instanceof Player && !((Player)targ).isCreative() && ((Player)targ).getEffect(MobEffects.INVISIBILITY) == null) {
            if (!omniTarget) {
               return true;
            }

            if (!ZAConfigPlayerLists.whiteListUsedOmniscient) {
               return true;
            }

            if (ZAConfigPlayerLists.whitelistOmniscientTargettedPlayers.contains(CoroUtilEntity.getName((Player)targ))) {
               if (ZAConfigGeneral.debugConsoleOmniscient) {
                  ZombieAwareness.dbg(CoroUtilEntity.getName((Player)targ) + " targetting omnisciently by " + ent);
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean sanityCheck(Entity ent, Entity entity1) {
      return true;
   }

   public static void markPerformedPathing(Mob ent) {
      ent.setNoActionTime(0);
      ZombieAwareness.instance().getPersistentData(ent).putLong(ZA_LAST_ACTION, ent.level().getGameTime());
   }

   public static void tickAI(Mob ent) {
      if (isZombieAwarenessActive(ent.level())) {
         if (ZAConfigGeneral.debugConsoleSuperDetailed) {
            ZombieAwareness.dbg("ZA DBG: Ticking: " + ent);
         }

         long lastActionTime = ZombieAwareness.instance().getPersistentData(ent).getLong(ZA_LAST_ACTION);
         if (lastActionTime <= 0L || ent.level().getGameTime() - ZAConfigGeneral.tickCooldownBetweenPathfinds >= lastActionTime) {
            if ((ent.level().getGameTime() + ent.getId()) % 40L == 0L) {
               if (ZAConfigGeneral.omniscient && ent.getTarget() == null) {
                  ai_FindTarget(ent, true);
               } else {
                  ai_FindTarget(ent, false);
               }
            }

            EntityScent senseTracked = null;
            if (ent.getTarget() == null && ent.getNavigation().isDone()) {
               if (ZAConfigGeneral.awareness_Light_OnlyZombies && !(ent instanceof Zombie)) {
                  senseTracked = ai_FindSense(ent);
               } else if ((!ZAConfigFeatures.awareness_Light || !ai_FindLightSource(ent)) && CU.rand().nextInt(3) == 0) {
                  senseTracked = ai_FindSense(ent, true);
               }
            }

            if (senseTracked != null && ent.getNavigation().getPath() != null) {
               Node pathTo = ent.getNavigation().getPath().getEndNode();
               if (pathTo != null) {
                  Player player = getClosestPlayer(ent.level(), pathTo.x, pathTo.y, pathTo.z, 6.0);
                  if (player != null) {
                     tryPlayInvestigateSound(ent, new Vector3d(pathTo.x, pathTo.y, pathTo.z));
                  }
               }
            }

            tickCustomMob(ent);
         }
      }
   }

   public static void tickCustomMob(Mob ent) {
      if (ZAConfigFeatures.wanderingHordes
         && ent instanceof Spider
         && ent.getPassengers().size() > 0
         && ent.getPassengers().get(0) instanceof Skeleton
         && CU.rand().nextInt(100) == 0) {
         spawnWaypoint(ent);
      }
   }

   public static boolean ai_FindLightSource(Mob ent) {
      if (ent.level().isDay()) {
         return false;
      }

      boolean forceOn = false;
      if (forceOn || CU.rand().nextInt(3) == 0) {
         float lightValueAtEntity = ent.level().getBrightness(LightLayer.BLOCK, ent.blockPosition());
         Random rand = new Random();

         for (int i = 0; i < 4; i++) {
            Player entP = getClosestPlayerToEntity(ent.level(), ent, 999.0);
            if (entP != null) {
               int size = 32 * (i + 1);
               int rX = (int)Math.floor(entP.getX() + (rand.nextInt(size) - size / 2));
               int rY = (int)Math.floor(entP.getY() + (rand.nextInt(size / 2) - size / 4));
               int rZ = (int)Math.floor(entP.getZ() + (rand.nextInt(size) - size / 2));
               BlockPos pos = new BlockPos(rX, rY, rZ);
               if (ent.level().isLoaded(pos)) {
                  float lightValueNearPlayer = entP.level().getBrightness(LightLayer.BLOCK, pos);
                  if ((forceOn || lightValueNearPlayer > 0.2F && lightValueNearPlayer >= lightValueAtEntity)
                     && (forceOn || CU.rand().nextInt(5) == 0)
                     && ent.distanceTo(entP) > 16.0F) {
                     boolean canSeePos = CoroUtilEntity.canSee(ent, new BlockPos(rX, rY, rZ));
                     if (canSeePos) {
                        ZombieAwareness.dbg("try path to light source - " + rX + ", " + rY + ", " + rZ);
                        ent.level().getProfiler().push("zombieawareness_pathfind");
                        boolean pathFound = CoroUtilPath.tryMoveToXYZLongDist(ent, rX, rY, rZ, 1.0);
                        ent.level().getProfiler().pop();
                        if (pathFound) {
                           ZombieAwareness.dbg("node count: " + ent.getNavigation().getPath().getNodeCount());
                           ZombieAwareness.dbg("pathing to lightsource at " + rX + ", " + rY + ", " + rZ + " - " + ent);
                           markPerformedPathing(ent);
                        }

                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   public static EntityScent ai_FindSense(Mob ent) {
      return ai_FindSense(ent, true);
   }

   public static EntityScent ai_FindSense(Mob ent, boolean includeWaypoints) {
      EntityScent var3 = getSenseNearEntity(ent);
      if (var3 != null && (includeWaypoints || var3.getSenseType() != 2)) {
         ent.level().getProfiler().push("zombieawareness_pathfind");
         boolean pathFound = CoroUtilPath.tryMoveToEntityLivingLongDist(ent, var3, 1.0);
         ent.level().getProfiler().pop();
         if (pathFound) {
            markPerformedPathing(ent);
            ZombieAwareness.dbg("ai_FindSense call, type: " + var3.getSenseType() + " - " + ent.getName() + " -> " + var3.position());
            return var3;
         }
      }

      return null;
   }

   public static boolean ai_FindTarget(Mob ent, boolean omniscient) {
      long huntRange = ZAConfigGeneral.sightRange;
      if (omniscient) {
         huntRange = 512L;
      }

      if (ent.getTarget() == null || CU.rand().nextInt(100) == 0) {
         boolean found = false;
         Entity clEnt = null;
         float closest = 9999.0F;
         List list = ent.level().getEntities(ent, ent.getBoundingBox().inflate(huntRange, huntRange / 2L, huntRange));

         for (int j = 0; j < list.size(); j++) {
            Entity entity1 = (Entity)list.get(j);
            if (!ent.getClass().getSimpleName().equals("EntityZombiePlayer")
               && isEnemy(ent, entity1, omniscient)
               && (omniscient || ZAConfigGeneral.seeThroughWalls || ((LivingEntity)entity1).hasLineOfSight(ent))
               && sanityCheck(ent, entity1)) {
               float dist = (float)ent.distanceToSqr(entity1);
               if (dist < closest) {
                  closest = dist;
                  clEnt = entity1;
               }
            }
         }

         if (clEnt != null) {
            huntTarget(ent, (LivingEntity)clEnt);
            markPerformedPathing(ent);
            ZombieAwareness.dbg(" hunting target " + ent + " " + clEnt);
            return true;
         }
      }

      return false;
   }

   public static EntityScent getSenseNearEntity(Entity entSource) {
      List<Entity> listEnts = entSource.level()
         .getEntities(
            entSource, entSource.getBoundingBox().inflate(ZAConfigGeneral.maxPFRangeSense, ZAConfigGeneral.maxPFRangeSense, ZAConfigGeneral.maxPFRangeSense)
         );
      EntityScent bestEnt = null;
      float bestRangeAkaStrength = 0.0F;
      double bestDist = 9999.0;
      float rangeTooClose = 5.0F;
      int randChance = 10;
      float percentChance = ZAConfigGeneral.findSense_PercentChance / 100.0F;
      if (CU.rand().nextFloat() <= percentChance) {
         for (int i = 0; i < listEnts.size(); i++) {
            Entity entCheck = listEnts.get(i);
            if (entCheck instanceof EntityScent entityScent) {
               double dist = entSource.distanceTo(entCheck);
               if (entityScent.getRange() > bestRangeAkaStrength
                  && dist < entityScent.getRange()
                  && (entityScent.getSenseType() != 2 || CU.rand().nextInt(2) == 0)) {
                  bestEnt = (EntityScent)entCheck;
                  bestRangeAkaStrength = entityScent.getRange();
                  bestDist = dist;
               }
            }
         }

         if (bestDist <= rangeTooClose) {
            return null;
         }
      }

      return bestEnt;
   }

   public static void hookPlayEvent(int type, Level world, double pX, double pY, double pZ, int data) {
      initSoundHookDataIfEmpty();
      if (!world.isClientSide() && canSpawnTraceQuickCheck(world)) {
         SoundProfileEntry entry = getSoundIDEntry(type);
         if (entry != null) {
            Player closestPlayer = getClosestPlayer(world, pX, pY, pZ, entry.getMaxDistToSpawnFromPlayer());
            if (closestPlayer != null) {
               Vector3d pos = new Vector3d(pX, pY, pZ);
               if (!canSpawnTrace(world, pX, pY, pZ)) {
                  return;
               }

               handleSoundProfileEvent(world, entry, pos, closestPlayer);
            }
         }
      }
   }

   public static void hookSoundEventClient(SoundEvent sound, Level world, double x, double y, double z, float volume, float pitch) {
      Player closestPlayer = getClosestPlayer(world, x, y, z, 5.0);
      if (closestPlayer != null) {
         System.out.println("client sound heard: " + SoundProfileEntry.getSoundEventName(sound));
      }
   }

   public static void hookSoundEvent(SoundEvent sound, Level world, double x, double y, double z, float volume, float pitch) {
      initSoundHookDataIfEmpty();
      if (!world.isClientSide() && sound != null && canSpawnTraceQuickCheck(world)) {
         String soundName = SoundProfileEntry.getSoundEventName(sound);
         SoundProfileEntry entry = getSoundIDEntry(soundName);
         if (entry != null) {
            Player closestPlayer = getClosestPlayer(world, x, y, z, entry.getMaxDistToSpawnFromPlayer());
            if (closestPlayer != null) {
               Vector3d pos = new Vector3d(x, y, z);
               if (!canSpawnTrace(world, x, y, z)) {
                  if (!canSpawnTrace(world, x, ++y, z)) {
                     return;
                  }
               }

               handleSoundProfileEvent(world, entry, pos, closestPlayer);
            }
         }
      }
   }

   public static void handleSoundProfileEvent(Level world, SoundProfileEntry entry, Vector3d pos, Player closestPlayer) {
      double distToPlayer = Math.sqrt(closestPlayer.distanceToSqr(pos.x, pos.y, pos.z));
      double strength = ZAConfigGeneral.soundStrength;
      if (distToPlayer <= entry.getMaxDistToSpawnFromPlayer() && (entry.getOddsTo1ToUse() <= 0 || rand.nextInt(entry.getOddsTo1ToUse()) == 0)) {
         strength *= entry.getMultiplier();
         EntityScent scent = spawnOrBuffSenseAtPos(world, pos, EnumSenseType.SOUND, (int)strength);
         ZombieAwareness.dbg("spawned or buffed sound sense from soundEvent, sound: " + entry.getSoundName() + ", str: " + scent.getStrengthPeak());
      }
   }

   public static void hookBlockEvent(Player player, int chance) {
      if (player == null || canSpawnTraceQuickCheck(player.level())) {
         if (player != null && (!ZAConfigPlayerLists.whiteListUsedSenses || ZAConfigPlayerLists.whitelistSenses.contains(CoroUtilEntity.getName(player)))) {
            if (!player.level().isClientSide() && CU.rand().nextInt(chance) == 0) {
               int strength = ZAConfigGeneral.soundStrength;
               Vector3d pos = new Vector3d(player.getX(), player.getY(), player.getZ());
               EntityScent scent = spawnOrBuffSenseAtPos(player.level(), pos, EnumSenseType.SOUND, strength);
               ZombieAwareness.dbg("spawned or buffed sound sense from PlayerEvent: " + scent.getStrengthPeak());
            }
         }
      }
   }

   public static void handleBlockBasedEvent(Player player, Level world, BlockPos pos, int chance) {
      if (player != null || !ZAConfigGeneral.blockBreakEvent_PlayersOnly) {
         if (canSpawnTraceQuickCheck(world)) {
            if (player == null || !ZAConfigPlayerLists.whiteListUsedSenses || !ZAConfigPlayerLists.whitelistSenses.contains(CoroUtilEntity.getName(player))) {
               if (!world.isClientSide() && CU.rand().nextInt(chance) == 0) {
                  int strength = ZAConfigGeneral.soundStrength;
                  Vector3d posVec = new Vector3d(pos.getX(), pos.getY(), pos.getZ());
                  EntityScent scent = spawnOrBuffSenseAtPos(world, posVec, EnumSenseType.SOUND, strength);
                  ZombieAwareness.dbg("spawned or buffed sound sense from BlockBasedEvent: " + scent.getStrengthPeak());
               }
            }
         }
      }
   }

   public static void test(Object... args) {
   }

   public static void hookSetAttackTarget(LivingEntity entity, LivingEntity target) {
      if (entity instanceof Mob) {
         if (target instanceof Player) {
            tryPlayTargetSound((Mob)entity, target, new Vector3d(entity.getX(), entity.getY(), entity.getZ()));
         } else if (target == null) {
         }
      }
   }

   public static void spawnWaypoint(Entity entSource) {
      int range = 128;
      double tryX = (int)entSource.getX() - range / 2 + rand.nextInt(range);
      double tryZ = (int)entSource.getZ() - range / 2 + rand.nextInt(range);
      double tryY = entSource.level().getHeight(Types.MOTION_BLOCKING, (int)Math.floor(tryX), (int)Math.floor(tryZ));
      if (canSpawnTrace(entSource.level(), tryX, tryY, tryZ)) {
         double height = entSource.getY();
         EntityScent var1 = getSenseNodeAtPos(entSource.level(), new Vector3d(tryX, tryY, tryZ), EnumSenseType.WAYPOINT);
         boolean newNode = false;
         if (var1 == null) {
            var1 = new EntityScent(ZombieAwareness.SENSE, entSource.level());
            newNode = true;
         }

         var1.setStrengthPeak(150);
         if (newNode) {
            var1.setPos(tryX, tryY, tryZ);
            var1.setSenseType(2);
            entSource.level().addFreshEntity(var1);
         }

         if (debug) {
            System.out.println("WP: " + entSource + " - range: " + var1.getRange());
         }
      }
   }

   public static boolean canSpawnTraceQuickCheck(Level world) {
      return !ZAConfigFeatures.awareness_Sound ? false : !ZAConfigFeatures.awareness_Sound_OverworldOnly || world.dimension() == Level.OVERWORLD;
   }

   public static boolean canSpawnTrace(Level world, double x, double y, double z) {
      BlockPos pos = CoroUtilBlock.blockPos(x, y, z);
      if (!world.isLoaded(pos)) {
         return false;
      }

      BlockState state = world.getBlockState(pos);
      return state.getPistonPushReaction() != PushReaction.DESTROY || state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock;
   }

   public static Player getClosestPlayerToEntity(Level world, Entity par1Entity, double par2) {
      return getClosestPlayer(world, par1Entity.getX(), par1Entity.getY(), par1Entity.getZ(), par2);
   }

   public static Player getClosestPlayer(Level world, double x, double y, double z, double maxDistance) {
      double closestDist = -1.0;
      Player closestPlayer = null;

      for (int i = 0; i < world.players().size(); i++) {
         Player entityplayer1 = (Player)world.players().get(i);
         if (!ZAConfigPlayerLists.whiteListUsedSenses || ZAConfigPlayerLists.whitelistSenses.contains(CoroUtilEntity.getName(entityplayer1))) {
            double d5 = entityplayer1.distanceToSqr(x, y, z);
            if ((maxDistance < 0.0 || d5 < maxDistance * maxDistance) && (closestDist == -1.0 || d5 < closestDist)) {
               closestDist = d5;
               closestPlayer = entityplayer1;
            }
         }
      }

      return closestPlayer;
   }

   public static EntityScent getSenseNodeAtPos(Level parWorld, Vector3d parPos, EnumSenseType type) {
      if (ZAConfigGeneral.extraScentCutoffRange == -1.0) {
         return null;
      }

      AABB aabb = new AABB(parPos.x, parPos.y, parPos.z, parPos.x + 1.0, parPos.y + 1.0, parPos.z + 1.0);
      aabb = aabb.inflate(ZAConfigGeneral.extraScentCutoffRange, ZAConfigGeneral.extraScentCutoffRange, ZAConfigGeneral.extraScentCutoffRange);
      List list = parWorld.getEntitiesOfClass(EntityScent.class, aabb);
      if (list.size() > 0) {
         for (int j = 0; j < list.size(); j++) {
            EntityScent node = (EntityScent)list.get(j);
            if (node.getSenseType() == type.ordinal()) {
               return node;
            }
         }
      }

      return null;
   }

   public static EntityScent spawnOrBuffSenseAtPos(Level world, Vector3d parPos, EnumSenseType type, int strength) {
      return spawnOrBuffSenseAtPos(world, parPos, type, strength, true);
   }

   public static EntityScent spawnOrBuffSenseAtPos(Level world, Vector3d parPos, EnumSenseType type, int strength, boolean frequentSoundMultiply) {
      EntityScent sense = getSenseNodeAtPos(world, parPos, type);
      if (sense == null) {
         sense = new EntityScent(ZombieAwareness.SENSE, world);
         sense.setSenseType(type.ordinal());
         sense.setPos(parPos.x, parPos.y, parPos.z);
         sense.setStrengthPeak(strength);
         world.addFreshEntity(sense);
      } else if (frequentSoundMultiply) {
         float str = sense.getStrengthPeak();
         if (str < strength) {
            str = strength;
         }

         if (sense.lastBuffTime + ZAConfigGeneral.frequentSoundThreshold > System.currentTimeMillis()) {
            sense.lastMultiply += 0.1F;
            str *= sense.lastMultiply;
         } else {
            sense.lastMultiply = 1.0F;
         }

         sense.lastBuffTime = System.currentTimeMillis();
         sense.setStrengthPeak((int)str);
      }

      return sense;
   }

   public static void tryPlayTargetSound(Mob entAlerted, LivingEntity entTargetted, Vector3d pos) {
      if (ZAConfigFeatures.soundAlerts) {
         if (ZAConfigFeatures.soundAlertsForAllAttackingMobs || ZombieAwareness.canProcessEntity(entAlerted)) {
            double distMaxCancel = 75.0;
            if ((!lookupLastAlertTime.containsKey(entAlerted) || lookupLastAlertTime.get(entAlerted) + alertDelay < entAlerted.level().getGameTime())
               && entAlerted.distanceTo(entTargetted) < distMaxCancel
               && entAlerted.level().dimension() == entTargetted.level().dimension()
               && entAlerted.level().isLoaded(entAlerted.blockPosition())
               && entTargetted.level().isLoaded(entTargetted.blockPosition())) {
               if (entAlerted.hasLineOfSight(entTargetted)) {
                  entAlerted.level()
                     .playSound(
                        null,
                        entTargetted.getX(),
                        entTargetted.getY(),
                        entTargetted.getZ(),
                        ZAConfigFeatures.soundUseAlternateAlertNoise ? SoundRegistry.get("alert") : SoundRegistry.get("target"),
                        SoundSource.HOSTILE,
                        (float)ZAConfigFeatures.soundVolumeAlertTarget,
                        ZAConfigFeatures.soundUseAlternateAlertNoise ? 1.0F : 0.8F + CU.rand().nextFloat() * 0.2F
                     );
                  lookupLastAlertTime.put(entAlerted, entAlerted.level().getGameTime());
               } else {
                  tryPlayInvestigateSound(entAlerted, pos);
               }
            }
         }
      }
   }

   public static void tryPlayInvestigateSound(Mob entAlerted, Vector3d pos) {
      if (ZAConfigFeatures.soundInvestigates) {
         if (ZombieAwareness.canProcessEntity(entAlerted)) {
            if (!lookupLastInvestigateTime.containsKey(entAlerted)
               || lookupLastInvestigateTime.get(entAlerted) + investigateDelay < entAlerted.level().getGameTime()) {
               entAlerted.level()
                  .playSound(
                     null,
                     pos.x,
                     pos.y,
                     pos.z,
                     SoundRegistry.get("investigate"),
                     SoundSource.HOSTILE,
                     (float)ZAConfigFeatures.soundVolumeInvestigate,
                     0.7F + CU.rand().nextFloat() * 0.3F
                  );
               lookupLastInvestigateTime.put(entAlerted, entAlerted.level().getGameTime());
               ZombieAwareness.dbg("!!! investigate play for ent: " + entAlerted.getId() + ", lookupSize: " + lookupLastInvestigateTime.size());
            }
         }
      }
   }

   public static boolean isZombieAwarenessActive(Level world) {
      if (world == null) {
         return false;
      }

      if (ZAConfigGeneral.daysBeforeFeaturesActivate <= 0.0) {
         return true;
      }

      double day = (double)world.getDayTime() / CoroUtilWorldTime.getDayLength();
      return day >= ZAConfigGeneral.daysBeforeFeaturesActivate;
   }
}
