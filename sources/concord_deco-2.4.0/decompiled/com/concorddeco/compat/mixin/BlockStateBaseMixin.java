package com.concorddeco.compat.mixin;

import com.concorddeco.block.Blastproof;
import com.concorddeco.compat.SuperbWarfare;
import com.concorddeco.network.ImpactNetwork;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockStateBase.class)
public abstract class BlockStateBaseMixin {
   @Inject(method = "getDrops", at = @At("HEAD"), cancellable = true)
   private void concordDeco$noExplosionDrops(Builder params, CallbackInfoReturnable<List<ItemStack>> callback) {
      if (SuperbWarfare.LOADED && params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS) != null && Blastproof.is((BlockState)this)) {
         callback.setReturnValue(List.of());
      }
   }

   @Inject(method = "onProjectileHit", at = @At("HEAD"))
   private void concordDeco$impact(Level level, BlockState state, BlockHitResult hit, Projectile projectile, CallbackInfo callback) {
      if (level instanceof ServerLevel server && SuperbWarfare.isFrom(projectile) && Blastproof.is(state)) {
         ImpactNetwork.send(server, hit, Blastproof.isConcrete(state));
      }
   }
}
