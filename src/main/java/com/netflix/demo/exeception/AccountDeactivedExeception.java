package com.netflix.demo.exeception;

public class AccountDeactivedExeception extends  RuntimeException{

    public AccountDeactivedExeception(String meg){
        super(meg);
    }
}
