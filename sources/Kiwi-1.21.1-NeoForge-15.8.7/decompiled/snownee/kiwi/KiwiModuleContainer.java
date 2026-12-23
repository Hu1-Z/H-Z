package snownee.kiwi;

import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.google.common.collect.MultimapBuilder.ListMultimapBuilder;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.block.IKiwiBlock;
import snownee.kiwi.item.ItemCategoryFiller;
import snownee.kiwi.item.ModBlockItem;
import snownee.kiwi.loader.ClientPlatform;
import snownee.kiwi.loader.Platform;
import snownee.kiwi.loader.event.InitEvent;
import snownee.kiwi.loader.event.PostInitEvent;
import snownee.kiwi.util.KUtil;

public final class KiwiModuleContainer {
   public final AbstractModule module;
   public final ModContext context;
   @Nullable
   public GroupSetting groupSetting;
   final KiwiModuleContainer.RegistryEntryStore registries = new KiwiModuleContainer.RegistryEntryStore();
   Map<Block, Properties> blockItemBuilders = Maps.newHashMap();
   Set<Object> noCategories = Sets.newHashSet();
   Set<Block> noItems = Sets.newHashSet();

   public KiwiModuleContainer(ResourceLocation id, AbstractModule module, ModContext context) {
      this.module = module;
      this.context = context;
      module.uid = id;
   }

   public <T> void register(KiwiGO<T> go) {
      this.registries.put(go);
      if (go.field != null) {
         KiwiModule.Category group = go.field.getAnnotation(KiwiModule.Category.class);
         if (group != null) {
            go.groupSetting = GroupSetting.of(group, this.groupSetting);
         }
      }
   }

