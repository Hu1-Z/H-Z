package org.spongepowered.configurate;

import java.io.IOException;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;

public class ConfigurateException extends IOException {
   private static final long serialVersionUID = 1635526451813128733L;
   private @Nullable Supplier<NodePath> path;

   public static ConfigurateException wrap(final ConfigurationNode source, final IOException ex) {
      return ex instanceof ConfigurateException ? (ConfigurateException)ex : new ConfigurateException(source, ex);
   }

   public ConfigurateException() {
   }

   public ConfigurateException(final String message) {
      super(message);
   }

   public ConfigurateException(final Throwable cause) {
      super(cause);
   }

   public ConfigurateException(final @Nullable String message, final @Nullable Throwable cause) {
      super(message, cause);
   }

   public ConfigurateException(final ConfigurationNode pos, final String message) {
      super(message);
      this.path = pos::path;
   }

   public ConfigurateException(final ConfigurationNode pos, final Throwable cause) {
      super(cause);
      this.path = pos::path;
   }

   public ConfigurateException(final ConfigurationNode pos, final @Nullable String message, final @Nullable Throwable cause) {
      super(message, cause);
      this.path = pos::path;
   }

   public ConfigurateException(final NodePath path, final @Nullable String message, final @Nullable Throwable cause) {
      super(message, cause);
      this.path = () -> path;
   }

   public NodePath path() {
      Supplier<NodePath> path = this.path;
      return path == null ? NodePath.path() : path.get();
   }

   public void initPath(final Supplier<NodePath> path) {
      if (this.path == null) {
         this.path = path;
      }
   }

   public @Nullable String rawMessage() {
      return super.getMessage();
   }

   @Override
   public @Nullable String getMessage() {
      return this.path().toString() + ": " + super.getMessage();
   }
}
