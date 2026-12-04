import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    static int length(HashNode<Integer, String> chain) {
        int n = 0;
        for (HashNode<Integer, String> c = chain; c != null; c = c.rest()) {
            n++;
        }
        return n;
    }

    // returns the value paired with key in the chain, or null if absent
    static String lookup(HashNode<Integer, String> chain, int key) {
        for (HashNode<Integer, String> c = chain; c != null; c = c.rest()) {
            if (c.key() == key) {
                return c.value();
            }
        }
        return null;
    }

    @Test
    public void testEmptyTable() {
        HashTable<Integer, String> t = HashTable.emptyTable();
        assertEquals(0, t.size());
        assertNull(t.entries());
        assertFalse(t.contains(1));
    }

    @Test
    public void testSetAndGet() {
        HashTable<Integer, String> t = HashTable.emptyTable();
        t.setItem(1, "one");
        t.setItem(2, "two");
        assertEquals("one", t.getItem(1));
        assertEquals("two", t.getItem(2));
        assertEquals(2, t.size());
    }

    @Test
    public void testContains() {
        HashTable<Integer, String> t = HashTable.emptyTable();
        t.setItem(1, "one");
        assertTrue(t.contains(1));
        assertFalse(t.contains(2));
        assertFalse(t.contains(9));  // same slot as 1, different key
    }


    @Test
    public void testRemove() {
        HashTable<Integer, String> t = HashTable.emptyTable();
        t.setItem(1, "one");
        t.setItem(2, "two");
        assertEquals("one", t.removeItem(1));
        assertEquals(1, t.size());
        assertFalse(t.contains(1));
        assertTrue(t.contains(2));
    }

    @Test
    public void testResizeKeepsEverything() {
        HashTable<Integer, String> t = HashTable.emptyTable();
        for (int i = 0; i < 100; i++) {
            t.setItem(i, "v" + i);
        }
        assertEquals(100, t.size());
        for (int i = 0; i < 100; i++) {
            assertEquals("v" + i, t.getItem(i));
        }
    }

    @Test
    public void testEntries() {
        HashTable<Integer, String> t = HashTable.emptyTable();
        t.setItem(1, "a");
        t.setItem(9, "b");
        t.setItem(2, "c");
        HashNode<Integer, String> all = t.entries();
        assertEquals(3, length(all));
        assertEquals("a", lookup(all, 1));
        assertEquals("b", lookup(all, 9));
        assertEquals("c", lookup(all, 2));
    }


}
