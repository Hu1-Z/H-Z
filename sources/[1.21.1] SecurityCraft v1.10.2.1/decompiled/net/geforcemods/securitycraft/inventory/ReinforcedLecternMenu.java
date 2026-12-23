package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.ReinforcedLecternBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;

public class ReinforcedLecternMenu extends LecternMenu {
   public final ReinforcedLecternBlockEntity be;

   public ReinforcedLecternMenu(int id, Level level, BlockPos pos) {
      super(id);
      this.be = (ReinforcedLecternBlockEntity)level.getBlockEntity(pos);
   }

   public ReinforcedLecternMenu(int id, ReinforcedLecternBlockEntity be) {
      super(id, be.bookAccess, be.dataAccess);
      this.be = be;
   }

   public boolean clickMenuButton(Player player, int id) {
      return this.be.isOwnedBy(player) || id != 3 && (!this.be.isPageLocked() || id != 1 && id != 2) ? super.clickMenuButton(player, id) : false;
   }

   public MenuType<?> getType() {
      return (MenuType<?>)SCContent.REINFORCED_LECTERN_MENU.get();
   }
}
