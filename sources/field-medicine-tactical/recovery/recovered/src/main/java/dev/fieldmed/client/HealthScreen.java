package dev.fieldmed.client;

import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.Temperature;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

final class HealthScreen extends Screen {
    private static final ResourceLocation SKELETON=FieldMedicine.id("textures/gui/skeleton_regions.png");
    private static final int CARD_W=114,CARD_H=34;
    // Approved first concept: one status strip, three rows, enlarged central scan.
    private static final Row[] ROWS={
        new Row(BodyPart.HEAD,8,80,193,85),
        new Row(BodyPart.CHEST,278,80,210,120),
        new Row(BodyPart.LEFT_ARM,8,139,163,151),
        new Row(BodyPart.RIGHT_ARM,278,139,237,151),
        new Row(BodyPart.LEFT_LEG,8,198,181,217),
        new Row(BodyPart.RIGHT_LEG,278,198,219,217)
    };
    private static final Row[] COMPACT_ROWS={
        new Row(BodyPart.HEAD,8,68,193,80),
        new Row(BodyPart.CHEST,278,68,210,105),
        new Row(BodyPart.LEFT_ARM,8,113,170,127),
        new Row(BodyPart.RIGHT_ARM,278,113,230,127),
        new Row(BodyPart.LEFT_LEG,8,158,185,173),
        new Row(BodyPart.RIGHT_LEG,278,158,215,173)
    };
    private static final Row[] EXTRAS={
        new Row(BodyPart.LEFT_TOE,8,212,0,0),
        new Row(BodyPart.GROIN,143,212,0,0),
        new Row(BodyPart.RIGHT_TOE,278,212,0,0)
    };
    private int left,top,panelHeight,mx,my;
    private float scale;
    HealthScreen(){super(Component.translatable("fieldmed.screen.title"));}
    private boolean expanded(){return FieldMedicineClient.condition().getBoolean("expanded");}
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean shouldCloseOnEsc(){return true;}
    @Override protected void init(){
        panelHeight=TacticalUi.panelHeight();
        scale=TacticalLayout.scale(width,height,panelHeight);
        left=TacticalLayout.left(width,scale);top=TacticalLayout.top(height,panelHeight,scale);
        TacticalCursor.restore(this);
    }
    private void mouse(double x,double y){
        mx=TacticalLayout.local(x,left,scale);my=TacticalLayout.local(y,top,scale);
    }
    private boolean inside(int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    private static int color(BodyPart.Grade grade){
        return TacticalUi.limbColor(grade);
    }
    private void label(GuiGraphics g,Component text,int x,int y,int max,int color){
        g.drawString(font,font.plainSubstrByWidth(text.getString(),max),x,y,color,false);
    }
    private void iconButton(GuiGraphics g,String icon,int x,int y,boolean selected){
        TacticalUi.cell(g,x,y,18,18,inside(x,y,18,18),selected,true);
        TacticalUi.icon(g,icon,x+3,y+3,12,selected?TacticalUi.ACCENT:TacticalUi.MUTED);
    }
    private Row[] rows(){return expanded()?COMPACT_ROWS:ROWS;}
    private void drawHeader(GuiGraphics g,CompoundTag state){
        int blood=state.getInt("blood"),degrees=state.getInt("degrees");
        boolean synced=state.contains("blood",99),thermal=synced&&state.getBoolean("thermal");
        Temperature.Stage temp=Temperature.stage(degrees);
        int bleed=synced?Math.clamp(state.getInt("bleed"),0,3):0;
        if(synced)TacticalUi.blood(g,9,35,16,blood);
        else TacticalUi.outlinedIcon(g,"blood_0",9,35,16,TacticalUi.MUTED);
        g.drawString(font,synced?blood+" / 3000":"— / 3000",27,39,TacticalUi.INK,false);
        for(int x:new int[]{96,170,231,300})g.fill(x,33,x+1,51,TacticalUi.EDGE);
        TacticalUi.temperature(g,102,35,16,temp,thermal);
        g.drawString(font,thermal?String.format(Locale.ROOT,"%.2f °C",degrees/100.0):"—",120,39,thermal?temp.color:TacticalUi.MUTED,false);
        String climate=thermal?Component.translatable("fieldmed.climate."+state.getString("climate"),"|RATE|").getString().split("\\|RATE\\|",2)[0].strip():"—";
        var lines=font.split(Component.literal(climate),53);
        for(int i=0;i<Math.min(2,lines.size());i++)g.drawString(font,lines.get(i),175,lines.size()>1?34+i*10:39,TacticalUi.INK,false);
        String rate=thermal?String.format(Locale.ROOT,"%+.2f °C/м",state.getInt("netRate")/100.0):"—";
        label(g,Component.literal(rate),237,39,61,TacticalUi.INK);
        TacticalUi.icon(g,"wound",304,35,14,bleed>0?TacticalUi.RED:TacticalUi.MUTED);
        for(int i=1;i<=3;i++){
            int x=321+(i-1)*16;
            boolean selected=bleed==i;
            TacticalUi.cell(g,x,34,14,16,false,selected,true);
            g.drawCenteredString(font,i==1?"I":i==2?"II":"III",x+7,38,selected?TacticalUi.RED:TacticalUi.MUTED);
        }
        iconButton(g,"realistic",374,33,expanded());
        g.fill(3,59,397,60,TacticalUi.EDGE);
    }
    private void drawBody(GuiGraphics g,CompoundTag state){
        int y=66,bottom=expanded()?207:268;
        g.fill(137,y,263,bottom,TacticalUi.DARK);
        for(int x=140;x<263;x+=7)g.fill(x,y,x+1,bottom,0xFF303840);
        for(int yy=y+2;yy<bottom;yy+=7)g.fill(137,yy,263,yy+1,0xFF303840);
        int h=expanded()?139:194,w=Math.round(h*216f/314f);
        int sx=200-w/2,sy=y+1;
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        for(BodyPart part:BodyPart.ALL){
            if(part.extra()&&!expanded())continue;
            int color=color(BodyPart.Grade.byId(state.getByte(part.name()+"_grade")));
            g.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,1f);
            try{g.blit(SKELETON,sx,sy,w,h,0f,part.ordinal()*314f,216,314,216,314*BodyPart.ALL.length);g.flush();}
            finally{g.setColor(1f,1f,1f,1f);}
        }
    }
    private void line(GuiGraphics g,int x1,int x2,int y,int color){
        g.fill(Math.min(x1,x2),y,Math.max(x1,x2)+1,y+1,color);
    }
    private void limb(GuiGraphics g,CompoundTag state,Row r){
        BodyPart part=r.part;
        BodyPart.Grade grade=BodyPart.Grade.byId(state.getByte(part.name()+"_grade"));
        int gradeColor=color(grade);
        float hp=state.getFloat(part.name());
        boolean selected=state.getInt("target")==part.ordinal(),hover=r.inside(mx,my);
        if(!part.extra()){
            int near=r.x<TacticalLayout.WIDTH/2?r.x+CARD_W:r.x,mid=r.x<TacticalLayout.WIDTH/2?near+6:near-6;
            int c=selected||hover?gradeColor:TacticalUi.EDGE;
            line(g,near,mid,r.y+15,c);
            g.fill(mid,Math.min(r.y+15,r.pinY),mid+1,Math.max(r.y+15,r.pinY)+1,c);
            line(g,mid,r.pinX,r.pinY,c);
        }
        TacticalUi.cell(g,r.x,r.y,CARD_W,CARD_H,hover,selected,true);
        g.fill(r.x+5,r.y+4,r.x+CARD_W-5,r.y+7,TacticalUi.DARK);
        int length=Math.round((CARD_W-10)*Math.clamp(hp/part.max,0f,1f));
        if(length>0)g.fill(r.x+5,r.y+4,r.x+5+length,r.y+7,gradeColor);
        label(g,part.label(),r.x+5,r.y+12,CARD_W-10,TacticalUi.INK);
        g.drawString(font,Math.round(hp)+"/"+part.max+" HP",r.x+5,r.y+23,gradeColor,false);
    }
    /** No instructional footer; retain only operational controls. */
    private void controls(GuiGraphics g,CompoundTag state){
        int y=TacticalLayout.PANEL_BOTTOM-22;
        if(minecraft!=null&&minecraft.player!=null){
            var player=minecraft.player;
            double load=dev.fieldmed.StaminaSync.load(player);
            int energy=Math.round(dev.fieldmed.StaminaSync.fraction(player)*100);
            int energyColor=energy<=20?TacticalUi.RED:TacticalUi.INK;
            // Keep both values within the leftmost 114-pixel footer zone.
            TacticalUi.icon(g,"stamina",8,y+2,13,energyColor);
            g.drawString(font,dev.fieldmed.StaminaSync.ready(player)?energy+"/100":"—/100",23,y+5,energyColor,false);
            TacticalUi.icon(g,"load",65,y+2,13,TacticalUi.INK);
            String loadText=dev.fieldmed.StaminaSync.ready(player)?String.format(Locale.ROOT,"+%.2f%%",load):"—%";
            if(font.width(loadText)>36)loadText=String.format(Locale.ROOT,"+%.0f%%",load);
            g.drawString(font,loadText,80,y+5,load>=100?TacticalUi.RED:load>80?0xFFC6AB6E:TacticalUi.INK,false);
        }
        if(BodyPart.byId(state.getInt("target"))!=null)iconButton(g,"reset",374,y,false);
        if(minecraft!=null&&minecraft.player!=null&&minecraft.player.isCreative()){
            TacticalUi.cell(g,190,y,82,18,inside(190,y,82,18),false,true);
            g.drawCenteredString(font,"Вылечить всё",231,y+5,TacticalUi.INK);
        }
        if(expanded()){
            iconButton(g,"temperature_4",278,y,state.getBoolean("thermal"));
            if(state.getBoolean("thermalAdmin"))iconButton(g,"settings",300,y,false);
            iconButton(g,"health",322,y,false);
            iconButton(g,"snowflake",344,y,false);
        }
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        if(panelHeight!=TacticalUi.panelHeight())init();
        mouse(x,y);
        CompoundTag state=FieldMedicineClient.condition();
        g.fill(0,0,width,height,TacticalUi.DIM);
        g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(scale,scale,1);
        TacticalUi.tabs(g,0,0,1,mx,my);
        TacticalUi.close(g,TacticalLayout.WIDTH-18,1,inside(TacticalLayout.WIDTH-18,1,18,18));
        TacticalUi.panel(g,0,23,TacticalLayout.WIDTH,TacticalLayout.PANEL_BOTTOM-23);
        drawHeader(g,state);drawBody(g,state);
        for(Row r:rows())limb(g,state,r);
        if(expanded())for(Row r:EXTRAS)limb(g,state,r);
        controls(g,state);g.pose().popPose();
        Component tooltip=null;
        if(inside(374,33,18,18))tooltip=Component.translatable(expanded()?"fieldmed.screen.disable":"fieldmed.screen.realistic");
        else if(inside(374,TacticalLayout.PANEL_BOTTOM-22,18,18)&&BodyPart.byId(state.getInt("target"))!=null)tooltip=Component.translatable("fieldmed.screen.reset");
        else if(inside(8,33,87,20))tooltip=HealthHud.bloodStatus(state);
        else if(inside(8,TacticalLayout.PANEL_BOTTOM-22,58,18))tooltip=Component.literal("Выносливость");
        else if(inside(65,TacticalLayout.PANEL_BOTTOM-22,55,18))tooltip=Component.literal("Нагрузка экипировки и переносимых вещей");
        else if(expanded()){
            int cy=TacticalLayout.PANEL_BOTTOM-22;
            if(inside(278,cy,18,18))tooltip=Component.translatable("fieldmed.temp.toggle");
            else if(state.getBoolean("thermalAdmin")&&inside(300,cy,18,18))tooltip=Component.translatable("fieldmed.temp.settings");
            else if(inside(322,cy,18,18))tooltip=Component.translatable("fieldmed.heal.button");
            else if(inside(344,cy,18,18))tooltip=Component.literal("Обморожение — приводит к гибели персонажа");
        }
        if(tooltip!=null)g.renderTooltip(font,tooltip,x,y);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button!=0)return false;
        mouse(x,y);
        int tab=TacticalLayout.tabAt(mx,my,1);
        if(tab>=0){if(tab!=1)TacticalUi.navigate(tab,this);return true;}
        if(inside(TacticalLayout.WIDTH-18,1,18,18)){onClose();return true;}
        if(inside(374,33,18,18)){
            if(expanded())FieldMedicineClient.select(-2);
            else minecraft.setScreen(new RealisticAccessScreen(this));
            return true;
        }
        if(inside(374,TacticalLayout.PANEL_BOTTOM-22,18,18)&&BodyPart.byId(FieldMedicineClient.condition().getInt("target"))!=null){
            FieldMedicineClient.select(-1);return true;
        }
        if(minecraft.player!=null&&minecraft.player.isCreative()&&inside(190,TacticalLayout.PANEL_BOTTOM-22,82,18)){
            FieldMedicineClient.select(-6);return true;
        }
        if(expanded()){
            int cy=TacticalLayout.PANEL_BOTTOM-22;
            if(inside(278,cy,18,18)){FieldMedicineClient.select(-4);return true;}
            if(inside(300,cy,18,18)&&FieldMedicineClient.condition().getBoolean("thermalAdmin")){
                minecraft.setScreen(new ThermalScreen(this));return true;
            }
            if(inside(322,cy,18,18)){FieldMedicineClient.select(-3);return true;}
            if(inside(344,cy,18,18)){
                minecraft.setScreen(new ConfirmScreen(confirmed->{
                    if(confirmed){FieldMedicineClient.select(-5);minecraft.setScreen(null);}
                    else minecraft.setScreen(this);
                },Component.literal("Обморожение"),Component.literal("Это действие приведёт к гибели персонажа. Продолжить?")));
                return true;
            }
            for(Row r:EXTRAS)if(r.inside(mx,my)){FieldMedicineClient.select(r.part.ordinal());return true;}
        }
        for(Row r:rows())if(r.inside(mx,my)){FieldMedicineClient.select(r.part.ordinal());return true;}
        return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(minecraft.options.keyInventory.matches(key,scan)){TacticalUi.navigate(0,this);return true;}
        if(FieldMedicineClient.OPEN.matches(key,scan)){onClose();return true;}
        return super.keyPressed(key,scan,mods);
    }
    private record Row(BodyPart part,int x,int y,int pinX,int pinY){
        boolean inside(int mx,int my){return mx>=x&&mx<x+CARD_W&&my>=y&&my<y+CARD_H;}
    }
}

