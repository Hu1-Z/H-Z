package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.shaders.Uniform;
import com.raiiiden.fracturepoint.client.compat.CruorCompat;
import com.raiiiden.fracturepoint.client.hand.PhantomHand;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.LensGlass;
import com.raiiiden.fracturepoint.gear.Respirator;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.packengine.client.anim.ThirdPersonAnimations;
import com.raiiiden.packengine.common.item.PackEngineItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.common.Tags.Biomes;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.GAME, value = Dist.CLIENT)
public final class VisorWeather {
   private static final int WIPE_LENGTH = 22;
   private static final int WIPE_START = 4;
   private static final int WIPE_END = 18;
   private static final int WIPE_COOLDOWN = 300;
   private static final float WIPE_AT = 0.5F;
   private static final ResourceLocation HAND = ResourceLocation.fromNamespaceAndPath("packengine", "fracturepoint_nvg_hand");
   private static final String WIPE_CLIP = "wipe";
   private static final RandomSource RANDOM = RandomSource.create();
   private static VisorWeather.Layer current = new VisorWeather.Layer(1.0F);
   private static VisorWeather.Layer previous;
   private static int wipeTick = -1;
   private static int cooldown;
   private static float smear;
   private static float running;
   private static float sootResidue;
   private static float sootResidueBefore;
   private static boolean nearFire;
   private static final float HUMID = 0.35F;
   private static final int X = 0;
   private static final int Y = 1;
   private static final int RADIUS = 2;
   private static final int AMOUNT = 3;
   private static final int SMEARED = 4;
   private static final int AGE = 5;
   private static final float[][] SPLATS = new float[6][6];
   private static final int[][] SPLAT_COLORS = new int[6][2];
   private static final int RED = 9310481;
   private static final int RED_DRIED = 5116942;
   private static final float DRY_TICKS = 1200.0F;
   private static float breath;
   private static float breathBefore;
   private static float exhaleScale;
   private static float cold;
   private static float fog;
   private static float exertion;
   private static float gasp;
   private static boolean holding;
   private static int lastHurt;
   private static int ticks;
   private static float yaw;
   private static float yawSpeed;
   private static boolean active;

   private VisorWeather() {
   }

