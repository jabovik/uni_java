package threads;

import functions.basic.Log;
import java.util.Random;

public class SimpleGenerator implements Runnable {
    private Task task;
    public SimpleGenerator(Task task){
        this.task = task;
    }

    @Override
    public void run() {
        Random random = new Random();
        for (int i = 0; i < task.tasksCount; i++) {
            synchronized (task) {
                // Генерация случайных параметров
                double base = 1.1 + random.nextDouble() * 8.9;  // основание логарифма [1.1, 10]
                task.function = new Log(base);
                task.leftX = random.nextDouble() * 100;         // левая граница [0, 100]
                task.rightX = 100 + random.nextDouble() * 100;  // правая граница [100, 200]
                task.step = 0.001 + random.nextDouble() * 0.999; // шаг [0.001, 1]

                System.out.printf("Исходные: %.4f %.4f %.4f%n", 
                                task.leftX, task.rightX, task.step);
            }
        }
    }
}
