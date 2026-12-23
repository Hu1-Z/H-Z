package com.mrcrayfish.framework.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.ConfigSpec;
import com.electronwill.nightconfig.core.InMemoryFormat;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.concurrent.SynchronizedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mrcrayfish.framework.Constants;
import com.mrcrayfish.framework.api.Environment;
import com.mrcrayfish.framework.api.FrameworkAPI;
import com.mrcrayfish.framework.api.LogicalEnvironment;
import com.mrcrayfish.framework.api.config.AbstractProperty;
import com.mrcrayfish.framework.api.config.ConfigProperty;
import com.mrcrayfish.framework.api.config.ConfigType;
import com.mrcrayfish.framework.api.config.FrameworkConfig;
import com.mrcrayfish.framework.api.config.event.FrameworkConfigEvents;
import com.mrcrayfish.framework.api.event.ClientConnectionEvents;
import com.mrcrayfish.framework.api.event.ServerEvents;
import com.mrcrayfish.framework.api.util.TaskRunner;
import com.mrcrayfish.framework.network.Network;
import com.mrcrayfish.framework.network.message.configuration.S2CConfigData;
import com.mrcrayfish.framework.network.message.play.S2CSyncConfigData;
import com.mrcrayfish.framework.platform.Services;
import com.mrcrayfish.framework.util.ConfigHelper;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ConfigurationTask.Type;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.commons.io.file.PathUtils;
import org.jetbrains.annotations.Nullable;

public class FrameworkConfigManager {
   private static final LevelResource WORLD_CONFIG = createLevelResource("serverconfig");
   private static FrameworkConfigManager instance;
   private final Map<ResourceLocation, FrameworkConfigManager.FrameworkConfigImpl> configs;
   private WeakReference<MinecraftServer> currentServer = new WeakReference<>(null);

   public static FrameworkConfigManager getInstance() {
      if (instance == null) {
         instance = new FrameworkConfigManager();
      }

      return instance;
   }

   private FrameworkConfigManager() {
      Map<ResourceLocation, FrameworkConfigManager.FrameworkConfigImpl> configs = new HashMap<>();
      Services.CONFIG.getAllFrameworkConfigs().forEach(pair -> {
         FrameworkConfigManager.ConfigScanData data = FrameworkConfigManager.ConfigScanData.analyze((FrameworkConfig)pair.getLeft(), pair.getRight());
         FrameworkConfigManager.FrameworkConfigImpl entry = new FrameworkConfigManager.FrameworkConfigImpl(data);
         configs.put(entry.getName(), entry);
      });
      this.configs = ImmutableMap.copyOf(configs);
      ServerEvents.STARTING.register(this::onServerStarting);
      ServerEvents.STOPPED.register(this::onServerStopped);
      ClientConnectionEvents.LOGGING_OUT.register(this::onClientDisconnect);
   }

   public List<FrameworkConfigManager.FrameworkConfigImpl> getConfigs() {
      return ImmutableList.copyOf(this.configs.values());
   }

   @Nullable
   public FrameworkConfigManager.FrameworkConfigImpl getConfig(ResourceLocation id) {
      return this.configs.get(id);
   }

   public List<S2CConfigData> getConfigurationMessages() {
      return this.configs
         .values()
         .stream()
         .filter(config -> config.getType().isSync())
         .map(config -> new S2CConfigData(config.getName(), config.asBytes()))
         .collect(Collectors.toList());
   }

   public boolean processConfigData(S2CConfigData message) {
      MinecraftServer server = this.currentServer.get();
      if (server != null && !server.isDedicatedServer()) {
         return true;
      }

      Constants.LOG.info("Loading synced config from server: " + message.key());
      FrameworkConfigManager.FrameworkConfigImpl entry = this.configs.get(message.key());
      return entry != null && entry.getType().isSync() ? entry.loadFromData(message.data()) : false;
   }

   public void onClientDisconnect(@Nullable Connection connection) {
      if (connection != null && !connection.isMemoryConnection()) {
         Constants.LOG.info("Unloading synced configs from server");
         this.configs.values().stream().filter(entry -> entry.getType().isSync()).forEach(entry -> entry.unload(true));
      }
   }

