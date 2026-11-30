import com.bixww.forecast.api.utils.RainfallRunoffNash;
import com.bixww.forecast.xaj.hydrologicalModel.XajModel;
import java.io.PrintWriter;

public class GenerateForecastFixtures {
    public static void main(String[] args) throws Exception {
        int n = 1440;
        double[] rain = new double[n];
        double[] evaporation = new double[n];
        for (int i = 0; i < n; i++) {
            rain[i] = Math.round((0.15 + 18 * Math.exp(-Math.pow((i - 260) / 9.0, 2))
                    + 26 * Math.exp(-Math.pow((i - 760) / 13.0, 2))
                    + 20 * Math.exp(-Math.pow((i - 1120) / 8.0, 2))
                    + 1.5 * Math.max(0, Math.sin(i / 17.0))) * 10000) / 10000.0;
            evaporation[i] = 1.2;
        }
        XajModel model = new XajModel();
        model.SetSoilWaterStorageParam(20, 70, 45)
                .SetEvapotranspirationParam(0.92, 0.16)
                .SetRunoffGenerationParam(0.3, 0.02)
                .SetSourcePartitionParam(20, 1.2, 0.25, 0.25)
                .SetRunoffConcentrationParam(0.82, 0.98, 1000);
        double[] xaj = model.ComputeRunoffGeneration(rain, evaporation, 12, 48, 40)
                .ComputeSourcePartition(8, 1)
                .ComputeRunoffConcentration(80, 120, 1).GetResult().Q;
        double[] netRain = new double[n];
        double pa = 42.5;
        for (int i = 0; i < n; i++) {
            double antecedent = Math.min(115, pa * 0.88);
            double available = Math.max(0, rain[i] - 2.4);
            netRain[i] = available <= 0 ? 0 : available * available / (available + antecedent);
            pa = Math.min(115, antecedent + rain[i]);
        }
        double[] iuh = RainfallRunoffNash.nashIUH(3, 3, 1, n);
        for (int i = 0; i < iuh.length; i++) {
            iuh[i] *= 21.5;
        }
        double[] api = new double[n];
        System.arraycopy(RainfallRunoffNash.convolve(netRain, iuh, 1), 0, api, 0, n);
        write(args[0], "fcst_xaj_fixture", "XAJ_DEMO", rain, xaj);
        write(args[1], "fcst_api_fixture", "API_DEMO", rain, api);
    }

    private static void write(String path, String table, String stcd, double[] rain, double[] q) throws Exception {
        try (PrintWriter writer = new PrintWriter(path, "UTF-8")) {
            writer.println("CREATE TEMP TABLE " + table + " AS SELECT * FROM (VALUES");
            for (int i = 0; i < rain.length; i++) {
                String timestamp = String.format("TIMESTAMP '2025-01-01 00:00:00' + INTERVAL '%d hours'", i);
                writer.printf("    ('%s', %s, %.4f, 1.2, %.5f, %.4f, 'SYNTHETIC_DEMO')%s%n",
                        stcd, timestamp, rain[i], q[i], 100 + q[i] / 80, i == rain.length - 1 ? "" : ",");
            }
            writer.println(") AS fixture(stcd, tm, rainfall, evaporation, q, z, source);");
        }
    }
}
