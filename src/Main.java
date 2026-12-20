import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        CentralBankSystem bank = new CentralBankSystem();

        List<Integer> accountIds = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Account account = bank.createAccount(23000);
            accountIds.add(account.getId());
        }

        bank.withdrawMoney(accountIds.get(1), 3000);
        bank.addMoney(accountIds.get(0), 6000);
        bank.withdrawMoney(accountIds.get(1), 99999);

        long totalBefore = bank.getTotalBalance();
        System.out.println("Общая сумма в банке до переводов: " + totalBefore);


        ExecutorService executorService = Executors.newFixedThreadPool(16);
        List<Future<?>> futures = new ArrayList<>();
        Random random = new Random();


        for (int i = 0; i < 5000; i++) {
            int fromId = accountIds.get(random.nextInt(accountIds.size()));
            int toId = accountIds.get(random.nextInt(accountIds.size()));
            int amount = random.nextInt(3000) + 1;


            Future<?> future = executorService.submit(() -> {bank.transferMoney(fromId, toId, amount);});
            futures.add(future);
        }

        for (Future<?> future : futures) {
            future.get();
        }
        executorService.shutdown();

        long totalAfter = bank.getTotalBalance();
        System.out.println("Общая сумма в банке после переводов (сумма должна сохраниться): " + totalAfter);
        int successCounter = 0;
        int failedCounter = 0;
        for (Transaction trans : bank.getTransactions()) {
            if (trans.getStatus() == Transaction.Status.SUCCESS) {
                successCounter++;
            } else {
                failedCounter++;
            }
        }

        System.out.println("\n--- Статистика транзакций ---");
        System.out.println("Всего записей: " + bank.getTransactions().size());
        System.out.println("Успешных: " + successCounter);
        System.out.println("Отклонённых: " + failedCounter);

        System.out.println("\n--- Балансы счетов ---");
        for (Account acc : bank.getAccounts()) {
            System.out.println("Счёт №" + acc.getId() + ": " + acc.getBalance());
        }

        System.out.println("\n--- Первые 50 записей журнала ---");
        int counter = 0;
        for (Transaction trans : bank.getTransactions()) {
            System.out.println(trans);
            counter++;
            if (counter == 50) {
                break;
            }
        }
    }
}