package experiment;

import net.CourseNetContext;
import sim.ModelSimulator;

/**
 * Розділ 4 (підрозділ 4.2): спеціалізований симулятор на базі ModelSimulator
 * для фіксації значень частки втрат P_drop через задані інтервали перехідного періоду.
 */
public class TransientTrajectorySimulator extends ModelSimulator {

    private double checkpointStep;
    private double[] drops;
    private int idx;
    private long checkpointCount;
    private double nextCheckpoint;

    public double[] sampleDropTrajectory(double maxTime, double step,
                                         double arrMean, double arrDev, double chTime) throws Exception {
        int numPoints = (int) (maxTime / step);
        this.checkpointStep = step;
        this.drops = new double[numPoints];
        this.idx = 0;
        this.checkpointCount = 1;
        this.nextCheckpoint = step;

        run(maxTime, arrMean, arrDev, chTime, chTime);
        return this.drops;
    }

    @Override
    protected void onTimeAdvance(double tCurr, double tNext, CourseNetContext ctx) {
        while (drops != null && idx < drops.length && nextCheckpoint <= tNext + 1e-9) {
            int dropped = ctx.pDropped.getMark();
            int total = dropped + ctx.pSuccess.getMark();
            drops[idx++] = (total > 0) ? (double) dropped / total : 0.0;
            checkpointCount++;
            nextCheckpoint = checkpointCount * checkpointStep;
        }
    }
}
