import java.util.Scanner;
import java.util.Random;

public class BrownianMotion {
    static int N, M;
    static int[][] grid;
    static Object[][] locks; // масив замків для кожної клітинки
    static int mode;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        System.out.print("розмір сітки N та M: ");
        N = sc.nextInt();
        M = sc.nextInt();
        
        System.out.print("к-ть частинок: ");
        int K = sc.nextInt();
        
        System.out.print("час симуляції: ");
        int time = sc.nextInt();
        
        System.out.println("Виберіть режим роботи:");
        System.out.println("1 - Race Condition");
        System.out.println("2 -  Deadlock");
        System.out.println("3 - Lock Ordering");
        mode = sc.nextInt();
        sc.close();

        // створюємо матриці
        grid = new int[N][M];
        locks = new Object[N][M];
        for(int i = 0; i < N; i++) {
            for(int j = 0; j < M; j++) {
                locks[i][j] = new Object();
            }
        }

        // ставимо всі частинки в центр сітки
        int startX = N / 2;
        int startY = M / 2;
        grid[startX][startY] = K;

        System.out.println("\nстарт!");
        printGrid();
        
        // запускаємо потоки
        Thread[] threads = new Thread[K];
        for(int i = 0; i < K; i++) {
            threads[i] = new Thread(new Atom(startX, startY));
            threads[i].start();
        }

        // цикл знімків
        for(int t = 1; t <= time; t++) {
            try { Thread.sleep(1000); } catch (Exception e) {}
            
            System.out.println("\nСекунда " + t);
            printGrid();
            System.out.println("загальна кількість частинок" + countParticles());
        }

        System.out.println("\nкінець симуляції.");
        System.out.println("було= частинок: " + K + ", стало: " + countParticles());
        System.exit(0);
    }

    static void moveParticle(int x1, int y1, int x2, int y2) {
        if (mode == 1) {
            // режим 1: без блокувань 
            grid[x1][y1]--;
            try { Thread.sleep(1); } catch (Exception e) {} // пауза 
            grid[x2][y2]++;
            
        } else if (mode == 2) {
            // режим 2: дедлок
            synchronized(locks[x1][y1]) {
                try { Thread.sleep(2); } catch (Exception e) {}
                synchronized(locks[x2][y2]) {
                    grid[x1][y1]--;
                    grid[x2][y2]++;
                }
            }
            
        } else if (mode == 3) {
            // режим 3: правильне блокування, щоб не було дедлоку
            // рахуємо унікальний id для клітинок
            int id1 = x1 * M + y1;
            int id2 = x2 * M + y2;
            
            // завжди спочатку беремо лок з меншим id
            Object lockA = (id1 < id2) ? locks[x1][y1] : locks[x2][y2];
            Object lockB = (id1 < id2) ? locks[x2][y2] : locks[x1][y1];
            
            synchronized(lockA) {
                synchronized(lockB) {
                    grid[x1][y1]--;
                    grid[x2][y2]++;
                }
            }
        }
    }

    static void printGrid() {
        for(int i = 0; i < N; i++) {
            for(int j = 0; j < M; j++) {
                System.out.print(grid[i][j] + "\t");
            }
            System.out.println();
        }
    }

    static int countParticles() {
        int sum = 0;
        for(int i = 0; i < N; i++) {
            for(int j = 0; j < M; j++) {
                sum += grid[i][j];
            }
        }
        return sum;
    }

    static class Atom implements Runnable {
        int x, y;
        Random rand = new Random();

        public Atom(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void run() {
            while(true) {
                int nx = x;
                int ny = y;
                int dir = rand.nextInt(4); // генеруємо напрямок
                
                if(dir == 0) nx--; // вгору
                else if(dir == 1) nx++; // вниз
                else if(dir == 2) ny--; // вліво
                else ny++; // вправо

                // перевірка чи не вийшли за межі матриці
                if(nx >= 0 && nx < N && ny >= 0 && ny < M) {
                    moveParticle(x, y, nx, ny);
                    x = nx;
                    y = ny;
                }

                try {
                    Thread.sleep(10); // швидкість руху частинки
                } catch (Exception e) {
                    break;
                }
            }
        }
    }
}
