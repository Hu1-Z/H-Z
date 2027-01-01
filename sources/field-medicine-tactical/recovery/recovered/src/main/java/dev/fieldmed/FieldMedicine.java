package dev.fieldmed;

import com.tacz.guns.entity.EntityKineticBullet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import me.xjqsh.lrtactical.entity.GrenadeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod("fieldmed")
public final class FieldMedicine {
   public static final String ID = "fieldmed";
   public static Predicate<Player> clientSprintBlocked = var0 -> false;
   private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "fieldmed");
   private static final Supplier<AttachmentType<HealthState>> HEALTH = ATTACHMENTS.register(
      "health", () -> AttachmentType.serializable(HealthState::new).build()
   );

   public FieldMedicine(IEventBus var1, ModContainer var2) {
      Kit.register(var1);
      HZCreativeTab.register(var1);
      ATTACHMENTS.register(var1);
      ThermalItems.register(var1);
      StoveBlock.register(var1);
      var1.addListener(HealthNetwork::register);
      var2.registerConfig(Type.SERVER, HealthConfig.SPEC, "field-medicine-server.toml");
      IEventBus var3 = NeoForge.EVENT_BUS;
      var3.addListener(EventPriority.LOWEST, FieldMedicine::beforeDamage);
      var3.addListener(FieldMedicine::afterDamage);
      var3.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent var0) -> {
         LivingEntity var2x;
         if ((var2x = var0.getEntity()) instanceof ServerPlayer) {
            ServerPlayer var1x = (ServerPlayer)var2x;
            if (state(var1x).frostTicks > 0 && (var0.getSource().is(DamageTypes.MAGIC) || var0.getSource().is(DamageTypes.WITHER))) {
               var0.setCanceled(true);
            }
         }
      });
      var3.addListener(InjectionEffects::beforeTick);
      var3.addListener(FieldMedicine::tick);
      var3.addListener(FieldMedicine::login);
      var3.addListener(FieldMedicine::respawn);
      var3.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone var0) -> {
         Player var2x;
         if (var0.isWasDeath() && (var2x = var0.getEntity()) instanceof ServerPlayer) {
            ServerPlayer var1x = (ServerPlayer)var2x;
            Player var4;
            if ((var4 = var0.getOriginal()) instanceof ServerPlayer) {
               ServerPlayer var3x = (ServerPlayer)var4;
               state(var1x).expanded = state(var3x).expanded;
               state(var1x).temperature.enabled = state(var3x).temperature.enabled;
            }
         }
      });
      var3.addListener(FieldMedicine::dimension);
      var3.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent var0) -> {
         Player var2x;
         if ((var2x = var0.getEntity()) instanceof ServerPlayer) {
            ServerPlayer var1x = (ServerPlayer)var2x;
            HealingScene.cancel(var1x);
         }
      });
      var3.addListener(HealingScene::discardOrphan);
      var3.addListener((net.neoforged.neoforge.event.entity.player.AttackEntityEvent var0) -> {
         if (HealingScene.isActor(var0.getTarget())) {
            var0.setCanceled(true);
         }
      });
      var3.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract var0) -> {
         if (HealingScene.isActor(var0.getTarget())) {
            var0.setCanceled(true);
         }
      });
      var3.addListener(Medicine::finished);
   }

   public static ResourceLocation id(String var0) {
      return ResourceLocation.fromNamespaceAndPath("fieldmed", var0);
   }

   static HealthState state(ServerPlayer var0) {
      return (HealthState)var0.getData(HEALTH);
   }

   private static boolean enabled(ServerPlayer var0) {
      return var0.isAlive() && !var0.isCreative() && !var0.isSpectator();
   }

   public static boolean sprintBlocked(Player var0) {
      return var0 instanceof ServerPlayer var1 ? enabled(var1) && state(var1).sprintBlocked() : clientSprintBlocked.test(var0);
   }

   private static boolean localized(DamageSource var0) {
      return !var0.is(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
         net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("hzundead","raid_bomb_close"))) && !var0.is(DamageTypes.FELL_OUT_OF_WORLD) && !var0.is(DamageTypes.GENERIC_KILL) && !var0.is(DamageTypes.STARVE) && !var0.is(DamageTypes.DROWN);
   }

   private static void beforeDamage(Pre var0) {
      LivingEntity var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (enabled(var1) && localized(var0.getSource())) {
            float var3 = var0.getNewDamage() * GunImpact.helmetMultiplier(var1, var0.getSource().getDirectEntity());
            var0.setNewDamage(var3);
            float var4 = Math.min(var1.getAbsorptionAmount(), var3);
            if (var3 > var4) {
               var0.setNewDamage(var4 + (var3 - var4) * ((Double)HealthConfig.HEALTH_FACTOR.get()).floatValue());
            }

            return;
         }
      }
   }

   private static void afterDamage(Post var0) {
      LivingEntity var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (enabled(var1) && !(var0.getNewDamage() <= 0.0F)) {
            DamageSource var3 = var0.getSource();
            if (!localized(var3)) {
               return;
            }

            float var4 = var0.getNewDamage() / ((Double)HealthConfig.HEALTH_FACTOR.get()).floatValue();
            if (var3.getDirectEntity() instanceof GrenadeEntity) {
               var4 *= 1.5F;
            }

            if (GunImpact.collect(var1, var3.getDirectEntity(), var4)) {
               return;
            }

            if (var3.is(DamageTypeTags.IS_FALL)) {
               wound(var1, BodyPart.LEFT_LEG, var4 / 2.0F, false);
               wound(var1, BodyPart.RIGHT_LEG, var4 / 2.0F, false);
               HealthNetwork.sync(var1, false);
            } else {
               Entity var6;
               if ((var6 = var3.getDirectEntity()) instanceof EntityKineticBullet) {
                  EntityKineticBullet var5 = (EntityKineticBullet)var6;
                  Vec3 var7 = var5.position();
                  Vec3 var8 = var7.add(var5.getDeltaMovement());
                  impact(var1, GunImpact.locate(var1, var7, var8, false), var4, true);
               } else {
                  impact(var1, environmentalPart(var1, var3), var4, false);
               }
            }

            return;
         }
      }
   }

   static void impact(ServerPlayer var0, BodyPart var1, float var2, boolean var3) {
      if (!var1.extra() || state(var0).visible(var1)) {
         wound(var0, var1, var2, var3);
      }

      HealthNetwork.sync(var0, false);
   }

   private static BodyPart environmentalPart(ServerPlayer var0, DamageSource var1) {
      if (!var1.is(DamageTypes.IN_WALL) && !var1.is(DamageTypes.FALLING_ANVIL)) {
         Entity var3;
         if ((var3 = var1.getDirectEntity()) instanceof Projectile) {
            Projectile var2 = (Projectile)var3;
            return GunImpact.locate(var0, var2.position(), var2.position().add(var2.getDeltaMovement()), false);
         } else {
            int var4 = var0.getRandom().nextInt(12);
            return var4 < 7 ? BodyPart.CHEST : (var4 == 7 ? BodyPart.HEAD : BodyPart.ALL[var4 - 6]);
         }
      } else {
         return BodyPart.HEAD;
      }
   }

   static void wound(ServerPlayer var0, BodyPart var1, float var2, boolean var3) {
      if (enabled(var0) && Float.isFinite(var2) && !(var2 <= 0.0F)) {
         if (!(var0.getRandom().nextDouble() >= (var3 ? (Double)HealthConfig.BULLET_CHANCE.get() : (Double)HealthConfig.OTHER_CHANCE.get()))) {
            HealthState var4 = state(var0);
            var2 *= ((Double)HealthConfig.LIMB_FACTOR.get()).floatValue();
            if (var4.grade(var1) == BodyPart.Grade.GREY) {
               spreadDamage(var0, var4, var2);
            } else {
               applyWound(var0, var4, var1, var2);
               if (var4.expanded) {
                  BodyPart var5 = switch (var1) {
                     case CHEST -> BodyPart.GROIN;
                     default -> null;
                     case LEFT_LEG -> BodyPart.LEFT_TOE;
                     case RIGHT_LEG -> BodyPart.RIGHT_TOE;
                  };
                  if (var5 != null) {
                     applyWound(var0, var4, var5, var2);
                  }
               }
            }
         }
      }
   }

   private static void spreadDamage(ServerPlayer var0, HealthState var1, float var2) {
      ArrayList<BodyPart> var3 = new ArrayList<>();

      for (BodyPart var4 : BodyPart.ALL) {
         if (var1.visible(var4) && var1.grade(var4) != BodyPart.Grade.GREY) {
            var3.add(var4);
         }
      }

      var3.sort(Comparator.comparingDouble(var1x -> (double)var1.hp[var1x.ordinal()]));
      int var8 = var3.size();

      for (BodyPart var9 : var3) {
         float var11 = Math.min(var1.hp[var9.ordinal()], var2 / (float)var8);
         applyWound(var0, var1, var9, var11);
         var2 -= var11;
         var8--;
      }
   }

   private static void applyWound(ServerPlayer var0, HealthState var1, BodyPart var2, float var3) {
      BodyPart.Grade var4 = var1.grade(var2);
      var1.setHp(var2, var1.hp[var2.ordinal()] - var3);
      boolean var5 = var2 == BodyPart.GROIN && var4 != BodyPart.Grade.GREY && !var1.veinBleed;
      if (var5) {
         var1.veinBleed = true;
         HealthNetwork.veinWarning(var0);
      }

      onDisabled(var0, var1, var2, var4, var5);
   }

   static void frost(ServerPlayer var0) {
      HealthState var1 = state(var0);
      if (var1.expanded && var1.frostTicks <= 0 && var0.isAlive() && !var0.isSpectator()) {
         var1.frostTicks = 60;
         HealthNetwork.sync(var0, true);
         BuiltInRegistries.MOB_EFFECT
            .holders()
            .filter(var0x -> var0x.key().location().getNamespace().equals("minecraft"))
            .forEach(var1x -> var0.addEffect(new MobEffectInstance(var1x, 60, 255)));
      }
   }

   private static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post var0) {
      Player var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         HealingScene.tick(var1);
         HealthState var3 = state(var1);
         if (var3.frostTicks > 0) {
            if (--var3.frostTicks == 0) {
               HealthNetwork.sync(var1, false);
               if (var1.isAlive()) {
                  var1.kill();
               }
            }
         } else if (enabled(var1)) {
            HealthEffects.tick(var1, var3);
            if (var1.tickCount % 5 == 0) {
               HealthNetwork.sync(var1, false);
            }
         }
      }
   }

   private static void login(PlayerLoggedInEvent var0) {
      refresh(var0.getEntity());
   }

   private static void respawn(PlayerRespawnEvent var0) {
      refresh(var0.getEntity());
   }

   private static void dimension(PlayerChangedDimensionEvent var0) {
      Player var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         HealingScene.cancel(var1);
      }

      refresh(var0.getEntity());
   }

   private static void refresh(Player var0) {
      if (var0 instanceof ServerPlayer var1) {
         HealthEffects.updateMaxHealth(var1, state(var1));
         HealthNetwork.sync(var1, true);
      }
   }

   static void drainPart(ServerPlayer var0, HealthState var1, BodyPart var2) {
      BodyPart.Grade var3 = var1.grade(var2);
      var1.setHp(var2, var1.hp[var2.ordinal()] - 1.0F);
      onDisabled(var0, var1, var2, var3, false);
   }

   private static void onDisabled(ServerPlayer var0, HealthState var1, BodyPart var2, BodyPart.Grade var3, boolean var4) {
      if (var3 != BodyPart.Grade.GREY && var1.grade(var2) == BodyPart.Grade.GREY) {
         HealthEffects.updateMaxHealth(var0, var1);
         if (var2 == BodyPart.GROIN) {
            var1.faint = Math.max(var1.faint, (Integer)HealthConfig.FAINT_DURATION.get());
            if (var4) {
               var0.displayClientMessage(Component.translatable("fieldmed.warning.groin"), true);
            } else {
               title(var0, "fieldmed.warning.groin", ChatFormatting.RED);
            }
         }

         if (var2.toe()) {
            HealthNetwork.toeFlash(var0);
         }

         if (var2 == BodyPart.CHEST) {
            HealthNetwork.chestSound(var0);
         }
      }
   }

   private static void title(ServerPlayer var0, String var1, ChatFormatting var2) {
      var0.connection.send(new ClientboundSetTitlesAnimationPacket(4, 65, 12));
      var0.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(var1).withStyle(var2)));
   }

   static void tickHands(ServerPlayer var0, HealthState var1) {
      for (BodyPart var2 : BodyPart.ARMS) {
         int var6 = var2 == BodyPart.LEFT_ARM ? 0 : 1;
         if (var1.grade(var2) != BodyPart.Grade.GREY) {
            var1.handTicks[var6] = 0;
         } else if (!var1.cure && var1.limbMedicine <= 0 && ++var1.handTicks[var6] >= (Integer)HealthConfig.DROP_STEP.get()) {
            var1.handTicks[var6] = 0;
            if (!(var0.getRandom().nextDouble() >= (Double)HealthConfig.DROP_CHANCE.get())) {
               boolean var7 = var0.getMainArm() == HumanoidArm.LEFT == (var2 == BodyPart.LEFT_ARM);
               InteractionHand var8 = var7 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
               ItemStack var9 = var0.getItemInHand(var8);
               if (!var9.isEmpty()) {
                  ItemEntity var10 = var0.drop(var9.copy(), false, true);
                  if (var10 != null) {
                     var10.setPickUpDelay(40);
                     if (var0.isUsingItem() && var0.getUsedItemHand() == var8) {
                        var0.stopUsingItem();
                     }

                     var0.setItemInHand(var8, ItemStack.EMPTY);
                  }
               }
            }
         }
      }
   }
}
