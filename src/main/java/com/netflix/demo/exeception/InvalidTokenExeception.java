package com.netflix.demo.exeception;

public class InvalidTokenExeception extends  RuntimeException{

    public InvalidTokenExeception(String meg){
        super(meg);
    }
}
