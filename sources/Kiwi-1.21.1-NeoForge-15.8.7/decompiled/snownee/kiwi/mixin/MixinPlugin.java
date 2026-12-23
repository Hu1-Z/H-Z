package snownee.kiwi.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.LoadingModList;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import snownee.kiwi.customization.CustomizationServiceFinder;

public class MixinPlugin implements IMixinConfigPlugin {
   private boolean customization;
   private boolean persistentCreativeInventory;
   private boolean fastScrolling;
   private boolean lavaClearView;
   private boolean fastsuite;

   public static boolean isModLoaded(String modId) {
      return LoadingModList.get().getModFileById(modId) != null;
   }

   public void onLoad(String mixinPackage) {
      boolean devEnv = !FMLEnvironment.production;
      this.customization = CustomizationServiceFinder.shouldEnable(LoadingModList.get().getMods());
      this.persistentCreativeInventory = this.customization || isModLoaded("persistentcreativeinventory") || devEnv;
      this.fastScrolling = isModLoaded("fastscroll") || devEnv;
      this.lavaClearView = isModLoaded("lavaclearview") || devEnv;
      this.fastsuite = this.customization && isModLoaded("fastsuite");
   }

   @Nullable
   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (mixinClassName.startsWith("snownee.kiwi.mixin.customization.fastsuite.")) {
         return this.fastsuite;
      }

      if (mixinClassName.startsWith("snownee.kiwi.mixin.customization.")) {
         return this.customization;
      }

      return switch (mixinClassName) {
         case "snownee.kiwi.mixin.client.CreativeModeInventoryScreenMixin" -> this.persistentCreativeInventory;
         case "snownee.kiwi.mixin.client.OptionInstanceMixin" -> this.fastScrolling;
         case "snownee.kiwi.mixin.client.FogRendererMixin", "snownee.kiwi.mixin.client.ScreenEffectRendererMixin" -> this.lavaClearView;
         default -> true;
      };
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   @Nullable
   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
