package experiment;

import sim.ModelSimulator;
import sim.SimulationResult;
import ua.stetsenkoinna.petriobj.PetriNet;

/**
 * Розділи 4–5: спільний агрегатор статистичних оцінок (вибіркове середнє та СКВ)
 * за серією повторних незалежних прогонів імітаційної моделі.
 */
public record AggregatedMetrics(
        double dropMean, double dropStd,
        double pResMean, double pResStd,
        double kResMean, double kResStd,
        double tSysMean, double tSysStd,
        double q1Mean, double q1Std,
        double q2Mean, double rho1Mean, double rho2Mean,
        double activationsMean
) {

    @FunctionalInterface
    public interface NetSupplier {
        PetriNet create() throws Exception;
    }

    public static SimulationResult[] collectReplications(
            ModelSimulator simulator, int pReplications, double simTime,
            double arrMean, double arrDev, double chTime) throws Exception {
        SimulationResult[] runs = new SimulationResult[pReplications];
        for (int i = 0; i < pReplications; i++) {
            runs[i] = simulator.run(simTime, arrMean, arrDev, chTime, chTime);
        }
        return runs;
    }

    public static SimulationResult[] collectReplications(
            ModelSimulator simulator, int pReplications, double simTime,
            NetSupplier netSupplier) throws Exception {
        SimulationResult[] runs = new SimulationResult[pReplications];
        for (int i = 0; i < pReplications; i++) {
            runs[i] = simulator.run(simTime, netSupplier.create());
        }
        return runs;
    }

    public static AggregatedMetrics fromReplications(SimulationResult[] runs) {
        int n = runs.length;
        double[] drops = new double[n];
        double[] pResArr = new double[n];
        double[] kResArr = new double[n];
        double[] tSysArr = new double[n];
        double[] q1Arr = new double[n];

        double sumQ2 = 0.0;
        double sumRho1 = 0.0;
        double sumRho2 = 0.0;
        double sumAct = 0.0;

        for (int i = 0; i < n; i++) {
            SimulationResult res = runs[i];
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
                sumQ2 / n,
                sumRho1 / n,
                sumRho2 / n,
                sumAct / n
        );
    }

    public static AggregatedMetrics evaluate(
            ModelSimulator simulator, int pReplications, double simTime,
            double arrMean, double arrDev, double chTime) throws Exception {
        return fromReplications(collectReplications(simulator, pReplications, simTime, arrMean, arrDev, chTime));
    }

    public static AggregatedMetrics evaluate(
            ModelSimulator simulator, int pReplications, double simTime,
            NetSupplier netSupplier) throws Exception {
        return fromReplications(collectReplications(simulator, pReplications, simTime, netSupplier));
    }

    private static double mean(double[] arr) {
        double sum = 0.0;
        for (double v : arr) {
            sum += v;
        }
        return sum / arr.length;
    }

    private static double stdDev(double[] arr) {
        if (arr.length < 2) {
            return 0.0;
        }
        double m = mean(arr);
        double sq = 0.0;
        for (double v : arr) {
            sq += (v - m) * (v - m);
        }
        return Math.sqrt(sq / (arr.length - 1));
    }
}
