package com.atm.service;

import com.atm.domain.Customer;
import com.atm.domain.Debt;
import com.atm.exception.AlreadyLoggedInException;
import com.atm.exception.CustomerNotFoundException;
import com.atm.exception.InvalidAmountException;
import com.atm.exception.InvalidTransferException;
import com.atm.repository.CustomerRepository;
import com.atm.repository.DebtRepository;

import java.math.BigDecimal;
import java.nio.Buffer;
import java.util.List;

public class ATMServiceImpl implements ATMService {
    private final CustomerRepository customerRepository;
    private final DebtRepository debtRepository;

    private Customer currentCustomer;

    public ATMServiceImpl(CustomerRepository customerRepository,DebtRepository debtRepository){
            this.customerRepository=customerRepository;
            this.debtRepository=debtRepository;
    }

    @Override
    public Customer login(String name) {
       if(currentCustomer!=null){
           throw new AlreadyLoggedInException("Already logged in as "+ currentCustomer.getName()+". Please logout first");
       }

       if(name==null||name.isBlank()){
           throw new IllegalArgumentException("Customer name cannot be blank");
       }
       Customer customer=customerRepository.findByName(name).orElseGet(() -> customerRepository.save(new Customer(name.trim())));
       currentCustomer=customer;
       return customer;
    }

    @Override
    public void logout(){
        if (currentCustomer == null) {
            throw new IllegalStateException(
                    "No customer is currently logged in"
            );
        }

        currentCustomer = null;
    }

    @Override
    public BigDecimal deposit(BigDecimal amount){
        validateLoggedIn();
        validateAmount(amount);

        BigDecimal remainingAmount=amount;

        List<Debt> debts=debtRepository.findByDebtor(currentCustomer);
        for(Debt debt:debts){
            if(remainingAmount.compareTo(BigDecimal.ZERO)<=0){
                break;
            }
            BigDecimal repayment=remainingAmount.min(debt.getAmount());
            debt.getCreditor().getAccount().deposit(repayment);
            debt.repay(repayment);

            remainingAmount=remainingAmount.subtract(repayment);
            if(debt.isSettled()){
                debtRepository.delete(debt);
            }

        }
        if(remainingAmount.compareTo(BigDecimal.ZERO)>0){
            currentCustomer.getAccount().deposit(remainingAmount);
        }
        return currentCustomer.getAccount().getBalance();
    }
    private void validateLoggedIn() {
        if (currentCustomer == null) {
            throw new IllegalStateException(
                    "No customer is currently logged in"
            );
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero"
            );
        }
    }

    @Override
    public BigDecimal withdraw(BigDecimal amount){
        validateLoggedIn();
        validateAmount(amount);
        currentCustomer.getAccount().withdraw(amount);
        return currentCustomer.getAccount().getBalance();
    }

    @Override
    public BigDecimal transfer(String targetCustomerName, BigDecimal amount){
        validateLoggedIn();
        validateAmount(amount);

        if(targetCustomerName==null||targetCustomerName.isBlank()){
            throw new IllegalArgumentException("Target customer name cannot be blank");
        }

        Customer targetCustomer=customerRepository.findByName(targetCustomerName).orElseThrow(() -> new CustomerNotFoundException("Customer not found: "+ targetCustomerName));
        if(currentCustomer.equals(targetCustomer)){
            throw new InvalidTransferException("Cannot transfer money to yourself");
        }
        BigDecimal currentBalance=currentCustomer.getAccount().getBalance();

        BigDecimal transferAmount=currentBalance.min(amount);

        if(transferAmount.compareTo(BigDecimal.ZERO)>0){
            currentCustomer.getAccount().withdraw(transferAmount);

            targetCustomer.getAccount().deposit(transferAmount);
        }
        BigDecimal remainingAmount=amount.subtract(transferAmount);

        if(remainingAmount.compareTo(BigDecimal.ZERO)>0){
            createOrIncreaseDebt(currentCustomer,targetCustomer,remainingAmount);
        }
        return currentCustomer.getAccount().getBalance();

    }

    private void createOrIncreaseDebt(Customer debtor, Customer creditor, BigDecimal amount){
        debtRepository.findByDebtorAndCreditor(debtor,creditor).ifPresentOrElse( debt -> {debt.increase(amount);},() ->{ Debt debt=new Debt(debtor,creditor,amount);
        debtRepository.save(debt);});
    }

    @Override
    public  Customer getCurrentCustomer(){
        return currentCustomer;
    }

    @Override
    public List<Debt> getDebtsOwedByCurrentCustomer() {
        validateLoggedIn();

        return debtRepository.findByDebtor(currentCustomer);
    }

    @Override
    public List<Debt> getDebtsOwedToCurrentCustomer() {
        validateLoggedIn();

        return debtRepository.findByCreditor(currentCustomer);
    }
}
