package me.xjqsh.lrtactical.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.client.input.InteractKey;
import com.tacz.guns.config.util.InteractKeyConfigRead;
import com.tacz.guns.util.InputExtraCheck;
import me.xjqsh.lrtactical.api.item.IMeleeWeapon;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Post;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public class LrInteractKey {
   @SubscribeEvent
   public static void onInteractKeyPress(Key event) {
      if (InputExtraCheck.isInGame()
         && event.getAction() == 1
         && InteractKey.INTERACT_KEY.isActiveAndMatches(InputConstants.getKey(event.getKey(), event.getScanCode()))) {
         doInteractLogic();
      }
   }

   @SubscribeEvent
   public static void onInteractMousePress(Post event) {
      if (InputExtraCheck.isInGame() && event.getAction() == 1 && InteractKey.INTERACT_KEY.isActiveAndMatches(Type.MOUSE.getOrCreate(event.getButton()))) {
         doInteractLogic();
      }
   }

   private static void doInteractLogic() {
      Minecraft mc = Minecraft.getInstance();
      if (!InteractKey.sharesUseBinding(mc.options.keyUse) && canInteract(mc)) {
         mc.startUseItem();
      }
   }

   public static boolean handlesBinding(Minecraft mc, KeyMapping binding) {
      return InteractKey.sharesUseBinding(binding) && canInteract(mc);
   }

   private static boolean canInteract(Minecraft mc) {
      LocalPlayer player = mc.player;
      if (player != null && !player.isSpectator() && player.getMainHandItem().getItem() instanceof IMeleeWeapon) {
         HitResult hit = mc.hitResult;
         return hit instanceof BlockHitResult blockHit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
            ? InteractKeyConfigRead.canInteractBlock(player.level().getBlockState(blockHit.getBlockPos()))
            : hit instanceof EntityHitResult entityHit && InteractKeyConfigRead.canInteractEntity(entityHit.getEntity());
      } else {
         return false;
      }
   }
}