   public void loadGameObjects() {
      this.context.setActiveContainer();
      boolean useOwnGroup;
      if (this.groupSetting == null) {
         KiwiModule.Category group = this.module.getClass().getDeclaredAnnotation(KiwiModule.Category.class);
         if (group != null && group.value().length > 0) {
            useOwnGroup = false;
            this.groupSetting = GroupSetting.of(group, null);
         } else {
            useOwnGroup = true;
         }
      } else {
         useOwnGroup = false;
      }

      String modId = Objects.requireNonNull(this.module.uid).getNamespace();
      Properties tmpBuilder = null;
      Field tmpBuilderField = null;

      for (Field field : this.module.getClass().getFields()) {
         if (field.getAnnotation(KiwiModule.Skip.class) == null) {
            int mods = field.getModifiers();
            if (Modifier.isPublic(mods) && Modifier.isStatic(mods)) {
               KiwiModule.Name nameAnnotation = field.getAnnotation(KiwiModule.Name.class);
               ResourceLocation id;
               if (nameAnnotation != null) {
                  id = KUtil.RL(nameAnnotation.value(), modId);
               } else {
                  id = KUtil.RL(field.getName().toLowerCase(Locale.ENGLISH), modId);
               }

               Objects.requireNonNull(id);
               if (field.getType() == this.module.getClass() && "instance".equals(id.getPath()) && id.getNamespace().equals(modId)) {
                  try {
                     field.set(null, this.module);
                  } catch (IllegalArgumentException | IllegalAccessException e) {
                     Kiwi.LOGGER.error("Kiwi failed to inject module instance to module class: %s".formatted(this.module.uid), e);
                  }
               } else {
                  Object o = null;

                  try {
                     o = field.get(null);
                  } catch (IllegalArgumentException | IllegalAccessException e) {
                     Kiwi.LOGGER.error("Kiwi failed to catch game object: %s".formatted(field), e);
                  }

                  if (o != null) {
                     if (o instanceof Properties properties) {
                        tmpBuilder = properties;
                        tmpBuilderField = field;
                     } else if (o instanceof KiwiGO<?> go) {
                        try {
                           go.field = field;
                           boolean isRef = go instanceof KiwiGO.Ref;
                           if (!isRef) {
                              o = go.getOrCreate();
                           }

                           ResourceKey<? extends Registry<?>> registryKey = go.findRegistry();
                           ResourceKey resourceKey = ResourceKey.create(registryKey, id);
                           go.setKey(resourceKey);
                           if (!isRef) {
                              if (o instanceof Block) {
                                 if (field.getAnnotation(KiwiModule.NoItem.class) != null) {
                                    this.noItems.add((Block)o);
                                 }

                                 this.checkNoGroup(field, o);
                                 if (tmpBuilder != null) {
                                    this.blockItemBuilders.put((Block)o, tmpBuilder);

                                    try {
                                       tmpBuilderField.set(this.module, null);
                                    } catch (Exception e) {
                                       Kiwi.LOGGER.error("Mod %s failed to clean used item builder: %s".formatted(modId, go), e);
                                    }
                                 }
                              } else if (o instanceof Item) {
                                 this.checkNoGroup(field, o);
                              } else if (o instanceof CreativeModeTab && useOwnGroup && this.groupSetting == null) {
                                 this.groupSetting = new GroupSetting(new String[]{id.toString()}, null);
                              }

                              this.register(go);
                              if (Registries.MOB_EFFECT == registryKey) {
                                 BiConsumer<KiwiModuleContainer, KiwiGO<?>> decorator = this.module.decorators.getOrDefault(registryKey, (a, b) -> {});
                                 decorator.accept(this, go);
                                 go.register();
                              }

                              tmpBuilder = null;
                              tmpBuilderField = null;
                           }
                        } catch (Throwable e) {
                           throw new IllegalStateException("Mod %s failed to register game object: %s".formatted(modId, go), e);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void checkNoGroup(Field field, Object o) {
      if (field.getAnnotation(KiwiModule.NoCategory.class) != null) {
         this.noCategories.add(o);
      }
   }

   public void registerGameObjects(ResourceKey<? extends Registry<?>> registryKey) {
      if (Registries.MOB_EFFECT != registryKey) {
         this.context.setActiveContainer();
         Collection<KiwiGO<?>> entries = this.registries.registries.get(registryKey.location());
         BiConsumer<KiwiModuleContainer, KiwiGO<?>> decorator = this.module.decorators.getOrDefault(registryKey, (a, b) -> {});
         if (Registries.ITEM == registryKey) {
            this.registries.get(Registries.BLOCK).forEach(e -> {
               if (!this.noItems.contains(e.get())) {
                  Properties builder = this.blockItemBuilders.get(e.get());
                  if (builder == null) {
                     builder = new Properties();
                  }

                  BlockItem item;
                  if (e.get() instanceof IKiwiBlock kiwiBlock) {
                     item = kiwiBlock.createItem(builder);
                  } else {
                     item = new ModBlockItem((Block)e.get(), builder);
                  }

                  if (this.noCategories.contains(e.get())) {
                     this.noCategories.add(item);
                  }

                  KiwiGO<Item> itemEntry = new KiwiGO.Direct<>(item);
                  itemEntry.setKey(ResourceKey.create(Registries.ITEM, e.key()));
                  itemEntry.groupSetting = e.groupSetting;
                  entries.add(itemEntry);
               }
            });
            Set<GroupSetting> groupSettings = Sets.newLinkedHashSet();
            MutableObject<GroupSetting> prevSetting = new MutableObject();
            if (this.groupSetting != null) {
               prevSetting.setValue(this.groupSetting);
               groupSettings.add(this.groupSetting);
            }

            entries.forEach(e -> {
               Item item = (Item)e.get();
               if (this.noCategories.contains(item)) {
                  prevSetting.setValue(this.groupSetting);
               } else {
                  if (!(item instanceof ItemCategoryFiller filler)) {
                     filler = (tab, flags, hasPermissions, items) -> items.add(new ItemStack(item));
                  }

                  if (e.groupSetting != null) {
                     e.groupSetting.apply(filler);
                     groupSettings.add(e.groupSetting);
                     prevSetting.setValue(e.groupSetting);
                  } else if (prevSetting.getValue() != null) {
                     ((GroupSetting)prevSetting.getValue()).apply(filler);
                  }
               }
            });
            groupSettings.forEach(GroupSetting::postApply);
         }

         entries.forEach(e -> {
            decorator.accept(this, (KiwiGO<?>)e);
            e.register();
         });
         if (Registries.ITEM == registryKey) {
            this.blockItemBuilders = null;
            this.noCategories = null;
            this.noItems = null;
         } else if (Registries.BLOCK == registryKey && Platform.isPhysicalClient() && !Platform.isDataGen()) {
            RenderType solid = RenderType.solid();
            Map<Class<?>, RenderType> cache = Maps.newHashMap();
            entries.forEach(e -> {
               Block block = (Block)e.get();
               if (e.field != null) {
                  KiwiModule.RenderLayer layer = e.field.getAnnotation(KiwiModule.RenderLayer.class);
                  if (layer != null) {
                     RenderType type = (RenderType)layer.value().value;
                     if (type != solid && type != null) {
                        ClientPlatform.setRenderType(block, type);
                        return;
                     }
                  }
               }

               Class<?> klass = block.getClass();
               RenderType type = cache.computeIfAbsent(klass, k -> {
                  while (k != Block.class) {
                     KiwiModule.RenderLayer layer = k.getDeclaredAnnotation(KiwiModule.RenderLayer.class);
                     if (layer != null) {
                        return (RenderType)layer.value().value;
                     }

                     k = k.getSuperclass();
                  }

                  return solid;
               });
               if (type != solid && type != null) {
                  ClientPlatform.setRenderType(block, type);
               }
            });
         }
      }
   }

   public void addRegistries() {
      this.context.setActiveContainer();
      this.module.addRegistries();
   }

   public void addEntries() {
      this.context.setActiveContainer();
      this.module.addEntries();
      this.registries.registries.keySet().stream().map(ResourceKey::createRegistryKey).forEach(KiwiModules.ALL_USED_REGISTRIES::add);
      KiwiModules.ALL_USED_REGISTRIES.forEach(this::registerGameObjects);
   }

   public void init(InitEvent event) {
      this.context.setActiveContainer();
      this.module.init(event);
   }

   public void postInit(PostInitEvent event) {
      this.context.setActiveContainer();
      this.module.postInit(event);
   }

   public <T> List<T> getRegistries(ResourceKey<Registry<T>> registry) {
      return this.getRegistryEntries(registry).map(KiwiGO::get).toList();
   }

   public <T> Stream<KiwiGO<T>> getRegistryEntries(ResourceKey<Registry<T>> registry) {
      return this.registries.<T>get(registry).stream();
   }

   public static final class RegistryEntryStore {
      final Multimap<ResourceLocation, KiwiGO<?>> registries = ListMultimapBuilder.linkedHashKeys().linkedListValues().build();

      <T> void put(KiwiGO<T> entry) {
         this.registries.put(entry.resourceKey().registry(), entry);
      }

      <T> Collection<KiwiGO<T>> get(ResourceKey<Registry<T>> registry) {
         return this.registries.get(registry.location());
      }
   }
}
