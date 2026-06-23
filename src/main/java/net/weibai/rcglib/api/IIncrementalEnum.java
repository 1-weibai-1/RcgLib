package net.weibai.rcglib.api;

import net.weibai.rcglib.api.annotations.NothingNullByDefault;
import net.weibai.rcglib.api.functions.ConstantPredicates;

import java.util.function.Predicate;

/**
 * 用于枚举的接口，以便它们易于递增
 */
@NothingNullByDefault
public interface IIncrementalEnum<TYPE extends Enum<TYPE> & IIncrementalEnum<TYPE>> {

    /**
     * 获取下一个“有效”元素
     *
     * @param isValid 用于定义元素是否有效的谓词
     *
     * @return 下一个“有效”元素
     */
    default TYPE getNext(Predicate<TYPE> isValid) {
        TYPE next = byIndex(ordinal() + 1);
        while (!isValid.test(next)) {
            if (next == this) {
                //不要无限循环，当我们回到自身时，只返回我们自己即可
                return next;
            }
            next = byIndex(next.ordinal() + 1);
        }
        //一旦我们跳出循环，我们就知道有一个有效的条目
        return next;
    }

    /**
     * 获取前一个“有效”元素
     *
     * @param isValid 用于定义元素是否有效的谓词
     *
     * @return 之前的“有效”元素
     */
    default TYPE getPrevious(Predicate<TYPE> isValid) {
        TYPE previous = byIndex(ordinal() - 1);
        while (!isValid.test(previous)) {
            if (previous == this) {
                //不要无限循环，当我们回到自身时，只需返回我们自己
                return previous;
            }
            previous = byIndex(previous.ordinal() - 1);
        }
        //一旦我们跳出循环，我们就知道有一个有效的条目
        return previous;
    }

    /**
     * 辅助方法，通过索引获取值，而无需重复所有前一项/后一项的逻辑。
     */
    TYPE byIndex(int index);

    /**
     * {@link Enum#ordinal()}
     */
    int ordinal();

    /**
     * 获取下一个“有效”元素
     *
     * @return 下一个“有效”元素
     */
    default TYPE getNext() {
        return getNext(ConstantPredicates.alwaysTrue());
    }

    /**
     * 获取前一个“有效”元素
     *
     * @return 之前的“有效”元素
     */
    default TYPE getPrevious() {
        return getPrevious(ConstantPredicates.alwaysTrue());
    }

    /**
     * 获取偏移指定位移的“有效”元素
     *
     * @param shift Shift 表示执行，可能为负值以表示向后移动
     *
     * @return 被给定偏移量偏移的“有效”元素
     *
     * @implNote 默认实现假定所有元素都是“有效的”，如果情况并非如此，请重写此方法。
     */
    default TYPE adjust(int shift) {
        return shift == 0 ? (TYPE) this : byIndex(ordinal() + shift);
    }

    /**
     * 获取由给定偏移量和给定有效性谓词确定的“有效”元素。
     *
     * @param shift   Shift以执行，可能为负数以表示倒退
     * @param isValid 用于定义元素是否有效的谓词
     *
     * @return 由给定偏移量移动的“有效”元素。如果没有“有效”元素，则返回当前元素。
     */
    default TYPE adjust(int shift, Predicate<TYPE> isValid) {
        TYPE result = (TYPE) this;
        while (shift < 0) {
            shift++;
            result = result.getPrevious(isValid);
        }
        while (shift > 0) {
            shift--;
            result = result.getNext(isValid);
        }
        return result;
    }
}
