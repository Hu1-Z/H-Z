package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.compat.SeasonalWindCompat;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.registry.ModParticles;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.MapColor;

public final class WindLeafSpawner {
   private static final ArrayList<WindLeafSpawner.Emitter> CANOPY = new ArrayList<>();
   private static final ArrayList<WindLeafSpawner.Emitter> PLANTS = new ArrayList<>();
   private static final ArrayList<WindLeafSpawner.Emitter> GRASS = new ArrayList<>();
   private static final int CANOPY_CAP = 176;
   private static final int PLANT_CAP = 128;
   private static final int GRASS_CAP = 160;
   private static final Direction[] FACES = Direction.values();
   private static final int SEARCH_LIMIT = 24;
   private static ClientLevel previousLevel;
   private static int ticks;
   private static int canopyCursor;
   private static int plantCursor;
   private static int grassCursor;
   private static float spawnCredit;
   private static float currentRate;
   private static SeasonalWindCompat.Snapshot seasonalState;
   private static SeasonalWindCompat.Season previousSeason;
   private static BlockPos lastSurveyCenter;
   private static int neighborhoodSurveys;
   private static final Map<Block, WindLeafSpawner.Profile> PROFILE_CACHE = new IdentityHashMap<>();

   private WindLeafSpawner() {
   }

   public static void reset() {
      CANOPY.clear();
      PLANTS.clear();
      GRASS.clear();
      previousLevel = null;
      ticks = 0;
      canopyCursor = 0;
      plantCursor = 0;
      grassCursor = 0;
      spawnCredit = 0.0F;
      currentRate = 0.0F;
      seasonalState = null;
      previousSeason = null;
      lastSurveyCenter = null;
      neighborhoodSurveys = 0;
      PROFILE_CACHE.clear();
   }

   public static int debugSourceCount() {
      return CANOPY.size();
   }

   public static int debugPlantSourceCount() {
      return PLANTS.size();
   }

   public static int debugGrassSourceCount() {
      return GRASS.size();
   }

   public static int debugReadyCanopyCount() {
      return readyCount(CANOPY);
   }

   public static int debugReadyPlantCount() {
      return readyCount(PLANTS);
   }

   public static int debugReadyGrassCount() {
      return readyCount(GRASS);
   }

   public static float debugEmissionRate() {
      return currentRate;
   }

   private static int readyCount(ArrayList<WindLeafSpawner.Emitter> emitters) {
      int ready = 0;

      for (WindLeafSpawner.Emitter emitter : emitters) {
         if (emitter.nextEmissionTick <= ticks) {
            ready++;
         }
      }

      return ready;
   }

