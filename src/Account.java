public class Account {
    private final int id;
    private int balance;

    public Account(int id) {
        this(id, 0);
    }

    public Account(int id, int initialSum) {
        if (initialSum < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }

        this.id = id;
        this.balance = initialSum;
    }

    public synchronized int getBalance() {
        return balance;
    }

    public int getId() {
        return id;
    }

    public synchronized void withdrawMoney(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть положительной");
        }
        if (balance < amount) {
            throw new IllegalArgumentException("Недостаточно средств");
        }

        balance -= amount;
    }

    public synchronized void addMoney(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }

        balance += amount;
    }
}