package com.example.springbootmvcexample.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException () {
        super ("An account with this email already exists. ");
    }
}
