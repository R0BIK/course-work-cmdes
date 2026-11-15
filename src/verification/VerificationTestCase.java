package verification;

/**
 * Розділ 3 (підрозділ 3.5): модель даних тестового сценарію верифікації,
 * що зберігає назву режиму та часові параметри вхідного потоку й каналів.
 */
public class VerificationTestCase {

    private final String name;
    private final double arrMean;
    private final double arrDev;
    private final double chTime;

    public VerificationTestCase(String name, double arrMean, double arrDev, double chTime) {
        this.name = name;
        this.arrMean = arrMean;
        this.arrDev = arrDev;
        this.chTime = chTime;
    }

    public String getName() {
        return name;
    }

    public double getArrMean() {
        return arrMean;
    }

    public double getArrDev() {
        return arrDev;
    }

    public double getChTime() {
        return chTime;
    }
}
