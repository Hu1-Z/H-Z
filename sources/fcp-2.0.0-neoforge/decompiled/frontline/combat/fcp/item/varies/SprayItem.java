package frontline.combat.fcp.item.varies;

import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import org.jetbrains.annotations.NotNull;

public class SprayItem extends Item {
   public SprayItem() {
      super(new Properties().stacksTo(1));
   }

   @ParametersAreNonnullByDefault
   public void appendHoverText(ItemStack pStack, TooltipContext pContext, @NotNull List<Component> pTooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
      pTooltipComponents.add(Component.translatable("des.fcp.spray").withStyle(ChatFormatting.GRAY));
      pTooltipComponents.add(Component.translatable("des.fcp.spray.usage").withStyle(ChatFormatting.DARK_GRAY));
   }
}
