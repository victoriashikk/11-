import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PoolExample {

    public static void main(String[] args) throws InterruptedException {

        // создаем пул для выполнения наших задач
        //   максимальное количество созданных задач - 3
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                3, 3, 1, TimeUnit.SECONDS, new LinkedBlockingQueue<>(3));


        executor.setRejectedExecutionHandler((r, ex) -> {
            try {
                if (ex.isShutdown()) {
                    throw new RejectedExecutionException("Executor is shutdown");
                }
                ex.getQueue().put(r); // блокируемся, пока очередь не освободится
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RejectedExecutionException("Interrupted while waiting for queue space", e);
            }
        });

        // сколько задач выполнилось
        AtomicInteger count = new AtomicInteger(0);

        // сколько задач выполняется
        AtomicInteger inProgress = new AtomicInteger(0);

        Semaphore backpressure = new Semaphore(6); //

        for (int i = 0; i < 30; i++) {
            final int number = i;

            backpressure.acquire(); //

            System.out.println("creating #" + number);
            try {
                executor.submit(() -> {
                    int working = inProgress.incrementAndGet();
                    System.out.println("start #" + number + ", in progress: " + working);
                    try {
                        Thread.sleep(Math.round(1000 + Math.random() * 2000));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); //
                    } finally {
                        working = inProgress.decrementAndGet();
                        System.out.println("end #" + number + ", in progress: " + working + ", done tasks: " + count.incrementAndGet());
                        backpressure.release(); //
                    }
                });
            } catch (RuntimeException e) {
                backpressure.release();
                throw e;
            }
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);
        System.out.println("All tasks is done. Total done tasks: " + count.get());
    }
}