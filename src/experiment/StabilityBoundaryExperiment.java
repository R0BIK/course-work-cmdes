package experiment;

import sim.ModelSimulator;
import sim.SimulationResult;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Експеримент 3 (Підрозділ 4.4): Аналіз номінального режиму та визначення меж
 * стійкого функціонування системи передачі цифрового мовлення.
 * Включає:
 * 1. Порівняння номінального режиму (6.0 ± 3.0 мс, 5.0 мс) без адаптивного ресурсу та з ним.
 * 2. Однофакторне сканування за середнім інтервалом надходження T_arr.
 * 3. Однофакторне сканування за часом передачі в каналі T_ch.
 */
public class StabilityBoundaryExperiment {

    private record AggregatedMetrics(
            double dropMean, double dropStd,
            double pResMean, double pResStd,
            double kResMean, double kResStd,
            double tSysMean, double tSysStd,
            double q1Mean, double q1Std,
            double q2Mean, double rho1Mean, double rho2Mean,
            double activationsMean
    ) {}

    /**
     * Виконання серії повторних прогонів для заданої конфігурації моделі та обчислення середніх і СКВ.
     */
    private static AggregatedMetrics evaluatePoint(
            ModelSimulator simulator, int pReplications, double simTime,
            double arrMean, double arrDev, double chTime, double dropThreshold) throws Exception {

        double[] drops = new double[pReplications];
        double[] pResArr = new double[pReplications];
        double[] kResArr = new double[pReplications];
        double[] tSysArr = new double[pReplications];
        double[] q1Arr = new double[pReplications];

        double sumQ2 = 0, sumRho1 = 0, sumRho2 = 0, sumAct = 0;

        for (int i = 0; i < pReplications; i++) {
            SimulationResult res = simulator.run(simTime, arrMean, arrDev, chTime, chTime, dropThreshold);
            drops[i] = res.dropRate;
            pResArr[i] = res.pRes;
            kResArr[i] = res.kRes;
            tSysArr[i] = res.meanTimeInSystem;
            q1Arr[i] = res.q1;

            sumQ2 += res.q2;
            sumRho1 += res.rho1;
            sumRho2 += res.rho2;
            sumAct += res.resourceActivations;
        }

        return new AggregatedMetrics(
                mean(drops), stdDev(drops),
                mean(pResArr), stdDev(pResArr),
                mean(kResArr), stdDev(kResArr),
                mean(tSysArr), stdDev(tSysArr),
                mean(q1Arr), stdDev(q1Arr),
                sumQ2 / pReplications, sumRho1 / pReplications, sumRho2 / pReplications,
                sumAct / pReplications
        );
    }

    private static double mean(double[] arr) {
        double s = 0.0;
        for (double v : arr) s += v;
        return s / arr.length;
    }

