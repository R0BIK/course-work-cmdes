package experiment;

import sim.ModelSimulator;
import sim.SimulationResult;

/**
 * Експеримент 2 (Підрозділ 4.3): Оцінка вибіркової дисперсії та розрахунок кількості
 * необхідних прогонів за нерівністю Чебишева для забезпечення довірчої ймовірності beta = 0.95.
 */
public class ChebyshevRunsExperiment {

    /**
     * Запуск пілотної серії прогонів та розрахунок статистичних параметрів.
     */
    public static void run(int pilotRuns, double simTime, double arrMean, double arrDev, double chTime) throws Exception {
        System.out.printf("\n>>> 2. Пілотна серія експериментів (N = %d прогонів, T_mod = %.0f мс) для розрахунку кількості прогонів...\n", pilotRuns, simTime);

        ModelSimulator simulator = new ModelSimulator();
        double[] arrPdrop = new double[pilotRuns];
        double[] arrPres = new double[pilotRuns];
        double[] arrKres = new double[pilotRuns];
        double[] arrTsys = new double[pilotRuns];

        for (int i = 0; i < pilotRuns; i++) {
            SimulationResult res = simulator.run(simTime, arrMean, arrDev, chTime, chTime);
            arrPdrop[i] = res.dropRate;
            arrPres[i] = res.pRes;
            arrKres[i] = res.kRes;
            arrTsys[i] = res.meanTimeInSystem;
        }
        System.out.println("    Пілотні прогони завершено успішно!");

        // Виведення статистичних оцінок та рекомендацій
        printStatsAndChebyshev("Частота втрат P_drop", arrPdrop, new double[]{0.01, 0.005, 0.002});
        printStatsAndChebyshev("Частота підключення ресурсу P_res", arrPres, new double[]{0.005, 0.002, 0.001});
        printStatsAndChebyshev("Частка часу з ресурсом K_res", arrKres, new double[]{0.01, 0.005, 0.002});
        printStatsAndChebyshev("Середній час у системі T_sys (мс)", arrTsys, new double[]{0.10, 0.05, 0.02});
    }

    // -------------------------------------------------------------------------
    // МЕТОД РОЗРАХУНКУ ТА ВИВЕДЕННЯ В КОНСОЛЬ
    // -------------------------------------------------------------------------

    private static void printStatsAndChebyshev(String name, double[] data, double[] epsilons) {
        int n = data.length;
        double sum = 0.0;
        for (double v : data) sum += v;
        double mean = sum / n;

        double sumSq = 0.0;
        for (double v : data) sumSq += (v - mean) * (v - mean);
        double variance = sumSq / (n - 1);
        double stdDev = Math.sqrt(variance);

        System.out.println("\nСтатистичні оцінки для відгуку: " + name);
        System.out.printf("  Вибіркове середнє (mean):       %.5f\n", mean);
        System.out.printf("  Вибіркова дисперсія (s^2):      %.7f\n", variance);
        System.out.printf("  Стандартне відхилення (sigma):  %.5f\n", stdDev);
        System.out.println("  Необхідна кількість прогонів p за Чебишевим (beta = 0.95, p = 20 * (sigma/eps)^2):");

        for (double eps : epsilons) {
            double p = 20.0 * (variance / (eps * eps));
            int pCeil = (int) Math.ceil(p);
            System.out.printf("    - точність eps = %-7.4f -> p = %-6.2f (рекомендовано %d прогонів)\n", eps, p, Math.max(1, pCeil));
        }
    }
}
