package com.bixww.forecast.giuh.utils;

import com.esri.arcgis.geoprocessing.GeoProcessor;
import com.esri.arcgis.geoprocessing.IGeoProcessorResult;
import com.esri.arcgis.system.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 在运行该示例工程代码前，一定要配置好 ArcObject 开发环境， jdk 32 位，并安装 ArcObject for java开发包
 */
public class NcToolbox {
    private GeoProcessor gp = null;

    public NcToolbox() {
        // TODO Auto-generated constructor stub
        try {
            gp = new GeoProcessor();
            gp.setOverwriteOutput(true);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 调用自定义arctoolbox，从带有投影信息的tif图，导出json
     */
    public int produceFormattedJSONFileFromTiff(String toolboxPath, List<String> params) {
        String projectRoot = new File("").getAbsolutePath();
        try {
            // Add the BestPath toolbox.
            gp.addToolbox(toolboxPath);
            // Generate the array of parameters.
            VarArray parameters = new VarArray();
            for (String param : params) {
                parameters.add(param);
            }
            // Execute the model tool by name.
            IGeoProcessorResult result = gp.execute("Model", parameters, null);
            while (result.getStatus() == esriJobStatus.esriJobSucceeded) {

                System.out.println(result.getOutputCount());

                String resultJsonPath = (String) result.getReturnValue();
                System.out.println(resultJsonPath);

                return result.getOutputCount();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }


    public static void main() {
        try {
            // Initialize the engine and licenses.
            EngineInitializer.initializeEngine();
            AoInitialize aoInit = new AoInitialize();
            initializeArcGISLicenses(aoInit);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * Initializes the lowest available ArcGIS License
     */
    private static void initializeArcGISLicenses(AoInitialize aoInit) {
        try {
            if (aoInit.isProductCodeAvailable(esriLicenseProductCode.esriLicenseProductCodeEngine)
                    == esriLicenseStatus.esriLicenseAvailable) {
                aoInit.initialize(esriLicenseProductCode.esriLicenseProductCodeEngine);
            }
            if (aoInit.isProductCodeAvailable(esriLicenseProductCode.esriLicenseProductCodeAdvanced)
                    == esriLicenseStatus.esriLicenseAvailable) {
                aoInit.initialize(esriLicenseProductCode.esriLicenseProductCodeAdvanced);
            } else if (aoInit.isProductCodeAvailable(esriLicenseProductCode.esriLicenseProductCodeBasic)
                    == esriLicenseStatus.esriLicenseAvailable) {
                aoInit.initialize(esriLicenseProductCode.esriLicenseProductCodeBasic);
            } else {
                System.err.println("Could not initialize an Engine or Basic License. Exiting application.");
                System.exit(-1);
            }

            aoInit.checkOutExtension(esriLicenseExtensionCode.esriLicenseExtensionCode3DAnalyst);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