   public boolean processSyncData(S2CSyncConfigData message) {
      FrameworkConfigManager.FrameworkConfigImpl config = this.configs.get(message.id());
      if (config == null) {
         Constants.LOG.error("Server sent data for a config that doesn't exist: {}", message.id());
         return false;
      } else if (config.isReadOnly()) {
         Constants.LOG.error("Server sent data for a read-only config '{}'. This should not happen!", message.id());
         return false;
      } else if (!config.getType().isSync()) {
         Constants.LOG.error("Server sent data for non-sync config '{}'. This should not happen!", message.id());
         return false;
      } else if (!config.isLoaded()) {
         Constants.LOG.error("Tried to perform sync update on an unloaded config. Something went wrong...");
         return false;
      } else if (!config.loadFromData(message.data())) {
         Constants.LOG.error("Received invalid config data update from server. Got bytes: {}", message.data());
         return false;
      } else {
         Constants.LOG.debug("Successfully processed sync update for config: {}", message.id());
         return true;
      }
   }

   private void onServerStarting(MinecraftServer server) {
      this.currentServer = new WeakReference<>(server);
      Constants.LOG.info("Loading server configs...");
      Path serverConfig = server.getWorldPath(WORLD_CONFIG);
      createDirectory(serverConfig);
      this.configs.values().forEach(entry -> {
         switch (entry.configType) {
            case WORLD:
            case WORLD_SYNC:
               entry.load(serverConfig, true);
               break;
            case SERVER:
            case SERVER_SYNC:
            case DEDICATED_SERVER:
               entry.load(Services.CONFIG.getConfigPath(), true);
         }
      });
   }

   private void onServerStopped(MinecraftServer server) {
      this.currentServer = new WeakReference<>(null);
      this.unloadServerConfigs(server);
   }

   private void unloadServerConfigs(MinecraftServer server) {
      Constants.LOG.info("Unloading server configs...");
      this.configs.values().stream().filter(config -> server.isDedicatedServer() ? true : config.getType().isServer()).forEach(entry -> entry.unload(true));
      Constants.LOG.info("Finished unloading server configs");
      if (server.isDedicatedServer()) {
         ConfigWatcher.get().stop();
      }
   }

   public void loadDefaultSyncConfigsIfUnloaded() {
      this.configs.values().stream().filter(config -> config.getType().isSync()).forEach(config -> {
         if (!config.isLoaded()) {
            config.loadWithDefaults();
         }
      });
   }

   private static boolean isValidSeparator(char c) {
      return c == '.' || c == '-';
   }

   private static CommentedConfig createFrameworkConfig(@Nullable Path folder, String id, char separator, String name) {
      if (folder != null) {
         String fileName = String.format("%s%s%s.toml", id, separator, name);
         File file = new File(folder.toFile(), fileName);
         return (CommentedConfig)CommentedFileConfig.builder(file, TomlFormat.instance())
            .preserveInsertionOrder()
            .autosave()
            .sync()
            .onFileNotFound((file1, configFormat) -> initConfig(file1, configFormat, fileName))
            .build();
      } else {
         return CommentedConfig.inMemory();
      }
   }

   private static UnmodifiableCommentedConfig createReadOnlyConfig(Path folder, String id, char separator, String name, Consumer<Config> corrector) {
      CommentedFileConfig temp = createTempConfig(folder, id, separator, name);
      ConfigHelper.loadConfig(temp);
      corrector.accept(temp);
      CommentedConfig config = CommentedConfig.inMemory();
      config.putAll(temp);
      temp.close();
      return config.unmodifiable();
   }

   private static CommentedFileConfig createTempConfig(Path folder, String id, char separator, String name) {
      String fileName = String.format("%s%s%s.toml", id, separator, name);
      File file = new File(folder.toFile(), fileName);
      return (CommentedFileConfig)CommentedFileConfig.builder(file, TomlFormat.instance())
         .preserveInsertionOrder()
         .sync()
         .onFileNotFound((file1, configFormat) -> initConfig(file1, configFormat, fileName))
         .build();
   }

   private static boolean initConfig(Path file, ConfigFormat<?> format, String fileName) throws IOException {
      Files.createDirectories(file.getParent());
      Path defaultConfigPath = Services.CONFIG.getGamePath().resolve(Services.CONFIG.getDefaultConfigPath());
      Path defaultConfigFile = defaultConfigPath.resolve(fileName);
      if (Files.exists(defaultConfigFile)) {
         Files.copy(defaultConfigFile, file);
         return true;
      } else {
         Files.createFile(file);
         format.initEmptyFile(file);
         return false;
      }
   }

   private static ConfigSpec createSpec(Set<AbstractProperty<?>> properties) {
      ConfigSpec spec = new ConfigSpec(Config.of(LinkedHashMap::new, InMemoryFormat.withUniversalSupport()));
      properties.forEach(p -> p.defineSpec(spec));
      return spec;
   }

