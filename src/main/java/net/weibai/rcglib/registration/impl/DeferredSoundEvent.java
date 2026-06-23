package net.weibai.rcglib.registration.impl;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.weibai.rcglib.registration.DeferredHolder;

public class DeferredSoundEvent <E extends SoundEvent> extends DeferredHolder<SoundEvent, E> {
    public DeferredSoundEvent(ResourceKey<SoundEvent> key) {
        super(key);
    }
}
