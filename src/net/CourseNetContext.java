package net;

import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriP;
import ua.stetsenkoinna.petriobj.PetriSim;

import java.util.List;

/**
 * Типізований контекст позицій мережі передачі цифрової інформації.
 * Надає іменований доступ до лічильників та статистичних позицій без "магічних" індексів,
 * а також обмежує список збору часового середнього у PetriSim лише потрібними 5 позиціями.
 */
public class CourseNetContext {

    public final PetriP pActivations;
    public final PetriP pQueue1;
    public final PetriP pFree1;
    public final PetriP pFree2;
    public final PetriP pQueue2;
    public final PetriP pResource;
    public final PetriP pTotal;
    public final PetriP pDropped;
    public final PetriP pSuccess;

    public CourseNetContext(PetriNet net) {
        PetriP[] places = net.getListP();
        this.pActivations = places[2];   // "Активацій ресурсу"
        this.pQueue1      = places[3];   // "Нові пакети" (Буфер 1)
        this.pFree1       = places[7];   // "Вільний 1"
        this.pFree2       = places[9];   // "Вільний 2"
        this.pQueue2      = places[11];  // "Черга" (Буфер 2)
        this.pResource    = places[12];  // "Ресурс"
        this.pTotal       = places[16];  // "Прийшло"
        this.pDropped     = places[17];  // "Видалено пакетів"
        this.pSuccess     = places[18];  // "Успішних пакетів"
    }

    /**
     * Залишає в переліку для розрахунку часових середніх лише 5 позицій,
     * значення getMean() яких використовуються у вихідних формулах.
     */
    public void configureTrackedStatistics(PetriSim sim) {
        List<PetriP> tracked = sim.getListPositionsForStatistica();
        tracked.clear();
        tracked.add(pFree1);
        tracked.add(pFree2);
        tracked.add(pQueue1);
        tracked.add(pQueue2);
        tracked.add(pResource);
    }
}
