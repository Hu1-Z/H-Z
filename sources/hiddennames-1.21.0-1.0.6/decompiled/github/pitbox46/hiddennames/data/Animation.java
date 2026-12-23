package github.pitbox46.hiddennames.data;

import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record Animation(ResourceLocation key, Function<Animation.Input, Animation.Return> renderer) {
   public static final ResourceLocation HIDDEN_KEY = ResourceLocation.fromNamespaceAndPath("hiddennames", "hidden");

   public boolean isHidden() {
      return this.key().equals(HIDDEN_KEY);
   }

   public record Input(Player player, Component ogName, Component displayName, long tick) {
   }

   public record Return(Component name, boolean show) {
   }
}
