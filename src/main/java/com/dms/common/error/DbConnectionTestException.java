package com.dms.common.error;

public class DbConnectionTestException extends RuntimeException {

    public DbConnectionTestException(String message, Throwable cause) {
        super(message, cause);
    }
}
