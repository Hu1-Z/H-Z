package net.mehvahdjukaar.moonlight.api.platform.configs.platform;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig.Entry;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigMetadata;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigType;
import net.mehvahdjukaar.moonlight.api.platform.configs.IConfigValue;
import net.mehvahdjukaar.moonlight.api.platform.configs.ModConfigHolder;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigCategory;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigReloadType;
import net.mehvahdjukaar.moonlight.api.util.TextHelper;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.mehvahdjukaar.moonlight.core.client.config.MoonlightConfigSelectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.ListValueSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Range;
import net.neoforged.neoforge.common.ModConfigSpec.RestartType;
import net.neoforged.neoforge.common.ModConfigSpec.ValueSpec;
import org.jetbrains.annotations.Nullable;

public final class NeoforgeConfigBridge {
   private static final Map<ModConfig, ForeignConfigHolder> CACHE = new WeakHashMap<>();
   private static final Map<String, List<ModConfig>> CONFIGS_BY_MOD = configsByModField();
   private static final Map<String, Boolean> GENERIC_SCREEN_CACHE = new HashMap<>();
   private static final String CONFIGURED_PACKAGE = "com.mrcrayfish.configured.";

   @Nullable
   public static Screen createScreen(String modId, Screen parent, @Nullable ResourceLocation background) {
      List<ModConfigHolder> holders = getHoldersFor(modId);
      return holders.isEmpty() ? null : MoonlightConfigSelectScreen.create(modId, holders, parent, background);
   }

   public static boolean hasOnlyGenericScreen(String modId) {
      return GENERIC_SCREEN_CACHE.computeIfAbsent(modId, NeoforgeConfigBridge::doesConfigLookLikeGenericOne);
   }

   private static boolean doesConfigLookLikeGenericOne(String modId) {
      ModContainer container = (ModContainer)ModList.get().getModContainerById(modId).orElse(null);
      if (container == null) {
         return false;
      }

      IConfigScreenFactory factory = (IConfigScreenFactory)container.getCustomExtension(IConfigScreenFactory.class).orElse(null);
      if (factory == null) {
         return true;
      }

      try {
         Screen screen = factory.createScreen(container, null);
         return screen instanceof ConfigurationScreen || screen.getClass().getName().startsWith("com.mrcrayfish.configured.");
      } catch (Exception e) {
         return false;
      }
   }

   public static boolean hasCustomConfigScreen(String modId) {
      for (ModConfig mc : CONFIGS_BY_MOD.getOrDefault(modId, List.of())) {
         if (ForgeConfigHolder.getFromForgeConfig(mc) == null && mc.getSpec() instanceof ModConfigSpec spec && (!spec.isLoaded() || !spec.isEmpty())) {
            return true;
         }
      }

      return false;
   }

   private static List<ModConfigHolder> getHoldersFor(String modId) {
      List<ModConfig> configs = CONFIGS_BY_MOD.getOrDefault(modId, List.of());
      List<ModConfigHolder> out = new ArrayList<>();

      for (ModConfig mc : configs) {
         if (ForgeConfigHolder.getFromForgeConfig(mc) == null && mc.getSpec() instanceof ModConfigSpec spec) {
            if (!spec.isLoaded()) {
               out.add(new ForeignConfigHolder(idFor(modId, mc), typeFor(mc), spec, new ConfigCategory(Component.empty()), nameFor(modId, mc)));
            } else {
               try {
                  ForeignConfigHolder holder = CACHE.get(mc);
                  if (holder == null) {
                     holder = build(modId, mc, spec);
                     CACHE.put(mc, holder);
                  }

                  if (holder.getConfigRoot() != null && !holder.getConfigRoot().isEmpty()) {
                     out.add(holder);
                  }
               } catch (Exception e) {
                  Moonlight.LOGGER.warn("Failed to adapt config {} of mod {}", mc.getFileName(), modId, e);
               }
            }
         }
      }

      return out;
   }

   private static ForeignConfigHolder build(String modId, ModConfig mc, ModConfigSpec spec) {
      ConfigCategory root = new ConfigCategory(Component.empty());
      walkSpec(mc, spec, spec.getValues(), List.of(), root);
      return new ForeignConfigHolder(idFor(modId, mc), typeFor(mc), spec, root, nameFor(modId, mc));
   }

