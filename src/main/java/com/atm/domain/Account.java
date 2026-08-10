package com.atm.domain;

import com.atm.exception.InsufficientBalanceException;
import com.atm.exception.InvalidAmountException;

import java.math.BigDecimal;

public class Account {
    private BigDecimal balance;

    public Account(){
        this.balance=BigDecimal.ZERO;
    }

    public BigDecimal getBalance(){
        return  balance;
    }
    public void deposit(BigDecimal amount){
        validateAmount(amount);
        balance=balance.add(amount);
    }
    public void withdraw(BigDecimal amount){
        validateAmount(amount);
        if(balance.compareTo(amount)<0){
            throw new InsufficientBalanceException("Insufficient Balance");
        }
        balance=balance.subtract(amount);
    }

    public void validateAmount(BigDecimal amount){
        if(amount==null||amount.compareTo(BigDecimal.ZERO)<=0){
            throw new InvalidAmountException("Amount must be greater than zero");
        }
    }
}
