package dev.hz.undead;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Both hands follow the approved original motion in camera space. The world camera
 * itself remains under player control, including during installation. */
@EventBusSubscriber(modid="hzundead",value=Dist.CLIENT)
public final class RaidFirstPerson{
    @SubscribeEvent public static void render(RenderHandEvent e){
        Minecraft mc=Minecraft.getInstance();var p=mc.player;var l=mc.level;
        if(p==null||l==null||p.isSpectator()||p.getMainArm()!=HumanoidArm.RIGHT)return;
        var stack=p.getMainHandItem();boolean heavy=stack.is(UndeadItems.HEAVY_CHARGE.get()),can=stack.is(UndeadItems.CAN_GRENADE.get());
        if(!heavy&&!can)return;
        RaidVisual.Frame active=RaidVisual.actor(p.getId());
        int clip=-1;float age=0;
        if(can&&p.isUsingItem()){
            clip=0;age=(RaidGrenade.WINDUP-p.getUseItemRemainingTicks()+e.getPartialTick())*RaidGrenade.ORIGINAL_MOTION_TICKS/RaidGrenade.WINDUP;
        }else if(heavy){
            clip=3;
            if(active!=null&&active.packet().tool()==4){clip=1;age=active.age(l.getGameTime(),e.getPartialTick());}
            if(active!=null&&active.packet().tool()==5){clip=2;age=active.age(l.getGameTime(),e.getPartialTick());}
        }
        if(clip<0||!p.getOffhandItem().isEmpty())return;
        if(!(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer renderer))return;
        e.setCanceled(true);
        if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        var frame=RaidMotion.frame(clip,age);var pose=e.getPoseStack();
        arm(renderer,p,true,frame,16,e);arm(renderer,p,false,frame,22,e);
        pose.pushPose();frame.model(pose,0);
        RaidApprovedMesh.drawParts(heavy?1:0,-1,frame.ring()==0?0:1,pose,e.getMultiBufferSource(),e.getPackedLight(),OverlayTexture.NO_OVERLAY);
        pose.popPose();
        if(can&&frame.ring()==1){
            pose.pushPose();frame.model(pose,8);
            RaidApprovedMesh.drawParts(0,-1,2,pose,e.getMultiBufferSource(),e.getPackedLight(),OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
    private static void arm(PlayerRenderer r,AbstractClientPlayer p,boolean right,RaidMotion.Frame frame,int i,RenderHandEvent e){
        Vector3f elbow=frame.elbow(i),d=frame.hand(i).sub(elbow);float len=d.length();if(len<.01f)return;
        d.div(len);PoseStack pose=e.getPoseStack();pose.pushPose();
        pose.translate(elbow.x,elbow.y,elbow.z);
        pose.mulPose(new Quaternionf().rotationTo(0,1,0,d.x,d.y,d.z));
        pose.scale(.8f,len/.75f,.8f);
        pose.translate(right?5f/16f:-5f/16f,-2f/16f,0);
        if(right)r.renderRightHand(pose,e.getMultiBufferSource(),e.getPackedLight(),p);
        else r.renderLeftHand(pose,e.getMultiBufferSource(),e.getPackedLight(),p);
        pose.popPose();
    }
}
