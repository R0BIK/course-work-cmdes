package experiment;

import net.CourseNet;
import net.CourseNetContext;
import net.OptimizedPetriSim;
import sim.AdaptiveController;
import sim.SimulationResult;
import sim.StatisticsAccumulator;
import ua.stetsenkoinna.petriobj.PetriNet;

import java.util.ArrayList;
import java.util.List;

/**
 * Експеримент 1 (Підрозділ 4.2): Дослідження тривалості перехідного періоду.
 * Виконує серію незалежних прогонів зі збереженням проміжних відгуків
 * на контрольних часових точках та оцінює збіжність P_drop і T_sys.
 */
public class TransientPeriodExperiment {

    /**
     * Послідовний запуск однієї реалізації моделі зі збереженням зрізів статистики на контрольних точках.
     */
    public static List<SimulationResult> runTrajectory(double[] checkpoints, double arrMean, double arrDev, double chTime) throws Exception {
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

    /**
     * Запуск серії прогонів та аналіз динаміки перехідного періоду.
     */
    public static void run(double[] checkpoints, int runsCount, double arrMean, double arrDev, double chTime) throws Exception {
        System.out.printf(">>> 1. Дослідження динаміки перехідного періоду (%d прогонів, номінальний режим)...\n", runsCount);
        List<List<SimulationResult>> allRuns = new ArrayList<>();

        for (int r = 1; r <= runsCount; r++) {
            System.out.printf("    Виконується траса %d з %d ... ", r, runsCount);
            List<SimulationResult> trajectory = runTrajectory(checkpoints, arrMean, arrDev, chTime);
            allRuns.add(trajectory);
            System.out.println("Готово!");
        }

        printConvergenceResults(checkpoints, allRuns, runsCount);
    }

    // -------------------------------------------------------------------------
    // МЕТОДИ ВИВЕДЕННЯ РЕЗУЛЬТАТІВ У КОНСОЛЬ
    // -------------------------------------------------------------------------

    private static void printConvergenceResults(double[] checkpoints, List<List<SimulationResult>> allRuns, int runsCount) {
        // Таблиця сходимості для P_drop
        System.out.println("\n--- Результати оцінки перехідного періоду за відгуком P_drop (частка втрат) ---");
        System.out.printf("%-10s | %-8s %-8s %-8s %-8s %-8s | %-10s\n", "Час t, мс", "Прогін 1", "Прогін 2", "Прогін 3", "Прогін 4", "Прогін 5", "Різниця max-min");
        System.out.println("-------------------------------------------------------------------------------");

        for (int i = 0; i < checkpoints.length; i++) {
            double t = checkpoints[i];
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

        for (int i = 0; i < checkpoints.length; i++) {
            double t = checkpoints[i];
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
    }
}
