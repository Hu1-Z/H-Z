package frontline.combat.fcp.vehicle.humvee;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import frontline.combat.fcp.FCP;
import frontline.combat.fcp.init.ModItems;
import frontline.combat.fcp.init.ModSounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import org.joml.Matrix4d;
import org.joml.Vector4d;

@EventBusSubscriber(modid = "fcp")
public final class HumveeAttachmentHandler {
   private static final double REACH = 5.0;

   private HumveeAttachmentHandler() {
   }

   @SubscribeEvent
   public static void onInteractSpecific(EntityInteractSpecific event) {
      cycle(event, event.getTarget(), event.getEntity(), event.getItemStack());
   }

   private static void cycle(PlayerInteractEvent event, Entity target, Player player, ItemStack stack) {
      if (!stack.isEmpty() && stack.getItem() == ModItems.SPRAY.get()) {
         if (target instanceof HumveeVehicle humvee && target instanceof VehicleEntity vehicle) {
            List<HumveeAttachments.Category> categories = HumveeAttachments.categories(humvee.humveeName());
            if (!categories.isEmpty()) {
               Vec3 eye = player.getEyePosition(1.0F);
               Vec3 end = eye.add(player.getViewVector(1.0F).scale(5.0));
               Matrix4d bodyTransform = VehicleVecUtils.getVehicleYOffsetTransform(vehicle, 1.0F);
               Matrix4d turretTransform = vehicle.getTurretTransform(1.0F);
               double root = vehicle.getRotateOffsetHeight();
               HumveeAttachments.Category best = null;
               double bestDist = Double.MAX_VALUE;

               for (HumveeAttachments.Category c : categories) {
                  AABB world = c.turret ? toWorldBox(c, turretTransform, 0.0) : toWorldBox(c, bodyTransform, root);
                  Optional<Vec3> hit = world.clip(eye, end);
                  if (hit.isPresent()) {
                     double d = hit.get().distanceToSqr(eye);
                     if (d < bestDist) {
                        bestDist = d;
                        best = c;
                     }
                  }
               }

               if (best != null) {
                  FCP.cancelInteraction(event, InteractionResult.SUCCESS);
                  if (!player.level().isClientSide()) {
                     humvee.cycleAttachment(best.name, best.variantCount);
                     player.level().playSound(null, target.blockPosition(), (SoundEvent)ModSounds.SPRAY.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                  }

                  player.swing(event.getHand());
               }
            }
         }
      }
   }

   private static AABB toWorldBox(HumveeAttachments.Category c, Matrix4d transform, double root) {
      double minX = Double.MAX_VALUE;
      double minY = Double.MAX_VALUE;
      double minZ = Double.MAX_VALUE;
      double maxX = -Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;
      double maxZ = -Double.MAX_VALUE;

      for (double[] corner : c.corners()) {
         Vector4d w = transform.transform(new Vector4d(corner[0], corner[1] - root, corner[2], 1.0));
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
