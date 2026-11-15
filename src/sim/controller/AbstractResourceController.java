package sim.controller;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

/**
 * Базовий абстрактний контролер, що інкапсулює спільну механіку перемикання
 * позиції ресурсу в мережі Петрі, підрахунку активацій та скидання стану.
 */
public abstract class AbstractResourceController implements ResourceController {

    private int resourceActivations = 0;
    private boolean isResourceActive = false;

    protected boolean isResourceActive() {
        return isResourceActive;
    }

    /**
     * Підключення додаткового ресурсу та негайна передача заявок у прискорені канали.
     */
    protected void activateResource(PetriSim sim, CourseNetContext ctx) {
        if (!isResourceActive) {
            isResourceActive = true;
            ctx.pResource.setMark(1);
            resourceActivations++;
            sim.input();
        }
    }

    /**
     * Відключення додаткового ресурсу зі збереженням поточного завершення вже зайнятих каналів.
     */
    protected void deactivateResource(CourseNetContext ctx) {
        if (isResourceActive) {
            isResourceActive = false;
            ctx.pResource.setMark(0);
        }
    }

    @Override
    public int getResourceActivations() {
        return resourceActivations;
    }

    @Override
    public void reset() {
        resourceActivations = 0;
        isResourceActive = false;
    }
}
