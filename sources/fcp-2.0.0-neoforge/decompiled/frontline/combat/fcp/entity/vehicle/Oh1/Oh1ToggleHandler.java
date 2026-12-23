package frontline.combat.fcp.entity.vehicle.Oh1;

import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import frontline.combat.fcp.init.ModItems;
import frontline.combat.fcp.init.ModSounds;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import org.joml.Matrix4d;
import org.joml.Vector4d;

@EventBusSubscriber(modid = "fcp")
public final class Oh1ToggleHandler {
   private static final double REACH = 5.0;
   private static final double[] MIN_1 = new double[]{0.7447, 0.7955, -0.7083};
   private static final double[] MAX_1 = new double[]{1.1634, 1.5173, 0.8769};
   private static final double[] MIN_2 = new double[]{-1.1634, 0.7955, -0.7083};
   private static final double[] MAX_2 = new double[]{-0.7447, 1.5173, 0.8769};

   private Oh1ToggleHandler() {
   }

   @SubscribeEvent
   public static void onInteract(EntityInteractSpecific event) {
      Player player = event.getEntity();
      ItemStack stack = event.getItemStack();
      if (!stack.isEmpty() && stack.getItem() == ModItems.SPRAY.get()) {
         if (event.getTarget() instanceof Oh1Entity heli) {
            Oh1Entity var15 = heli;
            Vec3 eye = player.getEyePosition(1.0F);
            Vec3 end = eye.add(player.getViewVector(1.0F).scale(5.0));
            Matrix4d transform = VehicleVecUtils.getVehicleYOffsetTransform(var15, 1.0F);
            double root = var15.getRotateOffsetHeight();
            AABB box1 = toWorldBox(MIN_1, MAX_1, transform, root);
            AABB box2 = toWorldBox(MIN_2, MAX_2, transform, root);
            Optional hit1 = box1.clip(eye, end);
            Optional hit2 = box2.clip(eye, end);
            Runnable toggle;
            if (!hit1.isPresent() || !hit2.isEmpty() && !(((Vec3)hit1.get()).distanceToSqr(eye) <= ((Vec3)hit2.get()).distanceToSqr(eye))) {
               if (!hit2.isPresent()) {
                  return;
               }

               toggle = heli::toggleToggle2;
            } else {
               toggle = heli::toggleToggle1;
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (!player.level().isClientSide()) {
               toggle.run();
               player.level().playSound(null, heli.blockPosition(), (SoundEvent)ModSounds.SPRAY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            player.swing(event.getHand());
         }
      }
   }

   private static AABB toWorldBox(double[] min, double[] max, Matrix4d transform, double root) {
      double minX = Double.MAX_VALUE;
      double minY = Double.MAX_VALUE;
      double minZ = Double.MAX_VALUE;
      double maxX = -Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;
      double maxZ = -Double.MAX_VALUE;

      for (int i = 0; i < 8; i++) {
         double x = (i & 1) == 0 ? min[0] : max[0];
         double y = (i & 2) == 0 ? min[1] : max[1];
         double z = (i & 4) == 0 ? min[2] : max[2];
         Vector4d w = transform.transform(new Vector4d(x, y - root, z, 1.0));
         minX = Math.min(minX, w.x);
         maxX = Math.max(maxX, w.x);
         minY = Math.min(minY, w.y);
         maxY = Math.max(maxY, w.y);
         minZ = Math.min(minZ, w.z);
         maxZ = Math.max(maxZ, w.z);
      }

      return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
   }
}
