package com.netflix.demo.exeception;

public class EmailNotVerfiedExeception extends  RuntimeException{

    public EmailNotVerfiedExeception(String meg){
        super(meg);
    }
}
