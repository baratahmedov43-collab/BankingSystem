import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Collection;

public class CentralBankSystem {
    private final ConcurrentHashMap<Integer, Account> idToAccount;
    private final ConcurrentLinkedQueue<Transaction> transactions;
    private final AtomicInteger idAccount;
    private final AtomicInteger idTransaction;
    private static final int NO_ACCOUNT = 0;

    public CentralBankSystem() {
        this.idToAccount = new ConcurrentHashMap<>();
        this.transactions = new ConcurrentLinkedQueue<>();
        this.idAccount = new AtomicInteger(0);
        this.idTransaction = new AtomicInteger(0);
    }

    public Account createAccount() {
        return createAccount(0);
    }

    public Account createAccount(int initialSum) {
        int id = idAccount.incrementAndGet();
        Account account = new Account(id, initialSum);
        idToAccount.put(id, account);
        return account;
    }

    public void addMoney(int accountID, int amount) {
        Account account = idToAccount.get(accountID);
        String comment;
        Transaction.Status status;

        if (account == null) {
            status = Transaction.Status.FAILED;
            comment = "Счёт не найден";
        }

        else {
            try {
                account.addMoney(amount);
                status = Transaction.Status.SUCCESS;
                comment = "Пополнение выполнено";
            } catch (IllegalArgumentException e) {
                status = Transaction.Status.FAILED;
                comment = e.getMessage();
            }
        }

        transactions.add(new Transaction(idTransaction.incrementAndGet(), NO_ACCOUNT, accountID,
                amount, status, Transaction.Type.ADDED_MONEY, comment
        ));
    }

    public void withdrawMoney(int accountID, int amount) {
        Account account = idToAccount.get(accountID);
        String comment;
        Transaction.Status status;

        if (account == null) {
            status = Transaction.Status.FAILED;
            comment = "Счёт не найден";
        }

        else {
            try {
                account.withdrawMoney(amount);
                status = Transaction.Status.SUCCESS;
                comment = "Снятие выполнено";
            } catch (IllegalArgumentException e) {
                status = Transaction.Status.FAILED;
                comment = e.getMessage();
            }
        }

        transactions.add(new Transaction(idTransaction.incrementAndGet(), accountID, NO_ACCOUNT,
                amount, status, Transaction.Type.WITHDRAW_MONEY, comment));
    }


    public void transferMoney(int fromId, int toId, int amount) {
        Account from = idToAccount.get(fromId);
        Account to = idToAccount.get(toId);

        String comment;
        Transaction.Status status;

        if (fromId == toId) {
            status = Transaction.Status.FAILED;
            comment = "Нельзя перевести на один и тот же счёт";
        }
        else if (from == null || to == null) {
            status = Transaction.Status.FAILED;
            comment = "Счёт не найден";
        }
        else {
            Account first;
            Account second;
            if (fromId < toId) {
                first = from;
                second = to;
            }
            else {
                first = to;
                second = from;
            }

            synchronized (first) {
                synchronized (second) {
                    try {
                        from.withdrawMoney(amount);
                        to.addMoney(amount);
                        status = Transaction.Status.SUCCESS;
                        comment = "Перевод выполнен";
                    } catch (IllegalArgumentException e) {
                        status = Transaction.Status.FAILED;
                        comment = e.getMessage();
                    }
                }
            }
        }

        transactions.add(new Transaction(idTransaction.incrementAndGet(), fromId, toId,
                amount, status, Transaction.Type.TRANSFER_MONEY, comment));
    }

    public long getTotalBalance() {
        long sum = 0;
        for (Account acc : idToAccount.values()) {
            sum += acc.getBalance();
        }
        return sum;
    }

    public Collection<Account> getAccounts() {
        return idToAccount.values();
    }

    public ConcurrentLinkedQueue<Transaction> getTransactions() {
        return transactions;
    }
}