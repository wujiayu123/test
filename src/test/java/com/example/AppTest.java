package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {
    @Test
    void greetReturnsDefaultWhenBlank() {
        assertEquals("Hello, World!", App.greet(" "));
        assertEquals("Hello, World!", App.greet(null));
    }

    @Test
    void greetTrimsAndFormatsName() {
        assertEquals("Hello, Java 21!", App.greet(" Java 21 "));
    }
}
