package frontline.combat.fcp.entity.vehicle.Kamaz;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import frontline.combat.fcp.init.ModItems;
import frontline.combat.fcp.init.ModSounds;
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
public final class KamazTentHandler {
   private static final double REACH = 5.0;
   private static final double[] TENT = new double[]{-1.6292, 1.0268, -2.08, 1.6335, 3.1423, 2.39};
   private static final double[] TENT2 = new double[]{-1.6292, 1.0268, -3.52, 1.6342, 3.1423, 2.77};

   private KamazTentHandler() {
   }

   @SubscribeEvent
   public static void onInteract(EntityInteractSpecific event) {
      Player player = event.getEntity();
      ItemStack stack = event.getItemStack();
      if (!stack.isEmpty() && stack.getItem() == ModItems.SPRAY.get()) {
         VehicleEntity vehicle;
         double[] box;
         Runnable toggle;
         if (event.getTarget() instanceof KamazEntity k) {
            vehicle = k;
            box = TENT;
            toggle = k::toggleTent;
         } else {
            if (!(event.getTarget() instanceof KamazLongEntity k)) {
               return;
            }

            vehicle = k;
            box = TENT2;
            toggle = k::toggleTent;
         }

         Vec3 eye = player.getEyePosition(1.0F);
         Vec3 end = eye.add(player.getViewVector(1.0F).scale(5.0));
         Matrix4d transform = VehicleVecUtils.getVehicleYOffsetTransform(vehicle, 1.0F);
         AABB world = toWorldBox(box, transform, vehicle.getRotateOffsetHeight());
         if (!world.clip(eye, end).isEmpty()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (!player.level().isClientSide()) {
               toggle.run();
               player.level().playSound(null, vehicle.blockPosition(), (SoundEvent)ModSounds.SPRAY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            player.swing(event.getHand());
         }
      }
   }

   private static AABB toWorldBox(double[] b, Matrix4d transform, double root) {
      double minX = Double.MAX_VALUE;
      double minY = Double.MAX_VALUE;
      double minZ = Double.MAX_VALUE;
      double maxX = -Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;
      double maxZ = -Double.MAX_VALUE;

      for (int i = 0; i < 8; i++) {
         double x = (i & 1) == 0 ? b[0] : b[3];
         double y = (i & 2) == 0 ? b[1] : b[4];
         double z = (i & 4) == 0 ? b[2] : b[5];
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
