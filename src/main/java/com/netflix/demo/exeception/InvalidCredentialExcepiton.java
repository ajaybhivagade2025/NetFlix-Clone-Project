package com.netflix.demo.exeception;

public class InvalidCredentialExcepiton extends  RuntimeException{

    public InvalidCredentialExcepiton(String meg){
        super(meg);
    }
}
