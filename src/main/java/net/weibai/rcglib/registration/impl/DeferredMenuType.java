package net.weibai.rcglib.registration.impl;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.weibai.rcglib.registration.DeferredHolder;

public class DeferredMenuType <E extends MenuType<?>> extends DeferredHolder<MenuType<?>, E> {
    public DeferredMenuType(ResourceKey<MenuType<?>> key) {
        super(key);
    }
}