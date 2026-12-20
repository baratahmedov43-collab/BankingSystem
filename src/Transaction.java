import java.time.LocalTime;

public class Transaction {
    public enum Type {WITHDRAW_MONEY, ADDED_MONEY, TRANSFER_MONEY}
    public enum Status {SUCCESS, FAILED}

    private final int id;
    private final int fromId;
    private final int toID;
    private final int amount;
    private final Status status;
    private final Type type;
    private final String comment;
    private final LocalTime time;

    public Transaction(int id, int fromId, int toID, int amount, Status status, Type type, String comment) {
        this.id = id;
        this.toID = toID;
        this.amount = amount;
        this.status = status;
        this.type = type;
        this.comment = comment;
        this.fromId = fromId;
        this.time = LocalTime.now().withNano(0);
    }

    public Status getStatus() {
        return status;
    }

    public Type getType() {
        return type;
    }

    @Override
    public String toString() {
        String direction;
        if (type == Type.ADDED_MONEY) {
            direction = "Наличные -> Счёт №" + toID;
        } else if (type == Type.WITHDRAW_MONEY) {
            direction = "Счёт №" + fromId + " -> Наличные";
        } else {
            direction = "Счёт №" + fromId + " -> Счёт №" + toID;
        }

        return "[" + time + "] " + id + " " + type
                + " | " + direction
                + " | сумма: " + amount
                + " | " + status + " (" + comment + ")";
    }
}