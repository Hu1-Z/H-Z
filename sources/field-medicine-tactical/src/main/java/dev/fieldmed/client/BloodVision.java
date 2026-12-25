package dev.fieldmed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Pre;

/** No post-chain or framebuffer mutation from a GUI callback.
 * Preserve blood-loss visual feedback with an ordinary translucent overlay. */
final class BloodVision {
    private BloodVision(){}
    static void render(Pre event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.player.isCreative()||mc.player.isSpectator()||!FieldMedicineClient.hasStatus())return;
        int blood=FieldMedicineClient.condition().getInt("blood");
        if(blood>2000)return;
        GuiGraphics g=event.getGuiGraphics();
        g.fill(0,0,g.guiWidth(),g.guiHeight(),blood<=1000?0x503B3B40:0x263B3B40);
        g.flush();
    }
    static void reload(){}
}
