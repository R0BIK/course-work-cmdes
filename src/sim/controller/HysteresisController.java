package sim.controller;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

/**
 * Удосконалений контролер із релейною характеристикою гістерезису [lowThreshold, highThreshold]
 * на основі кумулятивної оцінки частки втрачених пакетів.
 */
public class HysteresisController extends AbstractResourceController {

    private final double highThreshold;
    private final double lowThreshold;
    private final int minSamples;

    public HysteresisController(double highThreshold, double lowThreshold, int minSamples) {
        if (lowThreshold >= highThreshold) {
            throw new IllegalArgumentException("lowThreshold must be less than highThreshold");
        }
        this.highThreshold = highThreshold;
        this.lowThreshold = lowThreshold;
        this.minSamples = Math.max(1, minSamples);
    }

    public HysteresisController(double highThreshold, double lowThreshold) {
        this(highThreshold, lowThreshold, 30);
    }

    @Override
    public void checkAndAdapt(PetriSim sim, CourseNetContext ctx) {
        int dropped = ctx.pDropped.getMark();
        int success = ctx.pSuccess.getMark();
        int totalProcessed = dropped + success;

        if (totalProcessed < minSamples) {
            return;
        }

        double currentDropRate = (double) dropped / totalProcessed;

        if (!isResourceActive() && currentDropRate > highThreshold) {
            activateResource(sim, ctx);
        } else if (isResourceActive() && currentDropRate <= lowThreshold) {
            deactivateResource(ctx);
        }
    }
}
