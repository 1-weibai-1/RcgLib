package net.weibai.rcglib.tags;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.Supplier;

public class IntrinsicTagBuilder<TYPE> extends TagBuilder<TYPE, IntrinsicTagBuilder<TYPE>> {

    private final Function<TYPE, ResourceKey<TYPE>> keyExtractor;

    public IntrinsicTagBuilder(Function<TYPE, ResourceKey<TYPE>> keyExtractor, net.minecraft.tags.TagBuilder builder, String modID) {
        super(builder, modID);
        this.keyExtractor = keyExtractor;
    }

    public IntrinsicTagBuilder<TYPE> add(Collection<? extends Supplier<? extends TYPE>> elements) {
        return addTyped(Supplier::get, elements);
    }

    @SafeVarargs
    public final IntrinsicTagBuilder<TYPE> add(Supplier<TYPE>... elements) {
        return addTyped(Supplier::get, elements);
    }

    private ResourceLocation getKey(TYPE element) {
        return keyExtractor.apply(element).location();
    }

    @SafeVarargs
    public final IntrinsicTagBuilder<TYPE> add(TYPE... elements) {
        return add(this::getKey, elements);
    }

    @SafeVarargs
    public final <T> IntrinsicTagBuilder<TYPE> addTyped(Function<T, TYPE> converter, T... elements) {
        return add(converter.andThen(this::getKey), elements);
    }

    public <T> IntrinsicTagBuilder<TYPE> addTyped(Function<T, TYPE> converter, Collection<T> elements) {
        return add(converter.andThen(this::getKey), elements);
    }

    @SafeVarargs
    public final IntrinsicTagBuilder<TYPE> addOptional(TYPE... elements) {
        return addOptional(this::getKey, elements);
    }

    @SafeVarargs
    public final IntrinsicTagBuilder<TYPE> remove(TYPE... elements) {
        return remove(this::getKey, elements);
    }

    @SafeVarargs
    public final IntrinsicTagBuilder<TYPE> remove(Holder<TYPE>... elements) {
        return remove(element -> getKey(element.value()), elements);
    }
}