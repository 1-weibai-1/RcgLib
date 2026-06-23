package net.weibai.rcglib.registration.impl;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceKey;
import net.weibai.rcglib.registration.DeferredHolder;

public class DeferredDataComponent<T extends DataComponentType<?>> extends DeferredHolder<DataComponentType<?>, T> {
    public DeferredDataComponent(ResourceKey<DataComponentType<?>> key) {
        super(key);
    }
}