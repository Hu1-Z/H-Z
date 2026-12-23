package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1", value = Dist.CLIENT)
public class BloodWritingHandler {
   private static int cooldown = 0;

   @SubscribeEvent
   public static void onClientTick(Post event) {
      if (BloodVisuals.bloodWriting()) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (level == null || mc.player == null || mc.isPaused()) {
            cooldown = 0;
         } else if (!mc.player.isShiftKeyDown() || !mc.options.keyAttack.isDown()) {
            cooldown = 0;
         } else if (ClientEventHandler.isMeleeWeapon(mc.player.getMainHandItem())) {
            if (WoundStore.isWeaponBloody(mc.player.getUUID(), level.getGameTime())) {
               if (cooldown-- <= 0) {
                  cooldown = 2;
                  if (mc.hitResult instanceof BlockHitResult bhr && bhr.getType() == Type.BLOCK) {
                     Vec3 dir = mc.player.getViewVector(1.0F);
                     BloodDecalManager.spawnWriteMark(level, bhr, dir, WoundStore.bloodyWeaponColor(mc.player.getUUID()));
                  }
               }
            }
         }
      }
   }
}
