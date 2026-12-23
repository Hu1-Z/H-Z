package dev.lopyluna.dndesires.register;

import com.tterrag.registrate.providers.RegistrateLangProvider;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry.SpudSentryBE;
import java.util.ArrayList;
import java.util.List;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class DesiresLangPartial {
   public static void addTranslations() {
      DnDesires.REG.addRawLang(recipe("hydraulic_compacting"), "Hydraulic Compacting");
      DnDesires.REG.addRawLang(recipeFan("dragon_breathing"), "Bulk Dragon Breathing");
      DnDesires.REG.addRawLang(recipeFan("freezing"), "Bulk Freezing");
      DnDesires.REG.addRawLang(recipeFan("sanding"), "Bulk Sanding");
      DnDesires.REG.addRawLang(recipeFan("seething"), "Bulk Seething");
      DnDesires.REG.addRawLang("dndesires.spud_sentry.target_mode", "Target Mode");
      DnDesires.REG.addRawLang("dndesires.spud_sentry.filter_mode", "Filter Mode");

      for (SpudSentryBE.TargetMode value : SpudSentryBE.TargetMode.values()) {
         DnDesires.REG.addRawLang(value.getTranslationKey(), RegistrateLangProvider.toEnglishName(value.name().toLowerCase()));
      }

      for (SpudSentryBE.FilterMode value : SpudSentryBE.FilterMode.values()) {
         DnDesires.REG.addRawLang(value.getTranslationKey(), RegistrateLangProvider.toEnglishName(value.name().toLowerCase()));
      }
   }

   public static String recipeFan(String type) {
      return "create.recipe.fan_" + type;
   }

   public static String recipe(String type) {
      return newLang("", "", "recipe", type);
   }

   public static String item(String type) {
      return newLang("item", "", "", type);
   }

   public static String block(String type) {
      return newLang("block", "", "", type);
   }

   public static String biome(String type) {
      return newLang("biome", "", "", type);
   }

   public static String newLang(String prefix, String prefixType, String suffix, String suffixType) {
      String lang = "dndesires";
      if (!prefix.isEmpty()) {
         lang = prefix + "." + lang;
      }

      if (!prefixType.isEmpty()) {
         lang = prefixType + "." + lang;
      }

      if (!suffix.isEmpty()) {
         lang = lang + "." + suffix;
      }

      if (!suffixType.isEmpty()) {
         lang = lang + "." + suffixType;
      }

      return lang;
   }

   public static LangBuilder builder() {
      return new LangBuilder("dndesires");
   }

   public static MutableComponent translateDirect(String key, Object... args) {
      Object[] args1 = LangBuilder.resolveBuilders(args);
      return Component.translatable("dndesires." + key, args1);
   }

   public static List<Component> translatedOptions(String prefix, String... keys) {
      List<Component> result = new ArrayList<>(keys.length);

      for (String key : keys) {
         result.add(translate((prefix != null ? prefix + "." : "") + key).component());
      }

      return result;
   }

   public static LangBuilder translate(String langKey, Object... args) {
      return builder().translate(langKey, args);
   }
}
