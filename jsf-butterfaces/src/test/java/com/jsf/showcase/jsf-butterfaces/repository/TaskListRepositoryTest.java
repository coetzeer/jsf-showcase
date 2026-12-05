package com.jsf.showcase.butterfaces.repository;

import com.jsf.showcase.butterfaces.entity.TaskList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskListRepositoryTest {

    @Autowired
    private TaskListRepository taskListRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findAllByOrderBySortOrderAsc() {
        TaskList l1 = new TaskList("B");
        l1.setSortOrder(2);
        TaskList l2 = new TaskList("A");
        l2.setSortOrder(1);
        entityManager.persistAndFlush(l1);
        entityManager.persistAndFlush(l2);

        List<TaskList> result = taskListRepository.findAllByOrderBySortOrderAsc();
        assertEquals(2, result.size());
        assertEquals("A", result.get(0).getName());
        assertEquals("B", result.get(1).getName());
    }

    @Test
    void findByArchivedFalseOrderBySortOrderAsc() {
        TaskList active = new TaskList("Active");
        active.setSortOrder(1);
        TaskList archived = new TaskList("Archived");
        archived.setArchived(true);
        archived.setSortOrder(2);
        entityManager.persistAndFlush(active);
        entityManager.persistAndFlush(archived);

        List<TaskList> result = taskListRepository.findByArchivedFalseOrderBySortOrderAsc();
        assertEquals(1, result.size());
        assertEquals("Active", result.get(0).getName());
    }

    @Test
    void countByArchivedFalse() {
        entityManager.persistAndFlush(new TaskList("A"));
        entityManager.persistAndFlush(new TaskList("B"));
        TaskList archived = new TaskList("Archived");
        archived.setArchived(true);
        entityManager.persistAndFlush(archived);

        assertEquals(2, taskListRepository.findByArchivedFalseOrderBySortOrderAsc().size());
    }
}
