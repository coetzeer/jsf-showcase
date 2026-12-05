package com.jsf.showcase.mojarra.repository;

import com.jsf.showcase.mojarra.entity.Tag;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TagRepositoryContractTest {

    @Test
    void declaredMethodsExist() throws Exception {
        Class<TagRepository> repo = TagRepository.class;
        assertMethod(repo, "findAllByOrderByNameAsc", List.class);
        assertMethod(repo, "findByNameContainingIgnoreCase", List.class, String.class);
        assertMethod(repo, "findByName", Tag.class, String.class);
    }

    @Test
    void extendsJpaRepository() {
        assertTrue(org.springframework.data.jpa.repository.JpaRepository.class.isAssignableFrom(TagRepository.class));
    }

    private void assertMethod(Class<?> clazz, String name, Class<?> returnType, Class<?>... paramTypes)
            throws Exception {
        Method method = clazz.getMethod(name, paramTypes);
        assertNotNull(method);
        assertEquals(returnType, method.getReturnType());
    }
}
