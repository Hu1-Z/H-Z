package com.moulberry.axiom.mixin;

import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.hooks.MinecraftServerExt;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer implements MinecraftServerExt {
   @Unique
   private final AxiomServer axiomServer = new AxiomServer();

   @Override
   public AxiomServer axiom$getAxiomServer() {
      return this.axiomServer;
   }
}
