package com.kubadev.mail_sender.exception;

public class InvalidOriginException extends RuntimeException {

    public InvalidOriginException(String message) {
        super(message);
    }
}