   public static void tick(ClientLevel level, Player player) {
      if (previousLevel != level) {
         reset();
         previousLevel = level;
      }

      if (!(Boolean)ClientWindConfig.LEAF_PARTICLES_ENABLED.get()) {
         currentRate = 0.0F;
         spawnCredit = 0.0F;
      } else {
         RandomSource random = level.getRandom();
         int radius = (Integer)ClientWindConfig.LEAF_PARTICLE_RADIUS.get();
         BlockPos center = player.blockPosition();
         boolean enteredNewArea = lastSurveyCenter == null
            || Math.abs(center.getX() - lastSurveyCenter.getX()) >= 4
            || Math.abs(center.getZ() - lastSurveyCenter.getZ()) >= 4
            || Math.abs(center.getY() - lastSurveyCenter.getY()) >= 4;
         if (enteredNewArea) {
            lastSurveyCenter = center.immutable();
         }

         neighborhoodSurveys = 0;
         int samples = enteredNewArea ? 17 : 7;

         for (int i = 0; i < samples; i++) {
            discover(level, center, i % 3 == 0 ? radius : Math.min(10, radius), random);
         }

         ticks++;
         if (ticks % 60 == 0) {
            prune(level, center, radius, CANOPY, WindLeafSpawner.Kind.CANOPY, random);
            prune(level, center, radius, PLANTS, WindLeafSpawner.Kind.PLANT, random);
            prune(level, center, radius, GRASS, WindLeafSpawner.Kind.GRASS, random);
         }

         seasonalState = ClientWindConfig.SEASONAL_PARTICLES_ENABLED.get() ? SeasonalWindCompat.snapshot(level) : null;
         SeasonalWindCompat.Season currentSeason = seasonalState == null ? null : seasonalState.season();
         if (currentSeason != previousSeason) {
            previousSeason = currentSeason;
            WindFoliageColorCache.clear();
         }

         float wind = ClientWindState.altitudeStrength();
         float strength = Mth.clamp((wind - 0.1F) / 1.15F, 0.0F, 1.0F);
         float density = ((Double)ClientWindConfig.LEAF_PARTICLE_DENSITY.get()).floatValue();
         currentRate = wind < 0.1F ? 0.0F : (0.09F + 1.65F * (float)Math.pow(strength, 1.55)) * density;
         if (seasonalState != null) {
            currentRate = currentRate
               * Mth.clamp(
                  0.35F + 0.65F * SeasonalWindCompat.particleMultiplier(seasonalState, "canopy", (Double)ClientWindConfig.SEASONAL_PARTICLES_INTENSITY.get()),
                  0.4F,
                  1.4F
               );
         }

         ParticleStatus status = (ParticleStatus)Minecraft.getInstance().options.particles().get();
         if (status == ParticleStatus.DECREASED) {
            currentRate *= 0.55F;
         } else if (status == ParticleStatus.MINIMAL) {
            currentRate *= 0.22F;
         }

         if (CANOPY.isEmpty() && PLANTS.isEmpty() && GRASS.isEmpty()) {
            spawnCredit = 0.0F;
         } else {
            if (ticks % 120 == 0) {
               spawnOne(level, center, radius, random, true);
            }

            spawnCredit = Math.min(4.0F, spawnCredit + currentRate);
            int attempts = 0;

            while (spawnCredit >= 1.0F && attempts++ < 4) {
               spawnCredit--;
               spawnOne(level, center, radius, random, false);
            }
         }
      }
   }

   private static WindLeafSpawner.Kind classify(ClientLevel level, BlockPos pos, BlockState state) {
      return switch (profile(level, pos, state)) {
         case CANOPY -> ParticleWindFilter.shouldSpawnNativeLeaves() ? WindLeafSpawner.Kind.CANOPY : WindLeafSpawner.Kind.NONE;
         case GRASSLIKE -> WindLeafSpawner.Kind.GRASS;
         case FLOWER, FOLIAGE -> WindLeafSpawner.Kind.PLANT;
         default -> WindLeafSpawner.Kind.NONE;
      };
   }

   private static WindLeafSpawner.Profile profile(ClientLevel level, BlockPos pos, BlockState state) {
      Block block = state.getBlock();
      WindLeafSpawner.Profile cached = PROFILE_CACHE.get(block);
      if (cached != null) {
         return cached;
      }

      WindLeafSpawner.Profile resolved = resolveProfile(level, pos, state);
      PROFILE_CACHE.put(block, resolved);
      return resolved;
   }

   private static WindLeafSpawner.Profile resolveProfile(ClientLevel level, BlockPos pos, BlockState state) {
      if (state.is(WindBlockTags.LEAF_EMITTERS)
         || state.is(BlockTags.LEAVES)
         || LeafParticleTypes.hasOverride(state)
         || state.getBlock() instanceof LeavesBlock) {
         return WindLeafSpawner.Profile.CANOPY;
      } else if (!state.getFluidState().isEmpty()) {
         return WindLeafSpawner.Profile.NONE;
      } else {
         String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
         if (isWaterPlantName(name)) {
            return WindLeafSpawner.Profile.NONE;
         } else if (state.is(WindBlockTags.GRASS_EMITTERS) || isGrasslike(state, name)) {
            return WindLeafSpawner.Profile.GRASSLIKE;
         } else if (!state.is(BlockTags.FLOWERS)
            && !state.is(BlockTags.SMALL_FLOWERS)
            && !(state.getBlock() instanceof TallFlowerBlock)
            && !isFlowerLike(state, name)) {
            return !(state.getBlock() instanceof BushBlock)
                  && !(state.getBlock() instanceof DoublePlantBlock)
                  && !(state.getBlock() instanceof CropBlock)
                  && state.getMapColor(level, pos) != MapColor.PLANT
                  && !isGeneralFoliageName(name)
               ? WindLeafSpawner.Profile.NONE
               : WindLeafSpawner.Profile.FOLIAGE;
         } else {
            return WindLeafSpawner.Profile.FLOWER;
         }
      }
   }

