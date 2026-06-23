package net.weibai.rcglib.utils;

import lombok.Getter;

import java.util.function.Supplier;

public class SaveListUtil {
    @Getter
    public static class Two<V1, V2> {
        private final V1 value1;
        private final V2 value2;
        public Two(V1 value1, V2 value2) {
            this.value1 = value1;
            this.value2 = value2;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
    }
    @Getter
    public static class Three<V1, V2, V3> {
        private final V1 value1;
        private final V2 value2;
        private final V3 value3;
        public Three(V1 value1, V2 value2, V3 value3) {
            this.value1 = value1;
            this.value2 = value2;
            this.value3 = value3;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
        public boolean isV3Empty() {
            return this.value3 == null;
        }
    }
    @Getter
    public static class Four<V1, V2, V3, V4> {
        private final V1 value1;
        private final V2 value2;
        private final V3 value3;
        private final V4 value4;
        public Four(V1 value1, V2 value2, V3 value3, V4 value4) {
            this.value1 = value1;
            this.value2 = value2;
            this.value3 = value3;
            this.value4 = value4;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
        public boolean isV3Empty() {
            return this.value3 == null;
        }
        public boolean isV4Empty() {
            return this.value4 == null;
        }
    }
    @Getter
    public static class Five<V1, V2, V3, V4, V5> {
        private final V1 value1;
        private final V2 value2;
        private final V3 value3;
        private final V4 value4;
        private final V5 value5;
        public Five(V1 value1, V2 value2, V3 value3, V4 value4, V5 value5) {
            this.value1 = value1;
            this.value2 = value2;
            this.value3 = value3;
            this.value4 = value4;
            this.value5 = value5;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
        public boolean isV3Empty() {
            return this.value3 == null;
        }
        public boolean isV4Empty() {
            return this.value4 == null;
        }
        public boolean isV5Empty() {
            return this.value5 == null;
        }
    }
    public static class OneCache<V1> {
        private V1 value1;
        private Supplier<V1> supplier1;
        public OneCache(Supplier<V1> supplier1) {
            this.supplier1 = supplier1;
        }
        public V1 getValue1() {
            if (this.value1 == null) {
                this.value1 = this.supplier1.get();
            }

            return this.value1;
        }
        public void invalidate1() {
            this.value1 = null;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
    }
    public static class TwoCache<V1, V2> {
        private V1 value1;
        private Supplier<V1> supplier1;
        private V2 value2;
        private Supplier<V2> supplier2;
        public TwoCache(Supplier<V1> supplier1, Supplier<V2> supplier2) {
            this.supplier1 = supplier1;
            this.supplier2 = supplier2;
        }
        public V1 getValue1() {
            if (this.value1 == null) {
                this.value1 = this.supplier1.get();
            }

            return this.value1;
        }
        public void invalidate1() {
            this.value1 = null;
        }
        public V2 getValue2() {
            if (this.value2 == null) {
                this.value2 = this.supplier2.get();
            }

            return this.value2;
        }
        public void invalidate2() {
            this.value2 = null;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
    }
    public static class ThreeCache<V1, V2, V3> {
        private V1 value1;
        private Supplier<V1> supplier1;
        private V2 value2;
        private Supplier<V2> supplier2;
        private V3 value3;
        private Supplier<V3> supplier3;
        public ThreeCache(Supplier<V1> supplier1, Supplier<V2> supplier2, Supplier<V3> supplier3) {
            this.supplier1 = supplier1;
            this.supplier2 = supplier2;
            this.supplier3 = supplier3;
        }
        public V1 getValue1() {
            if (this.value1 == null) {
                this.value1 = this.supplier1.get();
            }

            return this.value1;
        }
        public void invalidate1() {
            this.value1 = null;
        }
        public V2 getValue2() {
            if (this.value2 == null) {
                this.value2 = this.supplier2.get();
            }

            return this.value2;
        }
        public void invalidate2() {
            this.value2 = null;
        }
        public V3 getValue3() {
            if (this.value3 == null) {
                this.value3 = this.supplier3.get();
            }

            return this.value3;
        }
        public void invalidate3() {
            this.value3 = null;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
        public boolean isV3Empty() {
            return this.value3 == null;
        }
    }
    public static class FourCache<V1, V2, V3, V4> {
        private V1 value1;
        private Supplier<V1> supplier1;
        private V2 value2;
        private Supplier<V2> supplier2;
        private V3 value3;
        private Supplier<V3> supplier3;
        private V4 value4;
        private Supplier<V4> supplier4;
        public FourCache(Supplier<V1> supplier1, Supplier<V2> supplier2, Supplier<V3> supplier3, Supplier<V4> supplier4) {
            this.supplier1 = supplier1;
            this.supplier2 = supplier2;
            this.supplier3 = supplier3;
            this.supplier4 = supplier4;
        }
        public V1 getValue1() {
            if (this.value1 == null) {
                this.value1 = this.supplier1.get();
            }

            return this.value1;
        }
        public void invalidate1() {
            this.value1 = null;
        }
        public V2 getValue2() {
            if (this.value2 == null) {
                this.value2 = this.supplier2.get();
            }

            return this.value2;
        }
        public void invalidate2() {
            this.value2 = null;
        }
        public V3 getValue3() {
            if (this.value3 == null) {
                this.value3 = this.supplier3.get();
            }

            return this.value3;
        }
        public void invalidate3() {
            this.value3 = null;
        }
        public V4 getValue4() {
            if (this.value4 == null) {
                this.value4 = this.supplier4.get();
            }

            return this.value4;
        }
        public void invalidate4() {
            this.value4 = null;
        }
        public boolean isV1Empty() {
            return this.value1 == null;
        }
        public boolean isV2Empty() {
            return this.value2 == null;
        }
        public boolean isV3Empty() {
            return this.value3 == null;
        }
        public boolean isV4Empty() {
            return this.value4 == null;
        }
    }
}
