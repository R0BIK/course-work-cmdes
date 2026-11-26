package experiment;

import net.CourseNet;
import sim.ModelSimulator;
import sim.SimulationResult;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import java.util.logging.LogManager;

/**
 * Розділ 4 (підрозділ 4.5): планування та проведення повного факторного експерименту 2^3
 * для керованих факторів T_arr, T_ch, T_boost (при фіксованому розкиді T_dev = 3.0 мс),
 * побудова регресії у нормованих змінних та багатофакторний дисперсійний аналіз (ANOVA).
 */
public class FactorialDesignExperiment {

    private static final double FIXED_ARR_DEV = 3.0;

    private static final double X1_0 = 6.0, D1 = 1.0;   // T_arr в [5.0; 7.0]
    private static final double X2_0 = 5.0, D2 = 0.25;  // T_ch в [4.75; 5.25]
    private static final double X3_0 = 4.0, D3 = 0.25;  // T_boost в [3.75; 4.25]

    private static final int[][] DESIGN_MATRIX = {
            {-1, -1, -1},
            {+1, -1, -1},
            {-1, +1, -1},
            {+1, +1, -1},
            {-1, -1, +1},
            {+1, -1, +1},
            {-1, +1, +1},
            {+1, +1, +1},
            { 0,  0,  0}
    };

