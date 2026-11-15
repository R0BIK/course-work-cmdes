package experiment;

import sim.ModelSimulator;
import sim.SimulationResult;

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

    public static AggregatedMetrics evaluate(
            ModelSimulator simulator, int pReplications, double simTime,
            double arrMean, double arrDev, double chTime) throws Exception {

        double[] drops = new double[pReplications];
        double[] pResArr = new double[pReplications];
        double[] kResArr = new double[pReplications];
        double[] tSysArr = new double[pReplications];
        double[] q1Arr = new double[pReplications];

        double sumQ2 = 0.0;
        double sumRho1 = 0.0;
        double sumRho2 = 0.0;
        double sumAct = 0.0;

        for (int i = 0; i < pReplications; i++) {
            SimulationResult res = simulator.run(simTime, arrMean, arrDev, chTime, chTime);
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
                sumQ2 / pReplications,
                sumRho1 / pReplications,
                sumRho2 / pReplications,
                sumAct / pReplications
        );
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
