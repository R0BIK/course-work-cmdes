package experiment;

import sim.ModelSimulator;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/**
 * Розділ 4 (підрозділ 4.5): планування та проведення повного факторного експерименту 2^3
 * для факторів T_arr, T_dev, T_ch із записом результатів у CSV та розрахунком рівнянь регресії.
 */
public class FactorialDesignExperiment {

    private static final double X1_0 = 6.0, D1 = 1.0;
    private static final double X2_0 = 3.0, D2 = 1.0;
    private static final double X3_0 = 5.0, D3 = 0.5;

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

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);

        System.out.println("\n================================================================================");
        System.out.println("   ПЛАНУВАННЯ ТА ПРОВЕДЕННЯ ПОВНОГО ФАКТОРНОГО ЕКСПЕРИМЕНТУ 2^3 (ПІДРОЗДІЛ 4.5)");
        System.out.println("================================================================================\n");

        ModelSimulator simulator = new ModelSimulator();
        int nExperiments = DESIGN_MATRIX.length;
        AggregatedMetrics[] results = new AggregatedMetrics[nExperiments];

        System.out.printf("Виконання плану експериментів (%d дослідів по p = %d прогонів, T_mod = %.0f мс)...\n",
                nExperiments, pReplications, simTime);

        for (int u = 0; u < nExperiments; u++) {
            int x1 = DESIGN_MATRIX[u][0];
            int x2 = DESIGN_MATRIX[u][1];
            int x3 = DESIGN_MATRIX[u][2];

            double arrMean = X1_0 + x1 * D1;
            double arrDev  = X2_0 + x2 * D2;
            double chTime  = X3_0 + x3 * D3;

            String label = (u == 8) ? "Центр" : String.format("№%d", u + 1);
            System.out.printf("  Дослід %-5s (x1=%+d, x2=%+d, x3=%+d -> T_arr=%.1f, T_dev=%.1f, T_ch=%.1f) ... ",
                    label, x1, x2, x3, arrMean, arrDev, chTime);

            results[u] = AggregatedMetrics.evaluate(simulator, pReplications, simTime, arrMean, arrDev, chTime);
            System.out.println("Готово!");
        }

        saveCsv(results);
        System.out.println("\nМатрицю результатів ПФЕ 2^3 збережено у factorial_results.csv.\n");

        calculateAndPrintRegression("Частота підключення ресурсу P_res", results, AggregatedMetrics::pResMean);
        calculateAndPrintRegression("Частка часу залучення ресурсу K_res", results, AggregatedMetrics::kResMean);
        calculateAndPrintRegression("Середня довжина черги 1 Q_1 (пакети)", results, AggregatedMetrics::q1Mean);
        calculateAndPrintRegression("Середній час у системі T_sys (мс)", results, AggregatedMetrics::tSysMean);
        calculateAndPrintRegression("Частота втрат пакетів P_drop", results, AggregatedMetrics::dropMean);

        System.out.println("================================================================================");
        System.out.println("   ФАКТОРНИЙ ЕКСПЕРИМЕНТ 2^3 УСПІШНО ЗАВЕРШЕНО!");
        System.out.println("================================================================================\n");
    }

    private static void saveCsv(AggregatedMetrics[] results) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter("factorial_results.csv"))) {
            pw.println("Exp,x1,x2,x3,T_arr,T_dev,T_ch,P_drop,P_res,K_res,T_sys,Q_1,Q_2,rho1,rho2");
            for (int u = 0; u < results.length; u++) {
                int x1 = DESIGN_MATRIX[u][0];
                int x2 = DESIGN_MATRIX[u][1];
                int x3 = DESIGN_MATRIX[u][2];
                double arrMean = X1_0 + x1 * D1;
                double arrDev  = X2_0 + x2 * D2;
                double chTime  = X3_0 + x3 * D3;
                AggregatedMetrics m = results[u];
                String numStr = (u == 8) ? "0" : String.valueOf(u + 1);
                pw.printf("%s,%d,%d,%d,%.1f,%.1f,%.1f,%.5f,%.5f,%.5f,%.4f,%.5f,%.5f,%.5f,%.5f\n",
                        numStr, x1, x2, x3, arrMean, arrDev, chTime,
                        m.dropMean(), m.pResMean(), m.kResMean(), m.tSysMean(),
                        m.q1Mean(), m.q2Mean(), m.rho1Mean(), m.rho2Mean());
            }
        }
    }

    private static void calculateAndPrintRegression(String responseName, AggregatedMetrics[] results,
                                                    ToDoubleFunction<AggregatedMetrics> extractor) {
        int N = 8;
        double[] y = new double[N];
        for (int i = 0; i < N; i++) {
            y[i] = extractor.applyAsDouble(results[i]);
        }

        double b0 = 0, b1 = 0, b2 = 0, b3 = 0;
        double b12 = 0, b13 = 0, b23 = 0, b123 = 0;

        for (int i = 0; i < N; i++) {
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

        b0 /= N;
        b1 /= N;
        b2 /= N;
        b3 /= N;
        b12 /= N;
        b13 /= N;
        b23 /= N;
        b123 /= N;

        double yMean = 0;
        for (int i = 0; i < N; i++) yMean += y[i];
        yMean /= N;

        double ssTot = 0, ssResLinear = 0;
        for (int i = 0; i < N; i++) {
            int x1 = DESIGN_MATRIX[i][0];
            int x2 = DESIGN_MATRIX[i][1];
            int x3 = DESIGN_MATRIX[i][2];

            double yHatLinear = b0 + b1 * x1 + b2 * x2 + b3 * x3;
            ssTot += (y[i] - yMean) * (y[i] - yMean);
            ssResLinear += (y[i] - yHatLinear) * (y[i] - yHatLinear);
        }

        double r2Linear = (ssTot > 1e-12) ? (1.0 - ssResLinear / ssTot) : 1.0;
        double rLinear = (r2Linear >= 0) ? Math.sqrt(r2Linear) : 0;

        System.out.printf("--- Рівняння регресії для відгуку: %s ---\n", responseName);
        System.out.println("  Лінійна модель у нормованих змінних:");
        System.out.printf("    y = %.5f %+.5f*x1 %+.5f*x2 %+.5f*x3\n", b0, b1, b2, b3);
        System.out.printf("    Коефіцієнт детермінації R^2 = %.4f, індекс кореляції R = %.4f\n", r2Linear, rLinear);

        System.out.println("  Повна модель з урахуванням ефектів взаємодії:");
        System.out.printf("    y = %.5f %+.5f*x1 %+.5f*x2 %+.5f*x3 %+.5f*x1*x2 %+.5f*x1*x3 %+.5f*x2*x3 %+.5f*x1*x2*x3\n\n",
                b0, b1, b2, b3, b12, b13, b23, b123);
    }

    public static void main(String[] args) {
        try {
            int replications = 20;
            double simTime = 30000.0;
            run(replications, simTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
