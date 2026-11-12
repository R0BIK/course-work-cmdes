import sim.ModelSimulator;
import sim.SimulationResult;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Клас автоматизованого запуску серії верифікаційних тестів моделі та експорту в CSV.
 */
public class VerificationRunner {

    private static class TestCase {
        String name;
        double arrMean;
        double arrDev;
        double chTime;

        TestCase(String name, double arrMean, double arrDev, double chTime) {
            this.name = name;
            this.arrMean = arrMean;
            this.arrDev = arrDev;
            this.chTime = chTime;
        }
    }

    public static void main(String[] args) {
        LogManager.getLogManager().reset();

        TestCase[] tests = new TestCase[] {
                new TestCase("Перевантаження", 4.0, 2.0, 5.0),
                new TestCase("Номінальний", 6.0, 3.0, 5.0),
                new TestCase("Помірний", 8.0, 3.0, 5.0),
                new TestCase("Розріджений", 12.0, 4.0, 5.0),
                new TestCase("Швидкі канали", 6.0, 3.0, 3.5),
                new TestCase("Повільні канали", 6.0, 3.0, 6.5)
        };

        double simTime = 500000.0;
        String csvFileName = "verification_results.csv";
        ModelSimulator simulator = new ModelSimulator();

        System.out.println("Запуск серії тестів верифікації моделі...");

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFileName))) {
            writer.println("Режим;T_arr;T_dev;T_ch;Згенеровано;Оброблено;Успішних;Знищених;P_drop;Активацій_ресурсу;P_res;K_res;rho1;rho2;Q1;Q2;T_sys");

            for (TestCase tc : tests) {
                System.out.printf("Виконується тест: %-18s ... ", tc.name);

                SimulationResult res = simulator.run(simTime, tc.arrMean, tc.arrDev, tc.chTime, tc.chTime);

                writer.println(String.format(Locale.US,
                        "%s;%.1f;%.1f;%.1f;%d;%d;%d;%d;%.4f;%d;%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.2f",
                        tc.name, tc.arrMean, tc.arrDev, tc.chTime,
                        res.generatedPackets, res.totalProcessed, res.successPackets, res.droppedPackets,
                        res.dropRate, res.resourceActivations, res.pRes, res.kRes,
                        res.rho1, res.rho2, res.q1, res.q2, res.meanTimeInSystem));

                System.out.println("Готово!");
            }

            System.out.println("\nУсі тести успішно виконано! Результати записано у файл: " + csvFileName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
