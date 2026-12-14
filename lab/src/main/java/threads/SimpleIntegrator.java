package threads;

import functions.Functions;

public class SimpleIntegrator implements Runnable {
    private Task task;
    public SimpleIntegrator(Task task){
        this.task = task;
    }

    @Override
    public void run() {
        for (int i = 0; i < task.tasksCount; i++) {
            if(task.function == null){
                i--;
                continue;
            }
            synchronized (task) {
                double result = Functions.integrate(task.function, task.leftX, task.rightX, task.step);
                System.out.printf("Результат: %.4f %.4f %.4f %.6f%n", 
                                task.leftX, task.rightX, task.step, result);
            }
        }
    }
}
