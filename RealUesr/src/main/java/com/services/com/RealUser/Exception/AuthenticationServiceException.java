package com.services.com.RealUser.Exception;

public class AuthenticationServiceException extends RuntimeException{
    public AuthenticationServiceException(String msg){
        super(msg);
    }
}
