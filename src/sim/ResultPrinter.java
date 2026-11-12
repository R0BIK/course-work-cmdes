package sim;

/**
 * Клас форматованого виведення результатів моделювання в консоль.
 */
public class ResultPrinter {

    public static void print(SimulationResult r) {
        System.out.println("==================================================");
        System.out.println("     РЕЗУЛЬТАТИ ІМІТАЦІЙНОГО МОДЕЛЮВАННЯ          ");
        System.out.println("==================================================");
        System.out.printf("Модельний час:                     %.2f мс\n", r.simTime);
        System.out.printf("Згенеровано пакетів:               %d\n", r.generatedPackets);
        System.out.printf("Оброблено пакетів:                 %d (Успішних: %d, Знищених: %d)\n",
                r.totalProcessed, r.successPackets, r.droppedPackets);
        System.out.printf("Частота знищення пакетів (P_drop): %.4f (%.2f%%)\n", r.dropRate, r.dropRate * 100);
        System.out.printf("Кількість активацій ресурсу:       %d\n", r.resourceActivations);
        System.out.printf("Частота підключення ресурсу(P_res):%.4f\n", r.pRes);
        System.out.printf("Частка часу з ресурсом (K_res):    %.4f (%.2f%%)\n", r.kRes, r.kRes * 100);
        System.out.printf("Завантаження Каналу 1 (rho1):      %.4f\n", r.rho1);
        System.out.printf("Завантаження Каналу 2 (rho2):      %.4f\n", r.rho2);
        System.out.printf("Середня черга в Буфері 1 (Q1):     %.4f пак.\n", r.q1);
        System.out.printf("Середня черга в Буфері 2 (Q2):     %.4f пак.\n", r.q2);
        System.out.printf("Середній час у системі (T_sys):    %.2f мс\n", r.meanTimeInSystem);
        System.out.println("==================================================");
    }
}
