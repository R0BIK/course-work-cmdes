package sim.controller;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

/**
 * Базовий контролер зворотного зв'язку з єдиним порогом керування
 * відповідно до початкових умов варіанта В8 (поріг 30% знищених пакетів).
 */
public class AdaptiveController extends AbstractResourceController {

    private final double dropThreshold;

    public AdaptiveController(double dropThreshold) {
        this.dropThreshold = dropThreshold;
    }

    public AdaptiveController() {
        this(0.30);
    }

    @Override
    public void checkAndAdapt(PetriSim sim, CourseNetContext ctx) {
        int dropped = ctx.pDropped.getMark();
        int success = ctx.pSuccess.getMark();
        int totalProcessed = dropped + success;

        if (totalProcessed > 0) {
            double currentDropRate = (double) dropped / totalProcessed;

            if (currentDropRate > dropThreshold) {
                activateResource(sim, ctx);
            } else {
                deactivateResource(ctx);
            }
        }
    }
}
