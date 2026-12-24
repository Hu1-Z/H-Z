package dev.fieldmed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import java.util.*;
import noppes.npcs.client.TextBlockClient;
import noppes.npcs.controllers.FactionController;
import noppes.npcs.controllers.PlayerQuestController;
import noppes.npcs.controllers.data.Faction;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.Quest;
import noppes.npcs.api.handler.data.IQuestObjective;

/** Only client presentation changes. The same CustomNPCs data remains authoritative. */
final class TacticalNpcScreens {
    private TacticalNpcScreens(){}
    static void open(int tab){
        if(!ModList.get().isLoaded("customnpcs")){Links.open(tab==2?"factions":"quests");return;}
        try{Minecraft.getInstance().setScreen(new NpcScreen(tab));}
        catch(LinkageError|RuntimeException e){Links.open(tab==2?"factions":"quests");}
    }
    private static final class NpcScreen extends Screen{
        private final int tab;
        private final List<Standing> factions=new ArrayList<>();
        private final SortedMap<String,List<Quest>> categories=new TreeMap<>();
        private List<Quest> quests=List.of();
        private Quest selected;
        private String category;
        private TextBlockClient details;
        private int page,detailPage,objectivePage,categoryIndex,left,top,panelHeight,mx,my;
        private float scale;
        private boolean unavailable;
        NpcScreen(int tab){super(Component.literal(TacticalUi.TAB_NAMES[tab]));this.tab=tab;}
        @Override public boolean isPauseScreen(){return false;}
    @Override public boolean shouldCloseOnEsc(){return true;}
        @Override protected void init(){
            panelHeight=TacticalUi.panelHeight();
            scale=TacticalLayout.scale(width,height,panelHeight);
            left=TacticalLayout.left(width,scale);top=TacticalLayout.top(height,panelHeight,scale);
        TacticalCursor.restore(this);
            factions.clear();categories.clear();unavailable=false;
            try{
                if(tab==2){
                    var data=PlayerData.get(minecraft.player).factionData;
                    for(int id:data.factionData.keySet()){
                        Faction f=FactionController.instance.getFaction(id);
                        if(f!=null&&!f.hideFaction)factions.add(new Standing(f,data.factionData.get(id)));
                    }
                    factions.sort(Comparator.comparing(s->s.faction.name));
                }else{
                    for(Quest q:PlayerQuestController.getActiveQuests(minecraft.player)){
                        String name=q.category==null?"Без категории":q.category.title;
                        categories.computeIfAbsent(name,k->new ArrayList<>()).add(q);
                    }
                    for(List<Quest> list:categories.values())list.sort(Comparator.comparing(q->q.title));
                    updateCategory();
                }
            }catch(RuntimeException|LinkageError e){unavailable=true;}
        }
        private void updateCategory(){
            if(categories.isEmpty()){category=null;quests=List.of();selected=null;return;}
            List<String> keys=new ArrayList<>(categories.keySet());
            categoryIndex=Math.max(0,Math.min(categoryIndex,keys.size()-1));
            String now=keys.get(categoryIndex);
            if(!Objects.equals(category,now)){selected=null;details=null;detailPage=0;objectivePage=0;page=0;}
            category=now;quests=categories.get(category);
            if(selected!=null&&!quests.contains(selected)){selected=null;details=null;}
        }
        private boolean inside(int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
        private void text(GuiGraphics g,String s,int x,int y,int max,int color){
            g.drawString(font,font.plainSubstrByWidth(s,max),x,y,color,false);
        }
        private void btn(GuiGraphics g,int x,int y,int w,int h,String s,boolean enabled){
            TacticalUi.cell(g,x,y,w,h,inside(x,y,w,h),false,enabled);
            g.drawCenteredString(font,s,x+w/2,y+(h-8)/2,enabled?TacticalUi.INK:TacticalUi.MUTED);
        }
        private void pager(GuiGraphics g,int x,int y,int current,int pages){
            btn(g,x,y,18,16,"‹",current>0);
            g.drawCenteredString(font,(current+1)+" / "+pages,x+48,y+4,TacticalUi.MUTED);
            btn(g,x+78,y,18,16,"›",current+1<pages);
        }
        @Override public void render(GuiGraphics g,int x,int y,float partial){
            mx=TacticalLayout.local(x,left,scale);my=TacticalLayout.local(y,top,scale);
            g.fill(0,0,width,height,TacticalUi.DIM);
            g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(scale,scale,1);
            TacticalUi.tabs(g,0,0,tab,mx,my);
            TacticalUi.close(g,TacticalLayout.WIDTH-18,1,inside(TacticalLayout.WIDTH-18,1,18,18));
            TacticalUi.panel(g,0,23,TacticalLayout.WIDTH,TacticalLayout.PANEL_BOTTOM-23);
            if(unavailable){
                g.drawCenteredString(font,"Данные недоступны",200,118,TacticalUi.MUTED);
                btn(g,150,134,100,18,"Оригинал",true);
            }
            else if(tab==2)drawFactions(g);
            else {
                try{drawQuests(g);}
                catch(RuntimeException|LinkageError e){unavailable=true;}
            }
            g.pose().popPose();
        }
        private int factionPages(){return Math.max(1,(factions.size()+5)/6);}
        private void drawFactions(GuiGraphics g){
            if(factions.isEmpty()){
                g.drawCenteredString(font,Component.translatable("faction.nostanding"),200,115,TacticalUi.MUTED);return;
            }
            page=Math.max(0,Math.min(page,factionPages()-1));
            for(int i=0;i<6&&page*6+i<factions.size();i++){
                Standing st=factions.get(page*6+i);Faction f=st.faction;int points=st.points,y=32+i*36;
                TacticalUi.cell(g,9,y,382,32,inside(9,y,382,32),false,true);
                TacticalUi.icon(g,"factions",14,y+7,18,TacticalUi.GHOST);
                text(g,Component.translatable(f.name).getString(),38,y+5,343,TacticalUi.INK);
                String key;int grade,threshold;
                if(points<f.neutralPoints){key="faction.unfriendly";grade=TacticalUi.RED;threshold=f.neutralPoints;}
                else if(points<f.friendlyPoints){key="faction.neutral";grade=0xFFC6AB6E;threshold=f.friendlyPoints;}
                else{key="faction.friendly";grade=TacticalUi.ACCENT;threshold=0;}
                text(g,Component.translatable(key).getString(),38,y+19,190,grade);
                String score=points+" / "+(threshold==0?"—":threshold);
                text(g,score,385-font.width(score),y+19,100,TacticalUi.MUTED);
            }
            pager(g,152,TacticalLayout.PANEL_BOTTOM-23,page,factionPages());
        }
        private int questPages(){return Math.max(1,(quests.size()+6)/7);}
        private int detailPages(){return details==null?1:Math.max(1,(details.lines.size()+7)/8);}
        private List<net.minecraft.util.FormattedCharSequence> objectiveLines(){
            List<net.minecraft.util.FormattedCharSequence> lines=new ArrayList<>();
            if(selected==null)return lines;
            for(IQuestObjective objective:selected.questInterface.getObjectives(minecraft.player))
                lines.addAll(font.split(Component.literal("• ").append(objective.getMCText()),211));
            return lines;
        }
        private int objectiveCapacity(){return Math.max(1,(TacticalLayout.PANEL_BOTTOM-47-176)/10);}
        private int objectivePages(int lines){return Math.max(1,(lines+objectiveCapacity()-1)/objectiveCapacity());}
        private void drawQuests(GuiGraphics g){
            if(categories.isEmpty()){
                g.drawCenteredString(font,Component.translatable("quest.noquests"),200,115,TacticalUi.MUTED);return;
            }
            btn(g,8,30,18,18,"‹",categoryIndex>0);
            btn(g,139,30,18,18,"›",categoryIndex+1<categories.size());
            text(g,Component.translatable(category).getString(),29,35,106,TacticalUi.INK);
            page=Math.max(0,Math.min(page,questPages()-1));
            for(int i=0;i<7&&page*7+i<quests.size();i++){
                Quest q=quests.get(page*7+i);int y=52+i*22;
                TacticalUi.cell(g,8,y,149,20,inside(8,y,149,20),q==selected,true);
                TacticalUi.icon(g,"quests",11,y+4,12,q==selected?TacticalUi.ACCENT:TacticalUi.MUTED);
                text(g,Component.translatable(q.title).getString(),26,y+6,127,TacticalUi.INK);
            }
            pager(g,35,TacticalLayout.PANEL_BOTTOM-23,page,questPages());
            TacticalUi.cell(g,165,30,227,TacticalLayout.PANEL_BOTTOM-60,false,false,true);
            if(selected==null){text(g,"Выберите квест",173,42,211,TacticalUi.MUTED);return;}
            text(g,Component.translatable(selected.title).getString(),173,38,211,TacticalUi.ACCENT);
            g.fill(173,50,384,51,TacticalUi.EDGE);
            detailPage=Math.max(0,Math.min(detailPage,detailPages()-1));
            if(details!=null)for(int i=0;i<8;i++){
                int index=detailPage*8+i;
                if(index<details.lines.size())text(g,details.lines.get(index).getString(),173,56+i*10,211,TacticalUi.INK);
            }
            pager(g,230,137,detailPage,detailPages());
            text(g,Component.translatable("quest.objectives").getString(),173,160,145,TacticalUi.ACCENT);
            List<net.minecraft.util.FormattedCharSequence> objectives=objectiveLines();
            int pages=objectivePages(objectives.size()),capacity=objectiveCapacity();
            objectivePage=Math.max(0,Math.min(objectivePage,pages-1));
            if(pages>1){
                btn(g,329,155,15,15,"‹",objectivePage>0);
                g.drawCenteredString(font,(objectivePage+1)+"/"+pages,351,159,TacticalUi.MUTED);
                btn(g,370,155,15,15,"›",objectivePage+1<pages);
            }
            g.fill(173,171,384,172,TacticalUi.EDGE);
            for(int i=0;i<capacity&&objectivePage*capacity+i<objectives.size();i++)
                g.drawString(font,objectives.get(objectivePage*capacity+i),173,176+i*10,TacticalUi.INK,false);
            String npc=selected.getNpcName();
            if(npc!=null&&!npc.isBlank())text(g,Component.translatable("quest.completewith",npc).getString(),173,TacticalLayout.PANEL_BOTTOM-44,211,TacticalUi.MUTED);
        }
        @Override public boolean mouseClicked(double x,double y,int button){
            if(button!=0)return false;
            mx=TacticalLayout.local(x,left,scale);my=TacticalLayout.local(y,top,scale);
            int picked=TacticalLayout.tabAt(mx,my,tab);
            if(picked>=0){if(picked!=tab)TacticalUi.navigate(picked,this);return true;}
            if(inside(TacticalLayout.WIDTH-18,1,18,18)){onClose();return true;}
            if(unavailable){
                if(inside(150,134,100,18))Links.open(tab==2?"factions":"quests");
                return true;
            }
            if(tab==2){
                if(inside(152,TacticalLayout.PANEL_BOTTOM-23,18,16))page=Math.max(0,page-1);
                if(inside(230,TacticalLayout.PANEL_BOTTOM-23,18,16))page=Math.min(factionPages()-1,page+1);
            }else if(!categories.isEmpty()){
                if(inside(8,30,18,18)){categoryIndex--;updateCategory();return true;}
                if(inside(139,30,18,18)){categoryIndex++;updateCategory();return true;}
                if(inside(35,TacticalLayout.PANEL_BOTTOM-23,18,16))page=Math.max(0,page-1);
                if(inside(113,TacticalLayout.PANEL_BOTTOM-23,18,16))page=Math.min(questPages()-1,page+1);
                if(inside(230,137,18,16))detailPage=Math.max(0,detailPage-1);
                if(inside(308,137,18,16))detailPage=Math.min(detailPages()-1,detailPage+1);
                if(selected!=null&&inside(329,155,15,15))objectivePage=Math.max(0,objectivePage-1);
                if(selected!=null&&inside(370,155,15,15))objectivePage=Math.min(objectivePages(objectiveLines().size())-1,objectivePage+1);
                for(int i=0;i<7&&page*7+i<quests.size();i++)if(inside(8,52+i*22,149,20)){
                    selected=quests.get(page*7+i);detailPage=0;objectivePage=0;
                    details=new TextBlockClient(selected.getLogText(),211,true,minecraft.player);break;
                }
            }
            return true;
        }
        @Override public boolean keyPressed(int key,int scan,int mods){
            if(minecraft.options.keyInventory.matches(key,scan)){TacticalUi.navigate(0,this);return true;}
            return super.keyPressed(key,scan,mods);
        }
        private record Standing(Faction faction,int points){}
    }
}
