package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.entity.SecuritySeaBoat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SecuritySeaBoatItem extends BoatItem {
   public SecuritySeaBoatItem(Type type, Properties properties) {
      super(true, type, properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      BlockHitResult hitResult = getPlayerPOVHitResult(level, player, Fluid.ANY);
      return !level.getFluidState(hitResult.getBlockPos()).is(FluidTags.LAVA)
         ? super.use(level, player, hand)
         : InteractionResultHolder.fail(player.getItemInHand(hand));
   }

   public Boat getBoat(Level level, HitResult hitResult, ItemStack stack, Player player) {
      Vec3 vec3 = hitResult.getLocation();
      SecuritySeaBoat boat = new SecuritySeaBoat(level, vec3.x, vec3.y, vec3.z);
      if (level instanceof ServerLevel serverLevel) {
         EntityType.createDefaultStackConfig(serverLevel, stack, player).accept(boat);
      }

      boat.setOwner(player);
      return boat;
   }
}
