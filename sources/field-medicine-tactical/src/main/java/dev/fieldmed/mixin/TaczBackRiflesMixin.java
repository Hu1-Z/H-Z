package dev.fieldmed.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.renderer.other.HumanoidOffhandRender;
import com.tacz.guns.client.resource.pojo.display.gun.LayerGunShow;
import dev.fieldmed.client.BackRifleClient;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reuse TaCZ's native fixed-item rendering. Do not duplicate its existing hotbar pass. */
@Mixin(value=HumanoidOffhandRender.class,remap=false)
abstract class TaczBackRiflesMixin {
    @Invoker("renderGunItem")
    private static void fieldmed$renderNative(LivingEntity entity,PoseStack pose,MultiBufferSource buffer,int light,ItemStack stack,LayerGunShow show){throw new AssertionError();}
    @Invoker("renderHotbarGun")
    private static void fieldmed$renderOther(LivingEntity entity,PoseStack pose,MultiBufferSource buffer,int light,ItemStack stack,int index){throw new AssertionError();}
    @Unique private static LayerGunShow fieldmed$mount(int index){
        LayerGunShow show=new LayerGunShow();
        show.getPos().set(index==0?-3f:3f,19f,index==0?6f:7f);
        show.getRotate().set(0f,0f,index==0?-32f:32f);
        return show;
    }
    @Unique private static void fieldmed$back(LivingEntity entity,PoseStack pose,MultiBufferSource buffer,int light,ItemStack stack,int index){
        if(stack.isEmpty())return;
        TimelessAPI.getGunDisplay(stack).ifPresent(display->{
            var configured=display.getHotbarShow();
            LayerGunShow mount=configured==null?null:configured.get(index);
            fieldmed$renderNative(entity,pose,buffer,light,stack,mount==null?fieldmed$mount(index):mount);
        });
    }
    @Inject(method="renderHotbarGun(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),cancellable=true)
    private static void fieldmed$rifles(LivingEntity entity,PoseStack pose,MultiBufferSource buffer,int light,CallbackInfo ci){
        if(!(entity instanceof Player player))return;
        var state=BackRifleClient.state(player);
        if(state==null)return;
        fieldmed$back(entity,pose,buffer,light,state.first(),0);
        fieldmed$back(entity,pose,buffer,light,state.second(),1);
        // Keep native pistol/other hotbar behavior. Offhand rendering is a separate native pass.
        var inv=player.getInventory();
        for(int i=2;i<9;i++)if(i!=inv.selected)fieldmed$renderOther(entity,pose,buffer,light,inv.getItem(i),i);
        ci.cancel();
    }
}
