package sim.controller;

import net.CourseNetContext;
import ua.stetsenkoinna.petriobj.PetriSim;

/**
 * Стратегія вимкненого керування (Null Object): не підключає додатковий ресурс
 * протягом усього прогону для порівняння з базовою некерованою системою.
 */
public class DisabledController extends AbstractResourceController {

    @Override
    public void checkAndAdapt(PetriSim sim, CourseNetContext ctx) {
        // Ресурс залишається відключеним протягом усього моделювання
    }
}
