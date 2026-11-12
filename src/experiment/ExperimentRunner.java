package experiment;

import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Точка входу для експериментальних досліджень (Розділ 4).
 * Задає всі необхідні параметри (контрольні точки, тривалості, кількості прогонів,
 * параметри вхідного потоку і каналів) та координує запуск експериментів.
 */
public class ExperimentRunner {

    // 1. Параметри дослідження перехідного періоду (Підрозділ 4.2)
    private static final double[] TRANSIENT_CHECKPOINTS = {
            1000.0, 2000.0, 5000.0, 10000.0, 20000.0, 50000.0, 100000.0, 200000.0, 500000.0
    };
    private static final int TRANSIENT_RUNS = 5;

    // 2. Параметри пілотної серії за нерівністю Чебишева (Підрозділ 4.3)
    private static final int PILOT_RUNS = 20;
    private static final double PILOT_SIM_TIME = 100000.0;

    // 3. Номінальні параметри системи для експериментів
    private static final double ARR_MEAN = 6.0;
    private static final double ARR_DEV = 3.0;
    private static final double CH_TIME = 5.0;

    /**
     * Запуск повного циклу експериментальних досліджень.
     */
    public static void runAll() {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        System.out.println("ЕКСПЕРИМЕНТАЛЬНЕ ДОСЛІДЖЕННЯ УМОВ МОДЕЛЮВАННЯ (РОЗДІЛ 4)");

        try {
            // Експеримент 1. Дослідження динаміки перехідного періоду
            TransientPeriodExperiment.run(
                    TRANSIENT_CHECKPOINTS,
                    TRANSIENT_RUNS,
                    ARR_MEAN,
                    ARR_DEV,
                    CH_TIME
            );

            // Експеримент 2. Оцінка вибіркової дисперсії та розрахунок кількості прогонів
            ChebyshevRunsExperiment.run(
                    PILOT_RUNS,
                    PILOT_SIM_TIME,
                    ARR_MEAN,
                    ARR_DEV,
                    CH_TIME
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Можливість автономного запуску пакету експериментів безпосередньо з цього класу.
     */
    public static void main(String[] args) {
        runAll();
    }
}
