package net.weibai.rcglib.init;


import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.weibai.rcglib.RcgLibMod;
import net.weibai.rcglib.registration.impl.DataComponentDeferredRegister;
import net.weibai.rcglib.registration.impl.DeferredDataComponent;

public class RcgLibDataComponents {
    public static final DataComponentDeferredRegister REGISTER = new DataComponentDeferredRegister(RcgLibMod.MODID);
    public static final DeferredDataComponent<DataComponentType<Integer>> MAX_EAT;
    public static final DeferredDataComponent<DataComponentType<Integer>> EAT;
    static {
        MAX_EAT = REGISTER.register("max_eat", (DataComponentType.Builder<Integer> integerBuilder) -> integerBuilder.persistent(ExtraCodecs.POSITIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
        EAT = REGISTER.register("eat", (DataComponentType.Builder<Integer> integerBuilder) -> integerBuilder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    }
}
