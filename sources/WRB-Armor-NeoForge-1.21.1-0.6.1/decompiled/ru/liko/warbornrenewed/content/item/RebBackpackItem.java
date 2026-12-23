package ru.liko.warbornrenewed.content.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.fml.ModList;
import ru.liko.warbornrenewed.Warbornrenewed;
import ru.liko.warbornrenewed.registry.ModDataComponents;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RebBackpackItem extends Item implements GeoItem {
   public static final String NBT_REB_ENABLED = "reb_enabled";
   public static final double REB_BACKPACK_RADIUS = 30.0;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final String variantId;
   private final ResourceLocation textureLocation;
   private final ResourceLocation itemTextureLocation;

   public RebBackpackItem(Properties properties, String variantId) {
      super(properties);
      this.variantId = variantId;
      this.textureLocation = Warbornrenewed.id("textures/reb-backpack-" + variantId + ".png");
      this.itemTextureLocation = Warbornrenewed.id("textures/item/reb-backpack-" + variantId + ".png");
   }

   public String getVariantId() {
      return this.variantId;
   }

   public ResourceLocation getTextureLocation() {
      return this.textureLocation;
   }

   public ResourceLocation getItemTextureLocation() {
      return this.itemTextureLocation;
   }

   public static boolean isRebEnabled(ItemStack stack) {
      Boolean value = (Boolean)stack.get((DataComponentType)ModDataComponents.REB_ENABLED.get());
      return value != null && value;
   }

   public static void setRebEnabled(ItemStack stack, boolean enabled) {
      stack.set((DataComponentType)ModDataComponents.REB_ENABLED.get(), enabled);
   }

   public static void toggleReb(ItemStack stack) {
      setRebEnabled(stack, !isRebEnabled(stack));
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
      boolean enabled = isRebEnabled(stack);
      tooltipComponents.add(
         Component.translatable(
               "tooltip.warbornrenewed.reb.status",
               new Object[]{
                  enabled
                     ? Component.translatable("tooltip.warbornrenewed.reb.enabled").withStyle(ChatFormatting.GREEN)
                     : Component.translatable("tooltip.warbornrenewed.reb.disabled").withStyle(ChatFormatting.RED)
               }
            )
            .withStyle(ChatFormatting.GRAY)
      );
      tooltipComponents.add(
         Component.translatable("tooltip.warbornrenewed.reb.radius", new Object[]{String.format("%.0f", 30.0)}).withStyle(ChatFormatting.DARK_AQUA)
      );
      if (ModList.get().isLoaded("wrbdrones")) {
         tooltipComponents.add(Component.translatable("tooltip.warbornrenewed.reb.wrbdrones_compat").withStyle(ChatFormatting.DARK_PURPLE));
      }
   }

   public void registerControllers(ControllerRegistrar controllers) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
