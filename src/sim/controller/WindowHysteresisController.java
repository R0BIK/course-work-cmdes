package sim.controller;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Адаптивний контролер із гістерезисом на базі ковзного вікна останніх W оброблених пакетів.
 * Усуває високочастотне брязкотіння перемикань та позбавляє регулятор від інерції повної історії.
 */
public class WindowHysteresisController extends AbstractResourceController {

    private final int windowSize;
    private final double highThreshold;
    private final double lowThreshold;
    private final int warmupSamples;

    private final Deque<Boolean> window = new ArrayDeque<>();
    private int windowDropped = 0;
    private int prevDropped = 0;
    private int prevSuccess = 0;

    public WindowHysteresisController(int windowSize, double highThreshold, double lowThreshold, int warmupSamples) {
        if (windowSize <= 0) {
            throw new IllegalArgumentException("windowSize must be positive");
        }
        if (lowThreshold >= highThreshold) {
            throw new IllegalArgumentException("lowThreshold must be less than highThreshold");
        }
        this.windowSize = windowSize;
        this.highThreshold = highThreshold;
        this.lowThreshold = lowThreshold;
        this.warmupSamples = Math.max(1, Math.min(windowSize, warmupSamples));
    }

    public WindowHysteresisController(int windowSize, double highThreshold, double lowThreshold) {
        this(windowSize, highThreshold, lowThreshold, Math.min(windowSize, 50));
    }

    private void recordOutcomes(int count, boolean isDropped) {
        for (int i = 0; i < count; i++) {
            if (window.size() >= windowSize) {
                boolean removed = window.removeFirst();
                if (removed) {
                    windowDropped--;
                }
            }
            window.addLast(isDropped);
            if (isDropped) {
                windowDropped++;
            }
        }
    }

    @Override
    public void checkAndAdapt(PetriSim sim, CourseNetContext ctx) {
        int dropped = ctx.pDropped.getMark();
        int success = ctx.pSuccess.getMark();

        int newDropped = dropped - prevDropped;
        int newSuccess = success - prevSuccess;
        prevDropped = dropped;
        prevSuccess = success;

        if (newDropped > 0) {
            recordOutcomes(newDropped, true);
        }
        if (newSuccess > 0) {
            recordOutcomes(newSuccess, false);
        }

        if (window.size() < warmupSamples) {
            return;
        }

        double windowDropRate = (double) windowDropped / window.size();

        if (!isResourceActive() && windowDropRate > highThreshold) {
            activateResource(sim, ctx);
        } else if (isResourceActive() && windowDropRate <= lowThreshold) {
            deactivateResource(ctx);
        }
    }

    @Override
    public void reset() {
        super.reset();
        window.clear();
        windowDropped = 0;
        prevDropped = 0;
        prevSuccess = 0;
    }
}
