package com.github.franckyi.guapi.base.theme;

import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.theme.Skin;
import com.github.franckyi.guapi.api.theme.SkinSupplier;
import com.github.franckyi.guapi.api.theme.Theme;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractTheme implements Theme {
   private final Map<Class<?>, SkinSupplier<?>> skinSupplierMap = new HashMap<>();

   protected AbstractTheme() {
   }

   protected <N extends Node> void registerGenericSkinSupplier(Class<?> type, SkinSupplier<N> skinSupplier) {
      this.skinSupplierMap.put(type, skinSupplier);
   }

   protected <N extends Node> void registerSkinSupplier(Class<? extends N> type, SkinSupplier<N> skinSupplier) {
      this.registerGenericSkinSupplier(type, skinSupplier);
   }

   protected <N extends Node> void registerSkinInstance(Class<? extends N> type, Skin<? super N> instance) {
      this.registerSkinSupplier(type, n -> instance);
   }

   @Override
   public <N extends Node> Skin<? super N> supplySkin(N node, Class<? extends N> type) {
      SkinSupplier<N> provider = (SkinSupplier<N>)this.skinSupplierMap.get(type);
      if (provider == null) {
         throw new IllegalStateException("Skin of type " + node.getClass().getName() + " can't be provided by Theme " + this.getClass().getName());
      } else {
         return provider.provide(node);
      }
   }
}
