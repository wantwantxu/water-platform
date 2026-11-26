package com.bixww.geosuite.utils;

import cn.hutool.json.JSONObject;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.api.data.SimpleFeatureSource;
import wContour.Contour;
import wContour.Global.Border;
import wContour.Global.PointD;
import wContour.Global.PolyLine;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public class KrigingUtil {

    double left = 103.519218;
    double right = 106.219361;
    double bottom = 29.865424;
    double top = 32.908889;

    private static final int DEFAULT_ALGORITHM_ROWS = 250;
    private static final int DEFAULT_ALGORITHM_COLS = 250;
    private static final double DEFAULT_ALGORITHM_UNDEFINE = Double.MIN_VALUE;


    public SimpleFeatureCollection getShpFile(String gridFile) throws IOException {
        File file = new File(gridFile);
        String path = file.getPath();
        ShapefileDataStore shpDataStore = new ShapefileDataStore(file.toURI().toURL());
        Charset charset = Charset.forName("GBK");
        shpDataStore.setCharset(charset);
        String typeName = shpDataStore.getTypeNames()[0];
        SimpleFeatureSource featureSource = null;
        featureSource = shpDataStore.getFeatureSource(typeName);
        SimpleFeatureCollection fc = featureSource.getFeatures();
        return fc;
    }


    public String kriging(double[] xList, double[] yList, double[] targetValues){
        Kriging kriging = new Kriging(Kriging.SPHERICAL_MODEL, 0, 100);
        kriging.train(targetValues, xList, yList);

        double[] bottomLeft = {left, bottom};
        double[] topLeft = {left, top};
        double[] topRight = {right, top};
        double[] bottomRight = {right, bottom};

        double[][][] polygons = {{bottomLeft, topLeft, topRight, bottomRight}};
        double xWidth = Math.abs(right - left) / 250;
        double yWidth = Math.abs(top - bottom) / 250;

        Kriging.Grid grid = kriging.grid(polygons, xWidth, yWidth);
        double[][] gridData = grid.A;


        int[][] S1 = new int[gridData.length][gridData[0].length];

        double[] x = new double[DEFAULT_ALGORITHM_ROWS+1];
        double[] y = new double[DEFAULT_ALGORITHM_COLS+1];

        createGridXY_Num(this.left, this.bottom, this.right, this.top, x, y);
        double[] dataInterval = new double[]{0,9.9,24.9,49.9,99.9,249.9,499.9,3000};;
        List<Border> borders = Contour.tracingBorders(gridData, x, y, S1, DEFAULT_ALGORITHM_UNDEFINE);
        List<PolyLine> contourLines = Contour.tracingContourLines(gridData, x, y, dataInterval.length,
                dataInterval, DEFAULT_ALGORITHM_UNDEFINE, borders, S1);
        return getPolygonGeoJson(contourLines);
    }

    //拼装geogson
    public static String getPolygonGeoJson(List<PolyLine> cPolygonList) {
        String geo = null;
        String geometry = " { \"type\":\"Feature\",\"geometry\":";
        String properties = ",\"properties\":{ \"value\":";

        String head = "{\"type\": \"FeatureCollection\"," + "\"features\": [";
        String end = "  ] }";
        if (cPolygonList == null || cPolygonList.size() == 0) {
            return null;
        }
        try {
            for (PolyLine pPolygon : cPolygonList) {
                List<Object> ptsTotal = new ArrayList<Object>();
                for (PointD ptd : pPolygon.PointList) {
                    List<Double> pt = new ArrayList<Double>();
                    pt.add(doubleFormat(ptd.X));
                    pt.add(doubleFormat(ptd.Y));
                    ptsTotal.add(pt);
                }
                List<Object> list3D = new ArrayList<Object>();
                list3D.add(ptsTotal);
                JSONObject js = new JSONObject();
                js.put("type", "Polygon");
                js.put("coordinates", list3D);

                geo = geometry + js.toString() + properties  +pPolygon.Value + "} }" + "," + geo;
            }
            if (geo.contains(",")) {
                geo = geo.substring(0, geo.lastIndexOf(","));
            }

            geo = head + geo + end;
        } catch (Exception e) {
            e.printStackTrace();
            return geo;
        }
        return geo;
    }
    /**
     * double保留两位小数
     */
    public static double doubleFormat(double d) {
        BigDecimal bg = new BigDecimal(d);
        double f1 = bg.setScale(4, BigDecimal.ROUND_HALF_UP).doubleValue();
        return f1;
    }


    public static void createGridXY_Num(double Xlb, double Ylb, double Xrt, double Yrt,
                                        double[] X, double[] Y) {
        int i;
        double XDelt, YDelt;
        int Xnum = X.length;
        int Ynum = Y.length;
        XDelt = (Xrt - Xlb) / Xnum;
        YDelt = (Yrt - Ylb) / Ynum;
        for (i = 0; i < Xnum; i++) {
            X[i] = Xlb + i * XDelt;
        }
        for (i = 0; i < Ynum; i++) {
            Y[i] = Ylb + i * YDelt;
        }
    }
}
