package org.spongepowered.configurate.serialize;

import io.leangen.geantyref.TypeToken;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;

final class MapSerializer implements TypeSerializer<Map<?, ?>> {
   static final TypeToken<Map<?, ?>> TYPE = new TypeToken<Map<?, ?>>() {};

   public Map<?, ?> deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
      Map<Object, Object> ret = new LinkedHashMap<>();
      if (node.isMap()) {
         if (!(type instanceof ParameterizedType)) {
            throw new SerializationException(type, "Raw types are not supported for collections");
         }

         ParameterizedType param = (ParameterizedType)type;
         if (param.getActualTypeArguments().length != 2) {
            throw new SerializationException(type, "Map expected two type arguments!");
         }

         Type key = param.getActualTypeArguments()[0];
         Type value = param.getActualTypeArguments()[1];
         TypeSerializer<?> keySerial = node.options().serializers().get(key);
         TypeSerializer<?> valueSerial = node.options().serializers().get(value);
         if (keySerial == null) {
            throw new SerializationException(type, "No type serializer available for key type " + key);
         }

         if (valueSerial == null) {
            throw new SerializationException(type, "No type serializer available for value type " + value);
         }

         BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());

         for (Entry<Object, ? extends ConfigurationNode> ent : node.childrenMap().entrySet()) {
            ret.put(
               Objects.requireNonNull(keySerial.deserialize(key, keyNode.set(ent.getKey())), "key"),
               Objects.requireNonNull(valueSerial.deserialize(value, ent.getValue()), "value")
            );
         }
      }

      return ret;
   }

   public void serialize(final Type type, final Map<?, ?> obj, final ConfigurationNode node) throws SerializationException {
      if (!(type instanceof ParameterizedType)) {
         throw new SerializationException(type, "Raw types are not supported for collections");
      }

      ParameterizedType param = (ParameterizedType)type;
      if (param.getActualTypeArguments().length != 2) {
         throw new SerializationException(type, "Map expected two type arguments!");
      }

      Type key = param.getActualTypeArguments()[0];
      Type value = param.getActualTypeArguments()[1];
      TypeSerializer keySerial = node.options().serializers().get(key);
      TypeSerializer valueSerial = node.options().serializers().get(value);
      if (keySerial == null) {
         throw new SerializationException(type, "No type serializer available for key type " + key);
      }

      if (valueSerial == null) {
         throw new SerializationException(type, "No type serializer available for value type " + value);
      }

      if (obj != null && !obj.isEmpty()) {
         Set<Object> unvisitedKeys;
         if (node.empty()) {
            node.raw(Collections.emptyMap());
            unvisitedKeys = Collections.emptySet();
         } else {
            unvisitedKeys = new HashSet<>(node.childrenMap().keySet());
         }

         BasicConfigurationNode keyNode = BasicConfigurationNode.root(node.options());

         for (Entry<?, ?> ent : obj.entrySet()) {
            keySerial.serialize(key, ent.getKey(), keyNode);
            Object keyObj = Objects.requireNonNull(keyNode.raw(), "Key must not be null!");
            ConfigurationNode child = node.node(keyObj);

            try {
               valueSerial.serialize(value, ent.getValue(), child);
            } catch (SerializationException ex) {
               ex.initPath(child::path);
            } finally {
               unvisitedKeys.remove(keyObj);
            }
         }

         for (Object unusedChild : unvisitedKeys) {
            node.removeChild(unusedChild);
         }
      } else {
         node.set(Collections.emptyMap());
      }
   }

   public Map<?, ?> emptyValue(final Type specificType, final ConfigurationOptions options) {
      return new LinkedHashMap();
   }
}
