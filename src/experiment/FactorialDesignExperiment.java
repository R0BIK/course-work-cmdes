package experiment;

import sim.ModelSimulator;
import sim.SimulationResult;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

/**
 * Експеримент 4 (Підрозділ 4.5): Планування та проведення повного факторного експерименту 2^3.
 * Дослідження впливу факторів T_arr (X1), T_dev (X2), T_ch (X3) навколо номінальної точки
 * (6.0; 3.0; 5.0) на відгуки моделі: P_drop, P_res, K_res, Q_1, Q_2, T_sys, rho1, rho2.
 */
public class FactorialDesignExperiment {

    // Рівні факторів у фізичних одиницях (мс) із центром у номінальній точці завдання
    // Фактор X1: T_arr in [5.0, 7.0], X1_0 = 6.0, delta1 = 1.0
    // Фактор X2: T_dev in [2.0, 4.0], X2_0 = 3.0, delta2 = 1.0
    // Фактор X3: T_ch  in [4.5, 5.5], X3_0 = 5.0, delta3 = 0.5
    private static final double X1_0 = 6.0, D1 = 1.0;
    private static final double X2_0 = 3.0, D2 = 1.0;
    private static final double X3_0 = 5.0, D3 = 0.5;

    // Матриця плану ПФЕ 2^3 (8 робочих точок + центр плану)
    private static final int[][] DESIGN_MATRIX = {
            {-1, -1, -1}, // Дослід 1
            {+1, -1, -1}, // Дослід 2
            {-1, +1, -1}, // Дослід 3
            {+1, +1, -1}, // Дослід 4
            {-1, -1, +1}, // Дослід 5
            {+1, -1, +1}, // Дослід 6
            {-1, +1, +1}, // Дослід 7
            {+1, +1, +1}, // Дослід 8
            { 0,  0,  0}  // Дослід 9 (Центр плану)
    };

