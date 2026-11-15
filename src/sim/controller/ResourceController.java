package sim.controller;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

/**
 * Інтерфейс стратегії адаптивного керування додатковим обчислювальним ресурсом.
 */
public interface ResourceController {

    /**
     * Аналіз поточного стану моделі та підключення або відключення додаткового ресурсу.
     */
    void checkAndAdapt(PetriSim sim, CourseNetContext ctx);

    /**
     * Повертає кількість підключень додаткового ресурсу за поточний прогін.
     */
    int getResourceActivations();

    /**
     * Скидає внутрішній стан контролера перед початком нового модельного прогону.
     */
    void reset();
}
