package org.spongepowered.configurate;

import org.checkerframework.checker.nullness.qual.Nullable;

class CommentedConfigurationNodeImpl
   extends AbstractCommentedConfigurationNode<CommentedConfigurationNode, CommentedConfigurationNodeImpl>
   implements CommentedConfigurationNode {
   protected CommentedConfigurationNodeImpl(
      final @Nullable Object path, final @Nullable CommentedConfigurationNodeImpl parent, final ConfigurationOptions options
   ) {
      super(path, parent, options);
   }

   protected CommentedConfigurationNodeImpl(final @Nullable CommentedConfigurationNodeImpl parent, final CommentedConfigurationNodeImpl copyOf) {
      super(parent, copyOf);
   }

   protected CommentedConfigurationNodeImpl createNode(final Object path) {
      return new CommentedConfigurationNodeImpl(path, this, this.options());
   }

   protected CommentedConfigurationNodeImpl copy(final @Nullable CommentedConfigurationNodeImpl parent) {
      CommentedConfigurationNodeImpl copy = new CommentedConfigurationNodeImpl(parent, this);
      COMMENT_UPDATER.set(copy, this.comment);
      return copy;
   }

   public CommentedConfigurationNodeImpl self() {
      return this;
   }

   protected CommentedConfigurationNodeImpl implSelf() {
      return this;
   }

   @Override
   public String toString() {
      return "CommentedConfigurationNodeImpl{super=" + super.toString() + ", comment=" + this.comment + '}';
   }
}
