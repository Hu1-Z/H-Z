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
    private static final Row[] ROWS={
        new Row(BodyPart.HEAD,8,62,192,73),
        new Row(BodyPart.CHEST,278,62,210,96),
        new Row(BodyPart.LEFT_ARM,8,107,169,113),
        new Row(BodyPart.RIGHT_ARM,278,107,235,113),
        new Row(BodyPart.LEFT_LEG,8,152,186,149),
        new Row(BodyPart.RIGHT_LEG,278,152,215,149)
    };
    private static final Row[] EXTRAS={
        new Row(BodyPart.LEFT_TOE,8,193,0,0),
        new Row(BodyPart.GROIN,143,193,0,0),
        new Row(BodyPart.RIGHT_TOE,278,193,0,0)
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
        return switch(grade){case GREEN->TacticalUi.ACCENT;case YELLOW->0xFFC6AB6E;case RED->TacticalUi.RED;case GREY->0xFF778084;};
    }
    private void label(GuiGraphics g,Component text,int x,int y,int max,int color){
        g.drawString(font,font.plainSubstrByWidth(text.getString(),max),x,y,color,false);
    }
    private void iconButton(GuiGraphics g,String icon,int x,int y,boolean selected){
        TacticalUi.cell(g,x,y,18,18,inside(x,y,18,18),selected,true);
        TacticalUi.icon(g,icon,x+3,y+3,12,selected?TacticalUi.ACCENT:TacticalUi.MUTED);
    }
    private void drawHeader(GuiGraphics g,CompoundTag state){
        int blood=state.getInt("blood");
        TacticalUi.blood(g,8,28,18,blood);
        g.drawString(font,blood+" / 3000",28,34,TacticalUi.INK,false);
        int degrees=state.getInt("degrees");
        Temperature.Stage temp=Temperature.stage(degrees);
        boolean thermal=state.getBoolean("thermal");
        TacticalUi.temperature(g,102,28,18,temp,thermal);
        g.drawString(font,thermal?String.format(Locale.ROOT,"%.2f °C",degrees/100.0):"—",123,34,thermal?temp.color:TacticalUi.MUTED,false);
        if(thermal){
            String rate=String.format(Locale.ROOT,"%+.2f",state.getInt("netRate")/100.0);
            label(g,Component.translatable("fieldmed.climate."+state.getString("climate"),rate),102,46,142,TacticalUi.MUTED);
        }
        int bleed=state.getInt("bleed");
        if(bleed>0){
            TacticalUi.bleeding(g,333,28,18,bleed);
            label(g,HealthHud.bloodStatus(state),8,46,92,TacticalUi.RED);
        }else label(g,HealthHud.bloodStatus(state),8,46,92,color(HealthHud.bloodGrade(blood)));
        iconButton(g,"realistic",374,28,expanded());
        g.fill(7,57,393,58,TacticalUi.EDGE);
    }
    private void drawBody(GuiGraphics g,CompoundTag state){
        g.fill(137,60,263,187,TacticalUi.DARK);
        for(int x=140;x<263;x+=8)g.fill(x,60,x+1,187,0xFF222A31);
        for(int y=62;y<187;y+=8)g.fill(137,y,263,y+1,0xFF222A31);
        for(BodyPart part:BodyPart.ALL){
            if(part.extra()&&!expanded())continue;
            int color=color(BodyPart.Grade.byId(state.getByte(part.name()+"_grade")));
            g.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,1f);
            try{g.blit(SKELETON,156,59,88,128,0f,part.ordinal()*314f,216,314,216,314*BodyPart.ALL.length);}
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
    private void footer(GuiGraphics g,CompoundTag state){
        int y=TacticalLayout.PANEL_BOTTOM-45;
        g.fill(7,y-3,393,y-2,TacticalUi.EDGE);
        BodyPart selected=BodyPart.byId(state.getInt("target"));
        Component status=selected==null?Component.translatable("fieldmed.screen.auto"):Component.translatable("fieldmed.screen.selected",selected.label());
        label(g,status,8,y+1,348,TacticalUi.INK);
        if(selected!=null)iconButton(g,"reset",374,y-1,false);
        label(g,Component.translatable("fieldmed.screen.use"),8,y+13,384,TacticalUi.MUTED);
        if(expanded()){
            int controls=TacticalLayout.PANEL_BOTTOM-22;
            iconButton(g,"temperature_4",8,controls,state.getBoolean("thermal"));
            if(state.getBoolean("thermalAdmin"))iconButton(g,"settings",30,controls,false);
            iconButton(g,"health",52,controls,false);
            iconButton(g,"snowflake",74,controls,false);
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
        for(Row r:ROWS)limb(g,state,r);
        if(expanded())for(Row r:EXTRAS)limb(g,state,r);
        footer(g,state);g.pose().popPose();
        Component tooltip=null;
        if(inside(374,28,18,18))tooltip=Component.translatable(expanded()?"fieldmed.screen.disable":"fieldmed.screen.realistic");
        else if(inside(374,TacticalLayout.PANEL_BOTTOM-46,18,18)&&BodyPart.byId(state.getInt("target"))!=null)tooltip=Component.translatable("fieldmed.screen.reset");
        else if(expanded()){
            int cy=TacticalLayout.PANEL_BOTTOM-22;
            if(inside(8,cy,18,18))tooltip=Component.translatable("fieldmed.temp.toggle");
            else if(state.getBoolean("thermalAdmin")&&inside(30,cy,18,18))tooltip=Component.translatable("fieldmed.temp.settings");
            else if(inside(52,cy,18,18))tooltip=Component.translatable("fieldmed.heal.button");
            else if(inside(74,cy,18,18))tooltip=Component.literal("Обморожение — приводит к гибели персонажа");
        }
        if(tooltip!=null)g.renderTooltip(font,tooltip,x,y);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button!=0)return false;
        mouse(x,y);
        int tab=TacticalLayout.tabAt(mx,my,1);
        if(tab>=0){if(tab!=1)TacticalUi.navigate(tab,this);return true;}
        if(inside(TacticalLayout.WIDTH-18,1,18,18)){onClose();return true;}
        if(inside(374,28,18,18)){
            if(expanded())FieldMedicineClient.select(-2);
            else minecraft.setScreen(new RealisticAccessScreen(this));
            return true;
        }
        if(inside(374,TacticalLayout.PANEL_BOTTOM-46,18,18)&&BodyPart.byId(FieldMedicineClient.condition().getInt("target"))!=null){
            FieldMedicineClient.select(-1);return true;
        }
        if(expanded()){
            int cy=TacticalLayout.PANEL_BOTTOM-22;
            if(inside(8,cy,18,18)){FieldMedicineClient.select(-4);return true;}
            if(inside(30,cy,18,18)&&FieldMedicineClient.condition().getBoolean("thermalAdmin")){
                minecraft.setScreen(new ThermalScreen(this));return true;
            }
            if(inside(52,cy,18,18)){FieldMedicineClient.select(-3);return true;}
            if(inside(74,cy,18,18)){
                minecraft.setScreen(new ConfirmScreen(confirmed->{
                    if(confirmed){FieldMedicineClient.select(-5);minecraft.setScreen(null);}
                    else minecraft.setScreen(this);
                },Component.literal("Обморожение"),Component.literal("Это действие приведёт к гибели персонажа. Продолжить?")));
                return true;
            }
            for(Row r:EXTRAS)if(r.inside(mx,my)){FieldMedicineClient.select(r.part.ordinal());return true;}
        }
        for(Row r:ROWS)if(r.inside(mx,my)){FieldMedicineClient.select(r.part.ordinal());return true;}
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