   private static CommentedConfig createComments(ConfigSpec spec, Map<List<String>, String> comments) {
      CommentedConfig config = CommentedConfig.inMemory();
      spec.correct(config);
      comments.forEach(config::setComment);
      return config;
   }

   private static void createDirectory(Path path) {
      try {
         PathUtils.createParentDirectories(path, new FileAttribute[0]);
         if (!Files.isDirectory(path)) {
            Files.createDirectory(path);
         }
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   private static LevelResource createLevelResource(String path) {
      try {
         Constructor<LevelResource> constructor = LevelResource.class.getDeclaredConstructor(String.class);
         constructor.setAccessible(true);
         return constructor.newInstance(path);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static <T> void encodeProperty(FriendlyByteBuf buf, AbstractProperty<T> property) {
      property.streamCodec().encode(buf, property.get());
   }

   private static <T> T decodeAndValidateProperty(FriendlyByteBuf buf, AbstractProperty<T> property) {
      T value = (T)property.streamCodec().decode(buf);
      if (!property.isValid(value)) {
         throw new DecoderException("Decoded property value is invalid");
      } else {
         return value;
      }
   }

   public static class ConfigDataTask implements ConfigurationTask {
      public static final Type TYPE = new Type("framework:config_data");

      public void start(Consumer<Packet<?>> consumer) {
      }

      public Type type() {
         return TYPE;
      }
   }

   private static class ConfigScanData {
      private final FrameworkConfig config;
      private final Object source;
      private final Set<AbstractProperty<?>> properties = new LinkedHashSet<>();
      private final Map<List<String>, String> comments = new HashMap<>();

      private ConfigScanData(FrameworkConfig config, Object source) {
         this.config = config;
         this.source = source;
      }

      public FrameworkConfig getConfig() {
         return this.config;
      }

      public Object getSource() {
         return this.source;
      }

      public Set<AbstractProperty<?>> getProperties() {
         return this.properties;
      }

      public Map<List<String>, String> getComments() {
         return this.comments;
      }

      private static FrameworkConfigManager.ConfigScanData analyze(FrameworkConfig config, Object source) {
         Preconditions.checkArgument(!source.getClass().isPrimitive(), "FrameworkConfig annotation can only be applied to objects");
         FrameworkConfigManager.ConfigScanData data = new FrameworkConfigManager.ConfigScanData(config, source);
         data.scan(new Stack<>(), source);
         return data;
      }

      private void scan(Stack<String> stack, Object instance) {
         Field[] fields = instance.getClass().getDeclaredFields();
         Stream.of(fields).forEach(field -> Optional.ofNullable(field.getDeclaredAnnotation(ConfigProperty.class)).ifPresent(prop -> {
            stack.push(prop.name());

            try {
               field.setAccessible(true);
               Object obj = field.get(instance);
               String comment = this.pushComment(stack, prop, obj);
               if (obj instanceof AbstractProperty<?> property) {
                  List<String> path = new ArrayList<>(stack);
                  String key = String.format("framework_config.%s.%s.%s", this.config.id(), this.config.name(), String.join(".", path));
                  property.initProperty(new FrameworkConfigManager.PropertyData(prop.name(), path, key, comment, prop.worldRestart(), prop.gameRestart()));
                  this.properties.add(property);
               } else {
                  this.scan(stack, obj);
               }
            } catch (IllegalAccessException e) {
               throw new RuntimeException(e);
            }

            stack.pop();
         }));
      }

      private String pushComment(Stack<String> stack, ConfigProperty prop, Object obj) {
         if (!prop.comment().isBlank()) {
            String comment = prop.comment();
            if (obj instanceof AbstractProperty<?> property) {
               String hint = property.getAllowedValuesString();
               if (!hint.isBlank()) {
                  comment = comment + "\n" + hint;
               }
            }

            comment = " " + comment.replace("\n", "\n ");
            this.comments.put(new ArrayList<>(stack), comment);
            return comment;
         } else {
            return "";
         }
      }
   }

   public static final class FrameworkConfigImpl {
      private final Object source;
      private final String id;
      private final String name;
      private final boolean readOnly;
      private final char separator;
      private final ConfigType configType;
      private final Set<AbstractProperty<?>> allProperties;
      private final ConfigSpec spec;
      private final ClassLoader classLoader;
      private final CommentedConfig comments;
      @Nullable
      private UnmodifiableConfig config;
      private boolean watched;
      private final Lock lock;

      private FrameworkConfigImpl(FrameworkConfigManager.ConfigScanData data) {
         Preconditions.checkArgument(!data.getConfig().id().trim().isEmpty(), "The 'id' of the config cannot be empty");
         Preconditions.checkArgument(Services.PLATFORM.isModLoaded(data.getConfig().id()), "The 'id' of the config must match a mod id");
         Preconditions.checkArgument(!data.getConfig().name().trim().isEmpty(), "The 'name' of the config cannot be empty");
         Preconditions.checkArgument(data.getConfig().name().length() <= 64, "The 'name' of the config must be 64 characters or less");
         Preconditions.checkArgument(
            FrameworkConfigManager.isValidSeparator(data.getConfig().separator()), "The 'separator' of the config is invalid. It can only be '.' or '-'"
         );
         this.source = data.getSource();
         this.id = data.getConfig().id();
         this.name = data.getConfig().name();
         this.readOnly = data.getConfig().readOnly();
         this.configType = data.getConfig().type();
         this.separator = data.getConfig().separator();
         this.allProperties = ImmutableSet.copyOf(data.getProperties());
         this.spec = FrameworkConfigManager.createSpec(this.allProperties);
         this.comments = FrameworkConfigManager.createComments(this.spec, data.getComments());
         this.classLoader = Thread.currentThread().getContextClassLoader();
         this.lock = new ReentrantLock();
         if (!this.configType.isServer()) {
            if (this.configType == ConfigType.MEMORY) {
               this.load(null, true);
            } else {
               this.load(Services.CONFIG.getConfigPath(), true);
            }
         }
      }

      public void load(@Nullable Path configDir, boolean watch) {
         Optional<Environment> env = this.getType().getEnv();
         if (!env.isPresent() || FrameworkAPI.getEnvironment().equals(env.get())) {
            if (this.config != null) {
               Constants.LOG
                  .error(
                     "Attempting to load the config '{}', however it is already loaded. This should not happen, however it will simply be reloaded.",
                     this.getName()
                  );
               this.unload(true);
            }

            this.lock(() -> {
               UnmodifiableConfig config = this.createConfig(configDir);
               ConfigHelper.loadConfig(config);
               this.correct(config);
               this.allProperties.forEach(p -> p.updateProxy(new FrameworkConfigManager.ValueProxy(config, p.getPath(), this.readOnly)));
               this.config = config;
            });
            if (!this.readOnly && this.configType != ConfigType.MEMORY && watch && ConfigWatcher.get().watch(this.config, this::changeCallback)) {
               this.watched = true;
            }
         }
      }

      public boolean loadFromData(byte[] data) {
         boolean loaded = this.config != null;
         Preconditions.checkState(FrameworkAPI.getEnvironment().isClient(), "Configs can only be loaded from data on the client");
         this.unload(false);

         try {
            Preconditions.checkState(this.configType.isServer(), "Only server configs can be loaded from data");
            SynchronizedConfig remoteConfig = new SynchronizedConfig(InMemoryFormat.defaultInstance(), LinkedHashMap::new);
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));

            for (AbstractProperty<?> prop : this.allProperties) {
               remoteConfig.add(prop.getPath(), FrameworkConfigManager.decodeAndValidateProperty(buf, prop));
            }

            if (buf.isReadable()) {
               throw new DecoderException("Server sent too much data (%s bytes remaining)".formatted(buf.readableBytes()));
            }

            this.lock(() -> {
               UnmodifiableConfig config = (UnmodifiableConfig)(this.isReadOnly() ? remoteConfig.unmodifiable() : remoteConfig);
               this.allProperties.forEach(p -> p.updateProxy(new FrameworkConfigManager.ValueProxy(config, p.getPath(), this.readOnly)));
               this.config = config;
            });
            if (loaded) {
               FrameworkConfigEvents.RELOAD.post().handle(this.source);
            } else {
               FrameworkConfigEvents.LOAD.post().handle(this.source);
            }

            return true;
         } catch (DecoderException e) {
            Constants.LOG.info("An error occurred while decoding config data from server", e);
            return false;
         } catch (Exception e) {
            Constants.LOG.info("An error occurred while loading config data from server", e);
            this.unload(false);
            return false;
         }
      }

      private void loadWithDefaults() {
         this.unload(false);
         Constants.LOG.info("Loading default config for {}", this.getName());
         this.lock(() -> {
            CommentedConfig commentedConfig = CommentedConfig.inMemory();
            this.correct(commentedConfig);
            UnmodifiableConfig config = (UnmodifiableConfig)(this.isReadOnly() ? commentedConfig.unmodifiable() : commentedConfig);
            this.allProperties.forEach(p -> p.updateProxy(new FrameworkConfigManager.ValueProxy(config, p.getPath(), this.readOnly)));
            this.config = config;
         });
         FrameworkConfigEvents.LOAD.post().handle(this.source);
      }

      public UnmodifiableConfig createConfig(@Nullable Path configDir) {
         if (this.readOnly) {
            Preconditions.checkArgument(configDir != null, "Config dir must not be null for read only configs");
            return FrameworkConfigManager.createReadOnlyConfig(configDir, this.id, this.separator, this.name, this::correct);
         } else {
            return FrameworkConfigManager.createFrameworkConfig(configDir, this.id, this.separator, this.name);
         }
      }

      public void unload(boolean sendEvent) {
         if (this.config != null) {
            this.lock(() -> {
               this.allProperties.forEach(p -> p.updateProxy(FrameworkConfigManager.ValueProxy.EMPTY));
               if (this.watched) {
                  ConfigWatcher.get().unwatch(this.config);
                  this.watched = false;
               }

               ConfigHelper.closeConfig(this.config);
               this.config = null;
            });
            if (sendEvent) {
               Constants.LOG.info("Sending config unload event for {}", this.getFileName());
               FrameworkConfigEvents.UNLOAD.post().handle(this.source);
            }
         }
      }

      private void changeCallback() {
         Thread.currentThread().setContextClassLoader(this.classLoader);
         if (this.config != null && !this.isReadOnly()) {
            this.lock(() -> {
               ConfigHelper.loadConfig(this.config);
               this.correct(this.config);
               this.allProperties.forEach(AbstractProperty::invalidateCache);
            });
            TaskRunner.submitOn(
               this.configType.getEnv().orElse(FrameworkAPI.getEnvironment()), () -> () -> FrameworkConfigEvents.RELOAD.post().handle(this.source)
            );
            if (this.configType.isServer() && this.configType.isSync()) {
               TaskRunner.submitOn(
                  LogicalEnvironment.SERVER, () -> () -> Network.getPlayChannel().sendToAll(new S2CSyncConfigData(this.getName(), this.asBytes()))
               );
            }
         }
      }

      public boolean isCorrect(UnmodifiableConfig config) {
         if (config instanceof CommentedConfig c) {
            for (AbstractProperty<?> prop : this.allProperties) {
               String propComment = prop.getComment();
               if (!propComment.isBlank()) {
                  String configComment = c.getComment(prop.getPath());
                  if (!propComment.equals(configComment)) {
                     return false;
                  }
               }
            }
         }

         return config instanceof Config ? this.spec.isCorrect((Config)config) : true;
      }

      public void correct(UnmodifiableConfig config) {
         if (config instanceof Config && !this.isCorrect(config)) {
            Constants.LOG.debug("Correcting config: {}", this.getFileName());
            ConfigHelper.createBackup(config);
            this.spec
               .correct(
                  (Config)config,
                  (action, path, incorrectValue, correctedValue) -> {
                     switch (action) {
                        case ADD:
                           Constants.LOG.debug("Adding config value at path '{}' with {}", String.join(".", path), correctedValue);
                           break;
                        case REPLACE:
                           Constants.LOG
                              .debug(
                                 "Replacing config value at path '{}' from '{}' with '{}'",
                                 new Object[]{String.join(".", path), incorrectValue, correctedValue}
                              );
                           break;
                        case REMOVE:
                           Constants.LOG.debug("Removing config value at path '{}'", String.join(".", path));
                     }
                  }
               );
            if (config instanceof CommentedConfig c) {
               c.putAllComments(this.comments);
            }

            ConfigHelper.saveConfig(config);
         }
      }

      public boolean isChanged() {
         if ((this.configType == ConfigType.WORLD || this.configType == ConfigType.WORLD_SYNC) && this.config == null) {
            return false;
         }

         if (this.getType() == ConfigType.MEMORY && this.config == null) {
            return false;
         }

         if (this.config != null) {
            return this.allProperties.stream().anyMatch(property -> !property.isDefault());
         }

         CommentedFileConfig tempConfig = FrameworkConfigManager.createTempConfig(Services.CONFIG.getConfigPath(), this.id, this.separator, this.name);
         ConfigHelper.loadConfig(tempConfig);
         this.correct(tempConfig);
         tempConfig.putAllComments(this.comments);
         this.allProperties.forEach(p -> p.updateProxy(new FrameworkConfigManager.ValueProxy(tempConfig, p.getPath(), this.readOnly)));
         boolean changed = this.allProperties.stream().anyMatch(property -> !property.isDefault());
         this.allProperties.forEach(p -> p.updateProxy(FrameworkConfigManager.ValueProxy.EMPTY));
         tempConfig.close();
         return changed;
      }

      public void restoreDefaults() {
         if (!this.readOnly) {
            if (this.configType != ConfigType.WORLD && this.configType != ConfigType.WORLD_SYNC || this.config != null) {
               if (this.config != null) {
                  this.allProperties.forEach(AbstractProperty::restoreDefault);
               } else {
                  CommentedFileConfig tempConfig = FrameworkConfigManager.createTempConfig(Services.CONFIG.getConfigPath(), this.id, this.separator, this.name);
                  ConfigHelper.loadConfig(tempConfig);
                  this.correct(tempConfig);
                  tempConfig.putAllComments(this.comments);
                  this.allProperties.forEach(property -> tempConfig.set(property.getPath(), property.getDefaultValue()));
                  ConfigHelper.saveConfig(tempConfig);
                  tempConfig.close();
               }
            }
         }
      }

      private void lock(Runnable runnable) {
         this.lock.lock();

         try {
            runnable.run();
         } finally {
            this.lock.unlock();
         }
      }

      public ResourceLocation getName() {
         return ResourceLocation.fromNamespaceAndPath(this.id, this.name);
      }

      public ConfigType getType() {
         return this.configType;
      }

      public String getFileName() {
         return String.format("%s%s%s.toml", this.id, this.separator, this.name);
      }

      public boolean isReadOnly() {
         return this.readOnly;
      }

      public boolean isLoaded() {
         return this.config != null;
      }

      public Object getSource() {
         return this.source;
      }

      @Nullable
      public UnmodifiableConfig getConfig() {
         return this.config;
      }

      public Set<AbstractProperty<?>> getAllProperties() {
         return this.allProperties;
      }

      public ConfigSpec getSpec() {
         return this.spec;
      }

      public CommentedConfig getComments() {
         return this.comments;
      }

      public char getSeparator() {
         return this.separator;
      }

      public byte[] asBytes() {
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());

         try {
            this.allProperties.forEach(prop -> FrameworkConfigManager.encodeProperty(buf, (AbstractProperty<?>)prop));
            buf.readerIndex(0);
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return data;
         } finally {
            buf.release();
         }
      }
   }

   public interface IMapEntry {
   }

   public static class PropertyData {
      private final String name;
      private final List<String> path;
      private final String translationKey;
      private final String comment;
      private final boolean worldRestart;
      private final boolean gameRestart;

      private PropertyData(String name, List<String> path, String translationKey, String comment, boolean worldRestart, boolean gameRestart) {
         this.name = name;
         this.path = ImmutableList.copyOf(path);
         this.translationKey = translationKey;
         this.comment = comment;
         this.worldRestart = worldRestart;
         this.gameRestart = gameRestart;
      }

      public String getName() {
         return this.name;
      }

      public List<String> getPath() {
         return this.path;
      }

      public String getTranslationKey() {
         return this.translationKey;
      }

      public String getComment() {
         return this.comment;
      }

      public boolean requiresWorldRestart() {
         return this.worldRestart;
      }

      public boolean requiresGameRestart() {
         return this.gameRestart;
      }
   }

   public static class ValueProxy {
      private static final FrameworkConfigManager.ValueProxy EMPTY = new FrameworkConfigManager.ValueProxy();
      private final UnmodifiableConfig config;
      private final List<String> path;
      private final boolean readOnly;

      private ValueProxy() {
         this.config = null;
         this.path = null;
         this.readOnly = true;
      }

      private ValueProxy(UnmodifiableConfig config, List<String> path, boolean readOnly) {
         this.config = config;
         this.path = path;
         this.readOnly = readOnly;
      }

      public boolean isLinked() {
         return this != EMPTY;
      }

      public boolean isWritable() {
         return !this.readOnly;
      }

      @Nullable
      public <T> T get(BiFunction<UnmodifiableConfig, List<String>, T> function) {
         return this.isLinked() && this.config != null ? function.apply(this.config, this.path) : null;
      }

      public <T> void set(T value) {
         if (this.isLinked() && this.isWritable() && this.config instanceof Config c) {
            c.set(this.path, value);
         }
      }
   }
}
