package com.netflix.demo.exeception;

public class EmailSendingException extends  RuntimeException{

    public EmailSendingException(String meg,Throwable cause){
        super(meg,cause);
    }
}
