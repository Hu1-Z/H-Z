package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", value = Dist.CLIENT)
public class ClientEventHandler {
   private static final Random DRIP_RNG = new Random();
   private static final int BLOODY_FOOT_STEPS = 8;
   private static final Map<UUID, Integer> bloodyFeet = new HashMap<>();
   private static final Map<UUID, float[]> bloodyFeetColor = new HashMap<>();
   private static final Map<UUID, Float> bloodBudget = new HashMap<>();
   private static final long DRIP_DURATION_TICKS = 200L;
   private static final float DRIP_MIN_SEVERITY = 0.3F;
   private static final Map<UUID, Boolean> wasSwinging = new HashMap<>();
   private static final Map<UUID, long[]> castState = new HashMap<>();
   private static boolean inArm;
   private static final Object[][] COLOR_BLOCKS = new Object[][]{
      {Blocks.RED_CONCRETE, new float[]{0.56F, 0.08F, 0.1F}},
      {Blocks.PURPLE_CONCRETE, new float[]{0.45F, 0.13F, 0.62F}},
      {Blocks.MAGENTA_CONCRETE, new float[]{0.66F, 0.22F, 0.62F}},
      {Blocks.PINK_CONCRETE, new float[]{0.84F, 0.4F, 0.55F}},
      {Blocks.BLUE_CONCRETE, new float[]{0.17F, 0.22F, 0.55F}},
      {Blocks.CYAN_CONCRETE, new float[]{0.09F, 0.42F, 0.47F}},
      {Blocks.GREEN_CONCRETE, new float[]{0.36F, 0.42F, 0.14F}},
      {Blocks.LIME_CONCRETE, new float[]{0.37F, 0.68F, 0.09F}},
      {Blocks.YELLOW_CONCRETE, new float[]{0.94F, 0.68F, 0.06F}},
      {Blocks.ORANGE_CONCRETE, new float[]{0.88F, 0.42F, 0.0F}},
      {Blocks.BROWN_CONCRETE, new float[]{0.4F, 0.25F, 0.15F}},
      {Blocks.BLACK_CONCRETE, new float[]{0.05F, 0.06F, 0.08F}},
      {Blocks.WHITE_CONCRETE, new float[]{0.8F, 0.8F, 0.8F}}
   };

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      WoundStore.clear();
      BloodDecalManager.clear();
      bloodyFeet.clear();
      bloodyFeetColor.clear();
      bloodBudget.clear();
      BloodVisuals.clearOverride();
   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (event.getLevel().isClientSide()) {
         Entity e = event.getEntity();
         if (e != Minecraft.getInstance().player) {
            if (e instanceof LivingEntity) {
               UUID id = e.getUUID();
               WoundStore.remove(id);
               bloodyFeet.remove(id);
               bloodyFeetColor.remove(id);
               bloodBudget.remove(id);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level != null && !mc.isPaused() && WoundStore.hasServerMod()) {
         long now = level.getGameTime();
         WoundStore.tickAnimations(now);
         BloodDecalManager.tick(level, now);
         HudBloodOverlay.tick(mc, now);
         tickCastOff(level, now);
         if (now % 3L == 0L) {
            boolean particles = BloodVisuals.dripParticles();
            boolean pools = BloodVisuals.groundPools();
            boolean splats = BloodVisuals.wallSplats();
            boolean bloodyWpn = BloodVisuals.bloodyWeapons();
            boolean trails = BloodVisuals.bloodTrails();
            if (particles || pools || splats || bloodyWpn || trails) {
               for (Entity entity : level.entitiesForRendering()) {
                  if (entity instanceof LivingEntity living) {
                     boolean inRain = level.isRainingAt(living.blockPosition().above());
                     if (inRain && DRIP_RNG.nextFloat() < 0.004F) {
                        WoundStore.clearSmears(living.getUUID());
                     }

                     if (bloodyWpn && WoundStore.isWeaponBloody(living.getUUID(), now)) {
                        if (!living.isInWater() && (!inRain || !(DRIP_RNG.nextFloat() < 0.004F))) {
                           if (isMeleeWeapon(living.getMainHandItem()) && DRIP_RNG.nextFloat() < 0.45F) {
                              float[] wpnColor = WoundStore.bloodyWeaponColor(living.getUUID());
                              spawnWeaponDripParticle(level, living, wpnColor);
                              Vec3 mv = living.getDeltaMovement();
                              if (pools && mv.x * mv.x + mv.z * mv.z < 0.002 && DRIP_RNG.nextFloat() < 0.15F) {
                                 BloodDecalManager.feedPool(level, living, 0.18F, now, wpnColor);
                              }
                           }
                        } else {
                           WoundStore.clearBloodyWeapon(living.getUUID());
                        }
                     }

                     if (trails && living.onGround() && now % 6L == 0L) {
                        Vec3 mv = living.getDeltaMovement();
                        boolean moving = mv.x * mv.x + mv.z * mv.z > 9.0E-4;
                        if (moving && BloodDecalManager.freshPoolAt(living.getX(), living.getY() + 0.05, living.getZ(), now)) {
                           bloodyFeet.put(living.getUUID(), 8);
                           bloodyFeetColor.put(living.getUUID(), BloodDecalManager.freshPoolColorAt(living.getX(), living.getY() + 0.05, living.getZ(), now));
                        }

                        Integer steps = bloodyFeet.get(living.getUUID());
                        if (steps != null && moving) {
                           float[] footColor = bloodyFeetColor.getOrDefault(living.getUUID(), BloodDecalManager.RED_COLOR);
                           BloodDecalManager.spawnTrail(level, living, now, steps.intValue() / 8.0F, footColor);
                           if (steps <= 1) {
                              bloodyFeet.remove(living.getUUID());
                              bloodyFeetColor.remove(living.getUUID());
                           } else {
                              bloodyFeet.put(living.getUUID(), steps - 1);
                           }
                        }
                     }

                     List<WoundStore.ClientWound> wounds = WoundStore.getWounds(living.getUUID());
                     if (wounds.isEmpty()) {
                        bloodBudget.remove(living.getUUID());
                     } else {
                        boolean inWater = living.isInWater();
                        float freshBleed = 0.0F;
                        float waterBlood = 0.0F;

                        for (WoundStore.ClientWound cw : wounds) {
                           boolean open = cw.data.category() == DamageCategory.BLOOD || cw.data.category() == DamageCategory.BULLET;
                           if (open && !cw.isDry && !cw.smear) {
                              waterBlood += cw.data.severity();
                              if (splats && !cw.splatterDone) {
                                 cw.splatterDone = true;
                                 BloodDecalManager.spawnWallSplats(level, living, cw.data);
                              }

                              long age = now - cw.createdAt;
                              if (age <= 200L) {
                                 float severity = cw.data.severity();
                                 if (!(severity < 0.3F)) {
                                    freshBleed += severity;
                                    if (particles && !inWater) {
                                       boolean arterial = severity > 0.72F && age < 140L && arterialEnabled() && hasHeartbeat(living);
                                       if (arterial) {
                                          int period = 18;
                                          long phase = (now + living.getId() * 7L) % period;
                                          if (phase < 3L) {
                                             spurt(living, cw.data, severity);
                                          }
                                       } else if (DRIP_RNG.nextFloat() <= 0.08F + severity * 0.22F) {
                                          spawnDripParticle(level, living, cw.data.limb());
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        if (particles && inWater && waterBlood > 0.25F && DRIP_RNG.nextFloat() < 0.75F) {
                           BloodDecalManager.spawnWaterCloud(level, living, 2 + DRIP_RNG.nextInt(3));
                        }

                        float[] ownColor = BloodTypeRegistry.colorFor(living.getType());
                        if (pools && !inWater && freshBleed > 0.4F) {
                           float maxBlood = BloodDecalManager.bloodVolume(living) * 15.0F;
                           float spent = bloodBudget.getOrDefault(living.getUUID(), 0.0F);
                           if (spent < maxBlood) {
                              BloodDecalManager.feedPool(level, living, freshBleed, now, ownColor);
                              bloodBudget.put(living.getUUID(), spent + freshBleed);
                           }
                        }

                        if (trails && freshBleed > 0.35F && now % 6L == 0L) {
                           Vec3 mv = living.getDeltaMovement();
                           if (mv.x * mv.x + mv.z * mv.z > 9.0E-4) {
                              BloodDecalManager.spawnTrail(level, living, now, ownColor);
                           }
                        }
                     }
                  } else if (pools) {
                     BloodDecalManager.maybeFeedCorpse(level, entity, now);
                  }
               }
            }
         }
      }
   }

   static void castOffNow(Player p, long now, int style, boolean leftward) {
      UUID id = p.getUUID();
      if (!p.isInWater() && WoundStore.isWeaponBloody(id, now)) {
         long until = WoundStore.bloodyUntil(id);
         long[] st = castState.computeIfAbsent(id, k -> new long[]{until, 0L});
         if (st[0] != until) {
            st[0] = until;
            st[1] = 0L;
         }

         float load = 1.0F / (1.0F + 0.6F * (float)(st[1]++));
         BloodFlight.castOff(p.getEyePosition(), p.getViewVector(1.0F), load, WoundStore.bloodyWeaponColor(id), style, leftward);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onRenderArm(RenderArmEvent e) {
      if (!inArm) {
         inArm = true;

         try {
            if (!BloodOverlayRenderer.hasFirstPersonBlood(e.getPlayer())) {
               return;
            }

            if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e.getPlayer()) instanceof PlayerRenderer pr) {
               boolean right = e.getArm() == HumanoidArm.RIGHT;
               if (right) {
                  pr.renderRightHand(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), e.getPlayer());
               } else {
                  pr.renderLeftHand(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), e.getPlayer());
               }

               PlayerModel<AbstractClientPlayer> m = (PlayerModel<AbstractClientPlayer>)pr.getModel();
               BloodOverlayRenderer.renderFirstPersonArm(
                  e.getPoseStack(),
                  e.getMultiBufferSource(),
                  e.getPackedLight(),
                  e.getPlayer(),
                  right ? m.rightArm : m.leftArm,
                  right ? m.rightSleeve : m.leftSleeve
               );
               e.setCanceled(true);
               return;
            }
         } catch (Throwable t) {
            if (System.getProperty("bbo.autotest") != null) {
               LogUtils.getLogger().warn("[BBO-FPARM] {}", t.toString());
            }

            return;
         } finally {
            inArm = false;
         }
      }
   }

   private static void tickCastOff(ClientLevel level, long now) {
      boolean on;
      try {
         on = (Boolean)BloodConfig.CLIENT.castOff.get();
      } catch (Exception e) {
         on = true;
      }

      if (on && BloodVisuals.bloodyWeapons() && !(BloodVisuals.bloodAmount() <= 0.01F)) {
         BetterCombatCompat.ensure();
         BetterCombatCompat.tick(level, now);

         for (Player p : level.players()) {
            UUID id = p.getUUID();
            boolean swinging = p.swinging;
            boolean started = swinging && !wasSwinging.getOrDefault(id, false);
            wasSwinging.put(id, swinging);
            if (started
               && !p.isInWater()
               && isMeleeWeapon(p.getMainHandItem())
               && (!BetterCombatCompat.active || p != Minecraft.getInstance().player)
               && WoundStore.isWeaponBloody(id, now)) {
               long until = WoundStore.bloodyUntil(id);
               long[] st = castState.computeIfAbsent(id, k -> new long[]{until, 0L});
               if (st[0] != until) {
                  st[0] = until;
                  st[1] = 0L;
               }

               float load = 1.0F / (1.0F + 0.6F * (float)(st[1]++));
               BloodFlight.castOff(p.getEyePosition(), p.getViewVector(1.0F), load, WoundStore.bloodyWeaponColor(id));
            }
         }

         if (wasSwinging.size() > 64) {
            wasSwinging.keySet().removeIf(u -> level.getPlayerByUUID(u) == null);
         }

         if (castState.size() > 64) {
            castState.keySet().removeIf(u -> level.getPlayerByUUID(u) == null);
         }
      }
   }

   public static boolean isMeleeWeapon(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else {
         return !(stack.getItem() instanceof SwordItem) && !(stack.getItem() instanceof AxeItem) && !(stack.getItem() instanceof TridentItem)
            ? stack.getAttributeModifiers()
               .modifiers()
               .stream()
               .anyMatch(e -> e.attribute().is(Attributes.ATTACK_DAMAGE) && e.slot().test(EquipmentSlot.MAINHAND))
            : true;
      }
   }

   private static void spawnWeaponDripParticle(ClientLevel level, LivingEntity e, float[] color) {
      Minecraft mc = Minecraft.getInstance();
      double yaw = Math.toRadians(e.yBodyRot);
      double rx = -Math.cos(yaw);
      double rz = -Math.sin(yaw);
      double fx = -Math.sin(yaw);
      double fz = Math.cos(yaw);
      double x = e.getX() + rx * 0.38 + fx * 0.3;
      double y = e.getY() + e.getBbHeight() * 0.45;
      double z = e.getZ() + rz * 0.38 + fz * 0.3;
      x += (DRIP_RNG.nextDouble() - 0.5) * 0.1;
      z += (DRIP_RNG.nextDouble() - 0.5) * 0.1;
      BloodFlight.dripAt(level, new Vec3(x, y, z), 0.35F + DRIP_RNG.nextFloat() * 0.4F, color, BloodDecalManager.carrier(e));
   }

   private static void spawnBloodDust(ClientLevel level, double x, double y, double z, float[] color) {
      float scale = Math.max(0.5F, Math.min(3.0F, BloodVisuals.particleScale()));
      int count = Math.max(1, Math.round(scale));
      BlockState state = isRedColor(color) ? Blocks.NETHER_WART_BLOCK.defaultBlockState() : nearestColorBlock(color).defaultBlockState();

      for (int i = 0; i < count; i++) {
         double jx = count == 1 ? 0.0 : (DRIP_RNG.nextDouble() - 0.5) * 0.12;
         double jy = count == 1 ? 0.0 : (DRIP_RNG.nextDouble() - 0.5) * 0.12;
         double jz = count == 1 ? 0.0 : (DRIP_RNG.nextDouble() - 0.5) * 0.12;
         level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, state), x + jx, y + jy, z + jz, 0.0, 0.0, 0.0);
      }
   }

   private static boolean isRedColor(float[] c) {
      return c == null || c[0] == 1.0F && c[1] == 0.0F && c[2] == 0.0F;
   }

   private static Block nearestColorBlock(float[] c) {
      Block best = Blocks.RED_CONCRETE;
      double bestD = Double.MAX_VALUE;

      for (Object[] row : COLOR_BLOCKS) {
         float[] rc = (float[])row[1];
         double d = (c[0] - rc[0]) * (c[0] - rc[0]) + (c[1] - rc[1]) * (c[1] - rc[1]) + (c[2] - rc[2]) * (c[2] - rc[2]);
         if (d < bestD) {
            bestD = d;
            best = (Block)row[0];
         }
      }

      return best;
   }

   private static void spawnDripParticle(ClientLevel level, LivingEntity p, Limb limb) {
      Vec3 w = woundPos(p, limb);
      BloodFlight.dripAt(level, w, 0.5F + DRIP_RNG.nextFloat() * 0.7F, BloodTypeRegistry.colorFor(p.getType()), BloodDecalManager.carrier(p));
   }

   private static boolean arterialEnabled() {
      try {
         return (Boolean)BloodConfig.CLIENT.arterialSpurts.get();
      } catch (Exception e) {
         return true;
      }
   }

   private static boolean hasHeartbeat(LivingEntity e) {
      return !e.getType().is(EntityTypeTags.UNDEAD);
   }

   private static void spurt(LivingEntity e, WoundRecord w, float severity) {
      double yaw = Math.toRadians(e.yBodyRot);
      double fx = -Math.sin(yaw);
      double fz = Math.cos(yaw);
      double rx = -Math.cos(yaw);
      double rz = -Math.sin(yaw);
      double nx;
      double nz;
      switch (w.faceIndex()) {
         case 1:
            nx = -fx;
            nz = -fz;
            break;
         case 2:
            nx = rx;
            nz = rz;
            break;
         case 3:
            nx = -rx;
            nz = -rz;
            break;
         default:
            nx = fx;
            nz = fz;
      }

      Vec3 at = woundPos(e, w.limb()).add(nx * e.getBbWidth() * 0.5, 0.0, nz * e.getBbWidth() * 0.5);
      double upward = w.limb() == Limb.HEAD ? 0.85 : 0.4;
      BloodFlight.spurt(at, new Vec3(nx, upward, nz), severity, BloodTypeRegistry.colorFor(e.getType()));
   }

   private static Vec3 woundPos(LivingEntity p, Limb limb) {
      double h = p.getBbHeight();
      double yOff = h * 0.55;
      double side = 0.0;
      switch (limb) {
         case HEAD:
            yOff = h * 0.85;
            break;
         case TORSO:
            yOff = h * 0.55;
            break;
         case RIGHT_ARM:
            yOff = h * 0.58;
            side = 0.4;
            break;
         case LEFT_ARM:
            yOff = h * 0.58;
            side = -0.4;
            break;
         case RIGHT_LEG:
            yOff = h * 0.22;
            side = 0.13;
            break;
         case LEFT_LEG:
            yOff = h * 0.22;
            side = -0.13;
      }

      side *= p.getBbWidth() / 0.6;
      double yaw = Math.toRadians(p.yBodyRot);
      double rx = -Math.cos(yaw);
      double rz = -Math.sin(yaw);
      return new Vec3(
         p.getX() + rx * side + (DRIP_RNG.nextDouble() - 0.5) * 0.25,
         p.getY() + yOff + (DRIP_RNG.nextDouble() - 0.5) * 0.15,
         p.getZ() + rz * side + (DRIP_RNG.nextDouble() - 0.5) * 0.25
      );
   }
}
