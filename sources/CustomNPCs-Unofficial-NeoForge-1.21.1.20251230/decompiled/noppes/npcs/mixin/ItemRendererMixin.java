package noppes.npcs.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.CustomItems;
import noppes.npcs.api.wrapper.ItemScriptedWrapper;
import noppes.npcs.api.wrapper.WrapperNpcAPI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
   @Redirect(
      method = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getModel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemModelShaper;getItemModel(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/resources/model/BakedModel;"
      )
   )
   public BakedModel getModel(ItemModelShaper thiss, ItemStack item) {
      if (item.getItem() == CustomItems.scripted_item) {
         ItemScriptedWrapper si = (ItemScriptedWrapper)WrapperNpcAPI.Instance().getIItemStack(item);
         if (si == null) {
            return thiss.getItemModel(item);
         }

         Item i = null;
         if (si.texture != null) {
            i = (Item)BuiltInRegistries.ITEM.get(si.texture);
         }

         if (i == null) {
            i = CustomItems.scripted_item;
         }

         BakedModel model = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(i);
         if (model != null) {
            return model;
         }
      }

      return thiss.getItemModel(item);
   }
}
