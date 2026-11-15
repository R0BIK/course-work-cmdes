package sim;

import net.CourseNet;
import net.CourseNetContext;
import net.OptimizedPetriSim;
import sim.controller.AdaptiveController;
import sim.controller.ResourceController;
import ua.stetsenkoinna.petriobj.PetriNet;

import java.util.Objects;

/**
 * Оркестратор дискретно-подійного моделювання системи передачі цифрової інформації.
 * Відповідає виключно за просування модельного часу та координацію фаз input/output.
 */
public class ModelSimulator {

    private final ResourceController controller;

    /**
     * Конструктор за замовчуванням із базовим пороговим контролером.
     */
    public ModelSimulator() {
        this(new AdaptiveController());
    }

    /**
     * Конструктор із впровадженням довільної стратегії керування додатковим ресурсом.
     */
    public ModelSimulator(ResourceController controller) {
        this.controller = Objects.requireNonNull(controller, "Controller must not be null");
    }

    /**
     * Точка розширення (шаблонний метод) для спеціалізованих симуляторів,
     * що викликається під час кожного кроку просування модельного часу [tCurr, tNext].
     */
    protected void onTimeAdvance(double tCurr, double tNext, CourseNetContext ctx) {
        // Базова реалізація не виконує додаткового семплювання на проміжних кроках
    }

    /**
     * Запуск імітаційного прогону моделі із заданою тривалістю та параметрами тракту.
     */
    public SimulationResult run(double simTime, double arrMean, double arrDev, double ch1Time, double ch2Time) throws Exception {
        PetriNet net = CourseNet.createNet(arrMean, arrDev, ch1Time, ch2Time);
        OptimizedPetriSim sim = new OptimizedPetriSim(net);
        sim.setSimulationTime(simTime);

        CourseNetContext ctx = new CourseNetContext(net);
        StatisticsAccumulator stats = new StatisticsAccumulator();
        this.controller.reset();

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

            onTimeAdvance(tCurr, tNext, ctx);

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
            this.controller.checkAndAdapt(sim, ctx);
        }

        return stats.buildResult(sim.getCurrentTime(), ctx, this.controller.getResourceActivations());
    }
}
