package net.mehvahdjukaar.supplementaries.integration.platform;

import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.BlockEntityRendererEvent;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper.TooltipComponentEvent;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.common.items.LunchBoxItem;
import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.mehvahdjukaar.supplementaries.common.items.components.QuiverContent;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.InventoryViewTooltip;
import net.mehvahdjukaar.supplementaries.integration.QuarkClientCompat;
import net.mehvahdjukaar.supplementaries.integration.quark.TaterInAJarTileRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.neoforge.common.NeoForge;
import org.violetmoon.quark.api.event.UsageTickerEvent.GetCount;
import org.violetmoon.quark.api.event.UsageTickerEvent.GetStack;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.client.module.ImprovedTooltipsModule;

public class QuarkClientCompatImpl {
   public static void initClient() {
      ClientHelper.addBlockEntityRenderersRegistration(QuarkClientCompat::registerEntityRenderers);
      NeoForge.EVENT_BUS.addListener(QuarkClientCompatImpl::usageTickerCount);
      NeoForge.EVENT_BUS.addListener(QuarkClientCompatImpl::usageTickerStack);
      ClientHelper.addTooltipComponentRegistration(QuarkClientCompatImpl::registerTooltipComponent);
   }

   public static void registerEntityRenderers(BlockEntityRendererEvent event) {
      event.register(QuarkCompatImpl.TATER_IN_A_JAR_TILE.get(), TaterInAJarTileRenderer::new);
   }

   public static void setupClient() {
      ClientHelper.registerRenderType(QuarkCompatImpl.TATER_IN_A_JAR.get(), RenderType.cutout());
   }

   public static boolean canRenderBlackboardTooltip() {
      return canRenderQuarkTooltip();
   }

   public static boolean canRenderQuarkTooltip() {
      return Quark.ZETA.modules.isEnabled(ImprovedTooltipsModule.class)
         && ImprovedTooltipsModule.shulkerTooltips
         && (!ImprovedTooltipsModule.shulkerBoxRequireShift || Screen.hasShiftDown());
   }

   public static void registerTooltipComponent(TooltipComponentEvent event) {
      event.register(InventoryViewTooltip.class, InventoryTooltipComponent::new);
   }

   public static void usageTickerStack(GetStack event) {
      ItemStack stack = event.currentRealStack;
      if (stack.getItem() instanceof LunchBoxItem li) {
         LunchBaskedContent data = (LunchBaskedContent)stack.get(li.getComponentType());
         if (data != null) {
            event.setResultStack(data.getSelected());
         }
      }
   }

   public static void usageTickerCount(GetCount event) {
      ItemStack stack = event.currentRealStack;
      if (stack.getItem() instanceof LunchBoxItem li) {
         LunchBaskedContent data = (LunchBaskedContent)stack.get(li.getComponentType());
         if (data != null) {
            event.setResultCount(data.getSelectedItemCount());
         }
      } else if (stack.getItem() instanceof ProjectileWeaponItem && event.currentStack != stack && event.player instanceof IQuiverEntity qe) {
         ItemStack entityQuiver = qe.supplementaries$getQuiver();
         if (!entityQuiver.isEmpty() && entityQuiver.getItem() instanceof QuiverItem qi) {
            QuiverContent data = (QuiverContent)stack.get(qi.getComponentType());
            if (data != null) {
               ItemStack selected = data.getSelected();
               if (event.currentStack.is(selected.getItem())) {
                  int count = data.getSelectedItemCount();
                  Inventory inventory = event.player.getInventory();

                  for (int i = 0; i < inventory.getContainerSize(); i++) {
                     ItemStack stackAt = inventory.getItem(i);
                     if (selected.is(stackAt.getItem())) {
                        count += stackAt.getCount();
                     }
                  }

                  event.setResultCount(count);
               }
            }
         }
      }
   }
}
