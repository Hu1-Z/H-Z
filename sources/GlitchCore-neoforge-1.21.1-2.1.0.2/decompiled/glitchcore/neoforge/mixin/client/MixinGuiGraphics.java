package glitchcore.neoforge.mixin.client;

import glitchcore.event.EventManager;
import glitchcore.event.client.RenderTooltipEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiGraphics.class)
public abstract class MixinGuiGraphics {
   @Shadow
   private ItemStack tooltipStack;

   @Shadow
   public abstract int guiWidth();

   @Shadow
   public abstract int guiHeight();

   @ModifyVariable(method = "renderTooltipInternal", at = @At(value = "LOAD", ordinal = 0), ordinal = 0, argsOnly = true)
   private List<ClientTooltipComponent> modifyRenderTooltipComponents(
      List<ClientTooltipComponent> components, Font fallbackFont, List<ClientTooltipComponent> components2, int x, int y, ClientTooltipPositioner positioner
   ) {
      components = new ArrayList<>(components);
      EventManager.fire(
         new RenderTooltipEvent(this.tooltipStack, (GuiGraphics)this, x, y, this.guiWidth(), this.guiHeight(), components, fallbackFont, positioner)
      );
      return components;
   }
}
