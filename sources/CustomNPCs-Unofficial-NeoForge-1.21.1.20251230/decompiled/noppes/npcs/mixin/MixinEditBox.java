package noppes.npcs.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.StringUtil;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EditBox.class)
public class MixinEditBox {
   @Redirect(method = "insertText", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringUtil;filterText(Ljava/lang/String;)Ljava/lang/String;"))
   public String filterTextProxy(String p_136191_) {
      return this instanceof GuiTextFieldNop ? p_136191_ : StringUtil.filterText(p_136191_);
   }
}
