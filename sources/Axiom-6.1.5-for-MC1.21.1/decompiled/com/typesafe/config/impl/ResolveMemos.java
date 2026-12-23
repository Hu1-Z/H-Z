package com.typesafe.config.impl;

final class ResolveMemos {
   private final BadMap<MemoKey, AbstractConfigValue> memos;

   private ResolveMemos(BadMap<MemoKey, AbstractConfigValue> memos) {
      this.memos = memos;
   }

   ResolveMemos() {
      this(new BadMap<>());
   }

   AbstractConfigValue get(MemoKey key) {
      return this.memos.get(key);
   }

   ResolveMemos put(MemoKey key, AbstractConfigValue value) {
      return new ResolveMemos(this.memos.copyingPut(key, value));
   }
}
