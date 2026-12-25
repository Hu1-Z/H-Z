package dev.fieldmed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import dev.fieldmed.BodyPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;

/** Dedicated pass after Gui.render returns, outside cancellable GUI events and layers. */
public final class TacticalHudPass {
    private static long lastSignature=Long.MIN_VALUE;
    private static int checkedTick=Integer.MIN_VALUE;
    private static Object lastPlayer;
    private TacticalHudPass(){}
    public static void render(GuiGraphics previous){
        Minecraft mc=Minecraft.getInstance();
        if(mc.screen instanceof KitScreen)return; // the kit draws above its own dimmer
        renderPass(previous,false,1f);
    }
    static void renderInventory(GuiGraphics previous,float kitScale){
        renderPass(previous,true,kitScale);
    }
    private static void renderPass(GuiGraphics previous,boolean inventory,float kitScale){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.options.hideGui||mc.player.isSpectator()
            ||mc.getOverlay()!=null||mc.screen instanceof HealthScreen)return;
        previous.flush();
        // Fresh pose and scissor stack; no inherited layer Z or damage-overlay tint.
        GuiGraphics g=new GuiGraphics(mc,previous.bufferSource());
        RenderSystem.disableScissor();
        RenderSystem.colorMask(true,true,true,true);
        RenderSystem.setShaderColor(1f,1f,1f,1f);
        RenderSystem.resetTextureMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        TacticalUi.hudPass=true;
        try{
            CompoundTag state=FieldMedicineClient.condition();
            if(inventory){
                float scale=HudPlacement.inventoryScale(g.guiWidth(),kitScale);
                g.pose().pushPose();
                try{
                    g.pose().translate(g.guiWidth()-105*scale-2,g.guiHeight()-23*scale,0);
                    g.pose().scale(scale,scale,1);
                    TacticalUi.vitalsAt(g,mc.player,state,0,0);
                    g.flush();
                }finally{g.pose().popPose();}
                // The kit already shows real front/back plates beside the vest.
            }else{
                TacticalUi.vitals(g,mc.player,state);
                TacticalGear.plateHud(g,mc.player);
                g.flush();
            }
            // Report only state transitions, not every frame or every hit.
            if(lastPlayer!=mc.player){lastPlayer=mc.player;lastSignature=Long.MIN_VALUE;checkedTick=Integer.MIN_VALUE;}
            if(checkedTick!=mc.player.tickCount){
                checkedTick=mc.player.tickCount;
                long signature=mc.gameMode==null?-1:mc.gameMode.getPlayerMode().ordinal();
                signature=signature*4+(state.getInt("blood")<=1000?0:state.getInt("blood")<=2000?1:2);
                signature=signature*4+Math.clamp(state.getInt("bleed"),0,3);
                for(BodyPart part:BodyPart.ALL)if(!part.extra())signature=signature*4+Math.clamp(state.getByte(part.name()+"_grade"),0,3);
                if(signature!=lastSignature){
                    lastSignature=signature;
                    LogUtils.getLogger().info("Field Medicine HUD: rendered, grade signature={}, snapshot={}, blood={}, bleed={}",
                        signature,state.contains("blood",99),state.getInt("blood"),state.getInt("bleed"));
                }
            }
        }finally{
            TacticalUi.hudPass=false;
            g.setColor(1f,1f,1f,1f);
            RenderSystem.setShaderColor(1f,1f,1f,1f);
            RenderSystem.disableDepthTest();
            RenderSystem.disableBlend();
        }
    }
}
