package com.goodbird.cnpcgeckoaddon.mixin.impl;

import com.goodbird.cnpcgeckoaddon.data.CustomModelData;
import com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay;
import com.goodbird.cnpcgeckoaddon.network.NetworkWrapper;
import com.goodbird.cnpcgeckoaddon.network.PacketSyncAnimation;
import noppes.npcs.api.entity.IPlayer;
import noppes.npcs.api.wrapper.EntityLivingWrapper;
import noppes.npcs.api.wrapper.NPCWrapper;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import software.bernie.geckolib.animation.RawAnimation;

@Mixin(NPCWrapper.class)
public class MixinNpcWrapper<T extends EntityNPCInterface> extends EntityLivingWrapper<T> {
   public MixinNpcWrapper() {
      super(null);
   }

   @Unique
   public CustomModelData getModelData() {
      return ((IDataDisplay)((EntityNPCInterface)this.getMCEntity()).display).getCustomModelData();
   }

   @Unique
   public void setGeckoModel(String model) {
      this.getModelData().setModel(model);
      ((EntityNPCInterface)this.getMCEntity()).updateClient();
   }

   @Unique
   public void setGeckoTexture(String texture) {
      ((EntityNPCInterface)this.getMCEntity()).display.setSkinTexture(texture);
      ((EntityNPCInterface)this.getMCEntity()).updateClient();
   }

   @Unique
   public void setGeckoAnimationFile(String animation) {
      this.getModelData().setAnimFile(animation);
      ((EntityNPCInterface)this.getMCEntity()).updateClient();
   }

   @Unique
   public void setGeckoIdleAnimation(String animation) {
      this.getModelData().setIdleAnim(animation);
      ((EntityNPCInterface)this.getMCEntity()).updateClient();
   }

   @Unique
   public void setGeckoWalkAnimation(String animation) {
      this.getModelData().setWalkAnim(animation);
      ((EntityNPCInterface)this.getMCEntity()).updateClient();
   }

   @Unique
   public void syncAnimationsFor(IPlayer player, RawAnimation builder) {
      NetworkWrapper.send(player.getMCEntity(), new PacketSyncAnimation(((EntityNPCInterface)this.entity).getId(), builder));
   }

   @Unique
   public void syncAnimationsForAll(RawAnimation builder) {
      NetworkWrapper.sendAll(new PacketSyncAnimation(((EntityNPCInterface)this.entity).getId(), builder));
   }
}
