/**
 * Основной класс для лабораторной работы №6: Многопоточность и численное интегрирование.
 * Тестирует последовательное и параллельное вычисление интегралов логарифмов.
 */
import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;

import java.util.Random;

public class Main6 {

    /**
     * Точка входа в программу. Запускает все задания лабораторной работы.
     */
    public static void main(String[] args) {
        // Задание 1: Проверка метода численного интегрирования
        System.out.println("ЗАДАНИЕ 1: ПРОВЕРКА МЕТОДА ИНТЕГРИРОВАНИЯ");
        testIntegration();

        // Задание 2: Последовательное выполнение (nonThread)
        System.out.println("\nЗАДАНИЕ 2: ПОСЛЕДОВАТЕЛЬНОЕ ВЫПОЛНЕНИЕ");
        nonThread();

        // Задание 3: Простые потоки с synchronized блоками
        System.out.println("\nЗАДАНИЕ 3: ПРОСТЫЕ ПОТОКИ (SYNCHRONIZED)");
        simpleThreads();

        // Задание 4: Сложные потоки с семафором и прерыванием
        System.out.println("\nЗАДАНИЕ 4: СЛОЖНЫЕ ПОТОКИ (SEMAPHORE + INTERRUPT)");
        complicatedThreads();
    }

    /**
     * Задание 1: Подбор шага для достижения точности 1e-7 при интегрировании exp(x) на [0,1].
     * Теоретическое значение: e-1 ≈ 1.718281828.
     */
    private static void testIntegration() {
        Exp exp = new Exp();
        double leftBorder = 0.0;
        double rightBorder = 1.0;
        double theoreticalValue = Math.E - 1.0;  // Точное значение интеграла
        double step = 0.1;  // Начальный шаг

        System.out.println("Интегрирование exp(x) на [" + leftBorder + ", " + rightBorder + "]");
        System.out.println("Теоретическое значение: " + String.format("%.9f", theoreticalValue));

        // Подбор оптимального шага интегрирования
        while (true) {
            double calculatedValue = Functions.integrate(exp, leftBorder, rightBorder, step);
            double error = Math.abs(calculatedValue - theoreticalValue);
            
            System.out.printf("Шаг %.8f: вычислено=%.9f, ошибка=%.2e%n", 
                            step, calculatedValue, error);
            
            if (error < 1e-7) {
                System.out.println("\n✅ Точность 1e-7 достигнута при шаге: " + String.format("%.8f", step));
                System.out.printf("Вычисленное: %.9f, Теоретическое: %.9f, Разница: %.2e%n", 
                                calculatedValue, theoreticalValue, error);
                break;
            }
            step /= 2;  // Уменьшаем шаг вдвое
        }
        System.out.println();
    }

    /**
     * Задание 2: Последовательное вычисление интегралов логарифмов с случайными параметрами.
     * Выполняется в одном потоке без параллелизма.
     */
    private static void nonThread() {
        Task task = new Task(100);  // 100 заданий
        Random random = new Random();

        System.out.println("Последовательное выполнение " + task.tasksCount + " интегралов:");
        System.out.println("Формат: leftX rightX step result");

        for (int i = 0; i < task.tasksCount; i++) {
            // Генерация случайных параметров
            double base = 1.1 + random.nextDouble() * 8.9;  // основание логарифма [1.1, 10]
            task.function = new Log(base);
            task.leftX = random.nextDouble() * 100;         // левая граница [0, 100]
            task.rightX = 100 + random.nextDouble() * 100;  // правая граница [100, 200]
            task.step = 0.001 + random.nextDouble() * 0.999; // шаг [0.001, 1]

            System.out.printf("Исходные: %.4f %.4f %.4f%n", 
                            task.leftX, task.rightX, task.step);

            // Последовательное вычисление интеграла
            double result = Functions.integrate(task.function, task.leftX, task.rightX, task.step);
            System.out.printf("Результат: %.4f %.4f %.4f %.6f%n", 
                            task.leftX, task.rightX, task.step, result);
        }
        System.out.println();
    }

    /**
     * Задание 3: Параллельное выполнение с использованием простых потоков и synchronized блоков.
     * Generator генерирует задачи, Integrator их вычисляет.
     */
    private static void simpleThreads() {
        Task task = new Task(100);
        
        // Создание потоков генератора и интегратора
        Thread generatorThread = new Thread(new SimpleGenerator(task));
        Thread integratorThread = new Thread(new SimpleIntegrator(task));

        // Настройка приоритетов потоков
        generatorThread.setPriority(Thread.NORM_PRIORITY);
        integratorThread.setPriority(Thread.MAX_PRIORITY);
        System.out.println("Запуск простых потоков (Generator: NORM_PRIORITY, Integrator: MAX_PRIORITY)");

        // Запуск потоков
        generatorThread.start();
        integratorThread.start();

        // Ожидание завершения потоков
        try {
            generatorThread.join();
            integratorThread.join();
            System.out.println("✅ Простые потоки завершили работу");
        } catch (InterruptedException e) {
            System.err.println("Ошибка ожидания потоков: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    /**
     * Задание 4: Сложная многопоточность с семафором и принудительным прерыванием.
     * Демонстрирует корректную обработку interrupt().
     */

    private static void complicatedThreads() {
        Task task = new Task(100);  // 100 заданий
        Semaphore semaphore = new Semaphore();

        // Создание продвинутых потоков
        Generator generator = new Generator(task, semaphore);
        Integrator integrator = new Integrator(task, semaphore);

        //generator.setPriority(Thread.NORM_PRIORITY);
        //integrator.setPriority(Thread.MAX_PRIORITY);

        System.out.println("Запуск сложных потоков с семафором...");
        generator.start();
        integrator.start();

        // Прерывание через 50 мс для демонстрации обработки interrupt
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            System.err.println("Ошибка ожидания: " + e.getMessage());
        }

        System.out.println("\n> Основной поток прерывает дочерние потоки...");
        generator.interrupt();
        integrator.interrupt();
        
        System.out.println("⏹️ Запрошено прерывание потоков через 50мс");
        System.out.println();
    }
}
