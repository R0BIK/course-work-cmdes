package sim;

import net.CourseNet;
import net.CourseNetContext;
import net.OptimizedPetriSim;
import ua.stetsenkoinna.petriobj.PetriNet;

/**
 * Оркестратор дискретно-подійного моделювання системи передачі цифрової інформації.
 * Відповідає виключно за просування модельного часу та координацію фаз input/output.
 */
public class ModelSimulator {

    /**
     * Запуск моделі з номінальними параметрами (для Main.java).
     */
    public SimulationResult run(double simTime) throws Exception {
        return run(simTime, 6.0, 3.0, 5.0, 5.0);
    }

    /**
     * Універсальний запуск моделі з довільними параметрами вхідного потоку та каналів (поріг 0.30).
     */
    public SimulationResult run(double simTime, double arrMean, double arrDev, double ch1Time, double ch2Time) throws Exception {
        return run(simTime, arrMean, arrDev, ch1Time, ch2Time, 0.30);
    }

    /**
     * Універсальний запуск моделі з налаштовуваним порогом адаптивного керування
     * (значення dropThreshold > 1.0 фактично відключає підключення ресурсу).
     */
    public SimulationResult run(double simTime, double arrMean, double arrDev, double ch1Time, double ch2Time, double dropThreshold) throws Exception {
        PetriNet net = CourseNet.createNet(arrMean, arrDev, ch1Time, ch2Time);
        OptimizedPetriSim sim = new OptimizedPetriSim(net);
        sim.setSimulationTime(simTime);

        CourseNetContext ctx = new CourseNetContext(net);
        StatisticsAccumulator stats = new StatisticsAccumulator();
        AdaptiveController controller = new AdaptiveController(dropThreshold);

        // Початковий запуск подій у момент t = 0
        sim.setTimeCurr(0.0);
        sim.input();

        while (sim.getCurrentTime() < simTime) {
            double tCurr = sim.getCurrentTime();
            double tNext = Math.min(sim.getTimeMin(), simTime);
            double dt = tNext - tCurr;

            // 1. Акумуляція статистики на часовому кроці dt
            if (dt > 0) {
                stats.update(dt, ctx);
            }

            if (tNext >= simTime) {
                sim.setTimeCurr(simTime);
                break;
            }

            // 2. Стрибок годинника до моменту найближчої події
            sim.setTimeCurr(tNext);

            // 3. Атомарні фази обробки подій
            sim.output(); // вихід завершених пакетів або спрацьовування таймера
            sim.input();  // вхід наступних маркерів у вільні переходи

            // 4. Перевірка критерію втрат та адаптивне регулювання
            controller.checkAndAdapt(sim, ctx);
        }

        return stats.buildResult(sim.getCurrentTime(), ctx, controller.getResourceActivations());
    }
}
