package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.content.custom_tracks.casing.CasingChecker;
import com.railwayteam.railways.content.custom_tracks.casing.SlabUseOnCurvePacket;
import com.railwayteam.railways.content.handcar.HandcarItem;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.AdventureUtils;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.CurvedTrackInteraction;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import com.simibubi.create.content.trains.track.TrackBlockOutline.BezierPointSelection;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CurvedTrackInteraction.class, remap = false)
public abstract class MixinCurvedTrackInteraction {
   @Inject(
      method = "onClickInput",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", remap = true),
      cancellable = true
   )
   private static void railways$encaseCurve(CallbackInfoReturnable<Boolean> cir) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (!AdventureUtils.isAdventure(player)) {
         ItemStack held = player.getMainHandItem();
         BezierPointSelection result = TrackBlockOutline.result;
         TrackBlockEntity track = result.blockEntity();
         BezierTrackPointLocation location = result.loc();
         BlockPos curveTarget = location.curveTarget();
         Map<BlockPos, BezierConnection> connections = track.getConnections();
         BezierConnection connection = connections == null ? null : connections.get(curveTarget);
         if (held.getItem() instanceof HandcarItem handcar && handcar.useOnCurve(result, held)) {
            player.swing(InteractionHand.MAIN_HAND);
            cir.setReturnValue(true);
         } else {
            if (connection == null || connection.getMaterial().trackType != CRTrackMaterials.CRTrackType.MONORAIL) {
               if (!held.isEmpty()) {
                  if (!(held.getItem() instanceof BlockItem block)) {
                     return;
                  }

                  if (!CasingChecker.isValid(block.getBlock())) {
                     return;
                  }
               }

               CRPackets.PACKETS.send(new SlabUseOnCurvePacket(track.getBlockPos(), curveTarget, BlockPos.containing(result.vec())));
               player.swing(InteractionHand.MAIN_HAND);
               cir.setReturnValue(true);
            }
         }
      }
   }
}
