package com.executablesignaturefinder.exceptions;


public class SignatureException extends Exception {

    /**
     * Создает исключение с указанным сообщением
     */
    public SignatureException(String message) {
        super(message);
    }

    /**
     * Создает исключение с указанным сообщением и причиной.
     */
    public SignatureException(String message, Throwable cause) {
        super(message, cause);
    }
}