package com.netflix.demo.exeception;

public class EmailAlreadyExistsExeception extends  RuntimeException{

    public EmailAlreadyExistsExeception(String meg){
        super(meg);
    }
}
