package com.raiiiden.fracturepoint.mixin.compat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public class OptionalMixinPlugin implements IMixinConfigPlugin {
   private static final Logger LOGGER = LoggerFactory.getLogger("FracturePoint");
   private static final Map<String, String> REQUIRED_MOD = Map.ofEntries(
      Map.entry("SuperbWarfareVehicleThermalMixin", "superbwarfare"),
      Map.entry("RagdollifiedThermalMixin", "ragdollified"),
      Map.entry("FootprintParticleThermalMixin", "footprintparticle"),
      Map.entry("TaczGunItemMixin", "tacz"),
      Map.entry("TaczScriptApiMixin", "tacz"),
      Map.entry("TaczStateMachineMixin", "tacz"),
      Map.entry("TaczHudMixin", "tacz"),
      Map.entry("TaczShieldCantMixin", "tacz"),
      Map.entry("TaczShieldHandMixin", "tacz"),
      Map.entry("TaczShieldRecoilMixin", "tacz"),
      Map.entry("TaczHudLegacyMixin", "tacz"),
      Map.entry("TaczHudAccessor", "tacz"),
      Map.entry("RecipeCategoryOrderMixin", "jei"),
      Map.entry("RecipeCategorySnapshotOrderMixin", "jei")
   );

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      String simpleName = mixinClassName.substring(mixinClassName.lastIndexOf(46) + 1);
      String mod = REQUIRED_MOD.get(simpleName);
      if (mod == null || !isLoaded(mod)) {
         return false;
      } else if (simpleName.equals("TaczHudMixin")) {
         return taczAtLeast120();
      } else if (simpleName.equals("TaczHudLegacyMixin") || simpleName.equals("TaczHudAccessor")) {
         return !taczAtLeast120();
      } else if (!simpleName.startsWith("RecipeCategory")) {
         return true;
      } else {
         return isLoaded("emi") ? false : jeiShapeMatches(simpleName, targetClassName);
      }
   }

   private static boolean jeiShapeMatches(String simpleName, String targetClassName) {
      boolean ok;
      try {
         ClassNode node = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
         ok = simpleName.equals("RecipeCategoryOrderMixin")
            ? callsLegacyComparator(node)
            : node.fields.stream().anyMatch(f -> f.name.equals("comparator") && f.desc.equals("Ljava/util/Comparator;"));
      } catch (Throwable t) {
         ok = false;
      }

      if (!ok && simpleName.equals("RecipeCategorySnapshotOrderMixin") && !legacyJei()) {
         LOGGER.warn("Unrecognized JEI version; FracturePoint recipe categories keep JEI's default order");
      }

      return ok;
   }

   private static boolean callsLegacyComparator(ClassNode node) {
      for (MethodNode m : node.methods) {
         if (m.name.equals("<init>")) {
            for (AbstractInsnNode insn : m.instructions) {
               if (insn instanceof MethodInsnNode call
                  && call.name.equals("getComparator")
                  && call.owner.equals("mezz/jei/library/config/RecipeCategorySortingConfig")) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean legacyJei() {
      try {
         return callsLegacyComparator(MixinService.getService().getBytecodeProvider().getClassNode("mezz.jei.library.recipes.RecipeManagerInternal"));
      } catch (Throwable t) {
         return false;
      }
   }

   private static boolean taczAtLeast120() {
      ModFileInfo file = LoadingModList.get().getModFileById("tacz");
      return file != null && !file.getMods().isEmpty()
         ? ((IModInfo)file.getMods().get(0)).getVersion().compareTo(new DefaultArtifactVersion("1.2.0")) >= 0
         : false;
   }

   private static boolean isLoaded(String modId) {
      return LoadingModList.get().getModFileById(modId) != null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
