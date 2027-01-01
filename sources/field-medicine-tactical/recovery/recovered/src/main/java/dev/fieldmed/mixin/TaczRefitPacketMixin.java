package dev.fieldmed.mixin;

import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.network.message.ClientMessageRefitGun;
import dev.fieldmed.PocketAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ClientMessageRefitGun.class,remap=false)
abstract class TaczRefitPacketMixin {
    @Shadow @Final private int attachmentSlotIndex;
    @Shadow @Final private int gunSlotIndex;
    @Shadow @Final private AttachmentType attachmentType;
    @Inject(method="handle",at=@At("HEAD"),cancellable=true,require=1)
    private static void hzsurvival$pocket(ClientMessageRefitGun message,IPayloadContext context,CallbackInfo ci){
        if(!context.flow().isServerbound()||!(context.player() instanceof ServerPlayer p))return;
        TaczRefitPacketMixin packet=(TaczRefitPacketMixin)(Object)message;
        int slot=packet.attachmentSlotIndex,gun=packet.gunSlotIndex;
        AttachmentType type=packet.attachmentType;
        if(!PocketAttachments.virtual(p.getInventory(),slot))return;
        ci.cancel();
        context.enqueueWork(()->PocketAttachments.install(p,slot,gun,type));
    }
}
