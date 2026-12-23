package net.mehvahdjukaar.supplementaries.mixins.neoforge.self;

import net.mehvahdjukaar.supplementaries.common.items.WrenchItem;
import net.mehvahdjukaar.supplementaries.mixins.IHangingEntityAccessor;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WrenchItem.class)
public abstract class SelfWrenchMixin extends Item {
   public SelfWrenchMixin(Properties properties) {
      super(properties);
   }

   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.is(Enchantments.KNOCKBACK) ? true : super.supportsEnchantment(stack, enchantment);
   }

   public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
      boolean shiftDown = player.isShiftKeyDown();
      if (entity instanceof HangingEntity hangingEntity && hangingEntity.getDirection().getAxis().isHorizontal()) {
         Direction dir = hangingEntity.getDirection();
         dir = shiftDown ? dir.getCounterClockWise() : dir.getClockWise();
         ((IHangingEntityAccessor)hangingEntity).invokeSetDirection(dir);
         WrenchItem.playTurningEffects(hangingEntity.getPos(), shiftDown, Direction.UP, player.level(), player);
         stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
         return true;
      } else {
         return entity instanceof LivingEntity armorStand && this.interactLivingEntity(stack, player, armorStand, InteractionHand.MAIN_HAND).consumesAction()
            ? true
            : super.onLeftClickEntity(stack, player, entity);
      }
   }
}
