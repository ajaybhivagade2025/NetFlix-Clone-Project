package com.netflix.demo.exeception;

public class ResourcesNotFoundExeception extends  RuntimeException{

    public ResourcesNotFoundExeception(String meg){
        super(meg);
    }
}
