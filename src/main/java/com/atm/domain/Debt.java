package com.atm.domain;
import com.atm.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.util.Objects;

public class Debt {
    private final Customer creditor;
    private final Customer debtor;
    private BigDecimal amount;

    public Debt(Customer debtor,Customer creditor,BigDecimal amount){
        if(debtor.equals(creditor)){
            throw new IllegalArgumentException("Debtor and creditor be the same customer");
        }
        if(amount==null||amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Debt amount must be greater than zero");
        }
        this.debtor=debtor;
        this.creditor=creditor;
        this.amount=amount;
    }

    public Customer getDebtor(){
        return debtor;
    }
    public Customer getCreditor(){
        return creditor;
    }

    public BigDecimal getAmount(){
        return amount;
    }

    public void repay(BigDecimal repayment){
        if(repayment==null||repayment.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Repayment must be greater than zero");
        }
        if(repayment.compareTo(amount)>0){
            throw new IllegalArgumentException("Repayment cannot exceed zero");
        }
        amount=amount.subtract(repayment);
    }
    public void increase(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                    "Debt increase must be greater than zero"
            );
        }

        this.amount = this.amount.add(amount);
    }
    public boolean isSettled(){
        return  amount.compareTo(BigDecimal.ZERO)==0;
    }
    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof Debt debt)) {
            return false;
        }

        return debtor.equals(debt.debtor)
                && creditor.equals(debt.creditor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(debtor, creditor);
    }
}
