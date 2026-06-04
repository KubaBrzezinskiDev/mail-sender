package com.kubadev.mail_sender.exception;

public class SiteNotFoundException extends RuntimeException {

    public SiteNotFoundException(String message) {
        super(message);
    }
}
