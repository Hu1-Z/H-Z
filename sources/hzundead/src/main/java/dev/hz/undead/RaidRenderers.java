package dev.hz.undead;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid="hzundead",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class RaidRenderers {
    private RaidRenderers(){}
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        RaidVisualNetwork.client=RaidVisual::receive;
        e.registerBlockEntityRenderer(SecurityBlocks.ENTITY.get(),Mounted::new);
    }
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent e){
        e.registerItem(new IClientItemExtensions(){
            private RaidItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer(){
                if(renderer==null)renderer=new RaidItemRenderer();
                return renderer;
            }
        },UndeadItems.LOCKPICK.get(),UndeadItems.DECODER.get(),UndeadItems.CHARGE.get());
    }
    private static final class RaidItemRenderer extends BlockEntityWithoutLevelRenderer {
        RaidItemRenderer(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
        @Override public void renderByItem(ItemStack s,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
            int model=s.is(UndeadItems.LOCKPICK.get())?0:s.is(UndeadItems.DECODER.get())?1:2;
            boolean hand=context==ItemDisplayContext.FIRST_PERSON_RIGHT_HAND||context==ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                ||context==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND||context==ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
            float age=hand?RaidVisual.itemAge(s,model):-1;
            if(model==2&&age>=10)return;
            pose.pushPose();pose.translate(.5,.38,.5);
            if(age>=0){
                float w=RaidMesh.ease(age/6);
                if(model==2)pose.translate(0,.06*w,-.24*w);
                else {pose.mulPose(Axis.XP.rotationDegrees(-10*w+3*(float)Math.sin(age*.24)*w));}
            }
            RaidMesh.draw(model,age,hand,pose,buffers,light,overlay);pose.popPose();
        }
    }
    private static final class Mounted implements BlockEntityRenderer<SecurityEntity>{
        Mounted(BlockEntityRendererProvider.Context context){}
        @Override public void render(SecurityEntity lock,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
            RaidVisual.Frame f=RaidVisual.mount(lock.getBlockPos());if(f==null||lock.getLevel()==null)return;
            var p=f.packet();var v=p.offset();var dir=p.face();
            pose.pushPose();pose.translate(v.x+dir.getStepX()*.008,v.y+dir.getStepY()*.008,v.z+dir.getStepZ()*.008);
            switch(dir){
                case UP -> {}
                case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(180));
                default -> {pose.mulPose(Axis.YP.rotationDegrees(switch(dir){case NORTH->180;case EAST->90;case WEST->-90;default->0;}));
                    pose.mulPose(Axis.XP.rotationDegrees(90));}
            }
            pose.scale(.66f,.66f,.66f);
            RaidMesh.draw(2,f.age(lock.getLevel().getGameTime(),partial),false,pose,buffers,light,overlay);pose.popPose();
        }
    }
}
