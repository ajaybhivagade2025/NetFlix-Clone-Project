package com.netflix.demo.exeception;

public class InvalidRoleExeception extends  RuntimeException{

    public InvalidRoleExeception(String meg){
        super(meg);
    }
}
