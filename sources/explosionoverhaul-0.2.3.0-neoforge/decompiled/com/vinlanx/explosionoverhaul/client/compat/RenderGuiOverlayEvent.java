package com.vinlanx.explosionoverhaul.client.compat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

public abstract class RenderGuiOverlayEvent extends Event {
   private final GuiGraphics guiGraphics;
   private final RenderGuiOverlayEvent.Overlay overlay;

   protected RenderGuiOverlayEvent(GuiGraphics guiGraphics, ResourceLocation overlayId) {
      this.guiGraphics = guiGraphics;
      this.overlay = new RenderGuiOverlayEvent.Overlay(overlayId);
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public RenderGuiOverlayEvent.Overlay getOverlay() {
      return this.overlay;
   }

   public record Overlay(ResourceLocation id) {
   }

   public static final class Post extends RenderGuiOverlayEvent {
      public Post(GuiGraphics guiGraphics, ResourceLocation overlayId) {
         super(guiGraphics, overlayId);
      }
   }
}
