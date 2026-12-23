package com.typesafe.config.impl;

import com.typesafe.config.ConfigException;
import com.typesafe.config.ConfigOrigin;
import com.typesafe.config.ConfigSyntax;
import java.util.ArrayList;
import java.util.Collection;

final class ConfigNodeRoot extends ConfigNodeComplexValue {
   private final ConfigOrigin origin;

   ConfigNodeRoot(Collection<AbstractConfigNode> children, ConfigOrigin origin) {
      super(children);
      this.origin = origin;
   }

   protected ConfigNodeRoot newNode(Collection<AbstractConfigNode> nodes) {
      throw new ConfigException.BugOrBroken("Tried to indent the root object");
   }

   protected ConfigNodeComplexValue value() {
      for (AbstractConfigNode node : this.children) {
         if (node instanceof ConfigNodeComplexValue) {
            return (ConfigNodeComplexValue)node;
         }
      }

      throw new ConfigException.BugOrBroken("ConfigNodeRoot did not contain a value");
   }

   protected ConfigNodeRoot setValue(String desiredPath, AbstractConfigNodeValue value, ConfigSyntax flavor) {
      ArrayList<AbstractConfigNode> childrenCopy = new ArrayList<>(this.children);

      for (int i = 0; i < childrenCopy.size(); i++) {
         AbstractConfigNode node = childrenCopy.get(i);
         if (node instanceof ConfigNodeComplexValue) {
            if (node instanceof ConfigNodeArray) {
               throw new ConfigException.WrongType(
                  this.origin, "The ConfigDocument had an array at the root level, and values cannot be modified inside an array."
               );
            }

            if (node instanceof ConfigNodeObject) {
               if (value == null) {
                  childrenCopy.set(i, ((ConfigNodeObject)node).removeValueOnPath(desiredPath, flavor));
               } else {
                  childrenCopy.set(i, ((ConfigNodeObject)node).setValueOnPath(desiredPath, value, flavor));
               }

               return new ConfigNodeRoot(childrenCopy, this.origin);
            }
         }
      }

      throw new ConfigException.BugOrBroken("ConfigNodeRoot did not contain a value");
   }

   protected boolean hasValue(String desiredPath) {
      Path path = PathParser.parsePath(desiredPath);
      ArrayList<AbstractConfigNode> childrenCopy = new ArrayList<>(this.children);

      for (int i = 0; i < childrenCopy.size(); i++) {
         AbstractConfigNode node = childrenCopy.get(i);
         if (node instanceof ConfigNodeComplexValue) {
            if (node instanceof ConfigNodeArray) {
               throw new ConfigException.WrongType(
                  this.origin, "The ConfigDocument had an array at the root level, and values cannot be modified inside an array."
               );
            }

            if (node instanceof ConfigNodeObject) {
               return ((ConfigNodeObject)node).hasValue(path);
            }
         }
      }

      throw new ConfigException.BugOrBroken("ConfigNodeRoot did not contain a value");
   }
}