   private static boolean isWaterPlantName(String name) {
      return name.contains("kelp")
         || name.contains("seagrass")
         || name.contains("coral")
         || name.contains("sea_pickle")
         || name.contains("lily_pad")
         || name.contains("waterlily")
         || name.contains("mangrove_roots")
         || name.contains("waterleaf")
         || name.contains("duckweed");
   }

   private static boolean isGrasslike(BlockState state, String name) {
      return state.getBlock() instanceof CropBlock
         ? true
         : name.contains("grass")
            || name.contains("fern")
            || name.contains("reed")
            || name.contains("rush")
            || name.contains("sedge")
            || name.contains("cattail")
            || name.contains("bulrush")
            || name.contains("blade")
            || name.contains("pampas")
            || name.contains("wheat")
            || name.contains("barley")
            || name.contains("oat")
            || name.contains("rye")
            || name.contains("rice")
            || name.contains("corn")
            || name.contains("maize")
            || name.contains("sugar_cane")
            || name.contains("bamboo")
            || name.contains("crop")
            || name.contains("stalk");
   }

   private static boolean isFlowerLike(BlockState state, String name) {
      return name.contains("flower")
         || name.contains("blossom")
         || name.contains("petal")
         || name.contains("poppy")
         || name.contains("rose")
         || name.contains("dandelion")
         || name.contains("sunflower")
         || name.contains("orchid")
         || name.contains("tulip")
         || name.contains("allium")
         || name.contains("peony")
         || name.contains("lilac")
         || name.contains("daisy")
         || name.contains("lavender")
         || name.contains("magnolia")
         || name.contains("camellia")
         || name.contains("bluebell")
         || name.contains("hibiscus")
         || name.contains("lotus")
         || name.contains("lily")
         || name.contains("azalea")
         || name.contains("cherry")
         || name.contains("bloom");
   }

   private static boolean isGeneralFoliageName(String name) {
      return name.contains("bush")
         || name.contains("shrub")
         || name.contains("hedge")
         || name.contains("ivy")
         || name.contains("vine")
         || name.contains("foliage")
         || name.contains("undergrowth")
         || name.contains("bramble")
         || name.contains("thicket")
         || name.contains("sprout")
         || name.contains("shoot")
         || name.contains("herb")
         || name.contains("plant")
         || name.contains("sapling")
         || name.contains("moss")
         || name.contains("leafy")
         || name.contains("frond");
   }

   private static ArrayList<WindLeafSpawner.Emitter> sources(WindLeafSpawner.Kind kind) {
      return switch (kind) {
         case CANOPY -> CANOPY;
         case PLANT -> PLANTS;
         case GRASS -> GRASS;
         default -> CANOPY;
      };
   }

   private static int sourceCap(WindLeafSpawner.Kind kind) {
      return switch (kind) {
         case CANOPY -> 176;
         case PLANT -> 128;
         case GRASS -> 160;
         default -> 0;
      };
   }

   private static BlockPos plantBase(ClientLevel level, BlockPos pos, BlockState state, WindLeafSpawner.Kind kind) {
      if (kind != WindLeafSpawner.Kind.PLANT) {
         return pos;
      }

      for (int n = 0; n < 8; n++) {
         BlockPos below = pos.below();
         if (level.isOutsideBuildHeight(below) || !level.hasChunkAt(below) || level.getBlockState(below).getBlock() != state.getBlock()) {
            break;
         }

         pos = below;
      }

      return pos;
   }

   private static double distanceSquared(BlockPos a, BlockPos b) {
      long dx = (long)a.getX() - b.getX();
      long dy = (long)a.getY() - b.getY();
      long dz = (long)a.getZ() - b.getZ();
      return (double)dx * dx + (double)dy * dy + (double)dz * dz;
   }

