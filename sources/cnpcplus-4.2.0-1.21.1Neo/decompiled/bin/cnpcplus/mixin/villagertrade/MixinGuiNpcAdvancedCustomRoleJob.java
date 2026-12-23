package bin.cnpcplus.mixin.villagertrade;

import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.trading.MerchantOffers;
import noppes.npcs.client.gui.mainmenu.GuiNpcAdvanced;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.client.gui.GuiVillagerTraderEdit;
import top.cnpcplus.client.gui.SubGuiRoleJobSelect;
import top.cnpcplus.roles.RoleVillagerTrader;
import top.cnpcplus.roles.TradeData;
import top.cnpcplus.villagertrade.EditableMerchant;
import top.cnpcplus.villagertrade.EditableMerchantMenu;

@Mixin(value = GuiNpcAdvanced.class, remap = false)
public class MixinGuiNpcAdvancedCustomRoleJob {
   private static final String BI_DIR_CTOR = "Lnoppes/npcs/shared/client/gui/components/GuiButtonBiDirectional;<init>(Lnoppes/npcs/shared/client/gui/listeners/IGuiInterface;IIIII[Ljava/lang/String;I)V";

   @ModifyArg(
      method = "init",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/shared/client/gui/components/GuiButtonBiDirectional;<init>(Lnoppes/npcs/shared/client/gui/listeners/IGuiInterface;IIIII[Ljava/lang/String;I)V",
         ordinal = 0
      ),
      index = 6
   )
   private String[] cnpcplus$extendRoleArray(String[] arr) {
      String[] n = Arrays.copyOf(arr, arr.length + 1);
      n[arr.length] = "role.villagertrader";
      return n;
   }

   @ModifyArg(
      method = "init",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/shared/client/gui/components/GuiButtonBiDirectional;<init>(Lnoppes/npcs/shared/client/gui/listeners/IGuiInterface;IIIII[Ljava/lang/String;I)V",
         ordinal = 1
      ),
      index = 6
   )
   private String[] cnpcplus$extendJobArray(String[] arr) {
      String[] n = Arrays.copyOf(arr, arr.length + 1);
      n[arr.length] = "job.testprofession";
      return n;
   }

   @Inject(method = "init", at = @At("TAIL"), require = 1)
   private void cnpcplus$quickSelect(CallbackInfo ci) {
      GuiNpcAdvanced self = (GuiNpcAdvanced)this;
      Font font = Minecraft.getInstance().font;
      int quickWidth = Math.max(44, font.width(I18n.get("cnpcplus.select.quick", new Object[0])) + 12);
      int labelWidth = Math.min(120, Math.max(60, Math.max(font.width(self.getButton(8).getMessage()), font.width(self.getButton(5).getMessage()))));

      for (int id : new int[]{8, 5}) {
         GuiButtonNop original = self.getButton(id);
         if (original != null) {
            original.visible = false;
            original.shown = false;
            GuiButtonNop edit = self.getButton(id == 8 ? 3 : 4);
            int rowWidth = quickWidth + 6 + labelWidth + 6 + edit.getWidth();
            int x = self.guiLeft + (self.imageWidth - rowWidth) / 2;
            String current = original.getMessage().getString();
            String label = font.width(current) <= labelWidth ? current : font.plainSubstrByWidth(current, labelWidth - font.width("…")) + "…";
            GuiLabel valueLabel = new GuiLabel(720 + id, label, x + quickWidth + 6, original.getY() + 6, current);
            valueLabel.setWidth(labelWidth);
            valueLabel.setCentered(true);
            self.addLabel(valueLabel);
            self.addButton(
               new GuiButtonNop(
                  self, 720 + id, x, original.getY(), quickWidth, 20, "cnpcplus.select.quick", pressed -> self.setSubGui(new SubGuiRoleJobSelect(self, id))
               )
            );
            edit.setX(x + quickWidth + 6 + labelWidth + 6);
         }
      }
   }

   @Inject(method = "setGuiData", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$openVillagerTraderEdit(CompoundTag compound, CallbackInfo ci) {
      if (compound.getBoolean("RoleData")) {
         GuiNpcAdvanced self = (GuiNpcAdvanced)this;
         self.npc.role.load(compound);
         if (self.npc.role instanceof RoleVillagerTrader role) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
               List<TradeData> trades = role.getTrades();
               MerchantOffers offers = new MerchantOffers();

               for (TradeData t : trades) {
                  offers.add(t.toOffer());
               }

               EditableMerchant merchant = new EditableMerchant(offers, () -> {});
               merchant.setTradingPlayer(player);
               EditableMerchantMenu menu = new EditableMerchantMenu(0, player.getInventory(), merchant, () -> {});
               GuiVillagerTraderEdit screen = new GuiVillagerTraderEdit(
                  self.npc, menu, player.getInventory(), Component.translatable("cnpcplus.villagertrader.edit"), merchant
               );
               Minecraft.getInstance().setScreen(screen);
               ci.cancel();
            }
         }
      }
   }
}
