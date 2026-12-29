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
    private static Object world;
    static {
        BuildVisualNetwork.client=BuildVisualClient::receive;
        BuildVisualNetwork.clientPlaceIntent=(pos,face)->{
            PacketDistributor.sendToServer(new BuildVisualNetwork.PlacementIntent(pos,face,Screen.hasControlDown()));
        };
    }
    private static void receive(BuildVisualNetwork.Zones packet){
        var level=Minecraft.getInstance().level;if(level==null)return;
        zones=packet;world=level;received=level.getGameTime();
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
