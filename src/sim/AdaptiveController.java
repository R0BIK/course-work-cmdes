package sim;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

/**
 * Контролер зворотного зв'язку, що реалізує адаптивне керування ресурсом
 * відповідно до вимог варіанта В8 (поріг 30% знищених пакетів).
 */
public class AdaptiveController {

    private final double dropThreshold;
    private int resourceActivations = 0;
    private boolean isResourceActive = false;

    public AdaptiveController(double dropThreshold) {
        this.dropThreshold = dropThreshold;
    }

    public AdaptiveController() {
        this(0.30);
    }

    /**
     * Перевірка поточної частки втрат та адаптивне підключення/відключення ресурсу.
     */
    public void checkAndAdapt(PetriSim sim, CourseNetContext ctx) {
        int dropped = ctx.pDropped.getMark();
        int success = ctx.pSuccess.getMark();
        int totalProcessed = dropped + success;

        if (totalProcessed > 0) {
            double currentDropRate = (double) dropped / totalProcessed;

            if (currentDropRate > dropThreshold && !isResourceActive) {
                isResourceActive = true;
                ctx.pResource.setMark(1);
                resourceActivations++;
                sim.input(); // маркери з черги негайно переходять у прискорені канали
            } else if (currentDropRate <= dropThreshold && isResourceActive) {
                isResourceActive = false;
                ctx.pResource.setMark(0);
            }
        }
    }

    public int getResourceActivations() {
        return resourceActivations;
    }
}
