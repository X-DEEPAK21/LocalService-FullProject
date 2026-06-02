package com.services.com.RealUser.Exception;

public class UserNotExist extends RuntimeException{
    public UserNotExist(String msg){
        super(msg);
    }
}
