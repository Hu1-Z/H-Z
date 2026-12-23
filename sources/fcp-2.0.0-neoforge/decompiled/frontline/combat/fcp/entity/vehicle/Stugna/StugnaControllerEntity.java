package frontline.combat.fcp.entity.vehicle.Stugna;

import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StugnaControllerEntity extends CamoVehicleBase {
   private Vec3 lockPos;

   public StugnaControllerEntity(EntityType<StugnaControllerEntity> type, Level world) {
      super(type, world);
   }

   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty()) {
         if (player instanceof ServerPlayer serverPlayer) {
            StugnaRemote.toggle(serverPlayer, this);
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide());
      } else {
         return super.interact(player, hand);
      }
   }

   protected boolean canAddPassenger(Entity passenger) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public void push(double x, double y, double z) {
   }

   public void push(Entity entity) {
   }

   @Override
   public void tick() {
      super.tick();
      if (this.lockPos == null) {
         this.lockPos = this.position();
      } else if (this.getX() != this.lockPos.x || this.getZ() != this.lockPos.z) {
         this.setPos(this.lockPos.x, this.getY(), this.lockPos.z);
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
      }
   }
}