   private static ConfigType typeFor(ModConfig mc) {
      return switch (mc.getType()) {
         case CLIENT -> ConfigType.CLIENT;
         case SERVER -> ConfigType.COMMON_SYNCED;
         default -> ConfigType.COMMON;
      };
   }

   private static ResourceLocation idFor(String modId, ModConfig mc) {
      return ResourceLocation.fromNamespaceAndPath(modId, modConfigTypeName(mc));
   }

   private static Component nameFor(String modId, ModConfig mc) {
      String fileKey = mc.getFileName().replaceAll("[^a-zA-Z0-9]+", ".").replaceFirst("^\\.", "").replaceFirst("\\.$", "").toLowerCase(Locale.ROOT);
      String sectionTitleKey = modId + ".configuration.section." + fileKey + ".title";
      String key = I18n.exists(sectionTitleKey) ? sectionTitleKey : "neoforge.configuration.uitext.title." + modConfigTypeName(mc);
      return Component.translatable(key, new Object[]{PlatHelper.getModName(modId)});
   }

   private static String modConfigTypeName(ModConfig mc) {
      return mc.getType().name().toLowerCase(Locale.ROOT);
   }

   private static void walkSpec(ModConfig mc, ModConfigSpec spec, UnmodifiableConfig config, List<String> path, ConfigCategory parent) {
      for (Entry entry : config.entrySet()) {
         String key = entry.getKey();
         List<String> childPath = append(path, key);
         Object raw = entry.getRawValue();
         if (raw instanceof UnmodifiableConfig sub) {
            String translationKey = translationKey(mc, spec.getLevelTranslationKey(childPath), key);
            ConfigCategory cat = new ConfigCategory(title(translationKey, key));
            Component desc = description(translationKey, spec.getLevelComment(childPath));
            if (desc != null) {
               cat.setDescription(desc);
            }

            walkSpec(mc, spec, sub, childPath, cat);
            if (!cat.isEmpty()) {
               parent.add(cat);
            }
         } else if (raw instanceof ConfigValue<?> cv) {
            ConfigOption<?> option = leaf(mc, spec, cv);
            if (option != null) {
               parent.add(option);
            }
         }
      }
   }

   @Nullable
   private static ConfigOption<?> leaf(ModConfig mc, ModConfigSpec spec, ConfigValue<?> cv) {
      List<String> path = cv.getPath();
      if (spec.getSpec().get(path) instanceof ValueSpec vs) {
         String key = path.isEmpty() ? "" : path.getLast();
         String translationKey = translationKey(mc, vs.getTranslationKey(), key);
         Component title = title(translationKey, key);
         Component desc = description(translationKey, vs.getComment());
         ConfigReloadType reload = mc.getType() == Type.STARTUP ? ConfigReloadType.GAME_RESTART : reloadType(vs.restartType());
         ConfigMetadata meta = new ConfigMetadata(reload, false);
         vs.getDefault();
         Object sample = vs.getDefault();
         switch (sample) {
            case Boolean b:
               return new ConfigOption.BooleanOption(title, desc, wrap(cv, meta), b);
            case Enum<?> e:
               Enum<?>[] options = Arrays.stream((Enum[])e.getDeclaringClass().getEnumConstants()).filter(vs::test).toArray(Enum[]::new);
               return new ConfigOption.EnumOption<>(title, desc, wrap(cv, meta), e, options);
            case Integer i: {
               int[] r = intRange(vs);
               return new ConfigOption.IntOption(title, desc, wrap(cv, meta), i, r[0], r[1]);
            }
            case Long l: {
               long[] r = longRange(vs);
               if (r[0] >= -2147483648L && r[1] <= 2147483647L) {
                  return new ConfigOption.IntOption(title, desc, longAsInt(cv, meta), l.intValue(), (int)r[0], (int)r[1]);
               }

               return new ConfigOption.UnsupportedOption(title, desc, (Supplier<Object>)cv);
            }
            case Double d: {
               double[] r = doubleRange(vs);
               return new ConfigOption.DoubleOption(title, desc, wrap(cv, meta), d, r[0], r[1]);
            }
            case String s:
               return new ConfigOption.StringOption(title, desc, wrap(cv, meta), s, vs::test);
            case List<?> list when list.stream().allMatch(o -> o instanceof String):
               List<String> def = list.stream().map(o -> (String)o).toList();
               Predicate<String> entryValidator = vs instanceof ListValueSpec lvs ? lvs::testElement : null;
               if (!def.isEmpty() && def.stream().allMatch(NeoforgeConfigBridge::isHexColor)) {
                  boolean hasAlpha = def.stream().anyMatch(c -> c.length() == 9);
                  return new ConfigOption.ColorListOption(title, desc, wrap(cv, meta), def, entryValidator, hasAlpha);
               }

               return new ConfigOption.ListOption(title, desc, wrap(cv, meta), def, entryValidator);
            default:
               return new ConfigOption.UnsupportedOption(title, desc, (Supplier<Object>)cv);
         }
      } else {
         return null;
      }
   }

