import net.CourseNet;
import net.CourseNetContext;
import net.OptimizedPetriSim;
import sim.AdaptiveController;
import sim.ModelSimulator;
import sim.SimulationResult;
import sim.StatisticsAccumulator;
import ua.stetsenkoinna.petriobj.PetriNet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Клас для проведення експериментальних досліджень умов моделювання (Підрозділ 4.2):
 * 1. Дослідження тривалості перехідного періоду (динаміка сходимості відгуків у 5 прогонах).
 * 2. Оцінка вибіркової дисперсії та розрахунок кількості повторних прогонів за Чебишевим.
 * Виведення здійснюється виключно в консоль.
 */
public class ExperimentRunner {

    // Контрольні точки часу для дослідження перехідного періоду (мс)
    private static final double[] CHECKPOINTS = {
            1000.0, 2000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0, 200000.0, 500000.0
    };

    /**
     * Послідовний запуск однієї реалізації зі збереженням зрізів статистики на контрольних точках.
     */
    private static List<SimulationResult> runTrajectory(double[] checkpoints, double arrMean, double arrDev, double chTime) throws Exception {
        PetriNet net = CourseNet.createNet(arrMean, arrDev, chTime, chTime);
        OptimizedPetriSim sim = new OptimizedPetriSim(net);

        CourseNetContext ctx = new CourseNetContext(net);
        StatisticsAccumulator stats = new StatisticsAccumulator();
        AdaptiveController controller = new AdaptiveController(0.30);

        List<SimulationResult> snapshots = new ArrayList<>();

        sim.setTimeCurr(0.0);
        sim.input();

        for (double targetCp : checkpoints) {
            sim.setSimulationTime(targetCp);

            while (sim.getCurrentTime() < targetCp) {
                double tCurr = sim.getCurrentTime();
                double tNext = Math.min(sim.getTimeMin(), targetCp);
                double dt = tNext - tCurr;

                if (dt > 0) {
                    stats.update(dt, ctx);
                }

                if (tNext >= targetCp) {
                    sim.setTimeCurr(targetCp);
                    break;
                }

                sim.setTimeCurr(tNext);
                sim.output();
                sim.input();
                controller.checkAndAdapt(sim, ctx);
            }

            snapshots.add(stats.buildResult(targetCp, ctx, controller.getResourceActivations()));
        }

        return snapshots;
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        System.out.println("================================================================================");
        System.out.println("   ЕКСПЕРИМЕНТАЛЬНЕ ДОСЛІДЖЕННЯ УМОВ МОДЕЛЮВАННЯ (ПІДРОЗДІЛ 4.2)");
        System.out.println("================================================================================\n");

        try {
            // -------------------------------------------------------------------------
            // ЧАСТИНА 1. ДОСЛІДЖЕННЯ ПЕРЕХІДНОГО ПЕРІОДУ (5 НЕЗАЛЕЖНИХ ПРОГОНІВ)
            // -------------------------------------------------------------------------
            System.out.println(">>> 1. Дослідження динаміки перехідного періоду (5 прогонів, номінальний режим)...");
            int runsCount = 5;
            List<List<SimulationResult>> allRuns = new ArrayList<>();

            for (int r = 1; r <= runsCount; r++) {
                System.out.printf("    Виконується траса %d з %d ... ", r, runsCount);
                List<SimulationResult> trajectory = runTrajectory(CHECKPOINTS, 6.0, 3.0, 5.0);
                allRuns.add(trajectory);
                System.out.println("Готово!");
            }

            // Таблиця сходимості для P_drop
            System.out.println("\n--- Результати оцінки перехідного періоду за відгуком P_drop (частка втрат) ---");
            System.out.printf("%-10s | %-8s %-8s %-8s %-8s %-8s | %-10s\n", "Час t, мс", "Прогін 1", "Прогін 2", "Прогін 3", "Прогін 4", "Прогін 5", "Різниця max-min");
            System.out.println("-------------------------------------------------------------------------------");

            for (int i = 0; i < CHECKPOINTS.length; i++) {
                double t = CHECKPOINTS[i];
                double minDrop = Double.MAX_VALUE, maxDrop = -Double.MAX_VALUE;
                double[] drops = new double[runsCount];

                for (int r = 0; r < runsCount; r++) {
                    SimulationResult snap = allRuns.get(r).get(i);
                    drops[r] = snap.dropRate;
                    if (drops[r] < minDrop) minDrop = drops[r];
                    if (drops[r] > maxDrop) maxDrop = drops[r];
                }
                double deltaDrop = maxDrop - minDrop;

                System.out.printf("%-10.0f | %-8.4f %-8.4f %-8.4f %-8.4f %-8.4f | %-10.4f\n",
                        t, drops[0], drops[1], drops[2], drops[3], drops[4], deltaDrop);
            }
            System.out.println("-------------------------------------------------------------------------------");

            // Таблиця сходимості для T_sys
            System.out.println("\n--- Результати оцінки перехідного періоду за відгуком T_sys (середній час у системі, мс) ---");
            System.out.printf("%-10s | %-8s %-8s %-8s %-8s %-8s | %-10s\n", "Час t, мс", "Прогін 1", "Прогін 2", "Прогін 3", "Прогін 4", "Прогін 5", "Різниця max-min");
            System.out.println("-------------------------------------------------------------------------------");

            for (int i = 0; i < CHECKPOINTS.length; i++) {
                double t = CHECKPOINTS[i];
                double minTsys = Double.MAX_VALUE, maxTsys = -Double.MAX_VALUE;
                double[] tsys = new double[runsCount];

                for (int r = 0; r < runsCount; r++) {
                    SimulationResult snap = allRuns.get(r).get(i);
                    tsys[r] = snap.meanTimeInSystem;
                    if (tsys[r] < minTsys) minTsys = tsys[r];
                    if (tsys[r] > maxTsys) maxTsys = tsys[r];
                }
                double deltaTsys = maxTsys - minTsys;

                System.out.printf("%-10.0f | %-8.2f %-8.2f %-8.2f %-8.2f %-8.2f | %-10.2f\n",
                        t, tsys[0], tsys[1], tsys[2], tsys[3], tsys[4], deltaTsys);
            }
            System.out.println("-------------------------------------------------------------------------------");

            // -------------------------------------------------------------------------
            // ЧАСТИНА 2. РОЗРАХУНОК КІЛЬКОСТІ ПРОГОНІВ ЗА ЧЕБИШЕВИМ (ПІЛОТНА СЕРІЯ N = 20)
            // -------------------------------------------------------------------------
            double pilotSimTime = 100000.0;
            int pilotN = 20;
            System.out.printf("\n>>> 2. Пілотна серія експериментів (N = %d прогонів, T_mod = %.0f мс) для розрахунку кількості прогонів...\n", pilotN, pilotSimTime);

            ModelSimulator simulator = new ModelSimulator();
            double[] arrPdrop = new double[pilotN];
            double[] arrPres = new double[pilotN];
            double[] arrKres = new double[pilotN];
            double[] arrTsys = new double[pilotN];

            for (int i = 0; i < pilotN; i++) {
                SimulationResult res = simulator.run(pilotSimTime, 6.0, 3.0, 5.0, 5.0);
                arrPdrop[i] = res.dropRate;
                arrPres[i] = res.pRes;
                arrKres[i] = res.kRes;
                arrTsys[i] = res.meanTimeInSystem;
            }
            System.out.println("    Пілотні прогони завершено успішно!");

            // Розрахунок середнього, дисперсії та СКО
            printStatsAndChebyshev("Частота втрат P_drop", arrPdrop, new double[]{0.01, 0.005, 0.002});
            printStatsAndChebyshev("Частота підключення ресурсу P_res", arrPres, new double[]{0.005, 0.002, 0.001});
            printStatsAndChebyshev("Частка часу з ресурсом K_res", arrKres, new double[]{0.01, 0.005, 0.002});
            printStatsAndChebyshev("Середній час у системі T_sys (мс)", arrTsys, new double[]{0.10, 0.05, 0.02});

            System.out.println("\n================================================================================");
            System.out.println("   УСІ ЕКСПЕРИМЕНТИ ЗАВЕРШЕНО УСПІШНО!");
            System.out.println("================================================================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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
