package net.weibai.rcglib.api.annotations;

import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.meta.TypeQualifierDefault;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 用于声明类中所有字段、方法和参数的接口 {@link NotNull}
 */
@NotNull
@Nonnull//注意：必须使用 javax 的 NonNull，这样 IntelliJ 才能在重写警告中正确识别它
@TypeQualifierDefault({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.CLASS)
public @interface NothingNullByDefault {
}