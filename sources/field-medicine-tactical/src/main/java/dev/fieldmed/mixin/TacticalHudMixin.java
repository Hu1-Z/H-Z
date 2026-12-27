package dev.fieldmed.mixin;

import dev.fieldmed.client.TacticalHudPass;
import dev.fieldmed.StaminaSync;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge 21.1 Gui.render returns after its entire layer manager and Post event.
 * Run even when a cancellable Pre prevents the normal Post event. */
@Mixin(Gui.class)
abstract class TacticalHudMixin {
    @Unique private static final ResourceLocation hzsurvival$track=ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    @Unique private static final ResourceLocation hzsurvival$fill=ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    @Unique private long hzsurvival$last;
    @Unique private float hzsurvival$shown;
    // The XP number is a separate NeoForge layer. Do not write to player XP fields.
    @Inject(method="renderExperienceBar(Lnet/minecraft/client/gui/GuiGraphics;I)V",at=@At("HEAD"),cancellable=true)
    private void hzsurvival$energy(GuiGraphics g,int left,CallbackInfo ci){
        var player=Minecraft.getInstance().player;
        if(player==null||player.isCreative()||player.isSpectator())return;
        ci.cancel();
        float value=StaminaSync.fraction(player);
        long now=net.minecraft.Util.getMillis(),dt=now-hzsurvival$last;
        hzsurvival$last=now;
        if(dt>500||value==0||value==1)hzsurvival$shown=value;
        else hzsurvival$shown+=(value-hzsurvival$shown)*(float)(1-Math.exp(-dt/65.0));
        int width=Math.clamp(Math.round(hzsurvival$shown*182),0,182),top=g.guiHeight()-29;
        g.blitSprite(hzsurvival$track,left,top,182,5);
        if(width==0)return;
        boolean low=value<=.20f;
        if(low){g.flush();g.setColor(1f,.45f,.25f,1f);}
        try{g.blitSprite(hzsurvival$fill,182,5,0,0,left,top,width,5);}
        finally{if(low){g.flush();g.setColor(1f,1f,1f,1f);}}
    }

    @Inject(method="render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",at=@At("RETURN"))
    private void fieldmed$afterGui(GuiGraphics graphics,DeltaTracker delta,CallbackInfo ci){
        TacticalHudPass.render(graphics);
    }
}

