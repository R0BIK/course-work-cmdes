package net;

import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriSim;
import ua.stetsenkoinna.petriobj.PetriT;
import java.util.ArrayList;

/**
 * Оптимізований симулятор мережі Петрі з детермінованими абсолютними пріоритетами.
 * Повністю усуває стохастичний рандомайзер конфліктів та надлишкове опитування статистики бібліотеки.
 */
public class OptimizedPetriSim extends PetriSim {

    public OptimizedPetriSim(PetriNet net) {
        super(net);
    }

    @Override
    public PetriT doConflikt(ArrayList<PetriT> transitions) {
        // Детермінований вибір першого переходу з найвищим пріоритетом (рандомайзер повністю зрізано):
        return transitions.getFirst();
    }

    @Override
    public void doStatistics() {
        // Порожній метод: чисельне інтегрування виконується виділеним модулем StatisticsAccumulator
    }
}
