package com.netflix.demo.exeception;

public class BadCredentionalExeception extends  RuntimeException{

    public BadCredentionalExeception(String meg){
        super(meg);
    }
}
