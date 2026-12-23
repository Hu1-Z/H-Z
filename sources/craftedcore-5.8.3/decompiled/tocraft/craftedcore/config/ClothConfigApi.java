package tocraft.craftedcore.config;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import tocraft.craftedcore.CraftedCore;
import tocraft.craftedcore.config.annotions.Comment;
import tocraft.craftedcore.patched.TComponent;

@OnlyIn(Dist.CLIENT)
@Internal
public class ClothConfigApi {
   @Nullable
   public static Screen constructConfigScreen(Config config, Screen parent) {
      try {
         Config defaultC = (Config)config.getClass().getDeclaredConstructor().newInstance();
         ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(TComponent.literal(String.format("Config Screen for %s", config.getName())))
            .setSavingRunnable(config::save);
         ConfigCategory general = builder.getOrCreateCategory(TComponent.literal("General"));

         for (Field field : config.getClass().getDeclaredFields()) {
            String name = field.getName();
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            try {
               String tooltip = "";

               for (Annotation annotation : field.getDeclaredAnnotations()) {
                  if (annotation instanceof Comment comment) {
                     tooltip = comment.value();
                     break;
                  }
               }

               CraftedCore.LOGGER.warn("Class of field {} is {}", name, field.getType());
               if (!boolean.class.isAssignableFrom(field.getType()) && !Boolean.class.isAssignableFrom(field.getType())) {
                  if (!int.class.isAssignableFrom(field.getType()) && !Integer.class.isAssignableFrom(field.getType())) {
                     if (!float.class.isAssignableFrom(field.getType()) && !Float.class.isAssignableFrom(field.getType())) {
                        if (!double.class.isAssignableFrom(field.getType()) && !Double.class.isAssignableFrom(field.getType())) {
                           if (long.class.isAssignableFrom(field.getType()) || Long.class.isAssignableFrom(field.getType())) {
                              general.addEntry(
                                 entryBuilder.startLongField(TComponent.literal(name), field.getLong(config))
                                    .setTooltip(new Component[]{TComponent.literal(tooltip)})
                                    .setDefaultValue(field.getLong(defaultC))
                                    .setSaveConsumer(n -> {
                                       try {
                                          field.setLong(config, n);
                                       } catch (IllegalAccessException e) {
                                          CraftedCore.LOGGER.error("Couldn't save config field {}", name);
                                       }
                                    })
                                    .build()
                              );
                           } else if (String.class.isAssignableFrom(field.getType())) {
                              general.addEntry(
                                 entryBuilder.startStrField(TComponent.literal(name), (String)field.get(config))
                                    .setTooltip(new Component[]{TComponent.literal(tooltip)})
                                    .setDefaultValue((String)field.get(defaultC))
                                    .setSaveConsumer(n -> {
                                       try {
                                          field.set(config, n);
                                       } catch (IllegalAccessException e) {
                                          CraftedCore.LOGGER.error("Couldn't save config field {}", name);
                                       }
                                    })
                                    .build()
                              );
                           }
                        } else {
                           general.addEntry(
                              entryBuilder.startDoubleField(TComponent.literal(name), field.getDouble(config))
                                 .setTooltip(new Component[]{TComponent.literal(tooltip)})
                                 .setDefaultValue(field.getDouble(defaultC))
                                 .setSaveConsumer(n -> {
                                    try {
                                       field.setDouble(config, n);
                                    } catch (IllegalAccessException e) {
                                       CraftedCore.LOGGER.error("Couldn't save config field {}", name);
                                    }
                                 })
                                 .build()
                           );
                        }
                     } else {
                        general.addEntry(
                           entryBuilder.startFloatField(TComponent.literal(name), field.getFloat(config))
                              .setTooltip(new Component[]{TComponent.literal(tooltip)})
                              .setDefaultValue(field.getFloat(defaultC))
                              .setSaveConsumer(n -> {
                                 try {
                                    field.setFloat(config, n);
                                 } catch (IllegalAccessException e) {
                                    CraftedCore.LOGGER.error("Couldn't save config field {}", name);
                                 }
                              })
                              .build()
                        );
                     }
                  } else {
                     general.addEntry(
                        entryBuilder.startIntField(TComponent.literal(name), field.getInt(config))
                           .setTooltip(new Component[]{TComponent.literal(tooltip)})
                           .setDefaultValue(field.getInt(defaultC))
                           .setSaveConsumer(n -> {
                              try {
                                 field.setInt(config, n);
                              } catch (IllegalAccessException e) {
                                 CraftedCore.LOGGER.error("Couldn't save config field {}", name);
                              }
                           })
                           .build()
                     );
                  }
               } else {
                  general.addEntry(
                     entryBuilder.startBooleanToggle(TComponent.literal(name), field.getBoolean(config))
                        .setTooltip(new Component[]{TComponent.literal(tooltip)})
                        .setDefaultValue(field.getBoolean(defaultC))
                        .setSaveConsumer(n -> {
                           try {
                              field.setBoolean(config, n);
                           } catch (IllegalAccessException e) {
                              CraftedCore.LOGGER.error("Couldn't save config field {}", name);
                           }
                        })
                        .build()
                  );
                  CraftedCore.LOGGER.warn("registered boolean " + name + " info; " + tooltip);
               }
            } catch (IllegalAccessException e) {
               CraftedCore.LOGGER.error("Couldn't create config entry {} for config {}. Caught: {}", new Object[]{name, config.getName(), e});
            }
         }

         return builder.build();
      } catch (Exception e) {
         CraftedCore.LOGGER.error("Couldn't create config file {}", config.getName());
         return null;
      }
   }
}
