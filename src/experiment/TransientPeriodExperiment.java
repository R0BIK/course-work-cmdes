package experiment;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 4 (підрозділ 4.2): експериментальне визначення тривалості перехідного періоду
 * шляхом виконання серії прогонів із фіксацією траєкторій P_drop у transient_pdrop_runs.csv.
 */
public class TransientPeriodExperiment {

    private static final double DEFAULT_MAX_TIME = 100000.0;
    private static final double DEFAULT_STEP = 10.0;
    private static final int DEFAULT_RUNS = 5;
    private static final String CSV_FILE = "transient_pdrop_runs.csv";

    private static final double DEFAULT_ARR_MEAN = 6.0;
    private static final double DEFAULT_ARR_DEV = 3.0;
    private static final double DEFAULT_CH_TIME = 5.0;

    public static double[] runTrajectoryPoints(double maxTime, double step, double arrMean, double arrDev, double chTime) throws Exception {
        TransientTrajectorySimulator simulator = new TransientTrajectorySimulator();
        return simulator.sampleDropTrajectory(maxTime, step, arrMean, arrDev, chTime);
    }

    public static void run(double maxTime, double step, int runsCount, double arrMean, double arrDev, double chTime) throws Exception {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        TransientTrajectorySimulator simulator = new TransientTrajectorySimulator();
        int numPoints = (int) (maxTime / step);
        double[][] allRuns = new double[runsCount][numPoints];

        for (int r = 0; r < runsCount; r++) {
            allRuns[r] = simulator.sampleDropTrajectory(maxTime, step, arrMean, arrDev, chTime);
        }

        File outFile = new File(CSV_FILE);
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
            pw.print("Time");
            for (int r = 1; r <= runsCount; r++) {
                pw.printf(",Run%d", r);
            }
            pw.println(",Mean");

            for (int i = 0; i < numPoints; i++) {
                double t = (i + 1) * step;
                double sum = 0.0;
                pw.printf(Locale.US, "%.1f", t);
                for (int r = 0; r < runsCount; r++) {
                    double val = allRuns[r][i];
                    sum += val;
                    pw.printf(Locale.US, ",%.5f", val);
                }
                pw.printf(Locale.US, ",%.5f\n", sum / runsCount);
            }
        }
    }

    public static void run(double[] checkpoints, int runsCount, double arrMean, double arrDev, double chTime) throws Exception {
        double maxTime = (checkpoints != null && checkpoints.length > 0) ? checkpoints[checkpoints.length - 1] : DEFAULT_MAX_TIME;
        run(maxTime, DEFAULT_STEP, runsCount, arrMean, arrDev, chTime);
    }

    public static void main(String[] args) {
        try {
            run(DEFAULT_MAX_TIME, DEFAULT_STEP, DEFAULT_RUNS, DEFAULT_ARR_MEAN, DEFAULT_ARR_DEV, DEFAULT_CH_TIME);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
