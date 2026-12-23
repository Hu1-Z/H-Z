package noppes.npcs.items;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.ItemScriptedWrapper;

public class ItemScripted extends Item {
   public ItemScripted(Properties props) {
      super(props);
   }

   public static ItemScriptedWrapper GetWrapper(ItemStack stack) {
      return (ItemScriptedWrapper)NpcAPI.Instance().getIItemStack(stack);
   }

   public boolean isBarVisible(ItemStack stack) {
      IItemStack istack = NpcAPI.Instance().getIItemStack(stack);
      return istack instanceof ItemScriptedWrapper ? ((ItemScriptedWrapper)istack).durabilityShow : super.isBarVisible(stack);
   }

   public int getBarWidth(ItemStack stack) {
      IItemStack istack = NpcAPI.Instance().getIItemStack(stack);
      return istack instanceof ItemScriptedWrapper ? Math.round(13.0F - ((ItemScriptedWrapper)istack).durabilityValue * 13.0F) : super.getBarWidth(stack);
   }

   public int getBarColor(ItemStack stack) {
      IItemStack istack = NpcAPI.Instance().getIItemStack(stack);
      if (!(istack instanceof ItemScriptedWrapper)) {
         return super.getBarColor(stack);
      }

      int color = ((ItemScriptedWrapper)istack).durabilityColor;
      return color >= 0 ? color : Mth.hsvToRgb(Math.max(0.0F, 1.0F - this.getBarWidth(stack)) / 3.0F, 1.0F, 1.0F);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      return true;
   }
}
