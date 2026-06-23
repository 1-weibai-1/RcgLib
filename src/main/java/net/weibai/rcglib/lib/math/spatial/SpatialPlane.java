package net.weibai.rcglib.lib.math.spatial;


import lombok.Getter;

import java.util.*;

/**
 * 空间面，描述一个空间中的面，用来存储块面相对于空间中某个面。
 * @author 1-weibai-1
 * @date 2025/11/12
 */
public class SpatialPlane {
    @Getter
    private List<SpatialPoint> vertices ;
    private List<SpatialPoint> spatialPlane ;
    /**
     * 构造一个空间面
     * @param vertices 面的顶点列表
     */
    public SpatialPlane(List<SpatialPoint> vertices) {
        this.vertices = new ArrayList<>(vertices);
    }
    /**
     * 创建三角形面
     * @param p0 第一个顶点
     * @param p1 第二个顶点
     * @param p2 第三个顶点
     * @return 三角形面
     */
    public SpatialPlane(SpatialPoint p0, SpatialPoint p1, SpatialPoint p2) {
        List<SpatialPoint> vertices = new ArrayList<>();
        vertices.add(p0);
        vertices.add(p1);
        vertices.add(p2);
        this.vertices = vertices;

        Set<SpatialPoint> pointSet = new HashSet<>();

        // 首先添加边界线上的点
        List<SpatialLine> edges = new ArrayList<>();
        edges.add(new SpatialLine(p0, p1));
        edges.add(new SpatialLine(p1, p2));
        edges.add(new SpatialLine(p2, p0));

        for (SpatialLine edge : edges) {
            pointSet.addAll(edge.getSpatialLine());
        }
        // 计算包围盒
        int minX = Math.min(Math.min(p0.getX(), p1.getX()), p2.getX());
        int maxX = Math.max(Math.max(p0.getX(), p1.getX()), p2.getX());
        int minY = Math.min(Math.min(p0.getY(), p1.getY()), p2.getY());
        int maxY = Math.max(Math.max(p0.getY(), p1.getY()), p2.getY());
        int minZ = Math.min(Math.min(p0.getZ(), p1.getZ()), p2.getZ());
        int maxZ = Math.max(Math.max(p0.getZ(), p1.getZ()), p2.getZ());

        // 扩展包围盒
        minX -= 1; maxX += 1;
        minY -= 1; maxY += 1;
        minZ -= 1; maxZ += 1;

        // 计算法向量和平面方程
        double[] v1 = {
                p1.getX() - p0.getX(),
                p1.getY() - p0.getY(),
                p1.getZ() - p0.getZ()
        };
        double[] v2 = {
                p2.getX() - p0.getX(),
                p2.getY() - p0.getY(),
                p2.getZ() - p0.getZ()
        };

        // 叉积计算法向量
        double a = v1[1] * v2[2] - v1[2] * v2[1];
        double b = v1[2] * v2[0] - v1[0] * v2[2];
        double c = v1[0] * v2[1] - v1[1] * v2[0];
        double d = -(a * p0.getX() + b * p0.getY() + c * p0.getZ());

        // 检查三点是否共线
        double norm = Math.sqrt(a * a + b * b + c * c);
        if (norm < 1e-10) {
            spatialPlane = new ArrayList<>(pointSet);
        }

        // XY平面投影扫描
        for (int y = minY; y <= maxY; y++) {
            List<Integer> xFound = new ArrayList<>();
            for (int x = minX; x <= maxX; x++) {
                if (isPointInTriangleXY(x, y, p0, p1, p2)) {
                    xFound.add(x);
                }
            }

            if (!xFound.isEmpty()) {
                int xMin = Collections.min(xFound);
                int xMax = Collections.max(xFound);
                for (int x = xMin; x <= xMax; x++) {
                    if (Math.abs(c) > 1e-10) {
                        double z = (-a * x - b * y - d) / c;
                        pointSet.add(new SpatialPoint(x, y, (int) Math.round(z)));
                    }
                }
            }
        }

        // XZ平面投影扫描
        for (int z = minZ; z <= maxZ; z++) {
            List<Integer> xFound = new ArrayList<>();
            for (int x = minX; x <= maxX; x++) {
                if (Math.abs(b) > 1e-10) {
                    double yProj = (-a * x - c * z - d) / b;
                    if (isPointInTriangleXY(x, yProj, p0, p1, p2)) {
                        xFound.add(x);
                    }
                }
            }

            if (!xFound.isEmpty()) {
                int xMin = Collections.min(xFound);
                int xMax = Collections.max(xFound);
                for (int x = xMin; x <= xMax; x++) {
                    if (Math.abs(b) > 1e-10) {
                        double y = (-a * x - c * z - d) / b;
                        pointSet.add(new SpatialPoint(x, (int) Math.round(y), z));
                    }
                }
            }
        }

        // YZ平面投影扫描
        for (int z = minZ; z <= maxZ; z++) {
            List<Integer> yFound = new ArrayList<>();
            for (int y = minY; y <= maxY; y++) {
                if (Math.abs(a) > 1e-10) {
                    double xProj = (-b * y - c * z - d) / a;
                    if (isPointInTriangleXY(xProj, y, p0, p1, p2)) {
                        yFound.add(y);
                    }
                }
            }

            if (!yFound.isEmpty()) {
                int yMin = Collections.min(yFound);
                int yMax = Collections.max(yFound);
                for (int y = yMin; y <= yMax; y++) {
                    if (Math.abs(a) > 1e-10) {
                        double x = (-b * y - c * z - d) / a;
                        pointSet.add(new SpatialPoint((int) Math.round(x), y, z));
                    }
                }
            }
        }
        spatialPlane = new ArrayList<>(pointSet);
    }
    /**
     * 使用重心坐标法判断点是否在三角形内（XY平面投影）
     */
    private boolean isPointInTriangleXY(double x, double y, SpatialPoint p0, SpatialPoint p1, SpatialPoint p2) {
        double x0 = p0.getX(), y0 = p0.getY();
        double x1 = p1.getX(), y1 = p1.getY();
        double x2 = p2.getX(), y2 = p2.getY();

        double denominator = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
        if (Math.abs(denominator) < 1e-10) {
            return false;
        }

        double a = ((y1 - y2) * (x - x2) + (x2 - x1) * (y - y2)) / denominator;
        double b = ((y2 - y0) * (x - x2) + (x0 - x2) * (y - y2)) / denominator;
        double c = 1 - a - b;

        return a >= -0.01 && b >= -0.01 && c >= -0.01;
    }
    /**
     * 创建四边形面
     * @param p1 第一个顶点
     * @param p2 第二个顶点
     * @param p3 第三个顶点
     * @param p4 第四个顶点
     * @return 四边形面
     */
    public SpatialPlane(SpatialPoint p1, SpatialPoint p2, SpatialPoint p3, SpatialPoint p4) {
        List<SpatialPoint> vertices = new ArrayList<>();
        vertices.add(p1);
        vertices.add(p2);
        vertices.add(p3);
        vertices.add(p4);
        this.vertices = vertices;
    }

