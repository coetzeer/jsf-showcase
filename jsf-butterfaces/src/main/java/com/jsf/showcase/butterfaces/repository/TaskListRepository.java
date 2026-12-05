package com.jsf.showcase.butterfaces.repository;

import com.jsf.showcase.butterfaces.entity.TaskList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskListRepository extends JpaRepository<TaskList, Long> {

    List<TaskList> findByArchivedFalseOrderBySortOrderAsc();

    List<TaskList> findBySharedTrue();

    TaskList findByName(String name);

    List<TaskList> findAllByOrderBySortOrderAsc();
}