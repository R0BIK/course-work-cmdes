package verification;

import sim.ModelSimulator;
import sim.SimulationResult;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Виконавець верифікаційних сценаріїв моделі.
 * Забезпечує послідовний прогін тестів з різними режимами навантаження,
 * експорт детальної статистики у CSV-файл та зведене виведення в консоль.
 */
public class ModelVerifier {

    public static class VerificationRecord {
        public final VerificationTestCase testCase;
        public final SimulationResult result;

        public VerificationRecord(VerificationTestCase testCase, SimulationResult result) {
            this.testCase = testCase;
            this.result = result;
        }
    }

    /**
     * Запуск списку тестів із заданим модельним часом та збереженням у CSV.
     */
    public static List<VerificationRecord> run(List<VerificationTestCase> testCases, double simTime, String csvFileName) throws Exception {
        System.out.printf(">>> Запуск серії тестів верифікації моделі (%d режимів, T_mod = %.0f мс)...\n",
                testCases.size(), simTime);

        ModelSimulator simulator = new ModelSimulator();
        List<VerificationRecord> records = new ArrayList<>();

        for (VerificationTestCase tc : testCases) {
            System.out.printf("    Виконується тест: %-18s ... ", tc.getName());
            SimulationResult res = simulator.run(simTime, tc.getArrMean(), tc.getArrDev(), tc.getChTime(), tc.getChTime());
            records.add(new VerificationRecord(tc, res));
            System.out.println("Готово!");
        }

        // Експорт у CSV-файл
        if (csvFileName != null && !csvFileName.isEmpty()) {
            exportToCsv(records, csvFileName);
        }

        // Табличне виведення у консоль
        printSummaryTable(records);

        return records;
    }

    // -------------------------------------------------------------------------
    // МЕТОДИ ЕКСПОРТУ В CSV ТА ВИВЕДЕННЯ В КОНСОЛЬ
    // -------------------------------------------------------------------------

    private static void exportToCsv(List<VerificationRecord> records, String csvFileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFileName))) {
            writer.println("Режим;T_arr;T_dev;T_ch;Згенеровано;Оброблено;Успішних;Знищених;P_drop;Активацій_ресурсу;P_res;K_res;rho1;rho2;Q1;Q2;T_sys");

            for (VerificationRecord rec : records) {
                VerificationTestCase tc = rec.testCase;
                SimulationResult res = rec.result;
                writer.println(String.format(Locale.US,
                        "%s;%.1f;%.1f;%.1f;%d;%d;%d;%d;%.4f;%d;%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.2f",
                        tc.getName(), tc.getArrMean(), tc.getArrDev(), tc.getChTime(),
                        res.generatedPackets, res.totalProcessed, res.successPackets, res.droppedPackets,
                        res.dropRate, res.resourceActivations, res.pRes, res.kRes,
                        res.rho1, res.rho2, res.q1, res.q2, res.meanTimeInSystem));
            }
            System.out.println("\nРезультати верифікації збережено у файл: " + csvFileName);
        } catch (Exception e) {
            System.err.println("Помилка під час запису CSV файлу: " + e.getMessage());
        }
    }

    private static void printSummaryTable(List<VerificationRecord> records) {
        System.out.println("\n--- Зведені результати верифікації моделі ---");
        System.out.printf("%-18s | %-7s %-7s %-7s | %-6s %-6s | %-7s\n",
                "Режим", "P_drop", "P_res", "K_res", "rho1", "rho2", "T_sys");
        System.out.println("-------------------------------------------------------------------------------");
        for (VerificationRecord rec : records) {
            System.out.printf(Locale.US, "%-18s | %-7.4f %-7.4f %-7.4f | %-6.3f %-6.3f | %-7.2f\n",
                    rec.testCase.getName(),
                    rec.result.dropRate,
                    rec.result.pRes,
                    rec.result.kRes,
                    rec.result.rho1,
                    rec.result.rho2,
                    rec.result.meanTimeInSystem);
        }
        System.out.println("-------------------------------------------------------------------------------");
    }
}
