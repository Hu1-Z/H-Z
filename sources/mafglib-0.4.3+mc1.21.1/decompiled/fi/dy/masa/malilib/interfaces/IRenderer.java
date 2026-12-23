package fi.dy.masa.malilib.interfaces;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import org.joml.Matrix4f;

public interface IRenderer {
   default void onRenderGameOverlayLastDrawer(GuiGraphics drawContext, float partialTicks, ProfilerFiller profiler, Minecraft mc) {
   }

   default void onRenderGameOverlayPost(GuiGraphics drawContext) {
   }

   default void onRenderWorldLast(Matrix4f posMatrix, Matrix4f projMatrix) {
   }

   default void onRenderTooltipComponentInsertFirst(TooltipContext context, ItemStack stack, List<Component> list) {
   }

   default void onRenderTooltipComponentInsertMiddle(TooltipContext context, ItemStack stack, List<Component> list) {
   }

   default void onRenderTooltipComponentInsertLast(TooltipContext context, ItemStack stack, List<Component> list) {
   }

   default void onRenderTooltipLast(GuiGraphics drawContext, ItemStack stack, int x, int y) {
   }

   default Supplier<String> getProfilerSectionSupplier() {
      return () -> this.getClass().getName();
   }
}
