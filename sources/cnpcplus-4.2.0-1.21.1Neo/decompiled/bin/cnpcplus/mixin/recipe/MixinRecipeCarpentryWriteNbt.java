package bin.cnpcplus.mixin.recipe;

import bin.cnpcplus.recipe.id.RecipeIds;
import java.lang.reflect.Field;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.RecipeCarpentry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeCarpentry.class)
public class MixinRecipeCarpentryWriteNbt {
   @Inject(method = "writeNBT", at = @At("HEAD"), remap = false)
   private void cnpcplusSanitize(Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
      RecipeCarpentry self = (RecipeCarpentry)this;
      if (self.name == null) {
         self.name = "unnamed";
      }

      Object g = cnpcplusGetField(self, "group");
      if (g == null) {
         cnpcplusSetField(self, "group", "");
      }
   }

   @Inject(method = "writeNBT", at = @At("RETURN"), remap = false)
   private void cnpcplusAttachSyncId(Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag tag = (CompoundTag)cir.getReturnValue();
      if (tag != null) {
         RecipeCarpentry self = (RecipeCarpentry)this;
         Integer sync = RecipeIds.INSTANCE.syncIdOfRecipe(self);
         if (sync == null && self.name != null) {
            sync = RecipeIds.INSTANCE.syncIdByName(self.name);
         }

         if (sync != null && sync > 0) {
            tag.putInt("CnpcPlusSyncId", sync);
         }

         if (self.name != null) {
            tag.putString("Name", self.name);
         }
      }
   }

   private static Object cnpcplusGetField(Object self, String name) {
      Class<?> c = self.getClass();

      while (c != null) {
         try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(self);
         } catch (NoSuchFieldException ignored) {
            c = c.getSuperclass();
         } catch (Exception e) {
            return null;
         }
      }

      return null;
   }

   private static void cnpcplusSetField(Object self, String name, Object value) {
      Class<?> c = self.getClass();

      while (c != null) {
         try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            f.set(self, value);
            return;
         } catch (NoSuchFieldException ignored) {
            c = c.getSuperclass();
         } catch (Exception e) {
            return;
         }
      }
   }
}
