package com.executablesignaturefinder.exceptions;


public class FileSearchException extends Exception {

    /**
     * Создает исключение с указанным сообщением
     */
    public FileSearchException(String message) {
        super(message);
    }

    /**
     * Создает исключение с указанным сообщением и причиной.
     *
     */
    public FileSearchException(String message, Throwable cause) {
        super(message, cause);
    }
}