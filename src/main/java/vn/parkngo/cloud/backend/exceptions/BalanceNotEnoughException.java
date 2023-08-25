package vn.parkngo.cloud.backend.exceptions;

import lombok.Getter;

@Getter
public class BalanceNotEnoughException extends SafeException {
    private final Double balance;
    private final Double wanted;

    public BalanceNotEnoughException(Double balance, Double wanted) {
        super("BALANCE_NOT_ENOUGH");
        this.balance = balance;
        this.wanted = wanted;
    }
}
