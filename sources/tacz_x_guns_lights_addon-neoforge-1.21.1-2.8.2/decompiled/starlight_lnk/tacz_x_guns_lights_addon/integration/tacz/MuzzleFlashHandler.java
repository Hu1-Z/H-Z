package starlight_lnk.tacz_x_guns_lights_addon.integration.tacz;

import com.mojang.logging.LogUtils;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.slf4j.Logger;
import starlight_lnk.tacz_x_guns_lights_addon.Config;
import starlight_lnk.tacz_x_guns_lights_addon.api.GunsLightsAPI;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightColor;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightSourceType;

@EventBusSubscriber(modid = "tacz_x_guns_lights_addon", value = Dist.CLIENT)
public final class MuzzleFlashHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final double MUZZLE_OFFSET = 0.8;

   private MuzzleFlashHandler() {
   }

   @SubscribeEvent
   public static void onGunFire(GunFireEvent event) {
      if (event.getLogicalSide().isClient()) {
         if ((Boolean)Config.MUZZLE_FLASH_ENABLED.get()) {
            if (GunsLightsAPI.isReady()) {
               ItemStack gunStack = event.getGunItemStack();
               if (!isBlacklisted(gunStack)) {
                  LivingEntity shooter = event.getShooter();
                  if (shooter != null) {
                     Vec3 eye = shooter.getEyePosition();
                     Vec3 look = shooter.getLookAngle();
                     Vec3 muzzle = eye.add(look.scale(0.8));
                     boolean hasMuzzleDevice = MuzzleAttachmentUtil.hasMuzzleDevice(gunStack);
                     int level = hasMuzzleDevice
                        ? Config.applyMuzzleDevicePercent((Integer)Config.MUZZLE_LIGHT_LEVEL.get())
                        : (Integer)Config.MUZZLE_LIGHT_LEVEL.get();
                     if (level > 0) {
                        int ttl = (Integer)Config.MUZZLE_FLASH_DURATION_TICKS.get();
                        GunsLightsAPI.builder()
                           .type(LightSourceType.MUZZLE_FLASH)
                           .at(muzzle)
                           .level(level)
                           .color(LightColor.ORANGE)
                           .duration(ttl)
                           .attachedTo(shooter.getId())
                           .spawn();
                        LOGGER.debug(
                           "[GunLights] muzzle flash shooter={} pos={} level={} ttl={} hasMuzzleDevice={}",
                           new Object[]{shooter.getUUID(), muzzle, level, ttl, hasMuzzleDevice}
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static void clearAll() {
   }

   private static boolean isBlacklisted(ItemStack gunStack) {
      if (gunStack.getItem() instanceof IGun igun) {
         ResourceLocation gunId = igun.getGunId(gunStack);
         return Config.isMuzzleFlashBlacklisted(gunId);
      } else {
         return false;
      }
   }
}
