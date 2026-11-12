package net;

import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriP;

/**
 * Типізований контекст позицій мережі передачі цифрової інформації.
 * Надає іменований доступ до позицій моделі без використання "магічних" числових індексів.
 */
public class CourseNetContext {

    public final PetriP pTotal;
    public final PetriP pQueue1;
    public final PetriP pQueue2;
    public final PetriP pSuccess;
    public final PetriP pDropped;
    public final PetriP pFree1;
    public final PetriP pFree2;
    public final PetriP pResource;

    public CourseNetContext(PetriNet net) {
        PetriP[] places = net.getListP();
        this.pTotal    = places[0];   // "Прийшло"
        this.pQueue1   = places[2];   // "Нові пакети" (Буфер 1)
        this.pSuccess  = places[7];   // "Успішних пакетів"
        this.pQueue2   = places[8];   // "Черга" (Буфер 2)
        this.pDropped  = places[9];   // "Видалено пакетів"
        this.pFree1    = places[11];  // "Вільний 1"
        this.pFree2    = places[12];  // "Вільний 2"
        this.pResource = places[13];  // "Ресурс"
    }
}