   private static boolean addSource(ClientLevel level, BlockPos center, BlockPos pos, WindLeafSpawner.Kind kind, RandomSource random) {
      ArrayList<WindLeafSpawner.Emitter> emitters = sources(kind);

      for (WindLeafSpawner.Emitter existing : emitters) {
         if (existing.pos.equals(pos)) {
            return false;
         }
      }

      if (exposedFace(level, pos, random) == null) {
         return false;
      }

      if (emitters.size() >= sourceCap(kind)) {
         int farthestIndex = -1;
         double farthestDistance = -1.0;

         for (int i = 0; i < emitters.size(); i++) {
            BlockPos old = emitters.get(i).pos;
            double dist = distanceSquared(old, center);
            if (dist > farthestDistance) {
               farthestDistance = dist;
               farthestIndex = i;
            }
         }

         if (farthestIndex < 0 || distanceSquared(pos, center) + 25.0 >= farthestDistance) {
            return false;
         }

         emitters.remove(farthestIndex);
      }

      WindLeafSpawner.Emitter emitter = new WindLeafSpawner.Emitter(pos);

      emitter.nextEmissionTick = ticks + switch (kind) {
         case CANOPY -> random.nextInt(10);
         case PLANT -> 12 + random.nextInt(35);
         case GRASS -> random.nextInt(24);
         default -> 0;
      };
      emitters.add(emitter);
      return true;
   }

   private static void discover(ClientLevel level, BlockPos center, int radius, RandomSource random) {
      int x = center.getX() + random.nextInt(radius * 2 + 1) - radius;
      int z = center.getZ() + random.nextInt(radius * 2 + 1) - radius;
      if (level.hasChunkAt(new BlockPos(x, center.getY(), z))) {
         float roll = random.nextFloat();
         int y;
         if (roll < 0.6F) {
            y = level.getHeight(Types.WORLD_SURFACE, x, z) - 1;
         } else if (roll < 0.86F) {
            y = level.getHeight(Types.WORLD_SURFACE, x, z) - 1 - random.nextInt(6);
         } else {
            y = center.getY() + random.nextInt(25) - 8;
         }

         if (Math.abs(y - center.getY()) <= 24 && !level.isOutsideBuildHeight(new BlockPos(x, y, z))) {
            BlockPos pos = new BlockPos(x, y, z);

            for (int j = 0; j < 3; j++) {
               BlockPos test = j == 0 ? pos : pos.offset(random.nextInt(5) - 2, random.nextInt(5) - 2, random.nextInt(5) - 2);
               if (!level.isOutsideBuildHeight(test) && level.hasChunkAt(test)) {
                  BlockState state = level.getBlockState(test);
                  WindLeafSpawner.Kind kind = classify(level, test, state);
                  if (kind != WindLeafSpawner.Kind.NONE) {
                     test = plantBase(level, test, state, kind);
                     boolean newlyAdded = addSource(level, center, test, kind, random);
                     if (newlyAdded && kind == WindLeafSpawner.Kind.PLANT && neighborhoodSurveys++ < 2) {
                        discoverPlantNeighbors(level, center, radius, test, random);
                     }
                     break;
                  }
               }
            }
         }
      }
   }

