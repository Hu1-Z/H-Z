package bin.cnpcplus.mixin.recipe;

import java.lang.reflect.Field;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.controllers.data.RecipeCarpentry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeCarpentry.class)
public class MixinRecipeCarpentryLoadName {
   @Inject(method = "load", at = @At("RETURN"), remap = false)
   private static void cnpcplusLoadName(CompoundTag compound, Provider provider, CallbackInfoReturnable<RecipeCarpentry> cir) {
      RecipeCarpentry recipe = (RecipeCarpentry)cir.getReturnValue();
      if (recipe != null && compound != null) {
         if (compound.contains("Name")) {
            recipe.name = compound.getString("Name");
         }

         if (recipe.name == null || recipe.name.isEmpty()) {
            recipe.name = "unnamed";
         }

         String group = compound.contains("Group") ? compound.getString("Group") : "";
         if (group == null) {
            group = "";
         }

         cnpcplusSetGroup(recipe, group);
      }
   }

   private static void cnpcplusSetGroup(Object recipe, String group) {
      Class<?> c = recipe.getClass();

      while (c != null) {
         try {
            Field f = c.getDeclaredField("group");
            f.setAccessible(true);
            f.set(recipe, group);
            return;
         } catch (NoSuchFieldException ignored) {
            c = c.getSuperclass();
         } catch (Exception e) {
            return;
         }
      }
   }
}