    private static double stdDev(double[] arr) {
        if (arr.length < 2) return 0.0;
        double m = mean(arr);
        double sq = 0.0;
        for (double v : arr) sq += (v - m) * (v - m);
        return Math.sqrt(sq / (arr.length - 1));
    }

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);
        ModelSimulator simulator = new ModelSimulator();

        System.out.println("\n================================================================================");
        System.out.println("   АНАЛІЗ НОМІНАЛЬНОГО РЕЖИМУ ТА МЕЖ СТІЙКОСТІ СИСТЕМИ (ПІДРОЗДІЛ 4.4)");
        System.out.println("================================================================================\n");
        System.out.printf("Умови моделювання: T_mod = %.0f мс, p = %d прогонів на точку.\n\n", simTime, pReplications);

        // 1. Порівняння номінального режиму без адаптивного керування та з ним
        AggregatedMetrics noControl = evaluatePoint(simulator, pReplications, simTime, 6.0, 3.0, 5.0, 2.0);
        AggregatedMetrics withControl = evaluatePoint(simulator, pReplications, simTime, 6.0, 3.0, 5.0, 0.30);

        System.out.println("--- 1. Номінальний режим (T_arr = 6.0 ± 3.0 мс, T_ch = 5.0 мс) ---");
        System.out.printf("%-24s | %-18s | %-18s\n", "Показник", "Без керування", "З керуванням (0.30)");
        System.out.println("--------------------------------------------------------------------");
        System.out.printf("%-24s | %.4f ± %.4f    | %.4f ± %.4f\n", "Частота втрат P_drop",
                noControl.dropMean, noControl.dropStd, withControl.dropMean, withControl.dropStd);
        System.out.printf("%-24s | %.4f ± %.4f    | %.4f ± %.4f\n", "Частота підкл. P_res",
                noControl.pResMean, noControl.pResStd, withControl.pResMean, withControl.pResStd);
        System.out.printf("%-24s | %.4f ± %.4f    | %.4f ± %.4f\n", "Частка часу K_res",
                noControl.kResMean, noControl.kResStd, withControl.kResMean, withControl.kResStd);
        System.out.printf("%-24s | %-18.2f | %-18.2f\n", "Активацій ресурсу N_act",
                noControl.activationsMean, withControl.activationsMean);
        System.out.printf("%-24s | %.3f ± %.3f      | %.3f ± %.3f\n", "Черга 1 Q_1 (пакетів)",
                noControl.q1Mean, noControl.q1Std, withControl.q1Mean, withControl.q1Std);
        System.out.printf("%-24s | %-18.4f | %-18.4f\n", "Черга 2 Q_2 (пакетів)",
                noControl.q2Mean, withControl.q2Mean);
        System.out.printf("%-24s | %.2f ± %.2f        | %.2f ± %.2f\n", "Час у системі T_sys (мс)",
                noControl.tSysMean, noControl.tSysStd, withControl.tSysMean, withControl.tSysStd);
        System.out.printf("%-24s | %-18.4f | %-18.4f\n", "Завантаження rho1",
                noControl.rho1Mean, withControl.rho1Mean);
        System.out.printf("%-24s | %-18.4f | %-18.4f\n\n", "Завантаження rho2",
                noControl.rho2Mean, withControl.rho2Mean);

        // 2. Однофакторне сканування за T_arr (при T_dev = 3.0 мс, T_ch = 5.0 мс)
        double[] arrSweep = {3.5, 4.0, 4.5, 5.0, 5.5, 6.0, 6.5, 7.0, 7.5, 8.0, 8.5};
        System.out.println("--- 2. Вплив середнього інтервалу надходження T_arr (T_dev = 3.0 мс, T_ch = 5.0 мс) ---");
        printSweepHeader("T_arr");
        try (PrintWriter pw = new PrintWriter(new FileWriter("sweep_tarr.csv"))) {
            pw.println("T_arr,P_drop,P_res,K_res,T_sys,Q_1,Q_2,rho1,rho2");
            for (double tArr : arrSweep) {
                AggregatedMetrics m = evaluatePoint(simulator, pReplications, simTime, tArr, 3.0, 5.0, 0.30);
                printSweepRow(tArr, m);
                pw.printf("%.2f,%.5f,%.5f,%.5f,%.4f,%.5f,%.5f,%.5f,%.5f\n",
                        tArr, m.dropMean, m.pResMean, m.kResMean, m.tSysMean, m.q1Mean, m.q2Mean, m.rho1Mean, m.rho2Mean);
            }
        }
        System.out.println();

        // 3. Однофакторне сканування за T_ch (при T_arr = 6.0 мс, T_dev = 3.0 мс)
        double[] chSweep = {3.5, 4.0, 4.25, 4.5, 4.75, 5.0, 5.25, 5.5, 5.75, 6.0};
        System.out.println("--- 3. Вплив базового часу передачі каналом T_ch (T_arr = 6.0 ± 3.0 мс) ---");
        printSweepHeader("T_ch");
        try (PrintWriter pw = new PrintWriter(new FileWriter("sweep_tch.csv"))) {
            pw.println("T_ch,P_drop,P_res,K_res,T_sys,Q_1,Q_2,rho1,rho2");
            for (double tCh : chSweep) {
                AggregatedMetrics m = evaluatePoint(simulator, pReplications, simTime, 6.0, 3.0, tCh, 0.30);
                printSweepRow(tCh, m);
                pw.printf("%.2f,%.5f,%.5f,%.5f,%.4f,%.5f,%.5f,%.5f,%.5f\n",
                        tCh, m.dropMean, m.pResMean, m.kResMean, m.tSysMean, m.q1Mean, m.q2Mean, m.rho1Mean, m.rho2Mean);
            }
        }
        System.out.println("\nДані збережено у sweep_tarr.csv та sweep_tch.csv.");
    }

    private static void printSweepHeader(String paramName) {
        System.out.println("------------------------------------------------------------------------------------------------");
        System.out.printf("%-7s | %-8s %-8s %-8s %-8s %-8s %-8s %-7s %-7s\n",
                paramName, "P_drop", "P_res", "K_res", "T_sys", "Q_1", "Q_2", "rho1", "rho2");
        System.out.println("------------------------------------------------------------------------------------------------");
    }

    private static void printSweepRow(double paramVal, AggregatedMetrics m) {
        System.out.printf("%-7.2f | %-8.4f %-8.4f %-8.4f %-8.2f %-8.4f %-8.4f %-7.4f %-7.4f\n",
                paramVal, m.dropMean, m.pResMean, m.kResMean, m.tSysMean, m.q1Mean, m.q2Mean, m.rho1Mean, m.rho2Mean);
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