    /**
     * 创建五边形面
     * @param p1 第一个顶点
     * @param p2 第二个顶点
     * @param p3 第三个顶点
     * @param p4 第四个顶点
     * @param p5 第五个顶点
     * @return 五边形面
     */
    public SpatialPlane(SpatialPoint p1, SpatialPoint p2, SpatialPoint p3, SpatialPoint p4, SpatialPoint p5) {
        List<SpatialPoint> vertices = new ArrayList<>();
        vertices.add(p1);
        vertices.add(p2);
        vertices.add(p3);
        vertices.add(p4);
        vertices.add(p5);
        this.vertices = vertices;
    }

    /**
     * 创建六边形面
     * @param p1 第一个顶点
     * @param p2 第二个顶点
     * @param p3 第三个顶点
     * @param p4 第四个顶点
     * @param p5 第五个顶点
     * @param p6 第六个顶点
     * @return 六边形面
     */
    public SpatialPlane(SpatialPoint p1, SpatialPoint p2, SpatialPoint p3, SpatialPoint p4, SpatialPoint p5, SpatialPoint p6) {
        List<SpatialPoint> vertices = new ArrayList<>();
        vertices.add(p1);
        vertices.add(p2);
        vertices.add(p3);
        vertices.add(p4);
        vertices.add(p5);
        vertices.add(p6);
        this.vertices = vertices;
    }
    /**
     * 创建多边形面面
     * @param p1 第一个顶点
     * @param p2 第二个顶点
     * @param polygonP 多边形的点
     * @return 多边形面
     */
    public SpatialPlane(SpatialPoint p1, SpatialPoint p2, SpatialPoint... polygonP) {
        List<SpatialPoint> vertices = new ArrayList<>();
        vertices.add(p1);
        vertices.add(p2);
        vertices.addAll(List.of(polygonP));
        this.vertices = vertices;
    }

    /**
     * 获取面的类型（根据顶点数量）
     * @return 面的类型描述
     */
    public String getType() {
        return switch (vertices.size()) {
            case 3 -> "triangle";
            case 4 -> "quadrilateral";
            case 5 -> "pentagon";
            case 6 -> "hexagon";
            default -> "polygon";
        };
    }

    @Override
    public String toString() {
        return "SpatialPlane{" +
                "vertices=" + vertices +
                ", type=" + getType() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SpatialPlane that)) return false;
        return Objects.equals(getVertices(), that.getVertices());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getVertices());
    }
}
