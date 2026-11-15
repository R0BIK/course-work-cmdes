package experiment;

import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Координатор та точка входу для експериментальних досліджень (Розділ 4).
 * Забезпечує послідовне виконання чотирьох етапів дослідження:
 * 1. Оцінка тривалості перехідного періоду (Підрозділ 4.2);
 * 2. Розрахунок необхідної кількості прогонів за Чебишевим (Підрозділ 4.3);
 * 3. Аналіз номінального режиму та визначення меж стійкості (Підрозділ 4.4);
 * 4. Повний факторний експеримент 2^3 (Підрозділ 4.5).
 */
public class ExperimentRunner {

    /**
     * Етап 1 (Підрозділ 4.2): Дослідження динаміки перехідного періоду системи.
     */
    public static void runTransientPeriodExperiment() {
        double maxTime = 100000.0;
        double step = 10.0;
        int runsCount = 5;
        double arrMean = 6.0;
        double arrDev = 3.0;
        double chTime = 5.0;

        try {
            TransientPeriodExperiment.run(maxTime, step, runsCount, arrMean, arrDev, chTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Етап 2 (Підрозділ 4.3): Оцінка вибіркової дисперсії та розрахунок кількості прогонів.
     * На основі знайденого на першому етапі T_mod = 30 000 мс виконує пілотну серію дослідів
     * для визначення необхідного обсягу вибірки p за нерівністю Чебишева (beta = 0.95).
     */
    public static void runChebyshevRunsExperiment() {
        int pilotRuns = 20;
        double simTime = 30000.0;
        double arrMean = 6.0;
        double arrDev = 3.0;
        double chTime = 5.0;

        try {
            ChebyshevRunsExperiment.run(pilotRuns, simTime, arrMean, arrDev, chTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Етап 3 (Підрозділ 4.4): Аналіз номінального режиму та сканування меж стійкості.
     */
    public static void runStabilityBoundaryExperiment() {
        int replications = 20;
        double simTime = 30000.0;

        try {
            StabilityBoundaryExperiment.run(replications, simTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Етап 4 (Підрозділ 4.5): Планування та проведення повного факторного експерименту 2^3.
     * Використовує визначені на попередніх кроках умови (T_mod = 30 000 мс, p = 20 прогонів)
     * для побудови регресійних моделей залежності відгуків від параметрів входу і каналів.
     */
    public static void runFactorialDesignExperiment() {
        int replications = 20;
        double simTime = 30000.0;

        try {
            FactorialDesignExperiment.run(replications, simTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Послідовний запуск повного циклу експериментальних досліджень Розділу 4.
     */
    public static void runAll() {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        System.out.println("================================================================================");
        System.out.println("   ЕКСПЕРИМЕНТАЛЬНЕ ДОСЛІДЖЕННЯ УМОВ МОДЕЛЮВАННЯ (РОЗДІЛ 4)");
        System.out.println("================================================================================\n");

//        runTransientPeriodExperiment();
        runChebyshevRunsExperiment();
        runStabilityBoundaryExperiment();
        runFactorialDesignExperiment();
    }

    /**
     * Можливість автономного запуску з цього класу.
     */
    public static void main(String[] args) {
        runAll();
    }
}
