package org.spongepowered.configurate.hocon;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.ConfigList;
import com.typesafe.config.ConfigObject;
import com.typesafe.config.ConfigOrigin;
import com.typesafe.config.ConfigOriginFactory;
import com.typesafe.config.ConfigRenderOptions;
import com.typesafe.config.ConfigValue;
import com.typesafe.config.ConfigValueFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.CommentedConfigurationNodeIntermediary;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.loader.AbstractConfigurationLoader;
import org.spongepowered.configurate.loader.CommentHandler;
import org.spongepowered.configurate.loader.CommentHandlers;
import org.spongepowered.configurate.loader.ParsingException;
import org.spongepowered.configurate.util.UnmodifiableCollections;

public final class HoconConfigurationLoader extends AbstractConfigurationLoader<CommentedConfigurationNode> {
   private static final Set<Class<?>> NATIVE_TYPES = UnmodifiableCollections.toSet(
      Double.class, Long.class, Integer.class, Boolean.class, String.class, Number.class
   );
   private static final ConfigRenderOptions DEFAULT_RENDER_OPTIONS = ConfigRenderOptions.defaults().setOriginComments(false).setJson(false);
   private static final ConfigOrigin CONFIGURATE_ORIGIN = ConfigOriginFactory.newSimple("configurate-hocon");
   private final ConfigRenderOptions render;
   private static final Constructor<? extends ConfigValue> CONFIG_OBJECT_CONSTRUCTOR;
   private static final Constructor<? extends ConfigValue> CONFIG_LIST_CONSTRUCTOR;

   public static HoconConfigurationLoader.Builder builder() {
      return new HoconConfigurationLoader.Builder();
   }

   private HoconConfigurationLoader(final HoconConfigurationLoader.Builder build) {
      super(build, new CommentHandler[]{CommentHandlers.HASH, CommentHandlers.DOUBLE_SLASH});
      this.render = build.render;
   }

   @Override
   protected void checkCanWrite(final ConfigurationNode node) throws ConfigurateException {
      if (!node.isMap() && !node.virtual() && node.raw() != null) {
         throw new ConfigurateException(node, "HOCON can only write nodes that are in map format!");
      }
   }

   protected void loadInternal(final CommentedConfigurationNode node, final BufferedReader reader) throws ParsingException {
      Config hoconConfig;
      try {
         hoconConfig = ConfigFactory.parseReader(reader);
         hoconConfig = hoconConfig.resolve();
      } catch (ConfigException ex) {
         throw new ParsingException(node, ex.origin().lineNumber(), 0, ex.origin().description(), null, ex);
      }

      for (Entry<String, ConfigValue> ent : hoconConfig.root().entrySet()) {
         readConfigValue(ent.getValue(), node.node(ent.getKey()));
      }
   }

   private static void readConfigValue(final ConfigValue value, final CommentedConfigurationNode node) {
      if (!value.origin().comments().isEmpty()) {
         node.comment(value.origin().comments().stream().map(input -> {
            String lineStripped = input.replace("\r", "");
            return !lineStripped.isEmpty() && lineStripped.charAt(0) == ' ' ? lineStripped.substring(1) : lineStripped;
         }).collect(Collectors.joining("\n")));
      }

      switch (value.valueType()) {
         case OBJECT:
            ConfigObject object = (ConfigObject)value;
            if (object.isEmpty()) {
               node.raw(Collections.emptyMap());
            } else {
               for (Entry<String, ConfigValue> ent : object.entrySet()) {
                  readConfigValue(ent.getValue(), node.node(ent.getKey()));
               }
            }
            break;
         case LIST:
            ConfigList list = (ConfigList)value;
            if (list.isEmpty()) {
               node.raw(Collections.emptyList());
            } else {
               for (int i = 0; i < list.size(); i++) {
                  readConfigValue(list.get(i), node.node(i));
               }
            }
            break;
         case NULL:
            return;
         default:
            node.raw(value.unwrapped());
      }
   }

   @Override
   protected void saveInternal(final ConfigurationNode node, final Writer writer) throws ConfigurateException {
      try {
         if (node.isMap() || !node.virtual() && node.raw() != null) {
            ConfigValue value = fromValue(node);
            String renderedValue = value.render(this.render);
            writer.write(renderedValue);
         } else {
            writer.write(SYSTEM_LINE_SEPARATOR);
         }
      } catch (IOException io) {
         throw new ConfigurateException(node, io);
      }
   }

