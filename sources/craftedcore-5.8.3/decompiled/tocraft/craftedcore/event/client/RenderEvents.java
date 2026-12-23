package tocraft.craftedcore.event.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

@OnlyIn(Dist.CLIENT)
public final class RenderEvents {
   public static final Event<RenderEvents.HUDRendering> HUD_RENDERING = EventFactory.createWithVoid();
   public static final Event<RenderEvents.OverlayRendering> RENDER_HEALTH = EventFactory.createWithInteractionResult();
   public static final Event<RenderEvents.OverlayRendering> RENDER_FOOD = EventFactory.createWithInteractionResult();
   public static final Event<RenderEvents.OverlayRendering> RENDER_BREATH = EventFactory.createWithInteractionResult();
   public static final Event<RenderEvents.OverlayRendering> RENDER_MOUNT_HEALTH = EventFactory.createWithInteractionResult();

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface HUDRendering {
      void render(GuiGraphics var1, DeltaTracker var2);
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface OverlayRendering {
      InteractionResult render(@Nullable GuiGraphics var1, Player var2);
   }
}
