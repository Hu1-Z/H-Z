package fi.dy.masa.malilib.mixin.item;

import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.malilib.event.RenderEventHandler;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class MixinItemStack {
   @Inject(
      method = "getTooltipLines(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V",
         shift = Shift.BEFORE
      )
   )
   private void onGetTooltipComponentsFirst(
      TooltipContext context, @Nullable Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> cir, @Local List<Component> list
   ) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderTooltipComponentInsertFirst(context, (ItemStack)this, list);
   }

   @Inject(
      method = "getTooltipLines(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
         ordinal = 0,
         shift = Shift.BEFORE
      )
   )
   private void onGetTooltipComponentsMiddle(
      TooltipContext context, @Nullable Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> cir, @Local List<Component> list
   ) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderTooltipComponentInsertMiddle(context, (ItemStack)this, list);
   }

   @Inject(
      method = "getTooltipLines(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
         ordinal = 6,
         shift = Shift.AFTER
      )
   )
   private void onGetTooltipComponentsLast(
      TooltipContext context, @Nullable Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> cir, @Local List<Component> list
   ) {
      ((RenderEventHandler)RenderEventHandler.getInstance()).onRenderTooltipComponentInsertLast(context, (ItemStack)this, list);
   }
}
