package com.atm.domain;
import java.util.Objects;

public class Customer {
    private final String name;
    private final Account account;

    public Customer(String name){
        if(name==null||name.isBlank()){
            throw new IllegalArgumentException("Customer name cannot be blank");
        }
        this.name=name;
        this.account=new Account();
    }

    public String getName() {
        return name;
    }

    public Account getAccount(){
        return account;
    }

    @Override
    public boolean equals(Object o){
        if(this==o){
            return true;
        }
        if(!(o instanceof Customer customer)){
            return false;
        }
        return name.equalsIgnoreCase(customer.name);
    }
    @Override
    public int hashCode(){
        return Objects.hash(name.toLowerCase());
    }
}
