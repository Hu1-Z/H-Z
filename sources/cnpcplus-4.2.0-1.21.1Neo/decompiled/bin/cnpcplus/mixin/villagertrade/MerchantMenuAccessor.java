package bin.cnpcplus.mixin.villagertrade;

import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = MerchantMenu.class, remap = false)
public interface MerchantMenuAccessor {
   @Accessor("tradeContainer")
   MerchantContainer getTradeContainer();

   @Accessor("trader")
   Merchant getTrader();
}
