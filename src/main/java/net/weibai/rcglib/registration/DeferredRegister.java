package net.weibai.rcglib.registration;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredRegister<T> extends net.neoforged.neoforge.registries.DeferredRegister<T> {

    private final Function<ResourceKey<T>, ? extends DeferredHolder<T, ?>> holderCreator;

    public DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this(registryKey, namespace, DeferredHolder::new);
    }

    public DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace,
                            Function<ResourceKey<T>, ? extends DeferredHolder<T, ? extends T>> holderCreator) {
        super(registryKey, namespace);
        this.holderCreator = holderCreator;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> func) {
        return (DeferredHolder<T, I>) super.register(name, func);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> sup) {
        return (DeferredHolder<T, I>) super.register(name, sup);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation key) {
        return (DeferredHolder<T, I>) holderCreator.apply(ResourceKey.create(registryKey, key));
    }
}