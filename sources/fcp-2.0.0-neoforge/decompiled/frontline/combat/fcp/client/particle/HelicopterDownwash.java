package frontline.combat.fcp.client.particle;

import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.SpritePixelHelper;
import frontline.combat.fcp.init.ModParticleTypes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class HelicopterDownwash {
   private static final Map<String, HelicopterDownwash.Rotor[]> ROTORS = new HashMap<>();
   private static final int SPOTS = 6;
   private static final double MAX_DISTANCE_SQR = 16384.0;
   private static final double REACH_RADII = 1.6;
   private static final float MIN_STRENGTH = 0.3F;
   private static final float VEIL = 0.25F;
   private static final float CLIPPINGS = 0.125F;
   private static final float LEAVES = 0.2F;
   private static final float CHIPS = 0.25F;
   private static final float GROUND_DUST = 0.14F;
   private static final float FOAM = 0.3F;
   private static final float VEIL_DENSE = 0.35F;
   private static final float VEIL_ALPHA = 0.14F;
   private static final float VEIL_ALPHA_DENSE = 0.3F;
   private static final float DENSE_SHADE = 0.88F;
   private static final int VEIL_COLOR = 14539215;
   private static final int WATER_VEIL_COLOR = 9221868;
   private static final double VEIL_SPEED = 0.12;
   private static final double VEIL_SPEED_SPREAD = 0.08;
   private static final double GUST_SWEEP = 0.35;
   private static final double GUST_WIDTH = 0.7;

   private static void rotors(HelicopterDownwash.Rotor[] rotors, String... ids) {
      for (String id : ids) {
         ROTORS.put(id, rotors);
      }
   }

   private HelicopterDownwash() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level != null && mc.player != null && !mc.isPaused()) {
         ParticleStatus status = (ParticleStatus)mc.options.particles().get();
         if (status != ParticleStatus.MINIMAL) {
            float budget = status == ParticleStatus.DECREASED ? 0.5F : 1.0F;

            for (Entity entity : level.entitiesForRendering()) {
               if (entity instanceof VehicleEntity vehicle
                  && vehicle.getVehicleType() == VehicleType.HELICOPTER
                  && !(vehicle.distanceToSqr(mc.player) > 16384.0)) {
                  ResourceLocation id = EntityType.getKey(vehicle.getType());
                  if (id.getNamespace().equals("fcp")) {
                     HelicopterDownwash.Rotor[] rotors = ROTORS.get(id.getPath());
                     if (rotors != null) {
                        blow(mc, level, vehicle, rotors, budget);
                     }
                  }
               }
            }
         }
      }
   }

   private static float strength(VehicleEntity vehicle) {
      return vehicle.getEngineInfo() instanceof Helicopter engine && !(engine.getLiftSpeed() <= 0.0F)
         ? Mth.clamp(vehicle.getSynchedPropellerRot() * engine.getLiftSpeed() * 0.66F / (float)vehicle.computed().getGravity(), 0.0F, 1.0F)
         : 0.0F;
   }

   private static void blow(Minecraft mc, ClientLevel level, VehicleEntity vehicle, HelicopterDownwash.Rotor[] rotors, float budget) {
      float strength = strength(vehicle);
      if (!(strength < 0.3F)) {
         RandomSource random = vehicle.getRandom();
         double yaw = Math.toRadians(vehicle.getYRot());
         double forwardX = -Math.sin(yaw);
         double forwardZ = Math.cos(yaw);
         MutableBlockPos pos = new MutableBlockPos();

         for (int spot = 0; spot < 6; spot++) {
            HelicopterDownwash.Rotor rotor = rotors[random.nextInt(rotors.length)];
            double gust = vehicle.tickCount * 0.35 + spot % 2 * Math.PI;
            double angle = gust + (random.nextDouble() * 2.0 - 1.0) * 0.7;
            double along = rotor.radius() * (0.15 + 0.5 * random.nextDouble());
            double outX = Math.cos(angle);
            double outZ = Math.sin(angle);
            double x = vehicle.getX() + forwardX * rotor.z() + outX * along;
            double z = vehicle.getZ() + forwardZ * rotor.z() + outZ * along;
            int top = level.getHeight(Types.WORLD_SURFACE, Mth.floor(x), Mth.floor(z));
            double height = vehicle.getY() - top;
            if (!(height < -1.0)) {
               double closeness = 1.0 - height / (rotor.radius() * 1.6);
               if (!(closeness <= 0.0)) {
                  float chance = strength * (float)closeness * budget;
                  double push = (0.25 + 0.25 * random.nextDouble()) * closeness;
                  pos.set(x, top - 1, z);
                  BlockState state = level.getBlockState(pos);
                  float veilSize = (float)Mth.clamp(rotor.radius() * 0.975, 4.5, 27.0);
                  double veilPush = rotor.radius() * (0.12 + 0.08 * random.nextDouble()) * (0.5 + 0.5 * closeness);
                  spawn(mc, level, state, pos, random, x, top, z, outX * push, outZ * push, outX * veilPush, outZ * veilPush, chance, veilSize);
               }
            }
         }
      }
   }

   private static void spawn(
      Minecraft mc,
      ClientLevel level,
      BlockState state,
      BlockPos pos,
      RandomSource random,
      double x,
      double y,
      double z,
      double vx,
      double vz,
      double veilVx,
      double veilVz,
      float chance,
      float veilSize
   ) {
      if (!state.is(BlockTags.SAND) && !state.is(BlockTags.SNOW)) {
         veil(mc, state.getFluidState().is(FluidTags.WATER) ? 9221868 : 14539215, 1.0F, 0.25F, 0.14F, veilSize, random, x, y, z, veilVx, veilVz, chance);
         if (state.getFluidState().is(FluidTags.WATER)) {
            if (random.nextFloat() < chance * 0.3F) {
               level.addAlwaysVisibleParticle(new CustomCloudOption(0.92F, 0.95F, 1.0F, 18, 1.2F, 0.02F, false, false), true, x, y + 0.1, z, vx, 0.08, vz);
               level.addAlwaysVisibleParticle(ParticleTypes.SPLASH, true, x, y + 0.1, z, vx, 0.2, vz);
            }
         } else if (state.is(BlockTags.LEAVES)) {
            if (random.nextFloat() < chance * 0.2F) {
               leaf(mc, level, state, pos, random, x, y, z, vx, vz);
            }
         } else if (!state.is(Blocks.GRASS_BLOCK) && (state.liquid() || !state.getCollisionShape(level, pos).isEmpty())) {
            if ((state.is(Blocks.GRAVEL) || state.is(BlockTags.DIRT)) && random.nextFloat() < chance * 0.25F) {
               chip(mc, state, random, x, y, z, vx, vz);
            }
         } else if (random.nextFloat() < chance * 0.125F) {
            clipping(mc, level, pos, random, x, y, z, vx, vz);
         }
      } else {
         veil(mc, state.getMapColor(level, pos).col, 0.88F, 0.35F, 0.3F, veilSize, random, x, y, z, veilVx, veilVz, chance);
         if (random.nextFloat() < chance * 0.14F) {
            groundDust(mc, level, state, random, x, y, z, vx, vz);
         }
      }
   }

   private static void veil(
      Minecraft mc,
      int color,
      float shade,
      float rate,
      float alpha,
      float size,
      RandomSource random,
      double x,
      double y,
      double z,
      double vx,
      double vz,
      float chance
   ) {
      if (!(random.nextFloat() >= chance * rate) && !FCPParticleRenderTypes.shaderPackInUse()) {
         float scale = size * (0.55F + random.nextFloat() * 0.25F);
         if (mc.particleEngine.createParticle((ParticleOptions)ModParticleTypes.DOWNWASH_DUST.get(), x, y + scale * 0.2, z, vx, 0.005, vz) instanceof DownwashDustParticle dust
            )
          {
            tint(dust, color, shade);
            dust.setPeakAlpha(alpha);
            dust.scale(scale);
         }
      }
   }

   private static void leaf(
      Minecraft mc, ClientLevel level, BlockState state, BlockPos pos, RandomSource random, double x, double y, double z, double vx, double vz
   ) {
      Particle particle = mc.particleEngine
         .createParticle((ParticleOptions)ModParticleTypes.LEAF_FLECK.get(), x, y + 0.1, z, vx * 1.2, 0.2 + 0.25 * random.nextDouble(), vz * 1.2);
      if (particle != null) {
         int color = mc.getBlockColors().getColor(state, level, pos, 0);
         tint(particle, color == -1 ? state.getMapColor(level, pos).col : color, 1.0F);
      }
   }

   private static void clipping(Minecraft mc, ClientLevel level, BlockPos pos, RandomSource random, double x, double y, double z, double vx, double vz) {
      Particle particle = mc.particleEngine
         .createParticle((ParticleOptions)ModParticleTypes.GRASS_CLIPPING.get(), x, y + 0.1, z, vx * 1.2, 0.2 + 0.25 * random.nextDouble(), vz * 1.2);
      if (particle != null) {
         tint(particle, BiomeColors.getAverageGrassColor(level, pos), 0.85F);
      }
   }

   private static void groundDust(Minecraft mc, ClientLevel level, BlockState state, RandomSource random, double x, double y, double z, double vx, double vz) {
      int color = SpritePixelHelper.INSTANCE.getRandomPixelRGB(mc.getModelManager().getBlockModelShaper().getBlockModel(state).getParticleIcon(), 0);
      float size = 1.0F + 7.0F * (float)Math.min(Math.hypot(vx, vz), 0.5) + random.nextFloat() * 2.0F;
      level.addAlwaysVisibleParticle(new CustomCloudOption(color, 70, size, random.nextFloat() * -0.12F, false, false), true, x, y + 0.2, z, vx, 0.02, vz);
   }

   private static void chip(Minecraft mc, BlockState state, RandomSource random, double x, double y, double z, double vx, double vz) {
      Particle particle = mc.particleEngine.createParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y + 0.1, z, 0.0, 0.0, 0.0);
      if (particle != null) {
         particle.setParticleSpeed(vx * 1.4, 0.2 + 0.2 * random.nextDouble(), vz * 1.4);
         particle.setLifetime(18 + random.nextInt(10));
         particle.scale(0.7F);
      }
   }

   private static void tint(Particle particle, int color, float shade) {
      particle.setColor((color >> 16 & 0xFF) / 255.0F * shade, (color >> 8 & 0xFF) / 255.0F * shade, (color & 0xFF) / 255.0F * shade);
   }

   static {
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.99, 25.05)}, "bigbird");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(6.22, 10.03), new HelicopterDownwash.Rotor(-6.56, 10.03)}, "ch47");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(-0.05, 13.17)}, "ch53a", "ch53e", "mh53");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.45, 5.76)}, "huey");
      rotors(
         new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(-1.35, 7.68)},
         "huey_m134_door_guns",
         "huey_m134_gunship",
         "huey_m60_door_guns",
         "huey_m60_gunship"
      );
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.26, 7.27)}, "ka52");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(1.0, 4.69)}, "littlebird");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(1.03, 4.69)}, "littlebird_armed", "littlebird_heavy");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.2, 9.42)}, "mh60l", "uh60", "uh60_minigun");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.8, 10.37)}, "mi8", "mi8_amtsh", "mi8_door_guns", "mi8_mtv", "mi17", "mi17_door_guns");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.0, 12.57)}, "oh1");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(-1.6, 6.83)}, "venom", "venom_door_guns", "venom_gunship");
      rotors(new HelicopterDownwash.Rotor[]{new HelicopterDownwash.Rotor(0.81, 8.39)}, "viper");
   }

   private record Rotor(double z, double radius) {
   }
}