   private static boolean isHexColor(String s) {
      return (s.length() == 7 || s.length() == 9) && s.charAt(0) == '#' && s.chars().skip(1L).allMatch(c -> Character.digit(c, 16) >= 0);
   }

   private static IConfigValue wrap(ConfigValue<?> cv, ConfigMetadata meta) {
      return ForgeConfigValue.simple(cv, meta);
   }

   private static IConfigValue<Integer> longAsInt(ConfigValue<?> cvRaw, final ConfigMetadata meta) {
      final ConfigValue<Long> cv = (ConfigValue<Long>)cvRaw;
      return new IConfigValue<Integer>() {
         public Integer get() {
            return ((Long)cv.get()).intValue();
         }

         public boolean setValue(Integer value) {
            boolean changed = (Long)cv.get() != value.longValue();
            cv.set(value.longValue());
            cv.clearCache();
            return changed;
         }

         @Override
         public ConfigReloadType reloadType() {
            return meta.reloadType();
         }

         @Override
         public boolean affectsDynamicPacks() {
            return meta.affectsDynamicPacks();
         }
      };
   }

   private static int[] intRange(ValueSpec vs) {
      Range<?> r = vs.getRange();
      return r != null && r.getMin() instanceof Number min && r.getMax() instanceof Number max
         ? new int[]{min.intValue(), max.intValue()}
         : new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE};
   }

   private static long[] longRange(ValueSpec vs) {
      Range<?> r = vs.getRange();
      return r != null && r.getMin() instanceof Number min && r.getMax() instanceof Number max
         ? new long[]{min.longValue(), max.longValue()}
         : new long[]{Long.MIN_VALUE, Long.MAX_VALUE};
   }

   private static double[] doubleRange(ValueSpec vs) {
      Range<?> r = vs.getRange();
      return r != null && r.getMin() instanceof Number min && r.getMax() instanceof Number max
         ? new double[]{min.doubleValue(), max.doubleValue()}
         : new double[]{-Double.MAX_VALUE, Double.MAX_VALUE};
   }

   private static String translationKey(ModConfig mc, @Nullable String specKey, String key) {
      return specKey != null ? specKey : mc.getModId() + ".configuration." + key;
   }

   private static Component title(String translationKey, String key) {
      return Component.translatableWithFallback(translationKey, TextHelper.getReadableName(key));
   }

   @Nullable
   private static Component description(String translationKey, @Nullable String comment) {
      String tooltipKey = translationKey + ".tooltip";
      boolean hasComment = comment != null && !comment.isBlank();
      return !hasComment && !I18n.exists(tooltipKey) ? null : Component.translatableWithFallback(tooltipKey, comment);
   }

   private static ConfigReloadType reloadType(RestartType rt) {
      return switch (rt) {
         case WORLD -> ConfigReloadType.WORLD_RELOAD;
         case GAME -> ConfigReloadType.GAME_RESTART;
         default -> ConfigReloadType.NONE;
      };
   }

   private static List<String> append(List<String> path, String key) {
      List<String> out = new ArrayList<>(path.size() + 1);
      out.addAll(path);
      out.add(key);
      return out;
   }

   private static Map<String, List<ModConfig>> configsByModField() {
      try {
         Field f = ConfigTracker.class.getDeclaredField("configsByMod");
         f.setAccessible(true);
         return (Map<String, List<ModConfig>>)f.get(ConfigTracker.INSTANCE);
      } catch (Exception e) {
         Moonlight.LOGGER.error("Could not access NeoForge config registry; foreign config conversion disabled", e);
         return Map.of();
      }
   }
}
