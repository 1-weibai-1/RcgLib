package net.weibai.rcglib.registration.impl;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.weibai.rcglib.registration.DeferredHolder;

public class DeferredCreativeModeTab <GROUP extends CreativeModeTab> extends DeferredHolder<CreativeModeTab, GROUP> {
    public DeferredCreativeModeTab(ResourceKey<CreativeModeTab> key) {
        super(key);
    }
}
