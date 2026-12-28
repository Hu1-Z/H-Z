package dev.hz.undead.mixin;

import dev.hz.undead.TeamPresentation;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** HiddenNames overwrites getNameForDisplay and discards the server override.
 * Decorate the call sites in render instead, keeping its actual chosen name. */
@Mixin(PlayerTabOverlay.class)
abstract class TeamTabMixin {
    @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/PlayerTabOverlay;getNameForDisplay(Lnet/minecraft/client/multiplayer/PlayerInfo;)Lnet/minecraft/network/chat/Component;"),require=1)
    private Component hzundead$teamTab(PlayerTabOverlay overlay,PlayerInfo info){
        return TeamPresentation.preserveTabTag(overlay.getNameForDisplay(info),info.getTabListDisplayName());
    }
}
