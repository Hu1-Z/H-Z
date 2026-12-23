package com.tacz.guns.entity.shooter;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.event.common.GunDrawEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.event.ServerMessageGunDraw;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import com.tacz.guns.util.time.GunTime;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

public class LivingEntityDrawGun {
   private final LivingEntity shooter;
   private final ShooterDataHolder data;

   public LivingEntityDrawGun(LivingEntity shooter, ShooterDataHolder data) {
      this.shooter = shooter;
      this.data = data;
   }

   public void draw(Supplier<ItemStack> gunItemSupplier) {
      this.data.initialData();
      if (this.data.drawTimestamp == -1L) {
         this.data.drawTimestamp = GunTime.nowMillis();
      }

      if (this.data.heatTimestamp == -1L) {
         this.data.heatTimestamp = GunTime.nowMillis();
      }

      long drawTime = GunTime.nowMillis() - this.data.drawTimestamp;
      if (drawTime >= 0L) {
         if ((float)drawTime < this.data.currentPutAwayTimeS * 1000.0F) {
            this.data.drawTimestamp = GunTime.nowMillis() + drawTime;
         } else {
            this.data.drawTimestamp = GunTime.nowMillis() + (long)(this.data.currentPutAwayTimeS * 1000.0F);
         }
      }

      ItemStack lastItem = this.data.currentGunItem == null ? ItemStack.EMPTY : this.data.currentGunItem.get();
      NeoForge.EVENT_BUS.post(new GunDrawEvent(this.shooter, lastItem, gunItemSupplier.get(), LogicalSide.SERVER));
      NetworkHandler.sendToTrackingEntity(new ServerMessageGunDraw(this.shooter.getId(), lastItem, gunItemSupplier.get()), this.shooter);
      this.data.setCurrentGunItem(gunItemSupplier);
      AttachmentPropertyManager.postChangeEvent(this.shooter, gunItemSupplier.get());
      this.updatePutAwayTime();
   }

   public long getDrawCoolDown() {
      if (this.data.currentGunItem == null) {
         return 0L;
      } else {
         ItemStack currentGunItem = this.data.currentGunItem.get();
         if (currentGunItem.getItem() instanceof IGun iGun) {
            ResourceLocation gunId = iGun.getGunId(currentGunItem);
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(gunId);
            return gunIndex.<Long>map(index -> {
               long coolDown = (long)(index.getGunData().getDrawTime() * 1000.0F) - (GunTime.nowMillis() - this.data.drawTimestamp);
               coolDown -= 5L;
               return coolDown < 0L ? 0L : coolDown;
            }).orElse(-1L);
         } else {
            return 0L;
         }
      }
   }

   private void updatePutAwayTime() {
      ItemStack gunItem = this.data.currentGunItem == null ? ItemStack.EMPTY : this.data.currentGunItem.get();
      IGun iGun = IGun.getIGunOrNull(gunItem);
      if (iGun != null) {
         Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(iGun.getGunId(gunItem));
         this.data.currentPutAwayTimeS = gunIndex.<Float>map(index -> index.getGunData().getPutAwayTime()).orElse(0.0F);
      } else {
         this.data.currentPutAwayTimeS = 0.0F;
      }
   }
}
