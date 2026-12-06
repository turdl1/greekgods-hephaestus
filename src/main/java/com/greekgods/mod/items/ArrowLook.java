package com.greekgods.mod.items;

/** Implemented by arrows (via mixin): the raw item id of the metal arrow that was shot, or -1, synced to clients. */
public interface ArrowLook {
   int greekgods$arrowItem();
}
