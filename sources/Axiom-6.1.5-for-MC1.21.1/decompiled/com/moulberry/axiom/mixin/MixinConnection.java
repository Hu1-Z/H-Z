package com.moulberry.axiom.mixin;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.ClientEvents;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipelineException;
import io.netty.channel.ConnectTimeoutException;
import java.nio.channels.ClosedChannelException;
import net.minecraft.class_2535;
import net.minecraft.class_2548;
import net.minecraft.class_2598;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_2535.class)
public abstract class MixinConnection {
   @Shadow
   @Final
   private class_2598 field_11643;
   @Unique
   private static long lastStackTrace = 0L;

   @Shadow
   public abstract boolean method_10758();

   @Inject(method = "method_60924(Lnet/minecraft/class_9812;)V", at = @At("HEAD"))
   public void beforeDisconnect(CallbackInfo ci) {
      if (this.field_11643 == class_2598.field_11942 && this.method_10758()) {
         ClientEvents.beforeDisconnect();
      }
   }

   @Inject(method = "exceptionCaught", at = @At("HEAD"))
   public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable, CallbackInfo ci) {
      if (this.field_11643 == class_2598.field_11942) {
         throwable = ignoreOrUnwrapException(throwable);
         if (throwable == null) {
            return;
         }

         long time = System.currentTimeMillis();
         long delta = time - lastStackTrace;
         if (delta < 0L || delta > 1000L) {
            lastStackTrace = time;
            Axiom.LOGGER.error("Exception in connection. Logging for debug purposes", throwable);
         }
      }
   }

   @Unique
   @Nullable
   private static Throwable ignoreOrUnwrapException(Throwable e) {
      if (e instanceof class_2548 || e instanceof ClosedChannelException) {
         return null;
      } else {
         return !(e instanceof ChannelException) && !(e instanceof ConnectTimeoutException) && !(e instanceof ChannelPipelineException)
            ? e
            : ignoreOrUnwrapException(e.getCause());
      }
   }
}
