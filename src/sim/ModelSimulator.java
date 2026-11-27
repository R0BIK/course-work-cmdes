package sim;

import net.CourseNet;
import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriObjModel;
import ua.stetsenkoinna.petriobj.PetriSim;
import ua.stetsenkoinna.petriobj.SimulationStatisticCollector;

import java.util.ArrayList;

/**
 * Оркестратор імітаційного прогону на базі стандартного рушія PetriObjModel бібліотеки Стеценко.
 * Конфігурує вибірковий збір статистики та формує підсумковий SimulationResult із позицій мережі.
 */
public class ModelSimulator {

    private final double boost1Time;
    private final double boost2Time;
    private final int lossWeight;
    private final int successWeight;
    private final int balanceOffset;
    private final double timerLimit;
    private final boolean resourceControlEnabled;

    public ModelSimulator() {
        this(
                CourseNet.DEFAULT_BOOST_TIME,
                CourseNet.DEFAULT_BOOST_TIME,
                CourseNet.DEFAULT_LOSS_WEIGHT,
                CourseNet.DEFAULT_SUCCESS_WEIGHT,
                CourseNet.DEFAULT_BALANCE_OFFSET,
                CourseNet.DEFAULT_TIMER_LIMIT,
                true
        );
    }

    public ModelSimulator(double boostTime, int lossWeight, int successWeight, boolean resourceControlEnabled) {
        this(
                boostTime, boostTime,
                lossWeight, successWeight, CourseNet.DEFAULT_BALANCE_OFFSET,
                CourseNet.DEFAULT_TIMER_LIMIT, resourceControlEnabled
        );
    }

    public ModelSimulator(double boost1Time, double boost2Time,
                          int lossWeight, int successWeight, int balanceOffset,
                          double timerLimit, boolean resourceControlEnabled) {
        this.boost1Time = boost1Time;
        this.boost2Time = boost2Time;
        this.lossWeight = lossWeight;
        this.successWeight = successWeight;
        this.balanceOffset = balanceOffset;
        this.timerLimit = timerLimit;
        this.resourceControlEnabled = resourceControlEnabled;
    }

    public SimulationResult run(double simTime, double arrMean, double arrDev, double ch1Time, double ch2Time)
            throws Exception {
        return run(simTime, arrMean, arrDev, ch1Time, ch2Time, null);
    }

    public SimulationResult run(double simTime, double arrMean, double arrDev,
                                double ch1Time, double ch2Time,
                                SimulationStatisticCollector collector) throws Exception {
        PetriNet net = CourseNet.createNet(
                arrMean, arrDev,
                ch1Time, ch2Time,
                boost1Time, boost2Time,
                lossWeight, successWeight, balanceOffset,
                timerLimit, resourceControlEnabled
        );
        return run(simTime, net, collector);
    }

    public SimulationResult run(double simTime, PetriNet net) throws Exception {
        return run(simTime, net, null);
    }

    public SimulationResult run(double simTime, PetriNet net,
                                SimulationStatisticCollector collector) throws Exception {
        CourseNetContext ctx = new CourseNetContext(net);
        PetriSim sim = new PetriSim(net);
        ctx.configureTrackedStatistics(sim);

        ArrayList<PetriSim> objects = new ArrayList<>(1);
        objects.add(sim);

        PetriObjModel model = new PetriObjModel(objects);
        model.setIsProtokol(false);
        if (collector != null) {
            model.setStatisticCollector(collector);
        }

        model.go(simTime);

        return buildResult(simTime, ctx);
    }

    private static SimulationResult buildResult(double simTime, CourseNetContext ctx) {
        int generated = ctx.pTotal.getMark();
        int success = ctx.pSuccess.getMark();
        int dropped = ctx.pDropped.getMark();
        int totalProcessed = success + dropped;
        int activations = ctx.pActivations.getMark();

        double dropRate = (totalProcessed > 0) ? (double) dropped / totalProcessed : 0.0;
        double pRes = (totalProcessed > 0) ? (double) activations / totalProcessed : 0.0;
        double kRes = ctx.pResource.getMean();

        double rho1 = 1.0 - ctx.pFree1.getMean();
        double rho2 = 1.0 - ctx.pFree2.getMean();
        double q1 = ctx.pQueue1.getMean();
        double q2 = ctx.pQueue2.getMean();

        double lambda = (simTime > 0) ? (double) generated / simTime : 0.0;
        double meanTimeInSystem = (lambda > 0) ? (q1 + rho1 + q2 + rho2) / lambda : 0.0;

        return new SimulationResult(
                simTime,
                generated,
                totalProcessed,
                success,
                dropped,
                dropRate,
                activations,
                pRes,
                kRes,
                rho1,
                rho2,
                q1,
                q2,
                meanTimeInSystem
        );
    }
}
