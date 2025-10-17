import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main
{
    public static void main(String[] args) throws IOException {
        String[] procNames = new String[3];
        Process[] runProcs = new Process[procNames.length];
        String[] procIdentifier = new String[procNames.length];
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Введи имена 3 исполняемых файлов:");
        for (int i = 0; i < 3; i++) {
            System.out.print("Файл " + (i + 1) + ": ");
            procNames[i] = reader.readLine();

            try {
                ProcessBuilder pb = new ProcessBuilder(procNames[i]);
                runProcs[i] = pb.start();

                long procId = runProcs[i].pid();
                System.out.println("Процесс '" + procNames[i] + "' запущен, PID: " + procId);
                procIdentifier[i] = String.valueOf(procId);

            } catch (IOException e) {
                System.out.println("Ошибка запуска '" + procNames[i] + "': " + e.getMessage());
                procIdentifier[i] = null;
                runProcs[i] = null;
            }
        }

        System.out.println("\nЗапущенные процессы:");
        for (int i = 0; i < 3; i++) {
            System.out.println((i + 1) + ". Имя: " + procNames[i] + ", PID: " + procIdentifier[i]);
        }

        boolean allDone = false;

        while (!allDone) {
            System.out.print("\nЗавершить процесс? (Да/Нет): ");
            String userResponse = reader.readLine().trim().toLowerCase();

            if ("нет".equals(userResponse)) {
                System.out.println("Продолжаем...");
            } else if ("да".equals(userResponse)) {
                System.out.print("Номер процесса (1-" + procNames.length + ")? : ");
                int procIndToKill = Integer.parseInt(reader.readLine()) - 1;

                if (procIndToKill >= 0 && procIndToKill < procNames.length) {
                    killProc(runProcs[procIndToKill], procNames[procIndToKill]);
                    runProcs[procIndToKill] = null;
                    procIdentifier[procIndToKill] = null;
                } else {
                    System.out.println("Неверный номер.");
                }
            } else {
                System.out.println("Непонятный ввод.");
            }

            allDone = check(runProcs);
        }

        System.out.println("Все завершено.");
    }

    private static void killProc(Process procToTerm, String name) {
        try {
            Process killCmd = Runtime.getRuntime().exec("taskkill /F /IM " + name);
            killCmd.waitFor();

            System.out.println("Процесс '" + name + "' завершен.");
        } catch (IOException | InterruptedException e) {
            System.err.println("Ошибка завершения '" + name + "': " + e.getMessage());
        }
    }

    private static boolean check(Process[] procs) {
        for (Process proc : procs) {
            if (proc != null) return false;
        }
        return true;
    }
}