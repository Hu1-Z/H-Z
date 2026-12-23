package top.cnpcplus.mixin;

import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import top.cnpcplus.bossbar.BossBarData;
import top.cnpcplus.bossbar.BossBarSettings;
import top.cnpcplus.data.NpcHitboxStore;

@Mixin(value = DataDisplay.class, remap = false)
public abstract class MixinDataDisplayScriptExtensions {
   @Shadow
   EntityNPCInterface npc;

   @Unique
   public void setHitbox(float length, float width, float height) {
      for (float value : new float[]{length, width, height}) {
         if (!Float.isFinite(value) || value < 0.0F || value > 100.0F) {
            throw new IllegalArgumentException("Hitbox dimensions must be 0..100 blocks (0 = native)");
         }
      }

      NpcHitboxStore.Settings old = NpcHitboxStore.get((DataDisplay)this);
      NpcHitboxStore.put((DataDisplay)this, new NpcHitboxStore.Settings(length, width, height, old.shadowScale()));
      this.npc.refreshDimensions();
      this.npc.updateClient = true;
   }

   @Unique
   public float getHitboxLength() {
      return NpcHitboxStore.get((DataDisplay)this).length();
   }

   @Unique
   public float getHitboxWidth() {
      return NpcHitboxStore.get((DataDisplay)this).width();
   }

   @Unique
   public float getHitboxHeight() {
      return NpcHitboxStore.get((DataDisplay)this).height();
   }

   @Unique
   public void setHitboxLength(float value) {
      this.setHitbox(value, this.getHitboxWidth(), this.getHitboxHeight());
   }

   @Unique
   public void setHitboxWidth(float value) {
      this.setHitbox(this.getHitboxLength(), value, this.getHitboxHeight());
   }

   @Unique
   public void setHitboxHeight(float value) {
      this.setHitbox(this.getHitboxLength(), this.getHitboxWidth(), value);
   }

   @Unique
   public void setShadowScale(float value) {
      if (Float.isFinite(value) && !(value < 0.0F) && !(value > 1.0F)) {
         NpcHitboxStore.Settings old = NpcHitboxStore.get((DataDisplay)this);
         NpcHitboxStore.put((DataDisplay)this, new NpcHitboxStore.Settings(old.length(), old.width(), old.height(), value));
         this.npc.updateClient = true;
      } else {
         throw new IllegalArgumentException("Shadow scale must be 0..1");
      }
   }

   @Unique
   public float getShadowScale() {
      return NpcHitboxStore.get((DataDisplay)this).shadowScale();
   }

   @Unique
   public void setBossBarColor(int red, int green, int blue) {
      if ((red | green | blue) >= 0 && red <= 255 && green <= 255 && blue <= 255) {
         BossBarData.put(this.npc, new BossBarSettings(BossBarData.get(this.npc.display).mode(), red << 16 | green << 8 | blue));
      } else {
         throw new IllegalArgumentException("RGB channels must be 0..255");
      }
   }

   @Unique
   public void setBossBarColor(String hex) {
      if (hex != null && hex.matches("#?[0-9a-fA-F]{6}")) {
         BossBarData.put(this.npc, new BossBarSettings(BossBarData.get(this.npc.display).mode(), Integer.parseInt(hex.replace("#", ""), 16)));
      } else {
         throw new IllegalArgumentException("Boss color must be RRGGBB");
      }
   }

   @Unique
   public String getBossBarColor() {
      return String.format("%06X", BossBarData.get(this.npc.display).rgb());
   }
}
