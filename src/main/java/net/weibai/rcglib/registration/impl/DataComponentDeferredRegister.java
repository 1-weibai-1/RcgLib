package net.weibai.rcglib.registration.impl;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.weibai.rcglib.registration.DeferredRegister;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class DataComponentDeferredRegister extends DeferredRegister<DataComponentType<?>> {

    public DataComponentDeferredRegister(String modid) {
        super(Registries.DATA_COMPONENT_TYPE, modid, DeferredDataComponent::new);
    }

    public <T> DeferredDataComponent<DataComponentType<T>> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return register(name, ()->builder.apply(DataComponentType.builder()).build());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <DATA extends DataComponentType<?>> DeferredDataComponent<DATA> register(String name, Supplier<? extends DATA> sup) {
        return (DeferredDataComponent<DATA>) super.register(name, sup);
    }

}