   private static ConfigValue fromValue(final ConfigurationNode node) {
      ConfigValue ret;
      if (node.isMap()) {
         Map<String, ConfigValue> children = node.options().mapFactory().create();

         for (Entry<Object, ? extends ConfigurationNode> ent : node.childrenMap().entrySet()) {
            children.put(String.valueOf(ent.getKey()), fromValue(ent.getValue()));
         }

         ret = newConfigObject(children);
      } else if (node.isList()) {
         List<ConfigValue> children = new ArrayList<>();

         for (ConfigurationNode ent : node.childrenList()) {
            children.add(fromValue(ent));
         }

         ret = newConfigList(children);
      } else {
         ret = ConfigValueFactory.fromAnyRef(node.rawScalar(), CONFIGURATE_ORIGIN.description());
      }

      if (node instanceof CommentedConfigurationNodeIntermediary) {
         CommentedConfigurationNodeIntermediary<?> commentedNode = (CommentedConfigurationNodeIntermediary<?>)node;
         String origComment = commentedNode.comment();
         if (origComment != null) {
            ret = ret.withOrigin(ret.origin().withComments(Arrays.asList(CONFIGURATE_LINE_PATTERN.split(origComment))));
         }
      }

      return ret;
   }

   static ConfigValue newConfigObject(final Map<String, ConfigValue> vals) {
      try {
         return CONFIG_OBJECT_CONSTRUCTOR.newInstance(CONFIGURATE_ORIGIN, vals);
      } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
         throw new RuntimeException(e);
      }
   }

   static ConfigValue newConfigList(final List<ConfigValue> vals) {
      try {
         return CONFIG_LIST_CONSTRUCTOR.newInstance(CONFIGURATE_ORIGIN, vals);
      } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
         throw new RuntimeException(e);
      }
   }

   public CommentedConfigurationNode createNode(final ConfigurationOptions options) {
      return CommentedConfigurationNode.root(options.nativeTypes(NATIVE_TYPES));
   }

   static {
      Class<? extends ConfigValue> objectClass;
      Class<? extends ConfigValue> listClass;
      try {
         objectClass = Class.forName("com.typesafe.config.impl.SimpleConfigObject").asSubclass(ConfigValue.class);
         listClass = Class.forName("com.typesafe.config.impl.SimpleConfigList").asSubclass(ConfigValue.class);
      } catch (ClassNotFoundException e) {
         throw new ExceptionInInitializerError(e);
      }

      try {
         CONFIG_OBJECT_CONSTRUCTOR = objectClass.getDeclaredConstructor(ConfigOrigin.class, Map.class);
         CONFIG_OBJECT_CONSTRUCTOR.setAccessible(true);
         CONFIG_LIST_CONSTRUCTOR = listClass.getDeclaredConstructor(ConfigOrigin.class, List.class);
         CONFIG_LIST_CONSTRUCTOR.setAccessible(true);
      } catch (NoSuchMethodException e) {
         throw new ExceptionInInitializerError(e);
      }
   }

   public static final class Builder extends AbstractConfigurationLoader.Builder<HoconConfigurationLoader.Builder, HoconConfigurationLoader> {
      private ConfigRenderOptions render = HoconConfigurationLoader.DEFAULT_RENDER_OPTIONS;

      Builder() {
      }

      public HoconConfigurationLoader.Builder prettyPrinting(final boolean prettyPrinting) {
         this.render = this.render.setFormatted(prettyPrinting);
         return this;
      }

      public HoconConfigurationLoader.Builder emitComments(final boolean emitComments) {
         this.render = this.render.setComments(emitComments);
         return this;
      }

      public HoconConfigurationLoader.Builder emitJsonCompatible(final boolean jsonCompatible) {
         this.render = this.render.setJson(jsonCompatible);
         return this;
      }

      public HoconConfigurationLoader build() {
         this.defaultOptions(o -> o.nativeTypes(HoconConfigurationLoader.NATIVE_TYPES));
         return new HoconConfigurationLoader(this);
      }
   }
}
