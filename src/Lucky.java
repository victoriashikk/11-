public class Lucky {
    private static int x = 0;
    private static int count = 0;
    private static final Object lock = new Object();

    static class LuckyThread extends Thread {
        @Override
        public void run() {
            while (true) {
                int currentNumber;

                synchronized (lock) {
                    if (x >= 999999) {
                        break;
                    }
                    currentNumber = ++x;
                }

                if (isLucky(currentNumber)) {
                    System.out.println(currentNumber);

                    synchronized (lock) {
                        count++;
                    }
                }
            }
        }

        private boolean isLucky(int number) {
            int sum1 = (number % 10) + (number / 10) % 10 + (number / 100) % 10;
            int sum2 = (number / 1000) % 10 + (number / 10000) % 10 + (number / 100000) % 10;
            return sum1 == sum2;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new LuckyThread();
        Thread t2 = new LuckyThread();
        Thread t3 = new LuckyThread();

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("Total: " + count);
    }
}