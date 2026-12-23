package frontline.combat.fcp.compat.vpb;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;

public final class VpbIntegration {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String VPB_MODID = "pointblank";
   private static boolean loaded;
   private static final float GUN_PEN = 7.0F;
   private static final float HEAVY_GUN_PEN = 16.0F;
   private static final Set<String> HEAVY_GUNS = Set.of("dshkq", "m2q", "gm6lynx", "hissniper", "cs_6p62", "whizzbangq");
   private static final Map<Class<?>, Boolean> GUN_CLASSES = new ConcurrentHashMap<>();

   private VpbIntegration() {
   }

   public static boolean isVpbLoaded() {
      return loaded;
   }

   public static float gunHitPenetration(DamageSource source) {
      if (loaded && source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof LivingEntity shooter) {
         ItemStack held = shooter.getMainHandItem();
         if (!held.isEmpty() && isGunItem(held.getItem().getClass())) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(held.getItem());
            return id != null && HEAVY_GUNS.contains(id.getPath()) ? 16.0F : 7.0F;
         } else {
            return -1.0F;
         }
      } else {
         return -1.0F;
      }
   }

   private static boolean isGunItem(Class<?> cls) {
      return GUN_CLASSES.computeIfAbsent(cls, c -> {
         for (Class<?> k = (Class<?>)c; k != null; k = k.getSuperclass()) {
            if (k.getName().equals("com.vicmatskiv.pointblank.item.GunItem")) {
               return true;
            }
         }

         return false;
      });
   }

   @EventBusSubscriber(modid = "fcp")
   public static final class ForgeBus {
      private ForgeBus() {
      }

      @SubscribeEvent
      public static void onServerAboutToStart(ServerAboutToStartEvent event) {
         VpbIntegrationConfig.load();
      }

      @SubscribeEvent
      public static void onRegisterCommands(RegisterCommandsEvent event) {
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("fcpvpb").requires(src -> src.hasPermission(2)))
                  .then(
                     Commands.literal("reload")
                        .executes(
                           ctx -> {
                              VpbIntegrationConfig.load();
                              VpbIntegrationConfig cfg = VpbIntegrationConfig.get();
                              ((CommandSourceStack)ctx.getSource())
                                 .sendSuccess(
                                    () -> Component.literal(
                                       "[FCP/VPB] Reloaded: "
                                          + cfg.projectileWarheads.size()
                                          + " warhead mapping(s), "
                                          + cfg.muzzleSmokeProjectiles.size()
                                          + " muzzle-smoke projectile(s)."
                                    ),
                                    true
                                 );
                              return 1;
                           }
                        )
                  )
            );
      }
   }

   @EventBusSubscriber(modid = "fcp", bus = Bus.MOD)
   public static final class ModBus {
      private ModBus() {
      }

      @SubscribeEvent
      public static void onCommonSetup(FMLCommonSetupEvent event) {
         VpbIntegration.loaded = ModList.get().isLoaded("pointblank");
         VpbIntegrationConfig.load();
         if (VpbIntegration.loaded) {
            VpbIntegration.LOGGER.info("[FCP/VPB] Point Blank detected - explosion replacement and muzzle smoke active.");
         } else {
            VpbIntegration.LOGGER.info("[FCP/VPB] Point Blank not installed - integration idle (FCP runs normally).");
         }
      }
   }
}
