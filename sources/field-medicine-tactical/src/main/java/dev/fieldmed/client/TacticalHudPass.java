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
    private static int plateBand(float value){return value<0?0:value==0?1:value<=.25f?2:3;}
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
                HudPlacement.Position p=HudPlacement.inventory(g.guiWidth(),g.guiHeight(),kitScale);
                g.pose().pushPose();
                try{
                    g.pose().translate(p.x(),p.y(),0);
                    g.pose().scale(p.scale(),p.scale(),1);
                    TacticalUi.vitalsAt(g,mc.player,state,0,0);
                    g.flush();
                }finally{g.pose().popPose();}
                TacticalGear.plateHudInventory(g,mc.player,kitScale);
                g.flush();
            }else{
                if(mc.screen==null&&KitClient.enabled()){
                    int x=g.guiWidth()/2-90,y=g.guiHeight()-20;
                    for(int i=0;i<3;i++)if(mc.player.getInventory().getItem(i).isEmpty())
                        TacticalUi.hotbarGhost(g,i,x+i*20,y);
                }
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
                // Include changes in the plate status (absent/broken/low/healthy).
                var chest=mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
                float f=dev.fieldmed.PlateStatus.resolve(state,chest,true),b=dev.fieldmed.PlateStatus.resolve(state,chest,false);
                signature=signature*4+plateBand(f);
                signature=signature*4+plateBand(b);
                if(signature!=lastSignature){
                    lastSignature=signature;
                    LogUtils.getLogger().info("Field Medicine HUD: rendered, signature={}, snapshot={}, blood={}, bleed={}, F={}, B={}, chest={}",
                        signature,state.contains("blood",99),state.getInt("blood"),state.getInt("bleed"),f,b,chest.getItem());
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
