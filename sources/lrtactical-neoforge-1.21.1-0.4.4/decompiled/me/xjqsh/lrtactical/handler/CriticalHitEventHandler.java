package me.xjqsh.lrtactical.handler;

import me.xjqsh.lrtactical.init.ModEnchantment;
import me.xjqsh.lrtactical.util.VectorUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

@EventBusSubscriber(modid = "lrtactical", bus = Bus.GAME)
public class CriticalHitEventHandler {
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onCriticalHit(CriticalHitEvent event) {
      Player player = event.getEntity();
      int level = player.getMainHandItem()
         .getEnchantmentLevel(player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ModEnchantment.BACKSTAB));
      if (level > 0) {
         Entity target = event.getTarget();
         Vec3 origin = player.getEyePosition();
         Vec3 positionVector = target.position().add(0.0, target.getBbHeight() / 2.0F, 0.0).subtract(origin);
         positionVector = new Vec3(positionVector.x, 0.0, positionVector.z).normalize();
         Vec3 targetForward = target.getForward();
         double angle = VectorUtil.angleBetween(positionVector, targetForward);
         if (angle <= 45.0) {
            event.setCriticalHit(true);
            event.setDamageMultiplier(event.getVanillaMultiplier() + level * 0.25F);
         }
      }
   }
}