    /**
     * Запуск повного факторного експерименту 2^3.
     *
     * @param pReplications кількість прогонів у кожній точці плану (визначено за Чебишевим)
     * @param simTime       час моделювання одного прогону (мс)
     */
    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);

        System.out.println("\n================================================================================");
        System.out.println("   ПЛАНУВАННЯ ТА ПРОВЕДЕННЯ ПОВНОГО ФАКТОРНОГО ЕКСПЕРИМЕНТУ 2^3 (ПІДРОЗДІЛ 4.5)");
        System.out.println("================================================================================\n");

        ModelSimulator simulator = new ModelSimulator();
        int nExperiments = DESIGN_MATRIX.length;
        // Індекси: 0=P_drop, 1=P_res, 2=K_res, 3=T_sys, 4=Q_1, 5=Q_2, 6=rho1, 7=rho2
        double[][] avgResults = new double[nExperiments][8];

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

            double sumDrop = 0, sumPres = 0, sumKres = 0, sumTsys = 0;
            double sumQ1 = 0, sumQ2 = 0, sumRho1 = 0, sumRho2 = 0;

            for (int rep = 0; rep < pReplications; rep++) {
                SimulationResult res = simulator.run(simTime, arrMean, arrDev, chTime, chTime);
                sumDrop += res.dropRate;
                sumPres += res.pRes;
                sumKres += res.kRes;
                sumTsys += res.meanTimeInSystem;
                sumQ1   += res.q1;
                sumQ2   += res.q2;
                sumRho1 += res.rho1;
                sumRho2 += res.rho2;
            }

            avgResults[u][0] = sumDrop / pReplications;
            avgResults[u][1] = sumPres / pReplications;
            avgResults[u][2] = sumKres / pReplications;
            avgResults[u][3] = sumTsys / pReplications;
            avgResults[u][4] = sumQ1   / pReplications;
            avgResults[u][5] = sumQ2   / pReplications;
            avgResults[u][6] = sumRho1 / pReplications;
            avgResults[u][7] = sumRho2 / pReplications;

            System.out.println("Готово!");
        }

        // Друк таблиці планування та збереження в CSV
        printPlanningMatrix(avgResults);
        saveCsv(avgResults);

        // Розрахунок та друк регресійних рівнянь
        calculateAndPrintRegression("Частота підключення ресурсу P_res", avgResults, 1);
        calculateAndPrintRegression("Частка часу залучення ресурсу K_res", avgResults, 2);
        calculateAndPrintRegression("Середня довжина черги 1 Q_1 (пакети)", avgResults, 4);
        calculateAndPrintRegression("Середній час у системі T_sys (мс)", avgResults, 3);
        calculateAndPrintRegression("Частота втрат пакетів P_drop", avgResults, 0);

        System.out.println("================================================================================");
        System.out.println("   ФАКТОРНИЙ ЕКСПЕРИМЕНТ 2^3 УСПІШНО ЗАВЕРШЕНО!");
        System.out.println("================================================================================\n");
    }

    private static void saveCsv(double[][] avgResults) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter("factorial_results.csv"))) {
            pw.println("Exp,x1,x2,x3,T_arr,T_dev,T_ch,P_drop,P_res,K_res,T_sys,Q_1,Q_2,rho1,rho2");
            for (int u = 0; u < avgResults.length; u++) {
                int x1 = DESIGN_MATRIX[u][0];
                int x2 = DESIGN_MATRIX[u][1];
                int x3 = DESIGN_MATRIX[u][2];
                double arrMean = X1_0 + x1 * D1;
                double arrDev  = X2_0 + x2 * D2;
                double chTime  = X3_0 + x3 * D3;
                String numStr = (u == 8) ? "0" : String.valueOf(u + 1);
                pw.printf("%s,%d,%d,%d,%.1f,%.1f,%.1f,%.5f,%.5f,%.5f,%.4f,%.5f,%.5f,%.5f,%.5f\n",
                        numStr, x1, x2, x3, arrMean, arrDev, chTime,
                        avgResults[u][0], avgResults[u][1], avgResults[u][2], avgResults[u][3],
                        avgResults[u][4], avgResults[u][5], avgResults[u][6], avgResults[u][7]);
            }
        }
    }

    private static void printPlanningMatrix(double[][] avgResults) {
        System.out.println("\n------------------------------------------------------------------------------------------------------------------------------------");
        System.out.println("Матриця планування повного факторного експерименту 2^3 та результати моделювання");
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-4s | %-4s %-4s %-4s | %-7s %-7s %-7s | %-8s %-8s %-8s %-8s %-8s %-8s %-7s %-7s\n",
                "№", "x1", "x2", "x3", "T_arr", "T_dev", "T_ch", "P_drop", "P_res", "K_res", "T_sys", "Q_1", "Q_2", "rho1", "rho2");
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------");

        for (int u = 0; u < avgResults.length; u++) {
            int x1 = DESIGN_MATRIX[u][0];
            int x2 = DESIGN_MATRIX[u][1];
            int x3 = DESIGN_MATRIX[u][2];
            double arrMean = X1_0 + x1 * D1;
            double arrDev  = X2_0 + x2 * D2;
            double chTime  = X3_0 + x3 * D3;

            String numStr = (u == 8) ? "0" : String.valueOf(u + 1);
            System.out.printf("%-4s | %+4d %+4d %+4d | %-7.1f %-7.1f %-7.1f | %-8.4f %-8.4f %-8.4f %-8.2f %-8.4f %-8.4f %-7.4f %-7.4f\n",
                    numStr, x1, x2, x3, arrMean, arrDev, chTime,
                    avgResults[u][0], avgResults[u][1], avgResults[u][2], avgResults[u][3],
                    avgResults[u][4], avgResults[u][5], avgResults[u][6], avgResults[u][7]);
        }
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------\n");
    }

    private static void calculateAndPrintRegression(String responseName, double[][] results, int colIndex) {
        int N = 8; // Розрахунок за 8 ортогональними точками ПФЕ 2^3
        double[] y = new double[N];
        for (int i = 0; i < N; i++) {
            y[i] = results[i][colIndex];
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

        // Розрахунок коефіцієнта детермінації R^2 та індексу кореляції R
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

    /**
     * Автономний запуск експерименту 4.5 безпосередньо з цього класу.
     */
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