   private static void discoverPlantNeighbors(ClientLevel level, BlockPos center, int radius, BlockPos origin, RandomSource random) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (dx != 0 || dz != 0) {
               for (int dy = -1; dy <= 1; dy++) {
                  BlockPos test = origin.offset(dx, dy, dz);
                  if (Math.abs(test.getY() - center.getY()) <= 24
                     && !(Math.hypot(test.getX() - center.getX(), test.getZ() - center.getZ()) > radius + 2)
                     && !level.isOutsideBuildHeight(test)
                     && level.hasChunkAt(test)) {
                     BlockState state = level.getBlockState(test);
                     if (classify(level, test, state) == WindLeafSpawner.Kind.PLANT) {
                        addSource(level, center, plantBase(level, test, state, WindLeafSpawner.Kind.PLANT), WindLeafSpawner.Kind.PLANT, random);
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private static void prune(
      ClientLevel level, BlockPos center, int radius, ArrayList<WindLeafSpawner.Emitter> found, WindLeafSpawner.Kind expected, RandomSource random
   ) {
      found.removeIf(
         emitter -> {
            BlockPos pos = emitter.pos;
            return Math.hypot(pos.getX() - center.getX(), pos.getZ() - center.getZ()) > radius + 2
               || Math.abs(pos.getY() - center.getY()) > 26
               || !level.hasChunkAt(pos)
               || classify(level, pos, level.getBlockState(pos)) != expected
               || exposedFace(level, pos, random) == null;
         }
      );
   }

   private static Direction exposedFace(ClientLevel level, BlockPos pos, RandomSource random) {
      int start = random.nextInt(FACES.length);

      for (int i = 0; i < FACES.length; i++) {
         Direction side = FACES[(start + i) % FACES.length];
         BlockPos outside = pos.relative(side);
         if (level.hasChunkAt(outside)) {
            BlockState state = level.getBlockState(outside);
            if (state.isAir() || state.getCollisionShape(level, outside).isEmpty()) {
               return side;
            }
         }
      }

      return null;
   }

   private static float availableWeight(WindLeafSpawner.Kind kind) {
      return switch (kind) {
         case CANOPY -> ParticleWindFilter.shouldSpawnNativeLeaves() ? 0.52F * Math.min(1.0F, CANOPY.size() / 18.0F) : 0.0F;
         case PLANT -> 0.25F * Math.min(1.0F, PLANTS.size() / 18.0F);
         case GRASS -> 0.23F * Math.min(1.0F, GRASS.size() / 32.0F);
         default -> 0.0F;
      };
   }

   private static float seasonalFactor(String kind) {
      return seasonalState == null
         ? 1.0F
         : SeasonalWindCompat.particleMultiplier(seasonalState, kind, (Double)ClientWindConfig.SEASONAL_PARTICLES_INTENSITY.get());
   }

   private static void spawnOne(ClientLevel level, BlockPos center, int radius, RandomSource random, boolean sheltered) {
      float wc = availableWeight(WindLeafSpawner.Kind.CANOPY) * seasonalFactor("canopy");
      float wp = availableWeight(WindLeafSpawner.Kind.PLANT) * seasonalFactor("petal");
      float wg = availableWeight(WindLeafSpawner.Kind.GRASS) * seasonalFactor("grass");
      float total = wc + wp + wg;
      if (!(total <= 0.0F)) {
         float roll = random.nextFloat() * total;
         WindLeafSpawner.Kind first = roll < wc ? WindLeafSpawner.Kind.CANOPY : (roll < wc + wp ? WindLeafSpawner.Kind.PLANT : WindLeafSpawner.Kind.GRASS);
         if (!trySpawn(level, center, radius, first, random, sheltered)) {
            WindLeafSpawner.Kind second = first == WindLeafSpawner.Kind.CANOPY
               ? (random.nextFloat() * (wp + wg) < wp ? WindLeafSpawner.Kind.PLANT : WindLeafSpawner.Kind.GRASS)
               : (
                  first == WindLeafSpawner.Kind.PLANT
                     ? (random.nextFloat() * (wc + wg) < wc ? WindLeafSpawner.Kind.CANOPY : WindLeafSpawner.Kind.GRASS)
                     : (random.nextFloat() * (wc + wp) < wc ? WindLeafSpawner.Kind.CANOPY : WindLeafSpawner.Kind.PLANT)
               );
            if (!trySpawn(level, center, radius, second, random, sheltered)) {
               WindLeafSpawner.Kind third = first != WindLeafSpawner.Kind.CANOPY && second != WindLeafSpawner.Kind.CANOPY
                  ? WindLeafSpawner.Kind.CANOPY
                  : (first != WindLeafSpawner.Kind.PLANT && second != WindLeafSpawner.Kind.PLANT ? WindLeafSpawner.Kind.PLANT : WindLeafSpawner.Kind.GRASS);
               trySpawn(level, center, radius, third, random, sheltered);
            }
         }
      }
   }

   private static int getCursor(WindLeafSpawner.Kind kind) {
      return switch (kind) {
         case CANOPY -> canopyCursor;
         case PLANT -> plantCursor;
         case GRASS -> grassCursor;
         default -> 0;
      };
   }

   private static void setCursor(WindLeafSpawner.Kind kind, int cursor) {
      switch (kind) {
         case CANOPY:
            canopyCursor = cursor;
            break;
         case PLANT:
            plantCursor = cursor;
            break;
         case GRASS:
            grassCursor = cursor;
      }
   }

   private static boolean trySpawn(ClientLevel level, BlockPos center, int radius, WindLeafSpawner.Kind kind, RandomSource random, boolean sheltered) {
      if (kind == WindLeafSpawner.Kind.CANOPY && !ParticleWindFilter.shouldSpawnNativeLeaves()) {
         return false;
      }

      ArrayList<WindLeafSpawner.Emitter> found = sources(kind);
      int count = found.size();
      if (count == 0) {
         return false;
      }

      int cursor = Math.floorMod(getCursor(kind), count);
      int scan = Math.min(24, count);

      for (int n = 0; n < scan; n++) {
         int index = (cursor + n) % count;
         WindLeafSpawner.Emitter emitter = found.get(index);
         if (emitter.nextEmissionTick <= ticks) {
            BlockPos source = emitter.pos;
            if (!(Math.hypot(source.getX() - center.getX(), source.getZ() - center.getZ()) > radius + 2) && level.hasChunkAt(source)) {
               BlockState foliage = level.getBlockState(source);
               if (classify(level, source, foliage) == kind) {
                  BlockPos emissionPos = source;
                  if (kind == WindLeafSpawner.Kind.PLANT) {
                     int rise = random.nextInt(4);

                     for (int step = 0; step < rise; step++) {
                        BlockPos above = emissionPos.above();
                        if (level.isOutsideBuildHeight(above) || !level.hasChunkAt(above) || level.getBlockState(above).getBlock() != foliage.getBlock()) {
                           break;
                        }

                        emissionPos = above;
                     }
                  }

                  Direction face = exposedFace(level, emissionPos, random);
                  if (face == null && !emissionPos.equals(source)) {
                     emissionPos = source;
                     face = exposedFace(level, source, random);
                  }

                  if (face != null) {
                     double x = emissionPos.getX() + 0.5 + face.getStepX() * 0.58;
                     double y = emissionPos.getY() + 0.5 + face.getStepY() * 0.58;
                     double z = emissionPos.getZ() + 0.5 + face.getStepZ() * 0.58;
                     double a = (random.nextDouble() - 0.5) * 0.78;
                     double b = (random.nextDouble() - 0.5) * 0.78;
                     if (face.getStepX() != 0) {
                        y += a;
                        z += b;
                     } else if (face.getStepY() != 0) {
                        x += a;
                        z += b;
                     } else {
                        x += a;
                        y += b;
                     }

                     float exposure = WindShelter.nativeEmitterExposureAt(level, x, y, z);
                     if (!(exposure < 0.0F) && exposure < 0.2F == sheltered && !ParticleWaterProtection.isSubmergedAtEmitter(level, x, y, z)) {
                        setCursor(kind, (index + 1) % count);

                        int cooldown = switch (kind) {
                           case CANOPY -> 12 + random.nextInt(19);
                           case PLANT -> 45 + random.nextInt(46);
                           case GRASS -> 20 + random.nextInt(25);
                           default -> 50;
                        };
                        float seasonalEmission = seasonalFactor(
                           kind == WindLeafSpawner.Kind.CANOPY ? "canopy" : (kind == WindLeafSpawner.Kind.GRASS ? "grass" : "petal")
                        );
                        if (kind == WindLeafSpawner.Kind.CANOPY && LeafParticleTypes.resolve(foliage) == LeafParticleTypes.Type.CONIFER) {
                           seasonalEmission = Math.max(0.65F, seasonalEmission);
                        }

                        emitter.nextEmissionTick = ticks + Math.max(6, Math.round(cooldown / seasonalEmission));
                        WindLeafSpawner.Profile profile = profile(level, emissionPos, foliage);
                        int color = emitterColor(level, emissionPos, foliage, kind, profile, random);
                        float shade = 0.84F + random.nextFloat() * 0.22F;
                        double red = Mth.clamp((color >> 16 & 0xFF) / 255.0F * shade, 0.06F, 1.0F);
                        double green = Mth.clamp((color >> 8 & 0xFF) / 255.0F * shade, 0.06F, 1.0F);
                        double blue = Mth.clamp((color & 0xFF) / 255.0F * shade, 0.06F, 1.0F);
                        if (kind == WindLeafSpawner.Kind.CANOPY && LeafParticleTypes.resolve(foliage) == LeafParticleTypes.Type.CONIFER) {
                           if (random.nextFloat() < (Double)ClientWindConfig.CONIFER_SPAWN_MULTIPLIER.get()) {
                              level.addParticle((ParticleOptions)ModParticles.WIND_NEEDLES.get(), x, y, z, red, green, blue);
                           }
                        } else if (kind == WindLeafSpawner.Kind.GRASS) {
                           level.addParticle((ParticleOptions)ModParticles.WIND_GRASS.get(), x, y, z, red, green, blue);
                        } else if (profile == WindLeafSpawner.Profile.FLOWER) {
                           if (random.nextFloat() < 0.82F) {
                              level.addParticle((ParticleOptions)ModParticles.WIND_PETAL.get(), x, y, z, red, green, blue);
                           } else {
                              level.addParticle((ParticleOptions)ModParticles.WIND_GRASS.get(), x, y, z, red * 0.82, green * 1.02, blue * 0.82);
                           }
                        } else if (random.nextFloat() < 0.62F) {
                           level.addParticle((ParticleOptions)ModParticles.WIND_GRASS.get(), x, y, z, red, green, blue);
                        } else {
                           level.addParticle((ParticleOptions)ModParticles.WIND_PETAL.get(), x, y, z, red, green, blue);
                        }

                        return true;
                     }
                  }
               }
            }
         }
      }

      setCursor(kind, (cursor + scan) % count);
      return false;
   }

   private static int emitterColor(
      ClientLevel level, BlockPos pos, BlockState state, WindLeafSpawner.Kind kind, WindLeafSpawner.Profile profile, RandomSource random
   ) {
      if (kind == WindLeafSpawner.Kind.CANOPY) {
         return WindFoliageColorCache.leafColor(state, level, pos, random, (Boolean)ClientWindConfig.LEAF_TEXTURE_COLORS.get());
      }

      int color = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
      if (color != -1) {
         return color & 16777215;
      }

      if ((Boolean)ClientWindConfig.LEAF_TEXTURE_COLORS.get()) {
         int textureColor = WindFoliageColorCache.colorFor(
            state, level, pos, random, profile == WindLeafSpawner.Profile.FLOWER || profile == WindLeafSpawner.Profile.FOLIAGE
         );
         if (textureColor != -1) {
            return textureColor;
         }
      }

      if (profile == WindLeafSpawner.Profile.FLOWER || profile == WindLeafSpawner.Profile.FOLIAGE) {
         String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
         if (name.contains("poppy") || name.contains("rose") || name.contains("red_") || name.contains("crimson")) {
            return 14631242;
         }

         if (name.contains("dandelion") || name.contains("sunflower") || name.contains("yellow")) {
            return 15778893;
         }

         if (name.contains("orange") || name.contains("torchflower")) {
            return 15503693;
         }

         if (name.contains("cornflower") || name.contains("blue_orchid") || name.contains("blue_")) {
            return 5541339;
         }

         if (name.contains("allium") || name.contains("lilac") || name.contains("purple") || name.contains("lavender")) {
            return 11631312;
         }

         if (name.contains("pink") || name.contains("peony") || name.contains("cherry")) {
            return 15507643;
         }

         if (name.contains("white") || name.contains("oxeye") || name.contains("lily_of_the_valley")) {
            return 15396320;
         }
      }

      return state.getMapColor(level, pos).col & 16777215;
   }

   private static final class Emitter {
      final BlockPos pos;
      int nextEmissionTick;

      Emitter(BlockPos pos) {
         this.pos = pos.immutable();
      }
   }

   private enum Kind {
      NONE,
      CANOPY,
      PLANT,
      GRASS;
   }

   private enum Profile {
      NONE,
      CANOPY,
      GRASSLIKE,
      FLOWER,
      FOLIAGE;
   }
}
