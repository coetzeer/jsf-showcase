package com.jsf.showcase.butterfaces.repository;

import com.jsf.showcase.butterfaces.entity.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TagRepositoryTest {

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findAllByOrderByNameAsc() {
        entityManager.persistAndFlush(new Tag("Banana"));
        entityManager.persistAndFlush(new Tag("Apple"));
        entityManager.persistAndFlush(new Tag("Cherry"));

        List<Tag> result = tagRepository.findAllByOrderByNameAsc();
        assertEquals(3, result.size());
        assertEquals("Apple", result.get(0).getName());
        assertEquals("Banana", result.get(1).getName());
        assertEquals("Cherry", result.get(2).getName());
    }

    @Test
    void findByNameContainingIgnoreCase() {
        entityManager.persistAndFlush(new Tag("urgent"));
        entityManager.persistAndFlush(new Tag("Urgent"));
        entityManager.persistAndFlush(new Tag("work"));
        entityManager.flush();

        List<Tag> result = tagRepository.findByNameContainingIgnoreCase("urg");
        assertEquals(2, result.size());
    }
}