   public static void tick() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !minecraft.isPaused()) {
         float yRot = player.getYRot();
         yawSpeed = yawSpeed + (Mth.wrapDegrees(yRot - yaw) - yawSpeed) * 0.3F;
         yaw = yRot;
         boolean was = active;
         active = (Boolean)FPConfig.VISOR_GLASS.get() && (Boolean)FPConfig.GEAR_OVERLAYS.get() && wearsGlass(player);
         if (!active) {
            if (was) {
               clear();
            }
         } else {
            ticks = (ticks + 1) % 12000;
            Level level = player.level();
            BlockPos eye = BlockPos.containing(player.getEyePosition());
            boolean underwater = player.isEyeInFluid(FluidTags.WATER);
            float exposure = Mth.clamp(0.55F - player.getXRot() / 90.0F * 0.45F, 0.1F, 1.0F);
            float downpour = 0.0F;
            float snowfall = 0.0F;
            if (level.isRaining() && level.canSeeSky(eye) && level.getHeightmapPos(Types.MOTION_BLOCKING, eye).getY() <= eye.getY()) {
               Precipitation kind = ((Biome)level.getBiome(eye).value()).getPrecipitationAt(eye);
               float strength = level.getRainLevel(1.0F) * (level.isThundering() ? 2.0F : 1.0F);
               if (kind == Precipitation.RAIN) {
                  downpour = strength;
               } else if (kind == Precipitation.SNOW) {
                  snowfall = strength;
               }
            }

            if (underwater) {
               for (VisorWeather.Layer layer : layers()) {
                  layer.sheet = 1.0F;
                  layer.rain = Math.max(layer.rain, 0.85F);
                  layer.snow = 0.0F;
               }

               smear = 0.0F;
               clearSplats();

               for (VisorWeather.Layer layer : layers()) {
                  layer.dust *= 0.93F;
                  layer.soot *= 0.995F;
                  if (layer.frost > 0.0F) {
                     layer.frost = Math.max(0.0F, layer.frost - 0.01F);
                  }
               }

               cooldown = Math.max(cooldown, 25);
            } else {
               current.snow = current.snow + (snowfall * exposure - current.snow) * 0.02F;
               boolean humid = level.getBiome(eye).is(Biomes.IS_WET);
               float drying = !(downpour > 0.0F) && !(snowfall > 0.0F) ? (humid ? (current.rain < 0.35F ? -2.5E-4F : 0.0F) : 4.0E-4F) : 0.0F;
               current.rain = Mth.clamp(current.rain + 0.001F * downpour * exposure + 2.0E-4F * current.snow - drying, 0.0F, 1.0F);

               for (VisorWeather.Layer layer : layers()) {
                  layer.sheet = Math.max(0.0F, layer.sheet - 0.025F);
               }
            }

            float runTarget = underwater ? 0.0F : Math.min(1.0F, downpour * exposure * 0.9F + current.sheet * 0.7F + current.snow * 0.3F);
            running = running + (runTarget - running) * 0.05F;
            boolean hurt = player.hurtTime > lastHurt;
            if (!underwater) {
               grime(player, level, eye, downpour * exposure, snowfall);
            }

            if (CruorCompat.available()) {
               CruorCompat.cover();
               float aspect = aspect(minecraft);
               CruorCompat.drain(
                  drop -> {
                     if (!underwater) {
                        addSplat(
                           (drop.x() * 2.0F - 1.0F) * aspect,
                           1.0F - drop.y() * 2.0F,
                           Mth.clamp(drop.size() * 0.6F, 0.02F, 0.3F),
                           drop.amount(),
                           drop.color(),
                           drop.dried()
                        );
                     }
                  }
               );
            } else if (player.hurtTime > lastHurt
               && !underwater
               && RANDOM.nextFloat() < 0.7F
               && !level.getEntitiesOfClass(
                     LivingEntity.class,
                     player.getBoundingBox().inflate(3.5),
                     entity -> entity != player && entity.isAlive() && !(entity instanceof ArmorStand)
                  )
                  .isEmpty()) {
               randomSplat(1.0F);
            }

            lastHurt = player.hurtTime;
            float wash = 4.0E-4F + downpour * exposure * 0.004F;

            for (float[] splat : SPLATS) {
               if (!(splat[3] <= 0.0F)) {
                  splat[3] = Math.max(0.0F, splat[3] - wash);
                  splat[5]++;
               }
            }

            if (wipeTick < 0) {
               smear = Math.max(0.0F, smear - 0.004F - downpour * 0.003F);
            }

            ItemStack mask = Respirator.maskFor(player);
            boolean masked = !mask.isEmpty();
            float left = masked ? (float)Math.max(0, Respirator.filterLeft(mask)) / Math.max(1, Respirator.capacity(mask)) : 1.0F;
            float health = Mth.clamp(player.getHealth() / Math.max(1.0F, player.getMaxHealth()), 0.0F, 1.0F);
            boolean working = player.isSprinting() || player.isSwimming() || player.onClimbable() && player.getDeltaMovement().y > 0.05;
            exertion = Mth.clamp(exertion + (working ? 0.006F : -0.0025F), 0.0F, 1.0F);
            float hurtBreath = 1.0F - smoothstep(0.15F, 0.6F, health);
            float period = 64.0F - 30.0F * exertion - 22.0F * hurtBreath;
            if (left < 0.2F) {
               period = Math.min(period, 40.0F);
            }

            if (player.isSprinting()) {
               period = Math.min(period, 30.0F);
            }

            period = Math.max(period, 22.0F);
            gasp = Math.max(0.0F, gasp - 0.02F);
            breathBefore = breath;
            if (underwater) {
               holding = true;
            } else if (!holding && (!hurt || !masked)) {
               breath += 1.0F / period;
            } else {
               holding = false;
               gasp = 1.0F;
               breathBefore = 0.55F;
               breath = 0.55F;
            }

            if (breath >= 1.0F) {
               breath--;
               breathBefore--;
            }

            float coldTarget = coldness(player, level, eye, snowfall);
            cold = cold + (coldTarget - cold) * 0.02F;
            exhaleScale = masked && !underwater ? Math.min(1.6F, (0.5F + 0.6F * cold) * (1.0F + 0.35F * exertion + 0.3F * hurtBreath + 0.5F * gasp)) : 0.0F;
            float spent = 1.0F - smoothstep(0.0F, 0.2F, left);
            float fogTarget = masked ? spent * 0.45F : 0.0F;
            fog = fog + (fogTarget - fog) * (fogTarget > fog ? 0.006F + 0.03F * spent : 0.01F);
            if (cooldown > 0) {
               cooldown--;
            }

            if (wipeTick >= 0) {
               if (++wipeTick >= 22) {
                  finishWipe();
               }
            } else if ((Boolean)FPConfig.VISOR_AUTO_WIPE.get() && cooldown == 0 && !underwater && !player.isUsingItem() && dirt() > 0.5F) {
               wipe();
            }
         }
      }
   }

   public static boolean wearingGlass() {
      return active;
   }

   public static void wipe() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && active && wipeTick < 0 && !PhantomHand.isActive()) {
         previous = current;
         current = new VisorWeather.Layer(RANDOM.nextFloat() * 100.0F);
         current.frost = previous.frost * 0.35F;
         current.rain = Math.min(1.0F, previous.frost * 0.4F);
         current.dust = previous.dust * 0.15F;
         sootResidueBefore = sootResidue;
         sootResidue = Math.min(0.9F, Math.max(sootResidue * 0.6F, previous.soot * 0.6F));
         smear = Math.max(smear, Math.min(0.8F, 0.15F + previous.rain * 0.5F + previous.snow * 0.4F + previous.sheet * 0.3F + previous.frost * 0.3F));
         wipeTick = 0;
         minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BRUSH_GENERIC, 1.3F, 0.35F));
         playWipe(player.getId());
         if (hand() instanceof PackEngineItem item) {
            PhantomHand.start(new ItemStack(item), "wipe", 22, true);
         }

         FPNetwork.sendToServer(new FPNetwork.WipeVisor());
      }
   }

   public static void playWipe(int entityId) {
      if (hand() instanceof PackEngineItem item) {
         ThirdPersonAnimations.play(entityId, item, "wipe");
      }
   }

   private static Item hand() {
      return (Item)BuiltInRegistries.ITEM.get(HAND);
   }

   private static void finishWipe() {
      previous = null;
      wipeTick = -1;
      cooldown = 300;
      smearSplats();
   }

   public static void gasp() {
      gasp = 1.0F;
      breathBefore = 0.55F;
      breath = 0.55F;
   }

   public static void soak(float rain) {
      current.rain = rain;
      running = 1.0F;
   }

   public static void reset() {
      clear();
      active = false;
   }

   private static void clear() {
      current = new VisorWeather.Layer(RANDOM.nextFloat() * 100.0F);
      previous = null;
      wipeTick = -1;
      cooldown = 0;
      running = 0.0F;
      smear = 0.0F;
      clearSplats();
      fog = 0.0F;
      sootResidueBefore = 0.0F;
      sootResidue = 0.0F;
   }

   public static void grime(float dust, float soot, float frost, float sootSmear) {
      current.dust = dust;
      current.soot = soot;
      current.frost = frost;
      sootResidueBefore = sootSmear;
      sootResidue = sootSmear;
   }

   private static float coldness(LocalPlayer player, Level level, BlockPos eye, float snowfall) {
      float temperature = ((Biome)level.getBiome(eye).value()).getBaseTemperature();
      float cold = Mth.clamp((0.35F - temperature) / 0.5F, 0.0F, 1.0F);
      if (snowfall > 0.0F) {
         cold = Math.max(cold, 0.8F);
      }

      if (player.getTicksFrozen() > 0) {
         cold = 1.0F;
      }

      if (nearFire) {
         cold *= 0.2F;
      }

      return cold;
   }

   private static void grime(LocalPlayer player, Level level, BlockPos eye, float rain, float snowfall) {
      if (ticks % 10 == 0) {
         nearFire = fireNear(level, player.blockPosition());
      }

      float exposure = level.canSeeSky(eye) ? 1.0F : 0.5F;
      boolean sandy = level.getBiome(eye).is(Biomes.IS_SANDY);
      boolean onSand = player.onGround() && level.getBlockState(player.getOnPos()).is(BlockTags.SAND);
      float moving = player.isSprinting() ? 2.5F : (player.getDeltaMovement().horizontalDistanceSqr() > 0.001 ? 1.0F : 0.4F);
      float dusting = rain > 0.0F ? 0.0F : ((sandy ? 4.0E-4F * exposure : 0.0F) + (onSand ? 5.0E-4F : 0.0F)) * moving;
      current.dust = Mth.clamp(current.dust + dusting - rain * 0.004F, 0.0F, 0.75F);
      sootResidue = Math.max(0.0F, sootResidue - rain * 2.0E-4F);
      float sooting = (player.isOnFire() ? 0.006F : 0.0F) + (nearFire ? 0.0012F : 0.0F);
      current.soot = Math.min(0.9F, current.soot + sooting);
      float coldNow = coldness(player, level, eye, snowfall);
      if (coldNow > 0.35F && !player.isOnFire()) {
         float rate = 6.0E-4F * (coldNow - 0.35F) / 0.65F * (level.isDay() ? 1.0F : 1.6F) + (player.getTicksFrozen() > 0 ? 0.004F : 0.0F);
         current.frost = Math.min(1.0F, current.frost + rate);
      } else if (current.frost > 0.0F && (coldNow < 0.2F || player.isOnFire())) {
         float melt = Math.min(current.frost, !player.isOnFire() && !nearFire ? 0.0025F : 0.012F);
         current.frost -= melt;
         current.rain = Math.min(1.0F, current.rain + melt * 0.9F);
      }
   }

   private static boolean fireNear(Level level, BlockPos at) {
      MutableBlockPos cursor = new MutableBlockPos();

      for (int dy = -2; dy <= 2; dy++) {
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               BlockState state = level.getBlockState(cursor.setWithOffset(at, dx, dy, dz));
               if (state.is(BlockTags.FIRE) || state.is(Blocks.LAVA) || CampfireBlock.isLitCampfire(state)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @SubscribeEvent
   public static void onSound(PlaySoundEvent event) {
      if (active && event.getSound() != null) {
         String path = event.getName();
         if (path != null && (path.contains("explode") || path.contains("explosion"))) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && !player.isEyeInFluid(FluidTags.WATER)) {
               double distance = Math.sqrt(player.distanceToSqr(event.getSound().getX(), event.getSound().getY(), event.getSound().getZ()));
               if (!(distance > 8.0)) {
                  float near = 1.0F - (float)distance / 8.0F;
                  current.soot = Math.min(0.9F, current.soot + near * 0.15F);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onAttack(AttackEntityEvent event) {
      Player player = event.getEntity();
      if (active && player == Minecraft.getInstance().player && !player.isEyeInFluid(FluidTags.WATER) && !CruorCompat.available()) {
         if (event.getTarget() instanceof LivingEntity target
            && !(target instanceof ArmorStand)
            && target.distanceToSqr(player) < 6.25
            && RANDOM.nextFloat() < 0.35F) {
            randomSplat(0.8F);
         }
      }
   }

   private static void randomSplat(float amount) {
      addSplat((RANDOM.nextFloat() * 2.0F - 1.0F) * 1.25F, RANDOM.nextFloat() * 1.2F - 0.5F, 0.07F + RANDOM.nextFloat() * 0.11F, amount, 9310481, 5116942);
   }

   private static void addSplat(float x, float y, float radius, float amount, int color, int dried) {
      if (!(amount <= 0.0F)) {
         for (int i = 0; i < SPLATS.length; i++) {
            float[] s = SPLATS[i];
            if (!(s[3] <= 0.0F) && !(s[4] > 0.0F)) {
               float dx = s[0] - x;
               float dy = s[1] - y;
               float reach = (s[2] + radius) * 0.5F;
               if (!(dx * dx + dy * dy > reach * reach)) {
                  float weight = amount / (amount + s[3]);
                  s[0] += (x - s[0]) * weight;
                  s[1] += (y - s[1]) * weight;
                  s[2] = Math.min(0.3F, Math.max(s[2], radius) * 1.08F);
                  s[3] = Math.min(1.0F, Math.max(s[3], amount) + Math.min(s[3], amount) * 0.3F);
                  s[5] = 0.0F;
                  SPLAT_COLORS[i][0] = color;
                  SPLAT_COLORS[i][1] = dried;
                  return;
               }
            }
         }

         int slot = 0;
         float least = Float.MAX_VALUE;

         for (int i = 0; i < SPLATS.length; i++) {
            float[] s = SPLATS[i];
            float worth = s[3] <= 0.0F ? -1.0F : s[3] * (s[4] > 0.0F ? 0.4F : 1.0F);
            if (worth < least) {
               least = worth;
               slot = i;
            }
         }

         float[] s = SPLATS[slot];
         s[0] = x;
         s[1] = y;
         s[2] = radius;
         s[3] = Math.min(1.0F, amount);
         s[4] = 0.0F;
         s[5] = 0.0F;
         SPLAT_COLORS[slot][0] = color;
         SPLAT_COLORS[slot][1] = dried;
      }
   }

   private static void smearSplats() {
      for (float[] s : SPLATS) {
         if (!(s[3] <= 0.0F)) {
            s[3] *= s[4] > 0.0F ? 0.35F : 0.7F;
            s[4] = 1.0F;
            if (s[3] < 0.08F) {
               s[3] = 0.0F;
            }
         }
      }
   }

   private static void clearSplats() {
      for (float[] s : SPLATS) {
         s[3] = 0.0F;
      }
   }

   private static float aspect(Minecraft minecraft) {
      return (float)minecraft.getWindow().getWidth() / Math.max(1, minecraft.getWindow().getHeight());
   }

   private static float channel(int fresh, int dried, int shift, float t) {
      float a = (fresh >> shift & 0xFF) / 255.0F;
      float b = (dried >> shift & 0xFF) / 255.0F;
      return a + (b - a) * t;
   }

   private static float dirt() {
      float blood = 0.0F;
      if (on(FPConfig.GlassPart.BLOOD)) {
         for (float[] splat : SPLATS) {
            blood = Math.max(blood, splat[3] * (splat[4] > 0.0F ? 0.3F : 0.8F));
         }
      }

      float grime = Math.max(
         shown(FPConfig.GlassPart.DUST, current.dust) * 0.6F,
         Math.max(shown(FPConfig.GlassPart.SOOT, current.soot) * 0.7F, shown(FPConfig.GlassPart.FROST, current.frost) * 0.8F)
      );
      return Math.max(
         Math.max(
            Math.max(shown(FPConfig.GlassPart.RAIN, current.rain) * 0.9F, shown(FPConfig.GlassPart.SNOW, current.snow) * 0.5F),
            Math.max(blood, shown(FPConfig.GlassPart.WATER, current.sheet) * 0.8F)
         ),
         grime
      );
   }

   private static boolean on(FPConfig.GlassPart part) {
      return part.on();
   }

   private static float shown(FPConfig.GlassPart part, float amount) {
      return part.on() ? amount : 0.0F;
   }

   private static VisorWeather.Layer[] layers() {
      return previous == null ? new VisorWeather.Layer[]{current} : new VisorWeather.Layer[]{current, previous};
   }

   private static boolean wearsGlass(Player player) {
      for (ItemStack stack : GearMenus.worn(player)) {
         ArmorDefinition armor = Gear.of(stack);
         if (armor != null) {
            ArmorDefinition.Overlay overlay = armor.overlay();
            if (overlay != null && overlay.glass() && (!overlay.hideWhenOpen() || !Visor.isOpen(stack)) && !LensGlass.broken(stack)) {
               return true;
            }
         }
      }

      return false;
   }

   public static void optics(Uniform optics, float wear, float partialTick) {
      LocalPlayer player = Minecraft.getInstance().player;
      float pitch = player == null ? 0.0F : player.getViewXRot(partialTick);
      float dx = Mth.clamp(-yawSpeed * 0.006F, -0.25F, 0.25F);
      optics.set(shown(FPConfig.GlassPart.REFLECTIONS, 0.45F), shown(FPConfig.GlassPart.SMUDGES, 0.3F + 0.4F * wear), dx, pitch / 90.0F * 0.18F);
   }

   public static void upload(
      Uniform wetOld, Uniform wetNew, Uniform wipe, Uniform breathUniform, Uniform[] splats, Uniform[] tints, boolean weather, float partialTick
   ) {
      if (weather && active) {
         VisorWeather.Layer ahead = previous != null ? previous : current;
         boolean rain = on(FPConfig.GlassPart.RAIN);
         boolean snow = on(FPConfig.GlassPart.SNOW);
         boolean water = on(FPConfig.GlassPart.WATER);
         wetOld.set(rain ? ahead.rain : 0.0F, snow ? ahead.snow : 0.0F, water ? ahead.sheet : 0.0F, ahead.seed);
         wetNew.set(rain ? current.rain : 0.0F, snow ? current.snow : 0.0F, water ? current.sheet : 0.0F, current.seed);
         float sweep = wipeTick >= 0 ? smoothstep(4.0F, 18.0F, wipeTick + partialTick) : 0.0F;
         wipe.set(sweep, rain ? smear : 0.0F, wipeTick >= 0 ? 1.0F : 0.0F, rain ? running : 0.0F);
         float phase = breathBefore + (breath - breathBefore) * partialTick;
         phase -= Mth.floor(phase);
         float seconds = (ticks + partialTick) / 20.0F;
         if (on(FPConfig.GlassPart.BREATH)) {
            breathUniform.set(exhale(phase) * exhaleScale, fog, cold, seconds);
         } else {
            breathUniform.set(0.0F, 0.0F, cold, seconds);
         }

         boolean blood = on(FPConfig.GlassPart.BLOOD);

         for (int i = 0; i < splats.length; i++) {
            if (!blood) {
               splats[i].set(0.0F, 0.0F, 0.0F, 0.0F);
               tints[i].set(0.0F, 0.0F, 0.0F, 0.0F);
            } else {
               float[] s = SPLATS[i];
               splats[i].set(s[0], s[1], s[2], s[4] > 0.0F ? -s[3] : s[3]);
               float dry = Math.min(1.0F, s[5] / 1200.0F);
               int fresh = SPLAT_COLORS[i][0];
               int dried = SPLAT_COLORS[i][1];
               tints[i].set(channel(fresh, dried, 16, dry), channel(fresh, dried, 8, dry), channel(fresh, dried, 0, dry), 1.0F - dry);
            }
         }
      } else {
         wetOld.set(0.0F, 0.0F, 0.0F, 0.0F);
         wetNew.set(0.0F, 0.0F, 0.0F, 0.0F);
         wipe.set(0.0F, 0.0F, 0.0F, 0.0F);
         breathUniform.set(0.0F, 0.0F, 0.0F, 0.0F);

         for (Uniform splat : splats) {
            splat.set(0.0F, 0.0F, 0.0F, 0.0F);
         }

         for (Uniform tint : tints) {
            tint.set(0.0F, 0.0F, 0.0F, 0.0F);
         }
      }
   }

   public static void uploadGrime(Uniform grimeOld, Uniform grimeNew, Uniform residue, boolean weather, float partialTick) {
      if (weather && active) {
         VisorWeather.Layer ahead = previous != null ? previous : current;
         boolean dust = on(FPConfig.GlassPart.DUST);
         boolean soot = on(FPConfig.GlassPart.SOOT);
         boolean frost = on(FPConfig.GlassPart.FROST);
         grimeOld.set(0.0F, dust ? ahead.dust : 0.0F, soot ? ahead.soot : 0.0F, frost ? ahead.frost : 0.0F);
         grimeNew.set(0.0F, dust ? current.dust : 0.0F, soot ? current.soot : 0.0F, frost ? current.frost : 0.0F);
         boolean wiping = wipeTick >= 0;
         residue.set(soot ? sootResidue : 0.0F, 0.0F, soot ? (wiping ? sootResidueBefore : sootResidue) : 0.0F, 0.0F);
      } else {
         grimeOld.set(0.0F, 0.0F, 0.0F, 0.0F);
         grimeNew.set(0.0F, 0.0F, 0.0F, 0.0F);
         residue.set(0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   private static float exhale(float phase) {
      if (phase < 0.55F) {
         return 0.0F;
      } else {
         return phase < 0.65F ? smoothstep(0.0F, 1.0F, (phase - 0.55F) / 0.1F) : 1.0F - smoothstep(0.0F, 1.0F, (phase - 0.65F) / 0.35F);
      }
   }

   private static float smoothstep(float from, float to, float x) {
      float t = Mth.clamp((x - from) / (to - from), 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private static final class Layer {
      float rain;
      float snow;
      float sheet;
      float dust;
      float soot;
      float frost;
      final float seed;

      Layer(float seed) {
         this.seed = seed;
      }
   }
}
