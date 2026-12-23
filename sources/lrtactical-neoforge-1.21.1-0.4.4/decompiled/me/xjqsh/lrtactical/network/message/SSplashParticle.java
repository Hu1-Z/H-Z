package me.xjqsh.lrtactical.network.message;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SSplashParticle(BlockPos blockPos, int color) implements CustomPacketPayload {
   public static final Type<SSplashParticle> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("lrtactical", "s_splash_particle"));
   public static final StreamCodec<FriendlyByteBuf, SSplashParticle> STREAM_CODEC = StreamCodec.of(
      (buf, message) -> encode(message, buf), SSplashParticle::decode
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void encode(SSplashParticle message, FriendlyByteBuf buf) {
      buf.writeBlockPos(message.blockPos);
      buf.writeInt(message.color);
   }

   public static SSplashParticle decode(FriendlyByteBuf buf) {
      return new SSplashParticle(buf.readBlockPos(), buf.readInt());
   }

   public static void handle(SSplashParticle message, IPayloadContext context) {
      context.enqueueWork(() -> handle(message));
   }

   @OnlyIn(Dist.CLIENT)
   private static void handle(SSplashParticle message) {
      Player player = Minecraft.getInstance().player;
      ClientLevel level = Minecraft.getInstance().level;
      ParticleEngine particleEngine = Minecraft.getInstance().particleEngine;
      if (player != null && level != null) {
         int color = message.color;
         RandomSource randomsource = level.random;
         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         Vec3 vec3 = Vec3.atBottomCenterOf(message.blockPos);
         ParticleOptions particleoptions = ParticleTypes.EFFECT;

         for (int k2 = 0; k2 < 100; k2++) {
            double d13 = randomsource.nextDouble() * 4.0;
            double d19 = randomsource.nextDouble() * Math.PI * 2.0;
            double d25 = Math.cos(d19) * d13;
            double d30 = 0.01 + randomsource.nextDouble() * 0.5;
            double d31 = Math.sin(d19) * d13;
            Particle particle1 = particleEngine.createParticle(particleoptions, vec3.x + d25 * 0.1, vec3.y + 0.3, vec3.z + d31 * 0.1, d25, d30, d31);
            if (particle1 != null) {
               float f2 = 0.75F + randomsource.nextFloat() * 0.25F;
               particle1.setColor(r * f2, g * f2, b * f2);
               particle1.setPower((float)d13);
            }
         }
      }
   }
}
