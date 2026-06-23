package net.weibai.rcglib.lib.math.spatial;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 空间线，描述一个空间中的一条线，用来存储条块相对于空间中某条线。
 * @author 1-weibai-1
 * @date 2025/11/12
 */
@Getter
public class SpatialLine {
    @Setter
    public SpatialPoint start;
    @Setter
    public SpatialPoint end;
    private final List<SpatialPoint> spatialLine;
    private final List<SpatialPoint> spatialCenterPoints;
    public SpatialLine(SpatialPoint start, SpatialPoint end) {
        this.start = start;
        this.end = end;
        this.spatialLine = calculateLinePoints(start, end);
        this.spatialCenterPoints = calculateCenterPoints();
    }
    /**
     * 计算中心点列表
     * @return 包含中心点的列表
     */
    private List<SpatialPoint> calculateCenterPoints() {
        List<SpatialPoint> centerPoints = new ArrayList<>();

        if (spatialLine.isEmpty()) {
            return centerPoints;
        }

        // 获取中间位置的点作为中心点
        int centerIndex = spatialLine.size() / 2;
        centerPoints.add(spatialLine.get(centerIndex));

        // 如果线段长度为偶数，还可以添加另一个中心点
        if (spatialLine.size() % 2 == 0 && spatialLine.size() > 1) {
            centerPoints.add(spatialLine.get(centerIndex - 1));
        }

        return centerPoints;
    }
    /**
     * 使用三维Bresenham算法计算两点间的所有整数坐标点
     * @param start 起始点
     * @param end 结束点
     * @return 一个包含所有整数坐标点的列表
     */
    private List<SpatialPoint> calculateLinePoints(SpatialPoint start, SpatialPoint end) {
        List<SpatialPoint> points = new ArrayList<>();

        int x0 = start.getX();
        int y0 = start.getY();
        int z0 = start.getZ();
        int x1 = end.getX();
        int y1 = end.getY();
        int z1 = end.getZ();

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int dz = Math.abs(z1 - z0);

        int sx = (x1 > x0) ? 1 : -1;
        int sy = (y1 > y0) ? 1 : -1;
        int sz = (z1 > z0) ? 1 : -1;

        if (dx >= dy && dx >= dz) {
            // X为主轴
            int err1 = 2 * dy - dx;
            int err2 = 2 * dz - dx;
            while (x0 != x1) {
                points.add(new SpatialPoint(x0, y0, z0));
                if (err1 >= 0) {
                    y0 += sy;
                    err1 -= 2 * dx;
                }
                if (err2 >= 0) {
                    z0 += sz;
                    err2 -= 2 * dx;
                }
                err1 += 2 * dy;
                err2 += 2 * dz;
                x0 += sx;
            }
        } else if (dy >= dx && dy >= dz) {
            // Y为主轴
            int err1 = 2 * dx - dy;
            int err2 = 2 * dz - dy;
            while (y0 != y1) {
                points.add(new SpatialPoint(x0, y0, z0));
                if (err1 >= 0) {
                    x0 += sx;
                    err1 -= 2 * dy;
                }
                if (err2 >= 0) {
                    z0 += sz;
                    err2 -= 2 * dy;
                }
                err1 += 2 * dx;
                err2 += 2 * dz;
                y0 += sy;
            }
        } else {
            // Z为主轴
            int err1 = 2 * dy - dz;
            int err2 = 2 * dx - dz;
            while (z0 != z1) {
                points.add(new SpatialPoint(x0, y0, z0));
                if (err1 >= 0) {
                    y0 += sy;
                    err1 -= 2 * dz;
                }
                if (err2 >= 0) {
                    x0 += sx;
                    err2 -= 2 * dz;
                }
                err1 += 2 * dy;
                err2 += 2 * dx;
                z0 += sz;
            }
        }
        points.add(new SpatialPoint(x1, y1, z1));

        return points;
    }

    @Override
    public String toString() {
        return "SpatialLine{" +
                "start=" + start +
                ", end=" + end +
                ", spatialLine=" + spatialLine +
                ", spatialCenterPoints=" + spatialCenterPoints +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SpatialLine that)) return false;
        return Objects.equals(getStart(), that.getStart()) && Objects.equals(getEnd(), that.getEnd()) && Objects.equals(getSpatialLine(), that.getSpatialLine()) && Objects.equals(getSpatialCenterPoints(), that.getSpatialCenterPoints());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getStart(), getEnd(), getSpatialLine(), getSpatialCenterPoints());
    }
}
