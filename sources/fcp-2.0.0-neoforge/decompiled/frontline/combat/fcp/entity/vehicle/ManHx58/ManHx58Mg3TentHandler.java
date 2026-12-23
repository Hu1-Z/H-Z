package frontline.combat.fcp.entity.vehicle.ManHx58;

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
public final class ManHx58Mg3TentHandler {
   private static final double REACH = 5.0;
   private static final double[] MIN = new double[]{-1.4058, 2.1317, -5.001};
   private static final double[] MAX = new double[]{1.4071, 4.0763, 2.7713};

   private ManHx58Mg3TentHandler() {
   }

   @SubscribeEvent
   public static void onInteract(EntityInteractSpecific event) {
      Player player = event.getEntity();
      ItemStack stack = event.getItemStack();
      if (!stack.isEmpty() && stack.getItem() == ModItems.SPRAY.get()) {
         if (event.getTarget() instanceof ManHx58Mg3Entity truck) {
            ManHx58Mg3Entity var10 = truck;
            Vec3 eye = player.getEyePosition(1.0F);
            Vec3 end = eye.add(player.getViewVector(1.0F).scale(5.0));
            Matrix4d transform = VehicleVecUtils.getVehicleYOffsetTransform(var10, 1.0F);
            AABB box = toWorldBox(transform, var10.getRotateOffsetHeight());
            Optional<Vec3> hit = box.clip(eye, end);
            if (!hit.isEmpty()) {
               event.setCanceled(true);
               event.setCancellationResult(InteractionResult.SUCCESS);
               if (!player.level().isClientSide()) {
                  truck.toggleTent();
                  player.level().playSound(null, truck.blockPosition(), (SoundEvent)ModSounds.SPRAY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
               }

               player.swing(event.getHand());
            }
         }
      }
   }

   private static AABB toWorldBox(Matrix4d transform, double root) {
      double minX = Double.MAX_VALUE;
      double minY = Double.MAX_VALUE;
      double minZ = Double.MAX_VALUE;
      double maxX = -Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;
      double maxZ = -Double.MAX_VALUE;

      for (int i = 0; i < 8; i++) {
         double x = (i & 1) == 0 ? MIN[0] : MAX[0];
         double y = (i & 2) == 0 ? MIN[1] : MAX[1];
         double z = (i & 4) == 0 ? MIN[2] : MAX[2];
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
