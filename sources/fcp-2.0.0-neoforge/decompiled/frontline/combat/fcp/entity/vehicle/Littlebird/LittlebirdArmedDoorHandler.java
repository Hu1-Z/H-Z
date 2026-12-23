package frontline.combat.fcp.entity.vehicle.Littlebird;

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
public final class LittlebirdArmedDoorHandler {
   private static final double REACH = 5.0;
   private static final double[] MIN_DOOR = new double[]{0.6764, 0.7167, -0.5263};
   private static final double[] MAX_DOOR = new double[]{0.8667, 2.1095, 0.6759};
   private static final double[] MIN_DOOR2 = new double[]{-0.8594, 0.7167, -0.5263};
   private static final double[] MAX_DOOR2 = new double[]{-0.6692, 2.1095, 0.6759};

   private LittlebirdArmedDoorHandler() {
   }

   @SubscribeEvent
   public static void onInteract(EntityInteractSpecific event) {
      Player player = event.getEntity();
      ItemStack stack = event.getItemStack();
      if (!stack.isEmpty() && stack.getItem() == ModItems.SPRAY.get()) {
         if (event.getTarget() instanceof LittlebirdArmedEntity heli) {
            LittlebirdArmedEntity var14 = heli;
            Vec3 eye = player.getEyePosition(1.0F);
            Vec3 end = eye.add(player.getViewVector(1.0F).scale(5.0));
            Matrix4d transform = VehicleVecUtils.getVehicleYOffsetTransform(var14, 1.0F);
            double root = var14.getRotateOffsetHeight();
            AABB doorBox = toWorldBox(MIN_DOOR, MAX_DOOR, transform, root);
            AABB door2Box = toWorldBox(MIN_DOOR2, MAX_DOOR2, transform, root);
            Optional hitDoor = doorBox.clip(eye, end);
            Optional hitDoor2 = door2Box.clip(eye, end);
            if (!hitDoor.isEmpty() || !hitDoor2.isEmpty()) {
               event.setCanceled(true);
               event.setCancellationResult(InteractionResult.SUCCESS);
               if (!player.level().isClientSide()) {
                  heli.toggleDoors();
                  player.level().playSound(null, heli.blockPosition(), (SoundEvent)ModSounds.SPRAY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
               }

               player.swing(event.getHand());
            }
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
