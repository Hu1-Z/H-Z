package dev.fieldmed;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Kit extends SavedData {
   private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "fieldmed");
   public static final Supplier<MenuType<KitMenu>> MENU = MENUS.register("kit", () -> new MenuType(KitMenu::new, FeatureFlags.VANILLA_SET));
   private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "fieldmed");
   public static final Supplier<EntityType<Remains>> BAG = ENTITIES.register(
      "bag", () -> Builder.of(Remains::new, MobCategory.MISC).sized(0.65F, 0.42F).clientTrackingRange(6).updateInterval(3).build("fieldmed:bag")
   );
   public static final Supplier<EntityType<Remains>> BODY = ENTITIES.register(
      "body", () -> Builder.of(Remains::new, MobCategory.MISC).sized(0.68F, 0.38F).clientTrackingRange(6).updateInterval(2).build("fieldmed:body")
   );
   public static BooleanSupplier localMode = () -> false;
   private static final ThreadLocal<ItemEntity> manual = new ThreadLocal<>();
   private boolean survival;
   int minutes = 30;

   static Kit get(ServerLevel var0) {
      return (Kit)var0.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(Kit::new, Kit::read), "fieldmed_kit");
   }

   private static Kit read(CompoundTag var0, Provider var1) {
      Kit var2 = new Kit();
      var2.survival = var0.getBoolean("survival");
      var2.minutes = Math.clamp((long)var0.getInt("minutes"), 1, 10080);
      return var2;
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      var1.putBoolean("survival", this.survival);
      var1.putInt("minutes", this.minutes);
      return var1;
   }

   public static boolean active(Player var0) {
      if (!(var0 instanceof ServerPlayer var1)) {
         return var0.level().isClientSide && localMode.getAsBoolean();
      } else {
         GameType var2 = var1.gameMode.getGameModeForPlayer();
         return var2 == GameType.ADVENTURE || var2 == GameType.SURVIVAL && get(var1.serverLevel()).survival;
      }
   }

   static void register(IEventBus var0) {
      MENUS.register(var0);
      ENTITIES.register(var0);
      NeoForge.EVENT_BUS.addListener(Kit::tick);
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent.Hands var0x) -> {
         LivingEntity var2;
         if ((var2 = var0x.getEntity()) instanceof ServerPlayer) {
            ServerPlayer var1 = (ServerPlayer)var2;
            if (active(var1) && Pockets.gun(var0x.getItemSwappedToOffHand())) {
               var0x.setCanceled(true);
            }
         }
      });
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Kit::drops);
      NeoForge.EVENT_BUS
         .addListener(
            (net.neoforged.neoforge.event.RegisterCommandsEvent var0x) -> {
               LiteralArgumentBuilder var1 = (LiteralArgumentBuilder)Commands.literal("fieldkit").requires(var0xx -> var0xx.hasPermission(2));

               boolean[] var5;
               for (boolean var2 : var5 = new boolean[]{true, false}) {
                  var1.then(
                     Commands.literal(var2 ? "on" : "off")
                        .executes(
                           var1x -> {
                              Kit var2x = get(((CommandSourceStack)var1x.getSource()).getLevel());
                              var2x.survival = var2;
                              var2x.setDirty();
                              ((CommandSourceStack)var1x.getSource())
                                 .sendSuccess(() -> Component.literal("Полевой инвентарь в выживании " + (var2 ? "включён" : "отключён")), true);
                              return 1;
                           }
                        )
                  );
               }

               var1.then(Commands.literal("panel").executes(var0xx -> {
                  ServerPlayer var1x = ((CommandSourceStack)var0xx.getSource()).getPlayerOrException();
                  CompoundTag var2x = new CompoundTag();
                  Kit var3 = get(var1x.serverLevel());
                  var2x.putInt("bagMinutes", var3.minutes);
                  var2x.putBoolean("survival", var3.survival);
                  PacketDistributor.sendToPlayer(var1x, new HealthNetwork.Update(var2x), new CustomPacketPayload[0]);
                  return 1;
               }));
               var0x.getDispatcher().register(var1);
            }
         );
   }

   private static void tick(Post var0) {
      Player var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (var1.isAlive() && active(var1)) {
            Inventory var3 = var1.getInventory();

            for (int var4 = 2; var4 <= 40; var4++) {
               if (var4 < 36 || var4 >= 40) {
                  ItemStack var5 = var3.getItem(var4);
                  if (!var5.isEmpty() && !Pockets.allows(var4, var5) && Pockets.gun(var5)) {
                     var3.setItem(var4, ItemStack.EMPTY);
                     Pockets.collect(var1, var5);
                     if (!var5.isEmpty()) {
                        var1.drop(var5, false);
                     }
                  }
               }
            }

            return;
         }
      }
   }

   public static Entity target(Player var0, boolean var1) {
      Vec3 var2 = var0.getEyePosition();
      Vec3 var3 = var2.add(var0.getLookAngle().scale(4.0));
      HitResult var4 = var0.pick(4.0, 1.0F, false);
      if (var4.getType() == Type.BLOCK) {
         var3 = var4.getLocation();
      }

      Entity var5 = null;
      double var6 = var2.distanceToSqr(var3);

      for (Entity var8 : var0.level().getEntities(var0, var0.getBoundingBox().expandTowards(var3.subtract(var2)).inflate(0.4))) {
         if (var8.isAlive() && (var8 instanceof Remains var10 && !var10.body() || var1 && var8 instanceof ItemEntity)) {
            AABB var11 = var8.getBoundingBox().inflate(0.15);
            Vec3 var12 = var11.contains(var2) ? var2 : (Vec3)var11.clip(var2, var3).orElse(null);
            if (var12 != null && var12.distanceToSqr(var2) <= var6) {
               var5 = var8;
               var6 = var12.distanceToSqr(var2);
            }
         }
      }

      return var5;
   }

   public static boolean canTouch(Player var0, ItemEntity var1) {
      return !active(var0) || manual.get() == var1;
   }

   static void request(ServerPlayer var0, CompoundTag var1) {
      String var2 = var1.getString("op");
      if (var2.equals("settings") && var0.hasPermissions(2)) {
         Kit var10 = get(var0.serverLevel());
         var10.minutes = Math.clamp((long)var1.getInt("minutes"), 1, 10080);
         var10.survival = var1.getBoolean("survival");
         var10.setDirty();
         var0.sendSystemMessage(Component.literal("Настройки сохранены. Срок хранения мешков — " + var10.minutes + " мин."));
      } else if (var0.isAlive() && !var0.isSpectator() && !var0.isCreative()) {
         boolean var3 = active(var0);
         if (var2.equals("open") && var3 && var0.containerMenu == var0.inventoryMenu) {
            open(var0, null);
         }

         if (var2.equals("pack") && var3 && Pockets.FP) {
            FractureGear.open(var0);
         }

         if (var2.equals("take") && var0.containerMenu == var0.inventoryMenu) {
            Entity var4 = target(var0, var3);
            if (var4 != null && var1.getInt("target") == var4.getId()) {
               if (var4 instanceof Remains var5) {
                  open(var0, var5);
               }

               if (var4 instanceof ItemEntity var6 && var3) {
                  manual.set(var6);

                  try {
                     var6.playerTouch(var0);
                  } finally {
                     manual.remove();
                  }
               }
            }
         }
      }
   }

   static void open(ServerPlayer var0, Remains var1) {
      var0.openMenu(new SimpleMenuProvider((var1x, var2, var3) -> new KitMenu(var1x, var2, var1), Component.literal(var1 == null ? "Инвентарь" : "Трофеи")));
   }

   private static void drops(LivingDropsEvent var0) {
      LivingEntity var2;
      if ((var2 = var0.getEntity()) instanceof ServerPlayer) {
         ServerPlayer var1 = (ServerPlayer)var2;
         if (active(var1)) {
            ServerLevel var3 = var1.serverLevel();
            Remains var4 = new Remains(BODY.get(), var3);
            var4.fall(var1);
            var3.addFreshEntity(var4);
            if (var0.getDrops().isEmpty()) {
               return;
            }

            Remains var5 = new Remains(BAG.get(), var3);
            var5.moveTo(var1.getX(), var1.getY() + 0.1, var1.getZ(), var1.getYRot(), 0.0F);
            var5.born = var3.getGameTime();
            int var6 = 0;
            ArrayList var7 = new ArrayList();

            for (ItemEntity var8 : var0.getDrops()) {
               if (var6 == 108) {
                  break;
               }

               if (!var8.getItem().isEmpty()) {
                  var5.inventory.setItem(var6++, var8.getItem().copy());
                  var7.add(var8);
               }
            }

            if (var6 > 0 && var3.addFreshEntity(var5)) {
               var0.getDrops().removeAll(var7);
            }

            return;
         }
      }
   }
}
