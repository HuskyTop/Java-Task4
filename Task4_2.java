package Task4;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Task4_2 {

    public static void main(String[] args) {
        System.out.println("Main thread started.");
        long startTimeGlobal = System.nanoTime();

        // асинхронно створюємо масив на 20 дійсних чисел
        CompletableFuture<double[]> dataFuture = CompletableFuture.supplyAsync(() -> {
            System.out.println("supplyAsync: Generating sequence...");

            double[] array = new Random().doubles(20, -100.0, 100.0).toArray();
            return array;
        });

        // Змінюємо форматування, перетворюємо у масив Stream та поєднуємо через кому.
        // Нічого не повертає
        CompletableFuture<Void> printSequenceFuture = dataFuture.thenAcceptAsync(array -> {
            String formatted = Arrays.stream(array)
                    .mapToObj(d -> String.format("%.2f", d))
                    .collect(Collectors.joining(", "));
            System.out.println("\nInfo: Initial Sequence (a1...a20):\n[" + formatted + "]");
        });

        // Пошук найменшого значення
        CompletableFuture<Double> minFuture = dataFuture.thenApplyAsync(array -> {
            double min = Double.MAX_VALUE;
            // Ітеруємо непарні числа та шукаємо найменше серед них
            for (int i = 0; i < array.length; i += 2) {
                if (array[i] < min)
                    min = array[i];
            }

            System.out.printf("Info: Calculated MIN: %.2f%n", min);
            return min;
        });

        // Пошук Найбільшого значення
        CompletableFuture<Double> maxFuture = dataFuture.thenApplyAsync(array -> {
            double max = -Double.MAX_VALUE;
            // Ітеруємо парні числа та шукаємо найбльіше
            for (int i = 1; i < array.length; i += 2) {
                if (array[i] > max)
                    max = array[i];
            }

            System.out.printf("Info: Calculated MAX: %.2f%n", max);
            return max;
        });

        // Поєднання (сума) результатів двох методів через thenCombineAsync
        CompletableFuture<Double> finalCalculationFuture = minFuture.thenCombineAsync(maxFuture, (min, max) -> {
            System.out.println("thenCombineAsync: Summing Min and Max...");
            return min + max;
        });

        // Фільнальний вивід результату
        CompletableFuture<Void> printResultFuture = finalCalculationFuture.thenAcceptAsync(result -> {
            System.out.printf("\nFinal result (Min + Max): %.4f%n", result);
        });

        // Синхронізація потоків (очікування)
        try {
            CompletableFuture.allOf(printSequenceFuture, printResultFuture).get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        long endTimeGlobal = System.nanoTime();
        double totalTime = (endTimeGlobal - startTimeGlobal) / 1_000_000.0;
        System.out.printf("\nTotal execution time of all operations: %.3f ms%n", totalTime);
    }
}