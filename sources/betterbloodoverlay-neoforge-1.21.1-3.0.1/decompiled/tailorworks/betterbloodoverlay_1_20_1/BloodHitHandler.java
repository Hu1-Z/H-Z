package tailorworks.betterbloodoverlay_1_20_1;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1")
public class BloodHitHandler {
   private static final Map<UUID, BloodHitHandler.ServerPlayerState> serverStates = new ConcurrentHashMap<>();
   private static final Map<UUID, List<BloodHitHandler.PendingWound>> pendingWounds = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> lastRegenState = new ConcurrentHashMap<>();
   private static final float HEAL_REDUCTION_FACTOR = 0.7F;
   private static final boolean CORPSE_MOD_LOADED = ModList.get().isLoaded("corpse");
   private static final boolean DAMAGE_CONTROL_LOADED = ModList.get().isLoaded("moderndamage");
   private static final Map<UUID, List<WoundRecord>> corpseSnapshots = new ConcurrentHashMap<>();
   private static final long SCAR_PERSIST_TICKS = 12000L;

   @SubscribeEvent(receiveCanceled = true)
   public static void onLivingHurt(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      if (!victim.level().isClientSide) {
         if (!event.isCanceled() || DAMAGE_CONTROL_LOADED && victim.isAlive()) {
            boolean isPlayer = victim instanceof ServerPlayer;
            if (isPlayer || isWoundableMob(victim)) {
               DamageSource source = event.getSource();
               float damage = event.getAmount();
               String msgId = source.getMsgId();
               if (!(damage <= 0.0F)) {
                  if (!isInternalDamage(source)) {
                     Entity origin = source.getDirectEntity() != null ? source.getDirectEntity() : source.getEntity();
                     double relY = hitRelativeHeight(origin, victim);
                     Limb primary = determineLimb(origin, victim, relY);
                     double toOriginX = 0.0;
                     double toOriginZ = 0.0;
                     double dist2D = 0.0;
                     double lateralSin = 0.0;
                     double forwardDot = 0.0;
                     float normU = 0.5F;
                     float normV = 0.5F;
                     int faceIndex = 0;
                     if (origin == null) {
                        Random srng = new Random(victim.getUUID().getLeastSignificantBits() ^ victim.level().getGameTime() * 2654435769L);
                        faceIndex = srng.nextInt(4);
                        normU = 0.15F + srng.nextFloat() * 0.7F;
                        normV = 0.15F + srng.nextFloat() * 0.7F;
                     }

                     if (origin != null) {
                        toOriginX = origin.getX() - victim.getX();
                        toOriginZ = origin.getZ() - victim.getZ();
                        dist2D = Math.sqrt(toOriginX * toOriginX + toOriginZ * toOriginZ);
                        double yawRad = Math.toRadians(victim.yBodyRot);
                        double rightX = -Math.cos(yawRad);
                        double rightZ = -Math.sin(yawRad);
                        double facingX = -Math.sin(yawRad);
                        double facingZ = Math.cos(yawRad);
                        if (dist2D > 0.1) {
                           lateralSin = (toOriginX * rightX + toOriginZ * rightZ) / dist2D;
                           forwardDot = (toOriginX * facingX + toOriginZ * facingZ) / dist2D;
                           if (forwardDot > 0.5) {
                              faceIndex = 0;
                              normU = (float)Math.max(0.05, Math.min(0.95, 0.5 + lateralSin * 0.4));
                           } else if (forwardDot < -0.5) {
                              faceIndex = 1;
                              normU = (float)Math.max(0.05, Math.min(0.95, 0.5 - lateralSin * 0.4));
                           } else if (lateralSin > 0.0) {
                              faceIndex = 2;
                              normU = (float)Math.max(0.05, Math.min(0.95, 0.5 + forwardDot * 0.4));
                           } else {
                              faceIndex = 3;
                              normU = (float)Math.max(0.05, Math.min(0.95, 0.5 - forwardDot * 0.4));
                           }

                           Vec3 hp = hitPoint(origin, victim);
                           if (hp != null) {
                              double ox = hp.x - victim.getX();
                              double oz = hp.z - victim.getZ();
                              double w = Math.max(0.3, victim.getBbWidth());
                              double alongRight = (ox * rightX + oz * rightZ) / w;
                              double alongFront = (ox * facingX + oz * facingZ) / w;

                              double u = switch (faceIndex) {
                                 case 0 -> 0.5 + alongRight;
                                 case 1 -> 0.5 - alongRight;
                                 case 2 -> 0.5 + alongFront;
                                 default -> 0.5 - alongFront;
                              };
                              normU = (float)Math.max(0.05, Math.min(0.95, u));
                           }
                        }
                        normV = switch (primary) {
                           case HEAD -> (float)Math.max(0.05, Math.min(0.95, 1.0 - (relY - 0.833) / 0.167));
                           case TORSO, RIGHT_ARM, LEFT_ARM -> (float)Math.max(0.05, Math.min(0.95, 1.0 - (relY - 0.417) / 0.416));
                           default -> (float)Math.max(0.05, Math.min(0.95, 1.0 - relY / 0.417));
                        };
                        if (primary == Limb.HEAD && !(origin instanceof Player)) {
                           long headSeed = victim.getUUID().getMostSignificantBits() ^ victim.level().getGameTime() * 2654435769L;
                           float jitter = (new Random(headSeed).nextFloat() - 0.5F) * 0.3F;
                           normV = Math.max(0.05F, Math.min(0.95F, normV + jitter));
                        }
                     }

                     boolean explosion = source.is(DamageTypeTags.IS_EXPLOSION);
                     WoundShape typeShape = null;
                     DamageCategory category;
                     if (!isFireDamage(source) && !explosion) {
                        WoundType wt = WoundTypeResolver.resolve(source);
                        if (wt != WoundType.BULLET && GunCompat.isGunDamage(source)) {
                           GunCompat.wound(victim, source, damage);
                           return;
                        }

                        if (wt == WoundType.BULLET) {
                           return;
                        }

                        category = wt.category();
                        typeShape = wt.defaultShape();
                     } else {
                        category = DamageCategory.BURN;
                     }

                     if (category != DamageCategory.BRUISE || BloodConfig.bruises()) {
                        float weaponMult = category == DamageCategory.BURN ? 1.3F : (category == DamageCategory.BRUISE ? 0.5F : weaponMultiplier(source));
                        float effective = damage;
                        if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
                           effective = CombatRules.getDamageAfterAbsorb(
                              victim, damage, source, victim.getArmorValue(), (float)victim.getAttributeValue(Attributes.ARMOR_TOUGHNESS)
                           );
                        }

                        float severity = scaleDamage(effective, victim.getMaxHealth()) * weaponMult;
                        if (category != DamageCategory.BLOOD || !msgId.equals("fall") && !msgId.equals("flyIntoWall")) {
                           if (category == DamageCategory.BURN) {
                              long burnSeed = victim.getUUID().getLeastSignificantBits() ^ victim.level().getGameTime();
                              Random burnRng = new Random(burnSeed);
                              Limb[] allLimbs = Limb.values();
                              int numBurns = Math.max(1, Math.round(severity * 3.5F));

                              for (int i = 0; i < numBurns; i++) {
                                 Limb bl = allLimbs[burnRng.nextInt(allLimbs.length)];
                                 int bf = burnRng.nextInt(4);
                                 float bu = 0.15F + burnRng.nextFloat() * 0.7F;
                                 float bv = 0.15F + burnRng.nextFloat() * 0.7F;
                                 float bSev = severity * (0.5F + burnRng.nextFloat() * 0.7F);
                                 createWound(victim, bl, bf, bu, bv, DamageCategory.BURN, bSev);
                              }

                              if (explosion) {
                                 int cuts = Math.max(1, Math.round(severity * 2.5F));

                                 for (int i = 0; i < cuts; i++) {
                                    Limb cl = allLimbs[burnRng.nextInt(allLimbs.length)];
                                    float cu = 0.15F + burnRng.nextFloat() * 0.7F;
                                    float cv = 0.15F + burnRng.nextFloat() * 0.7F;
                                    float cSev = severity * (0.4F + burnRng.nextFloat() * 0.6F);
                                    createWound(victim, cl, burnRng.nextInt(4), cu, cv, DamageCategory.BLOOD, cSev, WoundShape.PUNCTURE);
                                 }
                              }
                           } else if (category == DamageCategory.BRUISE) {
                              createWound(victim, primary, faceIndex, normU, normV, category, severity);
                           } else {
                              WoundShape shape = typeShape == WoundShape.PUNCTURE
                                 ? WoundShape.PUNCTURE
                                 : (BloodConfig.weaponSpecificWounds() ? weaponShape(source) : WoundShape.SLASH);
                              int tracks = shape == WoundShape.PUNCTURE ? 1 : (severity < 0.25F ? 1 : (severity < 0.55F ? 2 : 3));
                              float spread = 0.07F;

                              for (int i = 0; i < tracks; i++) {
                                 float wu = normU + (i - (tracks - 1) / 2.0F) * spread;
                                 wu = Math.max(0.05F, Math.min(0.95F, wu));
                                 createWound(victim, primary, faceIndex, wu, normV, DamageCategory.BLOOD, severity, shape);
                              }

                              if (victim instanceof Player || MobWoundProfiles.supports(victim.getType())) {
                                 scheduleWoundFlow(victim, primary, faceIndex, normU, normV, severity);
                              }

                              if (source.getEntity() instanceof LivingEntity attacker
                                 && source.getDirectEntity() == attacker
                                 && !attacker.getMainHandItem().isEmpty()) {
                                 ResourceLocation vid = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
                                 BloodNetworking.sendToTracking(attacker, WoundPacket.bloodyWeapon(attacker.getUUID(), 600, vid != null ? vid.toString() : ""));
                              }
                           }
                        } else {
                           Random fallRng = new Random(victim.getUUID().getLeastSignificantBits() ^ victim.level().getGameTime());
                           createWound(
                              victim,
                              Limb.RIGHT_LEG,
                              fallRng.nextInt(4),
                              0.2F + fallRng.nextFloat() * 0.6F,
                              0.55F + fallRng.nextFloat() * 0.35F,
                              DamageCategory.BLOOD,
                              severity
                           );
                           createWound(
                              victim,
                              Limb.LEFT_LEG,
                              fallRng.nextInt(4),
                              0.2F + fallRng.nextFloat() * 0.6F,
                              0.55F + fallRng.nextFloat() * 0.35F,
                              DamageCategory.BLOOD,
                              severity * 0.8F
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingHeal(LivingHealEvent event) {
      LivingEntity entity = event.getEntity();
      if (!entity.level().isClientSide) {
         BloodHitHandler.ServerPlayerState state = serverStates.get(entity.getUUID());
         if (state != null) {
            float healFraction = event.getAmount() / entity.getMaxHealth();
            float reduction = healFraction * 0.7F;
            UUID uuid = entity.getUUID();
            Iterator<BloodHitHandler.ServerWound> it = state.wounds.iterator();

            while (it.hasNext()) {
               BloodHitHandler.ServerWound sw = it.next();
               if (sw.isDry) {
                  sw.severity = Math.max(0.0F, sw.severity - reduction);
                  if (sw.severity <= 0.0F) {
                     BloodNetworking.sendToTracking(entity, WoundPacket.remove(uuid, sw.record.woundId()));
                     it.remove();
                  }
               } else if (sw.record.category() == DamageCategory.BURN) {
                  sw.severity = Math.max(0.0F, sw.severity - reduction * 0.3F);
                  if (sw.severity <= 0.0F) {
                     BloodNetworking.sendToTracking(entity, WoundPacket.remove(uuid, sw.record.woundId()));
                     it.remove();
                  }
               } else {
                  sw.severity = Math.max(0.0F, sw.severity - reduction);
                  if (sw.severity <= 0.04F) {
                     BloodNetworking.sendToTracking(entity, WoundPacket.remove(uuid, sw.record.woundId()));
                     it.remove();
                  }
               }
            }

            if (state.poisonAmount > 0.0F) {
               state.poisonAmount = Math.max(0.0F, state.poisonAmount - reduction);
               BloodNetworking.sendToTracking(entity, WoundPacket.poison(uuid, state.poisonAmount));
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         UUID var6 = player.getUUID();
         boolean hasRegen = player.hasEffect(Objects.requireNonNull(MobEffects.REGENERATION));
         Boolean prevRegen = lastRegenState.get(var6);
         if (prevRegen == null || prevRegen != hasRegen) {
            lastRegenState.put(var6, hasRegen);
            BloodNetworking.sendToTracking(player, WoundPacket.regen(var6, hasRegen));
         }

         if (player.level().getGameTime() % 10L == 0L && player.hasEffect(Objects.requireNonNull(MobEffects.POISON))) {
            BloodHitHandler.ServerPlayerState state = serverStates.computeIfAbsent(var6, k -> new BloodHitHandler.ServerPlayerState());
            if (state.poisonAmount < 1.0F) {
               state.poisonAmount = Math.min(1.0F, state.poisonAmount + 0.08F);
               BloodNetworking.sendToTracking(player, WoundPacket.poison(var6, state.poisonAmount));
            }
         }

         tickWashing(player);
         tickNaturalDry(player);
         tickScarExpiry(player);
         tickFireBurns(player);
         tickPendingFlows(player);
      }
   }

   @SubscribeEvent
   public static void onLivingTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         if (!entity.level().isClientSide && !(entity instanceof Player)) {
            boolean hasState = serverStates.containsKey(entity.getUUID());
            boolean onFire = entity.getRemainingFireTicks() > 0;
            if (hasState || onFire) {
               if (isWoundableMob(entity)) {
                  if (onFire && BloodConfig.mobWounds()) {
                     tickFireBurns(entity);
                  }

                  if (hasState) {
                     tickWashing(entity);
                     tickNaturalDry(entity);
                     tickScarExpiry(entity);
                     tickPendingFlows(entity);
                  }
               }
            }
         }
      }
   }

   private static void tickNaturalDry(LivingEntity entity) {
      if (entity.level().getGameTime() % 20L == 0L) {
         if (!entity.isInWater()) {
            BloodHitHandler.ServerPlayerState state = serverStates.get(entity.getUUID());
            if (state != null) {
               long now = entity.level().getGameTime();
               long dryTicks = BloodConfig.naturalDrySeconds() * 20L;
               UUID uuid = entity.getUUID();

               for (BloodHitHandler.ServerWound sw : state.wounds) {
                  if (!sw.isDry && sw.record.category() != DamageCategory.BURN && now - sw.createdTick >= dryTicks) {
                     sw.isDry = true;
                     sw.dryTick = now;
                     BloodNetworking.sendToTracking(entity, WoundPacket.wash(uuid, sw.record.woundId()));
                  }
               }
            }
         }
      }
   }

   private static void tickScarExpiry(LivingEntity entity) {
      if (entity.level().getGameTime() % 40L == 0L) {
         BloodHitHandler.ServerPlayerState state = serverStates.get(entity.getUUID());
         if (state != null) {
            long now = entity.level().getGameTime();
            UUID uuid = entity.getUUID();
            Iterator<BloodHitHandler.ServerWound> it = state.wounds.iterator();

            while (it.hasNext()) {
               BloodHitHandler.ServerWound sw = it.next();
               if (sw.isDry && sw.dryTick >= 0L && now - sw.dryTick > 12000L) {
                  BloodNetworking.sendToTracking(entity, WoundPacket.remove(uuid, sw.record.woundId()));
                  it.remove();
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRightClickItem(RightClickItem event) {
      if (BloodCleaning.use(event.getEntity(), event.getItemStack(), null)) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
      }
   }

   @SubscribeEvent
   public static void onRightClickBlock(RightClickBlock event) {
      if (BloodCleaning.use(event.getEntity(), event.getItemStack(), event.getHitVec())) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
      }
   }

   static void washAll(LivingEntity entity) {
      BloodHitHandler.ServerPlayerState state = serverStates.get(entity.getUUID());
      if (state != null) {
         long now = entity.level().getGameTime();

         for (BloodHitHandler.ServerWound sw : state.wounds) {
            if (!sw.isDry && sw.record.category() != DamageCategory.BURN && sw.record.category() != DamageCategory.BRUISE) {
               sw.isDry = true;
               sw.severity = 0.25F;
               sw.dryTick = now;
               BloodNetworking.sendToTracking(entity, WoundPacket.wash(entity.getUUID(), sw.record.woundId()));
            }
         }
      }
   }

   static void cleanWeapon(ServerPlayer player) {
      BloodNetworking.sendToTracking(player, WoundPacket.bloodyWeapon(player.getUUID(), 0, ""));
   }

   private static void tickWashing(LivingEntity entity) {
      if (entity.level().getGameTime() % 4L == 0L) {
         boolean inWater = entity.isInWater();
         boolean inRain = !inWater && entity.level().isRainingAt(entity.blockPosition().above());
         if (inWater || inRain) {
            float rate = inWater ? 0.025F : 0.008F;
            BloodHitHandler.ServerPlayerState state = serverStates.get(entity.getUUID());
            if (state != null) {
               UUID uuid = entity.getUUID();

               for (BloodHitHandler.ServerWound sw : state.wounds) {
                  if (!sw.isDry && sw.record.category() != DamageCategory.BURN && (!inWater || isLimbSubmerged(entity, sw.record.limb()))) {
                     sw.severity = Math.max(0.0F, sw.severity - rate);
                     if (sw.severity <= 0.0F) {
                        sw.isDry = true;
                        sw.severity = 0.25F;
                        sw.dryTick = entity.level().getGameTime();
                        BloodNetworking.sendToTracking(entity, WoundPacket.wash(uuid, sw.record.woundId()));
                     }
                  }
               }

               if (state.poisonAmount > 0.0F) {
                  state.poisonAmount = Math.max(0.0F, state.poisonAmount - rate);
                  BloodNetworking.sendToTracking(entity, WoundPacket.poison(uuid, state.poisonAmount));
               }
            }
         }
      }
   }

   private static boolean isLimbSubmerged(LivingEntity entity, Limb limb) {
      double y = entity.getY() + entity.getBbHeight() * limbHeightFrac(limb);
      BlockPos bp = BlockPos.containing(entity.getX(), y, entity.getZ());
      return entity.level().getFluidState(bp).is(FluidTags.WATER);
   }

   private static float limbHeightFrac(Limb limb) {
      return switch (limb) {
         case HEAD -> 0.9F;
         case TORSO -> 0.55F;
         case RIGHT_ARM, LEFT_ARM -> 0.6F;
         case RIGHT_LEG, LEFT_LEG -> 0.2F;
      };
   }

   private static void tickFireBurns(LivingEntity entity) {
      if (entity.getRemainingFireTicks() > 0) {
         if (entity.level().getGameTime() % BloodConfig.fireBurnIntervalTicks() == 0L) {
            Random rng = new Random(entity.level().getGameTime() ^ entity.getUUID().getLeastSignificantBits());
            Limb[] allLimbs = Limb.values();
            Limb randomLimb = allLimbs[rng.nextInt(allLimbs.length)];
            int randomFace = rng.nextInt(4);
            float randomU = 0.15F + rng.nextFloat() * 0.7F;
            float randomV = 0.15F + rng.nextFloat() * 0.7F;
            float burnSev = scaleDamage(0.5F + rng.nextFloat() * 1.5F, entity.getMaxHealth()) * 1.3F;
            createWound(entity, randomLimb, randomFace, randomU, randomV, DamageCategory.BURN, burnSev);
         }
      }
   }

   private static void tickPendingFlows(LivingEntity entity) {
      List<BloodHitHandler.PendingWound> flows = pendingWounds.get(entity.getUUID());
      if (flows != null && !flows.isEmpty()) {
         long gameTime = entity.level().getGameTime();
         Iterator<BloodHitHandler.PendingWound> it = flows.iterator();

         while (it.hasNext()) {
            BloodHitHandler.PendingWound pw = it.next();
            if (gameTime >= pw.fireAt()) {
               it.remove();
               addWound(entity, pw.wound());
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerLogin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         UUID var6 = player.getUUID();
         BloodHitHandler.ServerPlayerState state = serverStates.computeIfAbsent(var6, k -> new BloodHitHandler.ServerPlayerState());
         BloodNetworking.sendToPlayer(player, WoundPacket.clear(var6));

         for (BloodHitHandler.ServerWound sw : state.wounds) {
            BloodNetworking.sendToPlayer(player, WoundPacket.add(var6, sw.record));
            if (sw.isDry) {
               BloodNetworking.sendToPlayer(player, WoundPacket.wash(var6, sw.record.woundId()));
            }
         }

         if (state.poisonAmount > 0.01F) {
            BloodNetworking.sendToPlayer(player, WoundPacket.poison(var6, state.poisonAmount));
         }

         boolean hasRegen = player.hasEffect(Objects.requireNonNull(MobEffects.REGENERATION));
         lastRegenState.put(var6, hasRegen);
         BloodNetworking.sendToPlayer(player, WoundPacket.regen(var6, hasRegen));
         String sharedPreset = (String)BloodConfig.SERVER.sharedPreset.get();
         if (!sharedPreset.isBlank() && BloodPreset.decode(sharedPreset) != null) {
            BloodNetworking.sendToPlayer(player, WoundPacket.preset(var6, sharedPreset.trim()));
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      LivingEntity dead = event.getEntity();
      if (!dead.level().isClientSide) {
         if ((dead instanceof ServerPlayer || isWoundableMob(dead)) && dead.level() instanceof ServerLevel sl) {
            DamageSource src = event.getSource();
            float load = 0.0F;
            BloodHitHandler.ServerPlayerState gs = serverStates.get(dead.getUUID());
            if (gs != null) {
               for (BloodHitHandler.ServerWound sw : gs.wounds) {
                  if (!sw.isDry) {
                     load += sw.severity;
                  }
               }
            }

            float bw = dead.getBbWidth();
            float bh = dead.getBbHeight();
            float vol = Math.max(0.15F, Math.min(5.0F, bw * bw * bh / 0.648F));
            float intensity = Math.min(2.5F, (0.22F + load * 0.22F) * (float)Math.sqrt(vol));
            if (BloodConfig.deathBlood() && !isFireDamage(src)) {
               Entity from = src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity();
               float dirX = 0.0F;
               float dirZ = 0.0F;
               if (from != null) {
                  dirX = (float)(dead.getX() - from.getX());
                  dirZ = (float)(dead.getZ() - from.getZ());
               }

               int seed = dead.getUUID().hashCode() ^ (int)dead.level().getGameTime();
               ResourceLocation did = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType());
               BloodNetworking.sendNear(
                  sl,
                  dead.position(),
                  new DeathGorePacket(dead.getX(), dead.getY(), dead.getZ(), intensity, dirX, dirZ, seed, did != null ? did.toString() : "")
               );
            }

            if (src.getEntity() instanceof ServerPlayer killer && src.getDirectEntity() == killer && killer.distanceToSqr(dead) < 16.0) {
               BloodNetworking.sendToOnePlayer(killer, new GoreFeedbackPacket(0.6F + 0.4F * intensity));
            }
         }

         if (CORPSE_MOD_LOADED) {
            if (dead instanceof ServerPlayer player) {
               BloodHitHandler.ServerPlayerState state = serverStates.get(player.getUUID());
               if (state != null) {
                  List<WoundRecord> snapshot = new ArrayList<>();

                  for (BloodHitHandler.ServerWound sw : state.wounds) {
                     if (!sw.isDry) {
                        snapshot.add(sw.record);
                     }
                  }

                  if (!snapshot.isEmpty()) {
                     UUID uuid = player.getUUID();
                     corpseSnapshots.put(uuid, snapshot);
                     BloodNetworking.sendToTracking(player, WoundPacket.corpseClear(uuid));

                     for (WoundRecord record : snapshot) {
                        BloodNetworking.sendToTracking(player, WoundPacket.corpseAdd(uuid, record));
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onStartTracking(StartTracking event) {
      if (event.getEntity() instanceof ServerPlayer watcher) {
         Entity var8 = event.getTarget();
         if (CORPSE_MOD_LOADED && CorpseCompat.isCorpseEntity(var8)) {
            UUID dead = CorpseCompat.ownerOf(var8);
            if (dead != null) {
               List<WoundRecord> snapshot = corpseSnapshots.get(dead);
               if (snapshot != null) {
                  BloodNetworking.sendToPlayer(watcher, WoundPacket.corpseClear(dead));

                  for (WoundRecord record : snapshot) {
                     BloodNetworking.sendToPlayer(watcher, WoundPacket.corpseAdd(dead, record));
                  }
               }
            }
         } else if (var8 instanceof LivingEntity living) {
            BloodHitHandler.ServerPlayerState state = serverStates.get(living.getUUID());
            if (state != null && !state.wounds.isEmpty()) {
               UUID uuid = living.getUUID();

               for (BloodHitHandler.ServerWound sw : state.wounds) {
                  BloodNetworking.sendToPlayer(watcher, WoundPacket.add(uuid, sw.record));
                  if (sw.isDry) {
                     BloodNetworking.sendToPlayer(watcher, WoundPacket.wash(uuid, sw.record.woundId()));
                  }
               }

               if (state.poisonAmount > 0.01F) {
                  BloodNetworking.sendToPlayer(watcher, WoundPacket.poison(uuid, state.poisonAmount));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         Entity e = event.getEntity();
         if (!(e instanceof Player)) {
            if (e instanceof LivingEntity) {
               UUID uuid = e.getUUID();
               serverStates.remove(uuid);
               pendingWounds.remove(uuid);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerRespawn(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         clearEntity(player);
      }
   }

   @SubscribeEvent
   public static void onPlayerLogoff(PlayerLoggedOutEvent event) {
      UUID uuid = event.getEntity().getUUID();
      serverStates.remove(uuid);
      pendingWounds.remove(uuid);
      lastRegenState.remove(uuid);
   }

   static void createBulletWound(LivingEntity victim, Entity bullet, boolean headshot, float damage) {
      createBulletWound(victim, bullet.position(), bullet.getDeltaMovement(), headshot, damage);
   }

   static void createBulletWound(LivingEntity victim, Vec3 impact, Vec3 vel, boolean headshot, float damage) {
      if (!victim.level().isClientSide) {
         float severity = Math.min(1.0F, Math.max(scaleDamage(damage, victim.getMaxHealth()) * 1.15F, damage / 14.0F));
         double relY = Math.max(0.0, Math.min(1.0, (impact.y - victim.getY()) / Math.max(0.1, victim.getBbHeight())));
         double vlen = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
         double tx = vlen > 1.0E-4 ? -vel.x / vlen : 0.0;
         double tz = vlen > 1.0E-4 ? -vel.z / vlen : 1.0;
         double yaw = Math.toRadians(victim.yBodyRot);
         double rightX = -Math.cos(yaw);
         double rightZ = -Math.sin(yaw);
         double facingX = -Math.sin(yaw);
         double facingZ = Math.cos(yaw);
         double fwd = tx * facingX + tz * facingZ;
         double lat = tx * rightX + tz * rightZ;
         int face;
         float normU;
         if (fwd > 0.5) {
            face = 0;
            normU = clamp01(0.5 + lat * 0.4);
         } else if (fwd < -0.5) {
            face = 1;
            normU = clamp01(0.5 - lat * 0.4);
         } else if (lat > 0.0) {
            face = 2;
            normU = clamp01(0.5 + fwd * 0.4);
         } else {
            face = 3;
            normU = clamp01(0.5 - fwd * 0.4);
         }

         Limb limb;
         if (headshot || relY > 0.833) {
            limb = Limb.HEAD;
         } else if (relY > 0.417) {
            limb = Limb.TORSO;
         } else {
            limb = lat > 0.0 ? Limb.RIGHT_LEG : Limb.LEFT_LEG;
         }
         float normV = switch (limb) {
            case HEAD -> clamp01(1.0 - (relY - 0.833) / 0.167);
            case TORSO, RIGHT_ARM, LEFT_ARM -> clamp01(1.0 - (relY - 0.417) / 0.416);
            default -> clamp01(1.0 - relY / 0.417);
         };
         createWound(victim, limb, face, normU, normV, DamageCategory.BULLET, severity, WoundShape.PUNCTURE);
         float thickness = victim.getBbWidth() * (limb == Limb.HEAD ? 0.6F : 1.0F);
         float needed = 4.0F + 6.0F * thickness;
         if (damage >= needed) {
            int exitFace = switch (face) {
               case 0 -> 1;
               case 1 -> 0;
               case 2 -> 3;
               default -> 2;
            };
            float exitU = clamp01(1.0 - normU + (victim.getRandom().nextFloat() - 0.5F) * 0.12F);
            float exitV = clamp01(normV + victim.getRandom().nextFloat() * 0.08F);
            float exitSev = Math.min(1.0F, severity * (1.3F + Math.min(0.5F, (damage - needed) / 20.0F)));
            createWound(victim, limb, exitFace, exitU, exitV, DamageCategory.BULLET, exitSev, WoundShape.CHOP);
         }
      }
   }

   private static float clamp01(double v) {
      return (float)Math.max(0.05, Math.min(0.95, v));
   }

   static void createWound(LivingEntity entity, Limb limb, int faceIndex, float normU, float normV, DamageCategory category, float severity) {
      createWound(entity, limb, faceIndex, normU, normV, category, severity, WoundShape.SLASH);
   }

   static void createWound(LivingEntity entity, Limb limb, int faceIndex, float normU, float normV, DamageCategory category, float severity, WoundShape shape) {
      FirstAidCompat.noteWound(entity, limb, normV, category);
      BloodHitHandler.ServerPlayerState state = serverStates.computeIfAbsent(entity.getUUID(), k -> new BloodHitHandler.ServerPlayerState());
      int woundId = state.nextId++ & 32767;
      long now = entity.level().getGameTime();
      int seed = (entity.getUUID().hashCode() ^ woundId * -1640531527) + (int)now;
      WoundRecord record = new WoundRecord(woundId, limb, faceIndex, normU, normV, category, severity, seed, shape);
      addWound(entity, record);
   }

   private static WoundShape weaponShape(DamageSource source) {
      Entity direct = source.getDirectEntity();
      Entity attacker = source.getEntity();
      if (direct instanceof AbstractArrow) {
         return WoundShape.PUNCTURE;
      }

      String msgId = source.getMsgId();
      if (msgId.equals("trident")) {
         return WoundShape.SLASH;
      }

      if (attacker instanceof LivingEntity living) {
         ItemStack weapon = living.getMainHandItem();
         if (weapon.getItem() instanceof AxeItem) {
            return WoundShape.CHOP;
         }

         if (weapon.getItem() instanceof SwordItem) {
            return WoundShape.SLASH;
         }

         if (weapon.getItem() instanceof TridentItem) {
            return WoundShape.SLASH;
         }
      }

      return WoundShape.SLASH;
   }

   private static void addWound(LivingEntity entity, WoundRecord record) {
      BloodHitHandler.ServerPlayerState state = serverStates.computeIfAbsent(entity.getUUID(), k -> new BloodHitHandler.ServerPlayerState());
      int cap = entity instanceof ServerPlayer ? BloodConfig.maxWoundsPlayer() : BloodConfig.maxWoundsMob();
      if (state.wounds.size() >= cap) {
         BloodHitHandler.ServerWound evicted = state.wounds.remove(0);
         BloodNetworking.sendToTracking(entity, WoundPacket.remove(entity.getUUID(), evicted.record.woundId()));
      }

      state.wounds.add(new BloodHitHandler.ServerWound(record, entity.level().getGameTime()));
      BloodNetworking.sendToTracking(entity, WoundPacket.add(entity.getUUID(), record));
   }

   static void clearEntity(LivingEntity entity) {
      UUID uuid = entity.getUUID();
      serverStates.remove(uuid);
      pendingWounds.remove(uuid);
      lastRegenState.remove(uuid);
      BloodNetworking.sendToTracking(entity, WoundPacket.clear(uuid));
   }

   private static void scheduleWoundFlow(LivingEntity entity, Limb fromLimb, int faceIndex, float normU, float normV, float severity) {
      long now = entity.level().getGameTime();
      int[] srcFace = Limb.FACE_UVS[fromLimb.index][faceIndex];
      int srcFaceW = srcFace[2];
      int srcFaceH = srcFace[3];
      long pixelsToBottom = (long)Math.ceil((1.0F - normV) * srcFaceH);
      long dripDelay = pixelsToBottom * 2L + 5L;
      List<BloodHitHandler.PendingWound> flows = pendingWounds.computeIfAbsent(entity.getUUID(), k -> new ArrayList<>());
      switch (fromLimb) {
         case HEAD:
            int[] destFace = Limb.FACE_UVS[Limb.TORSO.index][faceIndex];
            float destU = Math.min(1.0F, normU * srcFaceW / destFace[2]);
            flows.add(pendingWound(now + dripDelay, Limb.TORSO, faceIndex, destU, 0.05F, severity * 0.55F, entity));
            break;
         case TORSO:
            if (faceIndex == 0 || faceIndex == 1) {
               Limb nearLeg = normU < 0.5F ? Limb.RIGHT_LEG : Limb.LEFT_LEG;
               Limb farLeg = normU < 0.5F ? Limb.LEFT_LEG : Limb.RIGHT_LEG;
               float nearU = normU < 0.5F ? normU / 0.5F : (normU - 0.5F) / 0.5F;
               float farU = 1.0F - nearU;
               flows.add(pendingWound(now + dripDelay, nearLeg, faceIndex, nearU, 0.05F, severity * 0.45F, entity));
               flows.add(pendingWound(now + dripDelay + 16L, farLeg, faceIndex, farU, 0.05F, severity * 0.2F, entity));
            }

            if (faceIndex == 2) {
               flows.add(pendingWound(now + dripDelay, Limb.RIGHT_ARM, faceIndex, normU, 0.05F, severity * 0.15F, entity));
            }

            if (faceIndex == 3) {
               flows.add(pendingWound(now + dripDelay, Limb.LEFT_ARM, faceIndex, normU, 0.05F, severity * 0.15F, entity));
            }
            break;
         case RIGHT_ARM:
         case LEFT_ARM:
            flows.add(pendingWound(now + dripDelay, Limb.TORSO, faceIndex, normU, 0.05F, severity * 0.1F, entity));
      }
   }

   private static BloodHitHandler.PendingWound pendingWound(
      long fireAt, Limb limb, int faceIndex, float normU, float normV, float severity, LivingEntity entity
   ) {
      BloodHitHandler.ServerPlayerState state = serverStates.computeIfAbsent(entity.getUUID(), k -> new BloodHitHandler.ServerPlayerState());
      int woundId = state.nextId++ & 32767;
      long now = entity.level().getGameTime();
      int seed = (entity.getUUID().hashCode() ^ woundId * -1640531527) + (int)now;
      return new BloodHitHandler.PendingWound(
         fireAt, new WoundRecord(woundId, limb, faceIndex, normU, normV, DamageCategory.BLOOD, severity, seed, WoundShape.SLASH)
      );
   }

   static boolean isWoundableMob(LivingEntity e) {
      if (!BloodConfig.mobWounds()) {
         return false;
      }

      if (MobWoundProfiles.supports(e.getType())) {
         return true;
      }

      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
      if (id == null) {
         return false;
      }

      if (BloodConfig.universalMobBlood()) {
         return !BloodConfig.mobBloodBlacklist().contains(id.toString());
      }

      Set<String> extra = BloodConfig.extraWoundMobs();
      return !extra.isEmpty() && extra.contains(id.toString());
   }

   private static float scaleDamage(float damage, float maxHealth) {
      float frac = Math.min(1.0F, damage / maxHealth);
      float scaled = frac * frac * 5.0F + frac * 0.8F;
      return Math.max(0.04F, Math.min(1.0F, scaled));
   }

   private static float weaponMultiplier(DamageSource source) {
      String msgId = source.getMsgId();
      Entity direct = source.getDirectEntity();
      Entity attacker = source.getEntity();
      if (msgId.contains("explosion")) {
         return 2.5F;
      }

      if (msgId.equals("fall") || msgId.equals("flyIntoWall")) {
         return 0.5F;
      }

      if (msgId.equals("trident")) {
         return 1.5F;
      }

      if (direct instanceof AbstractArrow) {
         return 1.0F;
      }

      if (attacker instanceof LivingEntity living) {
         ItemStack weapon = living.getMainHandItem();
         if (weapon.getItem() instanceof AxeItem) {
            return 1.8F;
         }

         if (weapon.getItem() instanceof SwordItem) {
            return 1.2F;
         }

         if (weapon.getItem() instanceof TridentItem) {
            return 1.5F;
         }
      }

      return 1.0F;
   }

   private static boolean isFireDamage(DamageSource source) {
      return source.is(DamageTypeTags.IS_FIRE)
         || source.is(DamageTypeTags.IS_LIGHTNING)
         || source.is(DamageTypes.HOT_FLOOR)
         || source.is(DamageTypes.DRAGON_BREATH);
   }

   private static boolean isInternalDamage(DamageSource source) {
      return source.getDirectEntity() instanceof EvokerFangs
         ? false
         : source.is(DamageTypeTags.IS_DROWNING)
            || source.is(DamageTypeTags.IS_FREEZING)
            || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
            || source.is(DamageTypes.STARVE)
            || source.is(DamageTypes.MAGIC)
            || source.is(DamageTypes.INDIRECT_MAGIC)
            || source.is(DamageTypes.WITHER)
            || source.is(DamageTypes.SONIC_BOOM)
            || source.is(DamageTypes.IN_WALL)
            || source.is(DamageTypes.CRAMMING)
            || source.is(DamageTypes.DRY_OUT)
            || source.is(DamageTypes.OUTSIDE_BORDER)
            || source.is(DamageTypes.GENERIC_KILL)
            || source.is(DamageTypes.FELL_OUT_OF_WORLD);
   }

   private static Vec3 hitPoint(Entity origin, LivingEntity victim) {
      if (origin instanceof LivingEntity living) {
         Vec3 eye = living.getEyePosition();
         Vec3 end = eye.add(living.getLookAngle().scale(8.0));
         return (Vec3)victim.getBoundingBox().inflate(0.15).clip(eye, end).orElse(null);
      } else {
         return null;
      }
   }

   private static double hitRelativeHeight(Entity origin, LivingEntity victim) {
      if (origin == null) {
         return 0.5;
      }

      double hitY;
      if (origin instanceof LivingEntity living) {
         Vec3 eye = living.getEyePosition();
         Vec3 end = eye.add(living.getLookAngle().scale(8.0));
         Optional<Vec3> clip = victim.getBoundingBox().inflate(0.15).clip(eye, end);
         hitY = clip.isPresent() ? clip.get().y : living.getEyeY();
      } else {
         hitY = origin.getEyeY();
      }

      return Math.max(0.0, Math.min(1.0, (hitY - victim.getY()) / victim.getBbHeight()));
   }

   private static Limb determineLimb(Entity origin, LivingEntity victim, double relY) {
      if (origin == null) {
         return Limb.TORSO;
      }

      boolean right = isFromRight(origin, victim);
      if (relY > 0.833) {
         return Limb.HEAD;
      }

      if (relY > 0.417) {
         Vec3 toOrigin = new Vec3(origin.getX() - victim.getX(), 0.0, origin.getZ() - victim.getZ());
         double dist2D = Math.sqrt(toOrigin.x * toOrigin.x + toOrigin.z * toOrigin.z);
         if (dist2D > 0.5) {
            double facingX = -Math.sin(Math.toRadians(victim.yBodyRot));
            double facingZ = Math.cos(Math.toRadians(victim.yBodyRot));
            double dot = (toOrigin.x * facingX + toOrigin.z * facingZ) / dist2D;
            if (dot < 0.5) {
               return right ? Limb.RIGHT_ARM : Limb.LEFT_ARM;
            }
         }

         return Limb.TORSO;
      } else {
         return right ? Limb.RIGHT_LEG : Limb.LEFT_LEG;
      }
   }

   private static boolean isFromRight(Entity origin, LivingEntity victim) {
      double yawRad = Math.toRadians(victim.yBodyRot);
      double rightX = -Math.cos(yawRad);
      double rightZ = -Math.sin(yawRad);
      return (origin.getX() - victim.getX()) * rightX + (origin.getZ() - victim.getZ()) * rightZ > 0.0;
   }

   private record PendingWound(long fireAt, WoundRecord wound) {
   }

   private static class ServerPlayerState {
      final List<BloodHitHandler.ServerWound> wounds = new ArrayList<>();
      int nextId = 0;
      float poisonAmount = 0.0F;
   }

   private static class ServerWound {
      WoundRecord record;
      float severity;
      boolean isDry;
      long createdTick;
      long dryTick = -1L;

      ServerWound(WoundRecord r, long now) {
         this.record = r;
         this.severity = r.severity();
         this.createdTick = now;
      }
   }
}
