package dev.fieldmed.client;

import dev.fieldmed.FieldMedicine;
import dev.fieldmed.BodyPart;
import dev.fieldmed.Temperature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

final class TacticalUi {
    // Operator-approved steel / graphite palette. Status colors remain semantic.
    static final int PANEL=0xFF161B21, WELL=0xFF222A31, EDGE=0xFF45525B, DARK=0xFF0B0E12,
        HOVER=0xFF303A43, ACCENT=0xFF7F9FB1, INK=0xFFE4E8EC, MUTED=0xFFA6B1BA,
        GHOST=0xFFA6B1BA, WEAPON_GHOST=0xFFD1D8DE, RED=0xFFA24A4A;
    static final int DIM=0x900B0E12, DISABLED=0xFF303840;
    static final String[] TAB_ICONS={"backpack","health","factions","quests"};
    static final String[] TAB_NAMES={"Инвентарь","Здоровье","Фракции","Квесты"};
    private static final Map<String,ResourceLocation> ICONS=new HashMap<>();
    static boolean hudPass;
    private TacticalUi() {}
    static Font font(){ return Minecraft.getInstance().font; }
    private static void image(GuiGraphics g,String name,int x,int y,int w,int h,int u,int v,int sw,int sh,int tw,int th,int color){
        ResourceLocation id=ICONS.computeIfAbsent(name,k->FieldMedicine.id("textures/gui/tactical/"+k+".png"));
        g.flush();
        if(hudPass)RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,((color>>>24)&255)/255f);
        try{g.blit(id,x,y,w,h,(float)u,(float)v,sw,sh,tw,th);}
        finally{g.setColor(1f,1f,1f,1f);RenderSystem.disableBlend();}
    }
    static void icon(GuiGraphics g,String name,int x,int y,int size,int color){
        image(g,name,x,y,size,size,0,0,128,128,128,128,color);
    }
    static void wideIcon(GuiGraphics g,String name,int x,int y,int w,int h,int color){
        image(g,name,x,y,w,h,0,0,256,80,256,80,color);
    }
    static void panel(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,DARK);
        g.fillGradient(x+1,y+1,x+w-1,y+h-1,0xFF222A31,PANEL);
        g.renderOutline(x,y,w,h,EDGE);
        g.renderOutline(x+2,y+2,w-4,h-4,0xFF303840);
    }
    static void cell(GuiGraphics g,int x,int y,int w,int h,boolean hover,boolean selected,boolean active){
        int border=selected?ACCENT:hover&&active?0xFF7F9FB1:EDGE;
        g.fill(x,y,x+w,y+h,DARK);
        g.fillGradient(x+1,y+1,x+w-1,y+h-1,active?(hover?HOVER:WELL):0xFF181E24,
                active?(hover?0xFF242D35:0xFF161B21):0xFF10151A);
        g.renderOutline(x,y,w,h,border);
        if(w>=30&&h>=26){
            int detail=selected?ACCENT:0xFF56636D;
            g.hLine(x+2,x+6,y+2,detail);g.vLine(x+2,y+2,y+6,detail);
            g.hLine(x+w-7,x+w-3,y+2,detail);g.vLine(x+w-3,y+2,y+6,detail);
            g.hLine(x+2,x+6,y+h-3,detail);g.vLine(x+2,y+h-7,y+h-3,detail);
            g.hLine(x+w-7,x+w-3,y+h-3,detail);g.vLine(x+w-3,y+h-7,y+h-3,detail);
        }
    }
    static void tabs(GuiGraphics g,int x,int y,int selected,int mx,int my){
        for(int i=0;i<4;i++){
            int tx=x+TacticalLayout.tabX(i,selected),w=TacticalLayout.tabWidth(i,selected);
            boolean hover=mx>=tx&&mx<tx+w&&my>=y&&my<y+20;
            cell(g,tx,y,w,20,hover,i==selected,true);
            icon(g,TAB_ICONS[i],tx+3,y+4,12,i==selected?ACCENT:MUTED);
            g.drawString(font(),font().plainSubstrByWidth(TAB_NAMES[i],w-18),tx+17,y+6,i==selected?INK:MUTED,false);
        }
    }
    static void close(GuiGraphics g,int x,int y,boolean hover){
        cell(g,x,y,18,18,hover,false,true);
        icon(g,"close",x+3,y+3,12,INK);
    }
    static void outlinedIcon(GuiGraphics g,String name,int x,int y,int size,int color){
        icon(g,name,x-1,y,size,0xFF0B0E12);
        icon(g,name,x+1,y,size,0xFF0B0E12);
        icon(g,name,x,y-1,size,0xFF0B0E12);
        icon(g,name,x,y+1,size,0xFF0B0E12);
        icon(g,name,x,y,size,color);
    }
    static void item(GuiGraphics g,ItemStack stack,int x,int y,int size){
        if(stack.isEmpty())return;
        PoseStack p=g.pose();p.pushPose();
        try{
            p.translate(x,y,0);
            p.scale(size/16f,size/16f,1);
            g.renderItem(stack,0,0);
            g.renderItemDecorations(font(),stack,0,0);
        }finally{p.popPose();}
    }
    static int grade(float ratio){ return ratio<=.25f?RED:ratio<.55f?0xFFCCAC65:INK; }
    static int level(float ratio){ return Math.max(0,Math.min(20,(int)Math.ceil(ratio*20))); }
    static void blood(GuiGraphics g,int x,int y,int size,int blood){
        outlinedIcon(g,"blood_"+level(blood/3000f),x,y,size,blood<=0?0xFF778084:blood<=1000?RED:blood<=2000?0xFFCCAC65:INK);
    }
    static void temperature(GuiGraphics g,int x,int y,int size,Temperature.Stage stage,boolean on){
        outlinedIcon(g,"temperature_"+(on?Math.max(0,Math.min(4,stage.ordinal())):0),x,y,size,on?stage.color:MUTED);
    }
    static void bleeding(GuiGraphics g,int x,int y,int size,int severity){
        if(severity<=0)return;
        outlinedIcon(g,"wound",x,y,size,RED);
        String mark=switch(Math.min(3,severity)){case 1->"I";case 2->"II";default->"III";};
        g.drawString(font(),mark,x+size-3,y+size-7,RED,true);
    }
    private static final BodyPart[] HUD_PARTS={BodyPart.HEAD,BodyPart.CHEST,BodyPart.LEFT_ARM,BodyPart.RIGHT_ARM,BodyPart.LEFT_LEG,BodyPart.RIGHT_LEG};
    static int limbColor(BodyPart.Grade grade){
        return switch(grade){case GREEN->ACCENT;case YELLOW->0xFFC6AB6E;case RED->RED;case GREY->0xFF778084;};
    }
    static void body(GuiGraphics g,CompoundTag state,int x,int y,int size){
        icon(g,"body_outline",x,y,size,DARK);
        for(BodyPart part:HUD_PARTS){
            String key=part.name()+"_grade";
            int color=state.contains(key,99)?limbColor(BodyPart.Grade.byId(state.getByte(key))):MUTED;
            icon(g,"body_"+part.name().toLowerCase(java.util.Locale.ROOT),x,y,size,color);
        }
    }
    static void vitals(GuiGraphics g,Player player,CompoundTag state){
        HudPlacement.Position p=HudPlacement.world(g.guiWidth(),g.guiHeight(),player.getMainArm()==net.minecraft.world.entity.HumanoidArm.LEFT);
        g.pose().pushPose();
        try{
            g.pose().translate(p.x(),p.y(),0);
            g.pose().scale(p.scale(),p.scale(),1);
            vitalsAt(g,player,state,0,0);
            g.flush();
        }finally{g.pose().popPose();}
    }
    static void vitalsAt(GuiGraphics g,Player player,CompoundTag state,int x,int y){
        boolean synced=state.contains("blood",99);
        int bleed=synced?state.getInt("bleed"):0;
        // Reserve the bleeding position, so the four base gauges never jump during combat.
        float food=player.getFoodData().getFoodLevel()/20f;
        outlinedIcon(g,"food_"+level(food),x,y,18,grade(food));
        if(synced){
            temperature(g,x+20,y,18,Temperature.stage(state.getInt("degrees")),state.getBoolean("thermal"));
            blood(g,x+40,y,18,state.getInt("blood"));
        }else{
            // Unknown until first server snapshot: muted outlines, not invented blood/temp.
            outlinedIcon(g,"temperature_0",x+20,y,18,MUTED);
            outlinedIcon(g,"blood_0",x+40,y,18,MUTED);
        }
        body(g,state,x+60,y,18);
        if(bleed>0)bleeding(g,x+80,y,18,bleed);
        int rate=state.getInt("netRate");
        if(rate!=0&&state.getBoolean("thermal")){
            int color=rate>0?0xFFC9A165:0xFF78AFC6;
            for(int i=0;i<3;i++){
                int yy=y+2+(rate>0?i:2-i);
                g.fill(x+37-i,yy,x+38+i,yy+1,color);
            }
        }
    }
    /** Front and rear integrity use the real FP plate values, not armor-item damage. */
    static void plateGauge(GuiGraphics g,int x,int y,int w,int h,float integrity,String side){
        // The HUD reserves these two positions even with no carrier/plate.
        boolean absent=!Float.isFinite(integrity)||integrity<0f;
        float ratio=absent?0f:Math.clamp(integrity,0f,1f);
        int color=ratio<=.25f?RED:ACCENT;
        int filled=Math.round(ratio*(h-2));
        for(int row=0;row<h;row++){
            int inset=row<3?3-row:row>=h-2?row-(h-3):0;
            int l=x+inset,r=x+w-inset;
            g.fill(l,y+row,r,y+row+1,absent?DISABLED:EDGE);
            if(row>0&&row<h-1&&r-l>2){
                int inside=row>=h-1-filled?color:DARK;
                g.fill(l+1,y+row,r-1,y+row+1,inside);
            }
        }
        var pose=g.pose();pose.pushPose();
        try{
            pose.translate(x+w/2f,y+h/2f,0);pose.scale(.65f,.65f,1);
            g.drawString(font(),side,-font().width(side)/2,-4,absent?MUTED:ratio>=.55f?DARK:INK,false);
        }finally{pose.popPose();}
    }
    static void arrow(GuiGraphics g,int x,int y,int color){
        g.fill(x-6,y-1,x+2,y+2,color);
        for(int i=0;i<5;i++)g.fill(x+1+i,y-4+i,x+2+i,y+5-i,color);
    }
    static int panelHeight(){return TacticalLayout.HEIGHT;}
    static void navigate(int tab,net.minecraft.client.gui.screens.Screen current){
        Minecraft mc=Minecraft.getInstance();
        TacticalCursor.remember(current);
        if(tab==0){
            if(KitClient.enabled()){KitScreen.requestCraft(true);KitClient.send("open");}
            else if(mc.player!=null)mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        }
        else if(tab==1){mc.setScreen(new HealthScreen());}
        else if(tab==2||tab==3){TacticalNpcScreens.open(tab);}
    }
}

