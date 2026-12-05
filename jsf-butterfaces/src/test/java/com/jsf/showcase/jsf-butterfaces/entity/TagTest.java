package com.jsf.showcase.butterfaces.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TagTest {

    @Test
    void constructorAndGettersSetters() {
        Tag tag = new Tag("urgent");
        assertNull(tag.getId());
        assertEquals("urgent", tag.getName());

        tag.setId(1L);
        tag.setName("important");
        tag.setColor("#ff0000");
        tag.setTextColor("#ffffff");

        assertEquals(1L, tag.getId());
        assertEquals("important", tag.getName());
        assertEquals("#ff0000", tag.getColor());
        assertEquals("#ffffff", tag.getTextColor());
    }

    @Test
    void tasksCollectionInitialized() {
        Tag tag = new Tag("Tag");
        assertNotNull(tag.getTasks());
        assertTrue(tag.getTasks().isEmpty());
    }

    @Test
    void equalsAndHashCodeById() {
        Tag a = new Tag("A");
        a.setId(1L);
        Tag b = new Tag("B");
        b.setId(1L);
        Tag c = new Tag("C");
        c.setId(2L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void toStringContainsName() {
        Tag tag = new Tag("MyTag");
        assertTrue(tag.toString().contains("MyTag"));
    }
}
