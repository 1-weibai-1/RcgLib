package net.weibai.rcglib.registration.impl;


import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.weibai.rcglib.registration.DeferredRegister;

import java.util.function.Supplier;

public class CreativeModeTabDeferredRegister extends DeferredRegister<CreativeModeTab> {

    public CreativeModeTabDeferredRegister(String modid) {
        super(Registries.CREATIVE_MODE_TAB, modid, DeferredCreativeModeTab::new);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <GROUP extends CreativeModeTab> DeferredCreativeModeTab<GROUP> register(String name, Supplier<? extends GROUP> sup) {
        return (DeferredCreativeModeTab<GROUP>) super.register(name, sup);
    }

}
