package experiment;

import net.CourseNet;
import net.CourseNetContext;
import net.OptimizedPetriSim;
import sim.AdaptiveController;
import sim.StatisticsAccumulator;
import ua.stetsenkoinna.petriobj.PetriNet;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Експеримент 1 (Підрозділ 4.2): Дослідження тривалості перехідного періоду.
 * Виконує 5 незалежних прогонів до 100 000 мс із фіксацією статистики кожні 10 мс
 * за стандартними номінальними параметрами завдання (T_arr = 6.0, T_dev = 3.0, T_ch = 5.0).
 * Записує всі дані у файл transient_pdrop_runs.csv без виведення в консоль.
 */
public class TransientPeriodExperiment {

    private static final double DEFAULT_MAX_TIME = 100000.0; // 100 000 мс
    private static final double DEFAULT_STEP = 10.0;         // крок 10 мс
    private static final int DEFAULT_RUNS = 5;               // 5 прогонів
    private static final String CSV_FILE = "transient_pdrop_runs.csv";

    // Стандартні номінальні параметри за умовою завдання
    private static final double DEFAULT_ARR_MEAN = 6.0;
    private static final double DEFAULT_ARR_DEV = 3.0;
    private static final double DEFAULT_CH_TIME = 5.0;

    /**
     * Послідовний запуск однієї реалізації моделі з фіксацією P_drop на кожному кроці step.
     */
    public static double[] runTrajectoryPoints(double maxTime, double step, double arrMean, double arrDev, double chTime) throws Exception {
        PetriNet net = CourseNet.createNet(arrMean, arrDev, chTime, chTime);
        OptimizedPetriSim sim = new OptimizedPetriSim(net);

        CourseNetContext ctx = new CourseNetContext(net);
        StatisticsAccumulator stats = new StatisticsAccumulator();
        AdaptiveController controller = new AdaptiveController(0.30);

        int numPoints = (int) (maxTime / step);
        double[] drops = new double[numPoints];

        sim.setTimeCurr(0.0);
        sim.input();

        for (int i = 0; i < numPoints; i++) {
            double targetCp = (i + 1) * step;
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

            int finalSuccess = ctx.pSuccess.getMark();
            int finalDropped = ctx.pDropped.getMark();
            int finalTotal = finalSuccess + finalDropped;
            drops[i] = (finalTotal > 0) ? (double) finalDropped / finalTotal : 0.0;
        }

        return drops;
    }

    /**
     * Запуск 5 прогонів та тихе збереження даних у CSV (без виведення в консоль).
     */
    public static void run(double maxTime, double step, int runsCount, double arrMean, double arrDev, double chTime) throws Exception {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        int numPoints = (int) (maxTime / step);
        double[][] allRuns = new double[runsCount][numPoints];

        for (int r = 0; r < runsCount; r++) {
            allRuns[r] = runTrajectoryPoints(maxTime, step, arrMean, arrDev, chTime);
        }

        File outFile = new File(CSV_FILE);
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
            pw.println("Time,Run1,Run2,Run3,Run4,Run5,Mean");
            for (int i = 0; i < numPoints; i++) {
                double t = (i + 1) * step;
                double sum = 0.0;
                for (int r = 0; r < runsCount; r++) {
                    sum += allRuns[r][i];
                }
                double mean = sum / runsCount;

                pw.printf(Locale.US, "%.1f,%.5f,%.5f,%.5f,%.5f,%.5f,%.5f\n",
                        t, allRuns[0][i], allRuns[1][i], allRuns[2][i], allRuns[3][i], allRuns[4][i], mean);
            }
        }
    }

    /**
     * Сумісність виклику зі старим інтерфейсом.
     */
    public static void run(double[] checkpoints, int runsCount, double arrMean, double arrDev, double chTime) throws Exception {
        double maxTime = (checkpoints != null && checkpoints.length > 0) ? checkpoints[checkpoints.length - 1] : DEFAULT_MAX_TIME;
        run(maxTime, DEFAULT_STEP, runsCount, arrMean, arrDev, chTime);
    }

    /**
     * Автономний запуск дослідження перехідного періоду (Підрозділ 4.2).
     */
    public static void main(String[] args) {
        try {
            run(DEFAULT_MAX_TIME, DEFAULT_STEP, DEFAULT_RUNS, DEFAULT_ARR_MEAN, DEFAULT_ARR_DEV, DEFAULT_CH_TIME);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
