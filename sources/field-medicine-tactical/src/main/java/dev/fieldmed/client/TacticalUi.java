package dev.fieldmed.client;

import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Temperature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

final class TacticalUi {
    static final int PANEL=0xF20A1411, WELL=0xFF13201A, EDGE=0xFF435950, DARK=0xFF080F0C,
        HOVER=0xFF21362A, ACCENT=0xFF80B59B, INK=0xFFD0DAD3, MUTED=0xFF82958A,
        GHOST=0xFF536F60, RED=0xFFC66865;
    static final String[] TAB_ICONS={"backpack","health","factions","quests","craft"};
    static final String[] TAB_NAMES={"Инвентарь","Здоровье","Фракции","Квесты","Создание"};
    private static final Map<String,ResourceLocation> ICONS=new HashMap<>();
    private TacticalUi() {}
    static Font font(){ return Minecraft.getInstance().font; }
    static void icon(GuiGraphics g,String name,int x,int y,int size,int color){
        ResourceLocation id=ICONS.computeIfAbsent(name,k->FieldMedicine.id("textures/gui/tactical/"+k+".png"));
        g.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,((color>>>24)&255)/255f);
        try {g.blit(id,x,y,size,size,0f,0f,64,64,64,64);}
        finally {g.setColor(1f,1f,1f,1f);}
    }
    static void wideIcon(GuiGraphics g,String name,int x,int y,int w,int h,int color){
        ResourceLocation id=ICONS.computeIfAbsent(name,k->FieldMedicine.id("textures/gui/tactical/"+k+".png"));
        g.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,1f);
        try{g.blit(id,x,y,w,h,0f,16f,64,32,64,64);}
        finally{g.setColor(1f,1f,1f,1f);}
    }
    static void panel(GuiGraphics g,int x,int y,int w,int h){
        g.fillGradient(x,y,x+w,y+h,0xF015241C,PANEL);
        g.renderOutline(x,y,w,h,EDGE);
        g.fill(x+2,y+2,x+w-2,y+3,0xFF263C30);
        g.fill(x+2,y+h-3,x+w-2,y+h-2,DARK);
    }
    static void cell(GuiGraphics g,int x,int y,int w,int h,boolean hover,boolean selected,boolean active){
        g.fillGradient(x,y,x+w,y+h,active?(hover?HOVER:WELL):0xFF111B15,active?(hover?0xFF14271C:0xFF0C1710):DARK);
        g.renderOutline(x,y,w,h,selected||hover&&active?ACCENT:EDGE);
        g.fill(x+1,y+h-2,x+w-1,y+h-1,DARK);
    }
    static void tabs(GuiGraphics g,int x,int y,int selected,int mx,int my){
        for(int i=0;i<5;i++){
            int tx=x+TacticalLayout.tabX(i,selected),w=TacticalLayout.tabWidth(i,selected);
            boolean hover=mx>=tx&&mx<tx+w&&my>=y&&my<y+20;
            cell(g,tx,y,w,20,hover,i==selected,true);
            icon(g,TAB_ICONS[i],tx+3,y+3,14,i==selected?ACCENT:MUTED);
            if(i==selected)g.drawString(font(),font().plainSubstrByWidth(TAB_NAMES[i],w-23),tx+21,y+6,INK,false);
        }
    }
    static void close(GuiGraphics g,int x,int y,boolean hover){
        cell(g,x,y,18,18,hover,false,true);
        icon(g,"close",x+3,y+3,12,INK);
    }
    static void outlinedIcon(GuiGraphics g,String name,int x,int y,int size,int color){
        icon(g,name,x-1,y,size,0xFF080E0B);
        icon(g,name,x+1,y,size,0xFF080E0B);
        icon(g,name,x,y-1,size,0xFF080E0B);
        icon(g,name,x,y+1,size,0xFF080E0B);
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
    static void vitals(GuiGraphics g,Player player,CompoundTag state){
        int bleed=state.getInt("bleed");
        int count=bleed>0?5:4;
        int x=g.guiWidth()-count*20-5;
        int y=g.guiHeight()-23;
        if(x<g.guiWidth()/2+100)y-=28;
        float food=player.getFoodData().getFoodLevel()/20f;
        float hp=player.getHealth()/Math.max(1f,player.getMaxHealth());
        outlinedIcon(g,"food_"+level(food),x,y,18,grade(food));
        temperature(g,x+20,y,18,Temperature.stage(state.getInt("degrees")),state.getBoolean("thermal"));
        blood(g,x+40,y,18,state.getInt("blood"));
        outlinedIcon(g,"health_"+level(hp),x+60,y,18,grade(hp));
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
    static int panelHeight(){return FieldMedicineClient.condition().getBoolean("expanded")?TacticalLayout.EXPANDED_HEIGHT:TacticalLayout.HEIGHT;}
    static void navigate(int tab,net.minecraft.client.gui.screens.Screen current){
        Minecraft mc=Minecraft.getInstance();
        TacticalCursor.remember(current);
        if(tab==0||tab==4){
            if(KitClient.enabled()){KitScreen.requestCraft(tab==4);KitClient.send("open");}
            else if(mc.player!=null)mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        }
        else if(tab==1){mc.setScreen(new HealthScreen());}
        else if(tab==2||tab==3){TacticalNpcScreens.open(tab);}
    }
}
