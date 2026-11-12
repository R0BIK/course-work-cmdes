package sim;

import net.CourseNetContext;

/**
 * Накопичувач часових інтегралів та обчислювач характеристик функціонування системи.
 * Забезпечує точне чисельне інтегрування станів за формулою Рімана на кожному кроці dt.
 */
public class StatisticsAccumulator {

    private double busyTime1 = 0.0;
    private double busyTime2 = 0.0;
    private double queueTime1 = 0.0;
    private double queueTime2 = 0.0;
    private double resActiveTime = 0.0;

    /**
     * Акумуляція часу активності каналів, черг та ресурсу на інтервалі dt.
     */
    public void update(double dt, CourseNetContext ctx) {
        if (ctx.pFree1.getMark() == 0) busyTime1 += dt;
        if (ctx.pFree2.getMark() == 0) busyTime2 += dt;
        queueTime1 += ctx.pQueue1.getMark() * dt;
        queueTime2 += ctx.pQueue2.getMark() * dt;
        if (ctx.pResource.getMark() > 0) resActiveTime += dt;
    }

    /**
     * Розрахунок підсумкових показників ефективності та пакування в DTO SimulationResult.
     */
    public SimulationResult buildResult(double simTime, CourseNetContext ctx, int resourceActivations) {
        int finalSuccess = ctx.pSuccess.getMark();
        int finalDropped = ctx.pDropped.getMark();
        int finalTotal = finalSuccess + finalDropped;
        double dropRate = (finalTotal > 0) ? (double) finalDropped / finalTotal : 0.0;

        double rho1 = (simTime > 0) ? busyTime1 / simTime : 0.0;
        double rho2 = (simTime > 0) ? busyTime2 / simTime : 0.0;
        double q1   = (simTime > 0) ? queueTime1 / simTime : 0.0;
        double q2   = (simTime > 0) ? queueTime2 / simTime : 0.0;
        double kRes = (simTime > 0) ? resActiveTime / simTime : 0.0;
        double pRes = (finalTotal > 0) ? (double) resourceActivations / finalTotal : 0.0;

        double lambda = (double) ctx.pTotal.getMark() / simTime;
        double meanTimeInSystem = (lambda > 0) ? (q1 + rho1 + q2 + rho2) / lambda : 0.0;

        return new SimulationResult(
                simTime,
                ctx.pTotal.getMark(),
                finalTotal,
                finalSuccess,
                finalDropped,
                dropRate,
                resourceActivations,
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
