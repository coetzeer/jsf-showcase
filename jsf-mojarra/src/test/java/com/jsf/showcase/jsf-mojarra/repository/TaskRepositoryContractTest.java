package com.jsf.showcase.mojarra.repository;

import com.jsf.showcase.mojarra.entity.EntryType;
import com.jsf.showcase.mojarra.entity.Horizon;
import com.jsf.showcase.mojarra.entity.Priority;
import com.jsf.showcase.mojarra.entity.Status;
import com.jsf.showcase.mojarra.entity.Task;
import com.jsf.showcase.mojarra.entity.TaskList;
import com.jsf.showcase.mojarra.entity.Tag;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskRepositoryContractTest {

    @Test
    void declaredMethodsExist() throws Exception {
        Class<TaskRepository> repo = TaskRepository.class;
        assertMethod(repo, "findByStatusOrderByPositionAsc", List.class, Status.class);
        assertMethod(repo, "findByPriorityAndStatusNotOrderByTargetDateAsc", List.class, Priority.class, Status.class);
        assertMethod(repo, "findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc",
                List.class, LocalDate.class, Status.class);
        assertMethod(repo, "findOverdueTasks", List.class, LocalDate.class, Status.class);
        assertMethod(repo, "countByStatus", long.class, Status.class);
        assertMethod(repo, "countByPriorityAndStatusNot", long.class, Priority.class, Status.class);
        assertMethod(repo, "countByTargetDateBetweenAndStatusNot",
                long.class, LocalDate.class, LocalDate.class, Status.class);
        assertMethod(repo, "countByTargetDateIsNullAndStatusNot", long.class, Status.class);
        assertMethod(repo, "findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc",
                List.class, LocalDate.class, EntryType.class, Status.class);
        assertMethod(repo, "findByTargetDateAndStatusInOrderByPriorityDesc",
                List.class, LocalDate.class, List.class);
        assertMethod(repo, "findByHorizonAndNotDone", List.class, Horizon.class, Status.class);
    }

    @Test
    void extendsJpaRepository() {
        assertTrue(org.springframework.data.jpa.repository.JpaRepository.class.isAssignableFrom(TaskRepository.class));
    }

    private void assertMethod(Class<?> clazz, String name, Class<?> returnType, Class<?>... paramTypes)
            throws Exception {
        Method method = clazz.getMethod(name, paramTypes);
        assertNotNull(method);
        assertEquals(returnType, method.getReturnType());
    }
}
