package com.example.jsf;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HelloBeanTest {

    private HelloBean bean;

    @BeforeEach
    void setUp() {
        bean = new HelloBean();
    }

    // Tests for sayHello()
    @Test
    void sayHello_WithNormalName_ProducesExpectedMessage() {
        bean.setName("Alice");
        bean.sayHello();
        assertEquals("Hello Alice!", bean.getMessage(), "Message should greet the provided name");
    }

    @Test
    void sayHello_WithNullName_ProducesMessageWithNullLiteral() {
        bean.setName(null);
        bean.sayHello();
        assertEquals("Hello null!", bean.getMessage(), "Message should contain the string 'null' when name is null");
    }

    @Test
    void sayHello_WithEmptyName_ProducesMessageWithTrailingSpace() {
        bean.setName("");
        bean.sayHello();
        assertEquals("Hello !", bean.getMessage(), "Message should handle empty name correctly");
    }

    // Tests for getName() and setName()
    @Test
    void setName_ThenGetName_ReturnsSameValue() {
        bean.setName("Bob");
        assertEquals("Bob", bean.getName(), "Getter should return the value set by setter");
    }

    @Test
    void setName_WithNull_ThenGetName_ReturnsNull() {
        bean.setName(null);
        assertNull(bean.getName(), "Getter should return null when setter is given null");
    }

    // Tests for getMessage() and setMessage()
    @Test
    void setMessage_ThenGetMessage_ReturnsSameValue() {
        bean.setMessage("Custom Message");
        assertEquals("Custom Message", bean.getMessage(), "Getter should return the value set by setter");
    }

    @Test
    void setMessage_WithNull_ThenGetMessage_ReturnsNull() {
        bean.setMessage(null);
        assertNull(bean.getMessage(), "Getter should return null when setter is given null");
    }

    // Additional verification that sayHello overwrites previous message
    @Test
    void sayHello_OverwritesExistingMessage() {
        bean.setMessage("Old Message");
        bean.setName("Carol");
        bean.sayHello();
        assertEquals("Hello Carol!", bean.getMessage(), "sayHello should replace any existing message");
    }

    // Verify that name remains unchanged after sayHello
    @Test
    void sayHello_DoesNotAlterName() {
        bean.setName("Dave");
        bean.sayHello();
        assertEquals("Dave", bean.getName(), "sayHello should not modify the name property");
    }

    // Verify that getMessage returns null before any message is set or sayHello is called
    @Test
    void getMessage_BeforeAnyMessage_IsNull() {
        assertNull(bean.getMessage(), "Initial message should be null");
    }
}