package com.example.jsf;

import java.io.Serializable;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

/**
 * Minimal CDI bean used by welcome.xhtml.
 *
 * Uses javax.* (Java EE 7 / CDI 1.2) annotations - NOT jakarta.*.
 */
@Named("helloBean")
@RequestScoped
public class HelloBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String message;

    public void sayHello() {
        message = "Hello " + name + "!";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
