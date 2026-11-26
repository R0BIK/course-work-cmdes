package experiment;

import net.CourseNetContext;
import sim.ModelSimulator;
import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriSim;
import ua.stetsenkoinna.petriobj.SimulationStatisticCollector;

/**
 * Розділ 4 (підрозділ 4.2): однопрохідний збір траєкторії P_drop(t)
 * через штатний SimulationStatisticCollector рушія PetriObjModel.
 */
public class TransientTrajectorySimulator {

    public double[] sampleDropTrajectory(double maxTime, double step,
                                         double arrMean, double arrDev, double chTime) throws Exception {
        int numPoints = (int) (maxTime / step);
        double[] drops = new double[numPoints];

        DropTrajectoryCollector collector = new DropTrajectoryCollector(step, drops);
        ModelSimulator simulator = new ModelSimulator();
        simulator.run(maxTime, arrMean, arrDev, chTime, chTime, collector);
        return drops;
    }

    private static class DropTrajectoryCollector implements SimulationStatisticCollector {

        private final double step;
        private final double[] drops;
        private int idx = 0;
        private long checkpointIndex = 1;
        private double nextCheckpoint;
        private double prevDropRate = 0.0;
        private CourseNetContext cachedCtx;

        DropTrajectoryCollector(double step, double[] drops) {
            this.step = step;
            this.drops = drops;
            this.nextCheckpoint = step;
        }

        @Override
        public boolean shouldCollect(double currentTime) {
            return idx < drops.length;
        }

        @Override
        public void onTimeStep(double currentTime, PetriNet net, int petriObjId) {
            if (cachedCtx == null) {
                cachedCtx = new CourseNetContext(net);
            }
            while (idx < drops.length && nextCheckpoint <= currentTime + 1e-9) {
                drops[idx++] = prevDropRate;
                checkpointIndex++;
                nextCheckpoint = checkpointIndex * step;
            }
            int dropped = cachedCtx.pDropped.getMark();
            int total = dropped + cachedCtx.pSuccess.getMark();
            prevDropRate = (total > 0) ? (double) dropped / total : 0.0;
        }

        @Override
        public void flush(double currentTime) {
        }

        @Override
        public void onSimulationEnd(double simulationEndTime, Iterable<PetriSim> objects) {
            while (idx < drops.length) {
                drops[idx++] = prevDropRate;
            }
        }

        @Override
        public void shutdown() {
        }
    }
}
