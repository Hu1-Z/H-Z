package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.hooks.CreativeModeInventoryScreenExt;
import com.moulberry.axiom.screen.CreativeColourScreen;
import com.moulberry.axiom.screen.CreativeGradientScreen;
import com.moulberry.axiom.screen.CustomCreativeTabButton;
import net.minecraft.class_1268;
import net.minecraft.class_1661;
import net.minecraft.class_1761;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_746;
import net.minecraft.class_1761.class_7916;
import net.minecraft.class_481.class_483;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_481.class)
public abstract class MixinCreativeModeInventoryScreen extends class_465<class_483> implements CreativeModeInventoryScreenExt {
   private static final class_2960 RETURN = class_2960.method_60654("axiom:return");
   @Shadow
   private static class_1761 field_2896;
   @Shadow
   private class_342 field_2894;
   @Shadow
   private boolean field_2888;
   @Unique
   private boolean forceDeselected = false;

   @Shadow
   protected abstract void method_2468(class_332 var1, class_1761 var2);

   @Shadow
   protected abstract boolean method_2471(class_332 var1, class_1761 var2, int var3, int var4);

   @Shadow
   protected abstract boolean method_2463(class_1761 var1, double var2, double var4);

   @Shadow
   protected abstract void method_2466(class_1761 var1);

   public MixinCreativeModeInventoryScreen(class_483 abstractContainerMenu, class_1661 inventory, class_2561 component) {
      super(abstractContainerMenu, inventory, component);
   }

   @Inject(
      method = "method_25394",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_481;method_2380(Lnet/minecraft/class_332;II)V", shift = Shift.BEFORE)
   )
   public void render(class_332 guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive() && Axiom.configuration.creativeMenu.searchQuickAdd) {
         if (field_2896.method_47312() == class_7916.field_41055
            && this.field_2894.method_25370()
            && this.field_2894.method_1885()
            && !this.field_2894.method_1882().isEmpty()
            && !((class_483)this.field_2797).field_2897.isEmpty()) {
            VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, RETURN, this.field_2776 + 157, this.field_2800 + 4, 14, 12);
            if (mouseX >= this.field_2776 + 157 && mouseY >= this.field_2800 + 4 && mouseX <= this.field_2776 + 171 && mouseY <= this.field_2800 + 16) {
               guiGraphics.method_51438(this.field_22793, class_2561.method_43471("axiom.creative_search_quick_add"), mouseX, mouseY);
            }
         }
      }
   }

   @Inject(method = "method_25404", at = @At("HEAD"), cancellable = true)
   public void keyPressed(int key, int j, int k, CallbackInfoReturnable<Boolean> cir) {
      if (AxiomClient.isAxiomActive() && Axiom.configuration.creativeMenu.searchQuickAdd) {
         if (key == 257
            && field_2896.method_47312() == class_7916.field_41055
            && this.field_2894.method_25370()
            && this.field_2894.method_1885()
            && !this.field_2894.method_1882().isEmpty()
            && !((class_483)this.field_2797).field_2897.isEmpty()) {
            class_1799 itemStack = (class_1799)((class_483)this.field_2797).field_2897.get(0);
            class_746 player = class_310.method_1551().field_1724;
            if (player != null) {
               itemStack = itemStack.method_7972();
               class_1661 inventory = player.method_31548();
               inventory.method_7374(itemStack);
               class_310.method_1551().field_1761.method_2909(player.method_5998(class_1268.field_5808), 36 + inventory.field_7545);
               class_310.method_1551().field_1705.field_2035.method_1507(null);
               cir.setReturnValue(true);
            }
         }
      }
   }

   @Inject(method = "method_25426", at = @At("RETURN"))
   public void init(CallbackInfo ci) {
      if (this.field_22787 != null
         && this.field_22787.field_1724.method_56992()
         && class_310.method_1551().field_1705.field_2035.field_1755 == this
         && AxiomClient.isAxiomActive()) {
         if (Axiom.configuration.creativeMenu.showColorPicker) {
            class_1792 yellowDyeItem = class_1802.field_8192;
            this.method_37063(
               new CustomCreativeTabButton(
                  this.field_2776 - 36,
                  this.field_2800 + 30,
                  26,
                  26,
                  class_2561.method_43471("axiom.color_picker"),
                  new class_1799(yellowDyeItem),
                  () -> class_310.method_1551().field_1705.field_2035.method_1507(new CreativeColourScreen(this.field_22787.field_1724, (class_481)this))
               )
            );
         }

         if (Axiom.configuration.creativeMenu.showGradientHelper) {
            this.method_37063(
               new CustomCreativeTabButton(
                  this.field_2776 - 36,
                  this.field_2800 + 30 + 36,
                  26,
                  26,
                  class_2561.method_43471("axiom.gradient_helper"),
                  new class_1799(class_1802.field_42716),
                  () -> class_310.method_1551().field_1705.field_2035.method_1507(new CreativeGradientScreen(this.field_22787.field_1724, (class_481)this))
               )
            );
         }
      }
   }

   @Override
   public void axiom$renderTabButton(class_332 guiGraphics, int mouseX, int mouseY, class_1761 creativeModeTab, boolean forceDeselected) {
      this.forceDeselected = forceDeselected;
      this.method_2468(guiGraphics, creativeModeTab);
      this.forceDeselected = false;
   }

   @Override
   public boolean axiom$checkTabHovering(class_332 guiGraphics, class_1761 creativeModeTab, int mouseX, int mouseY) {
      return this.method_2471(guiGraphics, creativeModeTab, mouseX, mouseY);
   }

   @Override
   public boolean axiom$checkTabClicked(class_1761 creativeModeTab, double mouseX, double mouseY) {
      return this.method_2463(creativeModeTab, mouseX, mouseY);
   }

   @Override
   public void axiom$selectTab(class_1761 creativeModeTab) {
      this.field_2888 = true;
      this.method_2466(creativeModeTab);
   }

   @WrapOperation(method = "method_2468", at = @At(value = "FIELD", target = "Lnet/minecraft/class_481;field_2896:Lnet/minecraft/class_1761;"))
   public class_1761 renderTabButton_selectedTab(Operation<class_1761> original) {
      return this.forceDeselected ? null : (class_1761)original.call(new Object[0]);
   }
}
