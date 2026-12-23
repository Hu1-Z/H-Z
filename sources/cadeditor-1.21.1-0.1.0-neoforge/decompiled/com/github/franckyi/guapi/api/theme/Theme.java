package com.github.franckyi.guapi.api.theme;

import com.github.franckyi.guapi.api.node.Node;

public interface Theme {
   <N extends Node> Skin<? super N> supplySkin(N var1, Class<? extends N> var2);
}
