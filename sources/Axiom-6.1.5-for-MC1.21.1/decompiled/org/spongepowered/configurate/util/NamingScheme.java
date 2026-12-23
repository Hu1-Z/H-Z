package org.spongepowered.configurate.util;

@FunctionalInterface
public interface NamingScheme {
   String coerce(String input);
}
