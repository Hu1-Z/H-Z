package com.yuushya.item;

import com.yuushya.registries.YuushyaRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AbstractMultiPurposeToolItem extends AbstractToolItem {
   private int _form_now = 0;
   protected int MAX_FORMS;

   public AbstractMultiPurposeToolItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   public int getForm() {
      return this._form_now;
   }

   public void changeForm() {
      if (++this._form_now >= this.MAX_FORMS) {
         this._form_now = 0;
      }
   }

   public void getTag(ItemStack itemStack) {
      this._form_now = (Integer)itemStack.getOrDefault((DataComponentType)YuushyaRegistries.TRANS_DIRECTION.get(), 0);
   }

   public void setTag(ItemStack itemStack) {
      itemStack.set((DataComponentType)YuushyaRegistries.TRANS_DIRECTION.get(), this._form_now);
   }

   @Override
   public InteractionResult inOffHandRightClickInAir(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      this.getTag(handItemStack);
      this.changeForm();
      this.setTag(handItemStack);
      player.displayClientMessage(Component.translatable(this.getDescriptionId() + "." + this._form_now), true);
      return InteractionResult.PASS;
   }
}