    private static final String[] EFFECT_NAMES = {
            "x1 (T_arr)",
            "x2 (T_ch)",
            "x3 (T_boost)",
            "x1*x2",
            "x1*x3",
            "x2*x3",
            "x1*x2*x3"
    };

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);

        System.out.println("\n================================================================================");
        System.out.println("   ПОВНИЙ ФАКТОРНИЙ ЕКСПЕРИМЕНТ 2^3 ТА ДИСПЕРСІЙНИЙ АНАЛІЗ (ПІДРОЗДІЛ 4.5)");
        System.out.println("================================================================================\n");

        int nExperiments = DESIGN_MATRIX.length;
        AggregatedMetrics[] results = new AggregatedMetrics[nExperiments];
        SimulationResult[][] rawRuns = new SimulationResult[nExperiments][];

        System.out.printf("Виконання плану експериментів (%d дослідів по p = %d прогонів, T_mod = %.0f мс, T_dev = %.1f мс)...\n",
                nExperiments, pReplications, simTime, FIXED_ARR_DEV);

        for (int u = 0; u < nExperiments; u++) {
            int x1 = DESIGN_MATRIX[u][0];
            int x2 = DESIGN_MATRIX[u][1];
            int x3 = DESIGN_MATRIX[u][2];

            double arrMean = X1_0 + x1 * D1;
            double chTime = X2_0 + x2 * D2;
            double boostTime = X3_0 + x3 * D3;

            ModelSimulator simulator = new ModelSimulator(
                    boostTime,
                    CourseNet.DEFAULT_LOSS_WEIGHT,
                    CourseNet.DEFAULT_SUCCESS_WEIGHT,
                    true
            );

            String label = (u == 8) ? "Центр" : String.format("№%d", u + 1);
            System.out.printf("  Дослід %-5s (x1=%+d, x2=%+d, x3=%+d -> T_arr=%.1f, T_ch=%.2f, T_boost=%.2f) ... ",
                    label, x1, x2, x3, arrMean, chTime, boostTime);

            rawRuns[u] = AggregatedMetrics.collectReplications(simulator, pReplications, simTime, arrMean, FIXED_ARR_DEV, chTime);
            results[u] = AggregatedMetrics.fromReplications(rawRuns[u]);
            System.out.println("Готово!");
        }

        saveResultsCsv(results);
        System.out.println("\nМатрицю результатів ПФЕ 2^3 збережено у factorial_results.csv.\n");

        List<String> anovaCsvRows = new ArrayList<>();
        analyzeResponse("P_res", "Частота підключення ресурсу P_res", results, rawRuns,
                AggregatedMetrics::pResMean, r -> r.pRes, anovaCsvRows);
        analyzeResponse("K_res", "Частка часу залучення ресурсу K_res", results, rawRuns,
                AggregatedMetrics::kResMean, r -> r.kRes, anovaCsvRows);
        analyzeResponse("Q_1", "Середня довжина черги 1 Q_1 (пакети)", results, rawRuns,
                AggregatedMetrics::q1Mean, r -> r.q1, anovaCsvRows);
        analyzeResponse("T_sys", "Середній час у системі T_sys (мс)", results, rawRuns,
                AggregatedMetrics::tSysMean, r -> r.meanTimeInSystem, anovaCsvRows);
        analyzeResponse("P_drop", "Частота втрат пакетів P_drop", results, rawRuns,
                AggregatedMetrics::dropMean, r -> r.dropRate, anovaCsvRows);

        saveAnovaCsv(anovaCsvRows);
        System.out.println("Таблицю дисперсійного аналізу збережено у factorial_anova.csv.\n");
        System.out.println("================================================================================");
        System.out.println("   ФАКТОРНИЙ ЕКСПЕРИМЕНТ 2^3 ТА ANOVA УСПІШНО ЗАВЕРШЕНО!");
        System.out.println("================================================================================\n");
    }

    private static void saveResultsCsv(AggregatedMetrics[] results) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter("factorial_results.csv"))) {
            pw.println("Exp,x1,x2,x3,T_arr,T_ch,T_boost,P_drop,P_res,K_res,T_sys,Q_1,Q_2,rho1,rho2");
            for (int u = 0; u < results.length; u++) {
                int x1 = DESIGN_MATRIX[u][0];
                int x2 = DESIGN_MATRIX[u][1];
                int x3 = DESIGN_MATRIX[u][2];
                double arrMean = X1_0 + x1 * D1;
                double chTime = X2_0 + x2 * D2;
                double boostTime = X3_0 + x3 * D3;
                AggregatedMetrics m = results[u];
                String numStr = (u == 8) ? "0" : String.valueOf(u + 1);
                pw.printf("%s,%d,%d,%d,%.1f,%.2f,%.2f,%.5f,%.5f,%.5f,%.4f,%.5f,%.5f,%.5f,%.5f\n",
                        numStr, x1, x2, x3, arrMean, chTime, boostTime,
                        m.dropMean(), m.pResMean(), m.kResMean(), m.tSysMean(),
                        m.q1Mean(), m.q2Mean(), m.rho1Mean(), m.rho2Mean());
            }
        }
    }

    private static void saveAnovaCsv(List<String> rows) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter("factorial_anova.csv"))) {
            pw.println("Response,Source,SS,df1,MS,df2,MS_err,F,F_crit,Significant");
            for (String row : rows) {
                pw.println(row);
            }
        }
    }

    private static void analyzeResponse(
            String responseCode,
            String responseTitle,
            AggregatedMetrics[] results,
            SimulationResult[][] rawRuns,
            ToDoubleFunction<AggregatedMetrics> meanExtractor,
            ToDoubleFunction<SimulationResult> rawExtractor,
            List<String> anovaCsvRows) {

        int n = 8;
        int p = rawRuns[0].length;
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            y[i] = meanExtractor.applyAsDouble(results[i]);
        }

        double b0 = 0, b1 = 0, b2 = 0, b3 = 0;
        double b12 = 0, b13 = 0, b23 = 0, b123 = 0;

        for (int i = 0; i < n; i++) {
            int x1 = DESIGN_MATRIX[i][0];
            int x2 = DESIGN_MATRIX[i][1];
            int x3 = DESIGN_MATRIX[i][2];

            b0 += y[i];
            b1 += x1 * y[i];
            b2 += x2 * y[i];
            b3 += x3 * y[i];
            b12 += x1 * x2 * y[i];
            b13 += x1 * x3 * y[i];
            b23 += x2 * x3 * y[i];
            b123 += x1 * x2 * x3 * y[i];
        }

        b0 /= n;
        b1 /= n;
        b2 /= n;
        b3 /= n;
        b12 /= n;
        b13 /= n;
        b23 /= n;
        b123 /= n;

        double ssTotMeans = 0.0, ssResLinear = 0.0;
        for (int i = 0; i < n; i++) {
            int x1 = DESIGN_MATRIX[i][0];
            int x2 = DESIGN_MATRIX[i][1];
            int x3 = DESIGN_MATRIX[i][2];
            double yHatLinear = b0 + b1 * x1 + b2 * x2 + b3 * x3;
            ssTotMeans += (y[i] - b0) * (y[i] - b0);
            ssResLinear += (y[i] - yHatLinear) * (y[i] - yHatLinear);
        }

        double r2Linear = (ssTotMeans > 1e-12) ? (1.0 - ssResLinear / ssTotMeans) : 1.0;
        double rLinear = (r2Linear >= 0) ? Math.sqrt(r2Linear) : 0.0;

        // Дисперсійний аналіз (ANOVA): залишкова дисперсія D_з за повторними прогонами
        double ssError = 0.0;
        for (int j = 0; j < n; j++) {
            for (int s = 0; s < p; s++) {
                double diff = rawExtractor.applyAsDouble(rawRuns[j][s]) - y[j];
                ssError += diff * diff;
            }
        }
        int dfError = n * (p - 1);
        double msError = ssError / dfError;

        double ssFactorTotal = p * ssTotMeans;
        int dfFactorTotal = n - 1;
        double msFactorTotal = ssFactorTotal / dfFactorTotal;
        double fTotal = (msError > 1e-18) ? msFactorTotal / msError : Double.POSITIVE_INFINITY;
        double fCritTotal = fCritical(dfFactorTotal, dfError, 0.05);
        double fCritSingle = fCritical(1, dfError, 0.05);

        System.out.printf("--- Аналіз відгуку: %s ---\n", responseTitle);
        System.out.println("  Лінійна модель у нормованих факторах x_i:");
        System.out.printf("    y = %.5f %+.5f*x1 %+.5f*x2 %+.5f*x3\n", b0, b1, b2, b3);
        System.out.printf("    Коефіцієнт детермінації R^2 = %.4f, індекс кореляції R = %.4f\n", r2Linear, rLinear);
        System.out.println("  Повна модель у нормованих факторах x_i:");
        System.out.printf("    y = %.5f %+.5f*x1 %+.5f*x2 %+.5f*x3 %+.5f*x1*x2 %+.5f*x1*x3 %+.5f*x2*x3 %+.5f*x1*x2*x3\n",
                b0, b1, b2, b3, b12, b13, b23, b123);

        System.out.printf("  Дисперсійний аналіз (ANOVA, D_з = %.7f, df_з = %d):\n", msError, dfError);
        System.out.printf("    Загальний вплив факторів (df1=%d): D_ф = %.7f, F = %.2f (F_крит = %.3f) -> %s\n",
                dfFactorTotal, msFactorTotal, fTotal, fCritTotal, (fTotal > fCritTotal) ? "ЗНАЧУЩИЙ" : "НЕЗНАЧУЩИЙ");
        anovaCsvRows.add(String.format(Locale.US, "%s,TOTAL,%.8f,%d,%.8f,%d,%.8f,%.4f,%.4f,%s",
                responseCode, ssFactorTotal, dfFactorTotal, msFactorTotal, dfError, msError, fTotal, fCritTotal,
                fTotal > fCritTotal));

        double[] coeffs = {b1, b2, b3, b12, b13, b23, b123};
        for (int k = 0; k < coeffs.length; k++) {
            double ssEffect = n * p * coeffs[k] * coeffs[k];
            double fEffect = (msError > 1e-18) ? ssEffect / msError : Double.POSITIVE_INFINITY;
            boolean significant = fEffect > fCritSingle;
            System.out.printf("    %-14s: SS = %.6f, F = %9.2f (F_крит = %.3f) -> %s\n",
                    EFFECT_NAMES[k], ssEffect, fEffect, fCritSingle, significant ? "значущий" : "незначущий");
            anovaCsvRows.add(String.format(Locale.US, "%s,%s,%.8f,1,%.8f,%d,%.8f,%.4f,%.4f,%s",
                    responseCode, EFFECT_NAMES[k], ssEffect, ssEffect, dfError, msError, fEffect, fCritSingle,
                    significant));
        }
        System.out.println();
    }

    /**
     * Обчислення критичного значення критерію Фішера F_{1-alpha}(df1, df2)
     * через обернення регуляризованої неповної бета-функції методом бісекції.
     */
    private static double fCritical(int df1, int df2, double alpha) {
        double targetCdf = 1.0 - alpha;
        double low = 0.0;
        double high = 1000.0;
        for (int iter = 0; iter < 80; iter++) {
            double mid = 0.5 * (low + high);
            double x = (df1 * mid) / (df1 * mid + df2);
            double cdf = regularizedBeta(x, 0.5 * df1, 0.5 * df2);
            if (cdf < targetCdf) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return 0.5 * (low + high);
    }

    private static double regularizedBeta(double x, double a, double b) {
        if (x <= 0.0) return 0.0;
        if (x >= 1.0) return 1.0;
        double bt = Math.exp(logGamma(a + b) - logGamma(a) - logGamma(b)
                + a * Math.log(x) + b * Math.log(1.0 - x));
        if (x < (a + 1.0) / (a + b + 2.0)) {
            return bt * betaContinuedFraction(x, a, b) / a;
        }
        return 1.0 - bt * betaContinuedFraction(1.0 - x, b, a) / b;
    }

    private static double betaContinuedFraction(double x, double a, double b) {
        final int maxIter = 200;
        final double eps = 3.0e-12;
        final double fpMin = 1.0e-30;
        double qab = a + b;
        double qap = a + 1.0;
        double qam = a - 1.0;
        double c = 1.0;
        double d = 1.0 - qab * x / qap;
        if (Math.abs(d) < fpMin) d = fpMin;
        d = 1.0 / d;
        double h = d;
        for (int m = 1; m <= maxIter; m++) {
            int m2 = 2 * m;
            double aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1.0 + aa * d;
            if (Math.abs(d) < fpMin) d = fpMin;
            c = 1.0 + aa / c;
            if (Math.abs(c) < fpMin) c = fpMin;
            d = 1.0 / d;
            h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1.0 + aa * d;
            if (Math.abs(d) < fpMin) d = fpMin;
            c = 1.0 + aa / c;
            if (Math.abs(c) < fpMin) c = fpMin;
            d = 1.0 / d;
            double del = d * c;
            h *= del;
            if (Math.abs(del - 1.0) < eps) {
                break;
            }
        }
        return h;
    }

    private static double logGamma(double z) {
        double[] cof = {
                76.18009172947146, -86.50532032941677, 24.01409824083091,
                -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5
        };
        double x = z;
        double y = z;
        double tmp = x + 5.5;
        tmp -= (x + 0.5) * Math.log(tmp);
        double ser = 1.000000000190015;
        for (double c : cof) {
            y += 1.0;
            ser += c / y;
        }
        return -tmp + Math.log(2.5066282746310005 * ser / x);
    }

    public static void main(String[] args) {
        LogManager.getLogManager().reset();
        try {
            run(20, 30000.0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
