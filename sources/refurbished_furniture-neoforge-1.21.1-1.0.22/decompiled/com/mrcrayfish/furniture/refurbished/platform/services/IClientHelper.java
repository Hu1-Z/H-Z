package com.mrcrayfish.furniture.refurbished.platform.services;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public interface IClientHelper {
   int getGuiLeft(AbstractContainerScreen<?> var1);

   int getGuiTop(AbstractContainerScreen<?> var1);

   CreativeModeTab getSelectedCreativeModeTab();

   void setTooltipCache(Tooltip var1, List<FormattedCharSequence> var2);

   TextureAtlasSprite[] getFluidSprites(Fluid var1, @Nullable BlockAndTintGetter var2, @Nullable BlockPos var3, FluidState var4);

   void drawBakedModel(BakedModel var1, PoseStack var2, VertexConsumer var3, int var4, int var5);

   BakedModel getBakedModel(ModelResourceLocation var1);

   RenderType getTelevisionScreenRenderType(ResourceLocation var1);

   RenderType createPaletteImageRenderType(ResourceLocation var1);

   void renderTooltip(GuiGraphics var1, Font var2, List<ClientTooltipComponent> var3, int var4, int var5, ClientTooltipPositioner var6);

   AbstractContainerScreen createFreezerScreen(AbstractContainerMenu var1, Inventory var2, Component var3);

   AbstractContainerScreen createMicrowaveScreen(AbstractContainerMenu var1, Inventory var2, Component var3);

   AbstractContainerScreen createStoveScreen(AbstractContainerMenu var1, Inventory var2, Component var3);
}
