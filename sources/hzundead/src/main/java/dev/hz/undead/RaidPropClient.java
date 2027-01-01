package dev.hz.undead;

import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid="hzundead",value=Dist.CLIENT)
public final class RaidPropClient {
    private static List<RaidPropNetwork.Prop> visible=List.of();
    private static Object world;
    private static long last;
    static {
        RaidPropNetwork.client=p->{
            var l=Minecraft.getInstance().level;
            if(l!=null){world=l;last=l.getGameTime();visible=p.values();}
        };
        RaidPropNetwork.effects=p->RaidVisual.detonate(p.center(),p.size());
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=Minecraft.getInstance();var l=mc.level;
        if(l==null||l!=world||l.getGameTime()-last>25)return;
        var cam=e.getCamera().getPosition();var pose=e.getPoseStack();
        var buffers=mc.renderBuffers().bufferSource();
        for(var p:visible){
            var v=Vec3.atLowerCornerOf(p.pos()).add(p.offset()).subtract(cam);
            var dir=p.face();
            pose.pushPose();pose.translate(v.x+dir.getStepX()*.008,v.y+dir.getStepY()*.008,v.z+dir.getStepZ()*.008);
            if(p.model()>=6){
                pose.translate(-dir.getStepX()*.008,0,-dir.getStepZ()*.008);
                pose.mulPose(Axis.YP.rotationDegrees(switch(dir){case NORTH->0;case EAST->-90;case WEST->90;default->180;}));
                RaidApprovedMesh.draw(p.model()-4,-1,pose,buffers,net.minecraft.client.renderer.LevelRenderer.getLightColor(l,p.pos()),OverlayTexture.NO_OVERLAY);
                pose.popPose();continue;
            }
            switch(dir){
                case UP -> {}
                case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(180));
                default -> {pose.mulPose(Axis.YP.rotationDegrees(switch(dir){case NORTH->180;case EAST->90;case WEST->-90;default->0;}));
                    pose.mulPose(Axis.XP.rotationDegrees(90));}
            }
            int age=p.age()<0?-1:p.age()+(int)(l.getGameTime()-last);
            int light=net.minecraft.client.renderer.LevelRenderer.getLightColor(l,p.pos().relative(dir));
            if(p.model()==2){pose.scale(.66f,.66f,.66f);RaidMesh.draw(2,age,false,pose,buffers,light,OverlayTexture.NO_OVERLAY);}
            else if(p.model()==4)RaidApprovedMesh.draw(1,age,pose,buffers,light,OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        buffers.endBatch();
    }
}
