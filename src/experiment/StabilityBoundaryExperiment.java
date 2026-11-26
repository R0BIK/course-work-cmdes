package experiment;

import net.CourseNet;
import sim.ModelSimulator;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 4 (підрозділ 4.4): порівняння номінального режиму без залучення ресурсу та з балансовим
 * керуванням у мережі Петрі, а також однофакторне сканування меж стійкості за T_arr і T_ch.
 */
public class StabilityBoundaryExperiment {

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);
        ModelSimulator noControlSimulator = new ModelSimulator(
                CourseNet.DEFAULT_BOOST_TIME,
                CourseNet.DEFAULT_LOSS_WEIGHT,
                CourseNet.DEFAULT_SUCCESS_WEIGHT,
                false
        );
        ModelSimulator simulator = new ModelSimulator();

        System.out.println("\n================================================================================");
        System.out.println("   АНАЛІЗ НОМІНАЛЬНОГО РЕЖИМУ ТА МЕЖ СТІЙКОСТІ СИСТЕМИ (ПІДРОЗДІЛ 4.4)");
        System.out.println("================================================================================\n");
        System.out.printf("Умови моделювання: T_mod = %.0f мс, p = %d прогонів на точку.\n\n", simTime, pReplications);

        AggregatedMetrics noControl = AggregatedMetrics.evaluate(noControlSimulator, pReplications, simTime, 6.0, 3.0, 5.0);
        AggregatedMetrics withControl = AggregatedMetrics.evaluate(simulator, pReplications, simTime, 6.0, 3.0, 5.0);

        System.out.println("--- 1. Номінальний режим (T_arr = 6.0 ± 3.0 мс, T_ch = 5.0 мс) ---");
        System.out.printf("%-24s | %-18s | %-18s\n", "Показник", "Без керування", "З керуванням (0.30)");
        System.out.println("--------------------------------------------------------------------");
        System.out.printf("%-24s | %.4f ± %.4f    | %.4f ± %.4f\n", "Частота втрат P_drop",
                noControl.dropMean(), noControl.dropStd(), withControl.dropMean(), withControl.dropStd());
        System.out.printf("%-24s | %.4f ± %.4f    | %.4f ± %.4f\n", "Частота підкл. P_res",
                noControl.pResMean(), noControl.pResStd(), withControl.pResMean(), withControl.pResStd());
        System.out.printf("%-24s | %.4f ± %.4f    | %.4f ± %.4f\n", "Частка часу K_res",
                noControl.kResMean(), noControl.kResStd(), withControl.kResMean(), withControl.kResStd());
        System.out.printf("%-24s | %-18.2f | %-18.2f\n", "Активацій ресурсу N_act",
                noControl.activationsMean(), withControl.activationsMean());
        System.out.printf("%-24s | %.3f ± %.3f      | %.3f ± %.3f\n", "Черга 1 Q_1 (пакетів)",
                noControl.q1Mean(), noControl.q1Std(), withControl.q1Mean(), withControl.q1Std());
        System.out.printf("%-24s | %-18.4f | %-18.4f\n", "Черга 2 Q_2 (пакетів)",
                noControl.q2Mean(), withControl.q2Mean());
        System.out.printf("%-24s | %.2f ± %.2f        | %.2f ± %.2f\n", "Час у системі T_sys (мс)",
                noControl.tSysMean(), noControl.tSysStd(), withControl.tSysMean(), withControl.tSysStd());
        System.out.printf("%-24s | %-18.4f | %-18.4f\n", "Завантаження rho1",
                noControl.rho1Mean(), withControl.rho1Mean());
        System.out.printf("%-24s | %-18.4f | %-18.4f\n\n", "Завантаження rho2",
                noControl.rho2Mean(), withControl.rho2Mean());

        double[] arrSweep = {3.5, 4.0, 4.5, 5.0, 5.5, 6.0, 6.5, 7.0, 7.5, 8.0, 8.5};
        runSweepToCsv(simulator, pReplications, simTime, "sweep_tarr.csv", "T_arr", arrSweep, true);

        double[] chSweep = {3.5, 4.0, 4.25, 4.5, 4.75, 5.0, 5.25, 5.5, 5.75, 6.0};
        runSweepToCsv(simulator, pReplications, simTime, "sweep_tch.csv", "T_ch", chSweep, false);

        System.out.println("Дані однофакторного сканування збережено у sweep_tarr.csv та sweep_tch.csv.");
    }

    private static void runSweepToCsv(
            ModelSimulator simulator, int pReplications, double simTime,
            String fileName, String paramName, double[] values, boolean varyArrival) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println(paramName + ",P_drop,P_res,K_res,T_sys,Q_1,Q_2,rho1,rho2");
            for (double val : values) {
                double arrMean = varyArrival ? val : 6.0;
                double chTime = varyArrival ? 5.0 : val;
                AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime, arrMean, 3.0, chTime);
                pw.printf("%.2f,%.5f,%.5f,%.5f,%.4f,%.5f,%.5f,%.5f,%.5f\n",
                        val, m.dropMean(), m.pResMean(), m.kResMean(), m.tSysMean(),
                        m.q1Mean(), m.q2Mean(), m.rho1Mean(), m.rho2Mean());
            }
        }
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
