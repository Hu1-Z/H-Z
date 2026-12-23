package bin.cnpcplus.mixin.melee;

import bin.cnpcplus.melee.MeleeBuff;
import bin.cnpcplus.melee.MeleeBuffUtil;
import bin.cnpcplus.melee.MeleeBuffsAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import noppes.npcs.entity.data.DataMelee;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DataMelee.class, remap = false)
public class MixinDataMeleeBuffs implements MeleeBuffsAccess {
   @Unique
   private final List<MeleeBuff> cnpcplus$buffs = new ArrayList<>();
   @Unique
   private static final String CNPCPLUS_KEY = "CNPCPlusMeleeBuffs";

   @Inject(method = "save", at = @At("RETURN"), require = 1)
   private void cnpcplus$saveBuffs(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag out = (CompoundTag)cir.getReturnValue();
      if (out != null) {
         if (this.cnpcplus$buffs.isEmpty()) {
            out.remove("CNPCPlusMeleeBuffs");
         } else {
            ListTag list = new ListTag();

            for (MeleeBuff b : this.cnpcplus$buffs) {
               if (b != null && b.effectId != null && !b.effectId.isEmpty()) {
                  CompoundTag t = new CompoundTag();
                  t.putString("Effect", b.effectId);
                  t.putInt("Amp", b.amp);
                  t.putInt("Seconds", b.seconds);
                  list.add(t);
               }
            }

            out.put("CNPCPlusMeleeBuffs", list);
         }
      }
   }

   @Inject(method = "load", at = @At("RETURN"), require = 1)
   private void cnpcplus$loadBuffs(CompoundTag compound, CallbackInfo ci) {
      this.cnpcplus$buffs.clear();
      if (compound != null) {
         if (!compound.contains("CNPCPlusMeleeBuffs", 9)) {
            int oldType = compound.getInt("PotionEffect");
            if (oldType != 0) {
               String name = MeleeBuffUtil.nameOfNumeric(oldType);
               if (name != null) {
                  int seconds = compound.getInt("PotionDuration");
                  this.cnpcplus$buffs.add(new MeleeBuff(name, compound.getInt("PotionAmp"), seconds <= 0 ? 5 : seconds));
               }
            }
         } else {
            ListTag list = compound.getList("CNPCPlusMeleeBuffs", 10);

            for (int i = 0; i < list.size() && this.cnpcplus$buffs.size() < 32; i++) {
               CompoundTag t = list.getCompound(i);
               String name = t.getString("Effect");
               if (name != null && !name.isEmpty()) {
                  this.cnpcplus$buffs.add(new MeleeBuff(name, t.getInt("Amp"), t.getInt("Seconds")));
               }
            }
         }
      }
   }

   @Override
   public List<MeleeBuff> cnpcplus$getMeleeBuffs() {
      return this.cnpcplus$buffs;
   }

   @Override
   public void cnpcplus$setMeleeBuffs(List<MeleeBuff> buffs) {
      this.cnpcplus$buffs.clear();
      if (buffs != null) {
         for (MeleeBuff b : buffs) {
            if (b != null) {
               if (this.cnpcplus$buffs.size() >= 32) {
                  break;
               }

               this.cnpcplus$buffs.add(b);
            }
         }
      }
   }
}
