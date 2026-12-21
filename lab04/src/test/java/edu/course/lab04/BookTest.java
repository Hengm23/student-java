package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void testEqualBooks() {
        Book first = new Book("123", "Java");
        Book second = new Book("123", "Programming");

        HashMap<Book, String> books = new HashMap<>();
        books.put(first, "Found");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("Found", books.get(second));
    }

    @Test
    void testDifferentBooks() {
        Book first = new Book("123", "Java");
        Book second = new Book("456", "Java");

        assertNotEquals(first, second);
    }
}