package verification;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 3 (підрозділ 3.6): конфігурація тестових режимів навантаження
 * та точка входу для запуску верифікації імітаційної моделі.
 */
public class VerificationRunner {

    private static final double SIM_TIME = 500000.0;
    private static final String CSV_FILE_NAME = "verification_results.csv";

    private static final List<VerificationTestCase> TEST_CASES = Arrays.asList(
            new VerificationTestCase("Перевантаження системи", 4.0, 2.0, 5.0),
            new VerificationTestCase("Номінальний режим", 6.0, 3.0, 5.0),
            new VerificationTestCase("Помірне навантаження", 8.0, 3.0, 5.0),
            new VerificationTestCase("Низьке навантаження", 12.0, 4.0, 5.0),
            new VerificationTestCase("Швидкі канали", 6.0, 3.0, 3.5),
            new VerificationTestCase("Повільні канали", 6.0, 3.0, 6.5)
    );

    public static void runAll() {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        System.out.println("================================================================================");
        System.out.println("   ВЕРИФІКАЦІЯ ІМІТАЦІЙНОЇ МОДЕЛІ (ПІДРОЗДІЛ 3.6)");
        System.out.println("================================================================================\n");

        try {
            ModelVerifier.run(TEST_CASES, SIM_TIME, CSV_FILE_NAME);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        runAll();
    }
}
