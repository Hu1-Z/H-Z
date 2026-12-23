package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.quest.ItemProductionEvent;
import top.cnpcplus.quest.ItemProductionEvents;
import top.cnpcplus.quest.ProductionSlotAccess;
import top.cnpcplus.quest.QuestCraft;

@Mixin(value = FurnaceResultSlot.class, remap = false)
public abstract class MixinFurnaceResultSlotProduction {
   @Shadow
   @Final
   private Player player;
   @Shadow
   private int removeCount;

   @Inject(method = "checkTakeAchievements", at = @At("HEAD"), require = 1)
   private void cnpcplus$takeProduction(ItemStack stack, CallbackInfo ci) {
      FurnaceResultSlot slot = (FurnaceResultSlot)this;
      if (!this.player.level().isClientSide && this.removeCount > 0 && slot.container instanceof AbstractFurnaceBlockEntity furnace) {
         ItemStack var18 = ((ProductionSlotAccess)slot).cnpcplus$takeProduction(stack).copyWithCount(this.removeCount);
         CompoundTag data = furnace.getPersistentData();
         ListTag batches = data.getList("CNPCPlusFurnaceOutputs", 10);
         int total = 0;

         for (int discarded = 0; discarded < batches.size(); discarded++) {
            total += batches.getCompound(discarded).getInt("Count");
         }

         int discarded = Math.max(0, total - furnace.getItem(2).getCount() - this.removeCount);
         int remaining = this.removeCount;
         int i = 0;

         while (i < batches.size() && (discarded > 0 || remaining > 0)) {
            CompoundTag batch = batches.getCompound(i);
            int count = batch.getInt("Count");
            int retired = Math.min(count, discarded);
            count -= retired;
            discarded -= retired;
            int taken = Math.min(count, remaining);
            count -= taken;
            remaining -= taken;
            QuestCraft.RecipeReference recipe = QuestCraft.furnaceRecipe(batch.getString("Recipe"));
            ItemStack produced = ItemStack.parseOptional(this.player.registryAccess(), batch.getCompound("Output"));
            if (recipe != null && taken > 0 && ItemStack.isSameItemSameComponents(var18, produced)) {
               ItemProductionEvents.post(
                  this.player, var18, ItemProductionEvent.Source.FURNACE, this.player.level(), furnace.getBlockPos(), taken, recipe.station(), recipe.id()
               );
            }

            if (count == 0) {
               batches.remove(i);
            } else {
               batch.putInt("Count", count);
               i++;
            }
         }

         data.put("CNPCPlusFurnaceOutputs", batches);
         furnace.setChanged();
      }
   }
}
