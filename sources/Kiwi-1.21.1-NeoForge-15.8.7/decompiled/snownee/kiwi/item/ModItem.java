package snownee.kiwi.item;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import snownee.kiwi.KiwiClientConfig;
import snownee.kiwi.loader.Platform;

public class ModItem extends Item {
   public ModItem(Properties builder) {
      super(builder);
   }

   public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, List<Component> tooltip, TooltipFlag tooltipFlag) {
      super.appendHoverText(itemStack, tooltipContext, tooltip, tooltipFlag);
      if (Platform.isPhysicalClient() && !KiwiClientConfig.globalTooltip) {
         addTip(itemStack, tooltip, tooltipFlag);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void addTip(ItemStack stack, List<Component> tooltip, TooltipFlag flagIn) {
      if (!tooltip.isEmpty()) {
         boolean shift = Screen.hasShiftDown();
         boolean ctrl = Screen.hasControlDown();
         String key;
         if (shift == ctrl) {
            key = stack.getDescriptionId() + ".tip";
         } else if (shift) {
            key = stack.getDescriptionId() + ".tip.shift";
         } else {
            key = stack.getDescriptionId() + ".tip.ctrl";
         }

         boolean hasKey = I18n.exists(key);
         if (hasKey || shift == ctrl) {
            if (hasKey) {
               List<String> lines = Lists.newArrayList(I18n.get(key, new Object[0]).split("\n"));
               tooltip.addAll(lines.stream().map(Component::literal).peek(c -> c.withStyle(ChatFormatting.GRAY)).toList());
            }

            if (shift == ctrl) {
               boolean hasShiftKey = I18n.exists(key + ".shift");
               boolean hasCtrlKey = I18n.exists(key + ".ctrl");
               if (hasShiftKey && hasCtrlKey) {
                  tooltip.add(Component.translatable("tip.kiwi.press_shift_or_ctrl"));
               } else if (hasShiftKey) {
                  tooltip.add(Component.translatable("tip.kiwi.press_shift"));
               } else if (hasCtrlKey) {
                  tooltip.add(Component.translatable("tip.kiwi.press_ctrl"));
               }
            }
         }
      }
   }
}
