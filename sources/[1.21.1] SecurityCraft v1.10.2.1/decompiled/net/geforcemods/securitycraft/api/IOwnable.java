package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.items.UniversalOwnerChangerItem;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.TeamUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface IOwnable {
   Owner getOwner();

   void setOwner(String var1, String var2);

   default boolean needsValidation() {
      return false;
   }

   default void onValidate() {
   }

   default void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
      if (this.needsValidation()) {
         this.getOwner().setValidated(false);
         if (player != null) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((UniversalOwnerChangerItem)SCContent.UNIVERSAL_OWNER_CHANGER.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:universalOwnerChanger.ownerInvalidated"),
               ChatFormatting.GREEN
            );
         }
      }

      BlockEntity be = (BlockEntity)this;
      if (be instanceof LinkableBlockEntity linkable) {
         linkable.propagate(new ILinkedAction.OwnerChanged(this.getOwner()), linkable);
      }

      be.setChanged();
   }

   default boolean isOwnedBy(Entity entity) {
      return entity instanceof Player player && this.isOwnedBy(player, false);
   }

   default boolean isOwnedBy(Player player, boolean ignoreMask) {
      return this.isOwnedBy(new Owner(player)) && (ignoreMask || this.isOwnedBy(PlayerUtils.getOwnerFromPlayerOrMask(player)));
   }

   default boolean isOwnedBy(Owner otherOwner) {
      return this.getOwner().isTreatedTheSameAs(otherOwner);
   }

   default boolean allowsOwnableEntity(OwnableEntity entity) {
      Owner beOwner = this.getOwner();
      return entity.getOwnerUUID() != null
         && (entity.getOwnerUUID().toString().equals(beOwner.getUUID()) || TeamUtils.areOnSameTeam(beOwner, new Owner(entity.getOwner())));
   }

   default boolean ignoresOwner() {
      return false;
   }
}
