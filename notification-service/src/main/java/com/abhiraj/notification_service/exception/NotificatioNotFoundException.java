package com.abhiraj.notification_service.exception;

public class NotificatioNotFoundException extends RuntimeException{
    public NotificatioNotFoundException(String message){
        super(message);
    }
}
