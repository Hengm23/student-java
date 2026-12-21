package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class IssueRegistryTest {

    @Test
    void testEqualKeys() {
        IssueRegistry registry = new IssueRegistry();

        IssueId first = new IssueId("JAVA", 1);
        IssueId second = new IssueId("JAVA", 1);

        ProjectTask task = new ProjectTask("Testing", 5);

        registry.put(first, task);

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertSame(task, registry.get(second));
    }

    @Test
    void testReplacement() {
        IssueRegistry registry = new IssueRegistry();

        IssueId first = new IssueId("JAVA", 1);
        IssueId second = new IssueId("JAVA", 1);

        ProjectTask oldTask = new ProjectTask("Testing", 5);
        ProjectTask newTask = new ProjectTask("Database", 7);

        registry.put(first, oldTask);
        registry.put(second, newTask);

        assertEquals(1, registry.size());
        assertSame(newTask, registry.get(first));
    }

    @Test
    void testCollision() {
        IssueRegistry registry = new IssueRegistry();

        IssueId first = new IssueId("Aa", 1);
        IssueId second = new IssueId("BB", 1);

        ProjectTask firstTask = new ProjectTask("Testing", 5);
        ProjectTask secondTask = new ProjectTask("Database", 7);

        assertNotEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        registry.put(first, firstTask);
        registry.put(second, secondTask);

        assertEquals(2, registry.size());
        assertSame(firstTask, registry.get(first));
        assertSame(secondTask, registry.get(second));
    }

    @Test
    void testNullAndOtherType() {
        IssueId id = new IssueId("JAVA", 1);

        assertFalse(id.equals(null));
        assertFalse(id.equals("JAVA"));
    }

    @Test
    void testOperations() {
        IssueRegistry registry = new IssueRegistry();

        IssueId id = new IssueId("JAVA", 1);
        ProjectTask task = new ProjectTask("Testing", 5);

        assertEquals(0, registry.size());
        assertNull(registry.get(id));

        registry.put(id, task);

        assertTrue(registry.containsKey(id));
        assertEquals(1, registry.size());

        assertSame(task, registry.remove(id));

        assertFalse(registry.containsKey(id));
        assertNull(registry.get(id));
        assertEquals(0, registry.size());
    }

    @Test
    void testMutableKey() {
        HashMap<MutableKey, String> map = new HashMap<>();

        MutableKey key = new MutableKey(1);

        map.put(key, "Task");

        assertEquals("Task", map.get(key));

        key.number = 2;

        assertNull(map.get(key));
        assertEquals(1, map.size());
    }

    private static class MutableKey {

        private int number;

        MutableKey(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof MutableKey other
                    && number == other.number;
        }

        @Override
        public int hashCode() {
            return number;
        }
    }
}