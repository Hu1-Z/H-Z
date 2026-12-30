package dev.hz.undead;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid="hzundead",value=Dist.CLIENT)
public final class BuildVisualClient {
    private static BuildVisualNetwork.Zones zones;
    private static long received;
    private static BuildVisualNetwork.Health health;
    private static long healthAt;
    private static Object healthWorld;
    private static Object world;
    static {
        BuildVisualNetwork.client=BuildVisualClient::receive;
        BuildVisualNetwork.healthClient=h->{
            var level=Minecraft.getInstance().level;
            if(level!=null){health=h;healthAt=level.getGameTime();healthWorld=level;}
        };
        BuildVisualNetwork.clientPlaceIntent=(pos,face)->{
            PacketDistributor.sendToServer(new BuildVisualNetwork.PlacementIntent(pos,face,Screen.hasControlDown()));
        };
    }
    private static void receive(BuildVisualNetwork.Zones packet){
        var level=Minecraft.getInstance().level;if(level==null)return;
        zones=packet;world=level;received=level.getGameTime();
    }
    @SubscribeEvent public static void healthHud(net.neoforged.neoforge.client.event.RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();
        if(mc.options.hideGui||mc.level==null||mc.level!=healthWorld||mc.player==null||!BuildTool.holding(mc.player)||
            health==null||health.max()<=0||mc.level.getGameTime()-healthAt>10||
            !(mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit)||hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK||
            !health.pos().equals(hit.getBlockPos())||ProtectionBlocks.tier(mc.level.getBlockState(hit.getBlockPos()))<0)return;
        var g=e.getGuiGraphics();int x=g.guiWidth()/2,y=g.guiHeight()/2+14;
        int w=72,filled=(int)Math.round(w*Math.clamp((double)health.hp()/health.max(),0,1));
        g.fill(x-w/2-1,y-1,x+w/2+1,y+5,0xcc090a0b);
        g.fill(x-w/2,y,x-w/2+filled,y+4,filled>w/2?0xff67b86b:filled>w/4?0xffd5aa45:0xffcb514c);
        g.drawCenteredString(mc.font,health.hp()+"/"+health.max()+" HP",x,y+8,0xffeeeeee);
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.level!=world||mc.player==null||!BuildTool.holding(mc.player)||zones==null||mc.level.getGameTime()-received>20)return;
        var cam=e.getCamera().getPosition();
        var buffers=mc.renderBuffers().bufferSource();var out=buffers.getBuffer(RenderType.lines());
        for(var z:zones.boxes()){
            var box=new AABB(z.min().getX(),z.min().getY(),z.min().getZ(),z.max().getX()+1,z.max().getY()+1,z.max().getZ()+1).move(-cam.x,-cam.y,-cam.z);
            float r=z.color()==1?.96f:.2f,g=z.color()==0?.90f:.45f,b=z.color()==0?.25f:1f;
            LevelRenderer.renderLineBox(e.getPoseStack(),out,box,r,g,b,.8f);
        }
        buffers.endBatch(RenderType.lines());
    }
}
