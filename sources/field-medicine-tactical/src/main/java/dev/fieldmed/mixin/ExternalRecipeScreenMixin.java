package dev.fieldmed.mixin;
import dev.fieldmed.ExternalPocketLayout;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The native recipe book switches to its narrow-screen view sooner, to fit the wider panel. */
@Mixin(CraftingScreen.class)
abstract class ExternalRecipeScreenMixin {
    @ModifyConstant(method="init",constant=@Constant(intValue=379),require=0)
    private int fieldmed$bookWidth(int original){
        return (Object)this instanceof ExternalPocketLayout.TacticalTable?ExternalPocketLayout.WIDTH+203:original;
    }
}
