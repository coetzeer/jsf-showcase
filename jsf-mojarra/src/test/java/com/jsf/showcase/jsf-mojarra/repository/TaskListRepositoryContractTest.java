package com.jsf.showcase.mojarra.repository;

import com.jsf.showcase.mojarra.entity.TaskList;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskListRepositoryContractTest {

    @Test
    void declaredMethodsExist() throws Exception {
        Class<TaskListRepository> repo = TaskListRepository.class;
        assertMethod(repo, "findAllByOrderBySortOrderAsc", List.class);
        assertMethod(repo, "findByArchivedFalseOrderBySortOrderAsc", List.class);
        assertMethod(repo, "findBySharedTrue", List.class);
        assertMethod(repo, "findByName", TaskList.class, String.class);
        assertMethod(repo, "countByArchivedFalse", long.class);
    }

    @Test
    void extendsJpaRepository() {
        assertTrue(org.springframework.data.jpa.repository.JpaRepository.class.isAssignableFrom(TaskListRepository.class));
    }

    private void assertMethod(Class<?> clazz, String name, Class<?> returnType, Class<?>... paramTypes)
            throws Exception {
        Method method = clazz.getMethod(name, paramTypes);
        assertNotNull(method);
        assertEquals(returnType, method.getReturnType());
    }
}
