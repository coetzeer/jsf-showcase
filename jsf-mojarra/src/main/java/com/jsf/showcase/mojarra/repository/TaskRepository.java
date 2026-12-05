package com.jsf.showcase.mojarra.repository;

import com.jsf.showcase.mojarra.entity.Task;
import com.jsf.showcase.mojarra.entity.TaskList;
import com.jsf.showcase.mojarra.entity.Status;
import com.jsf.showcase.mojarra.entity.Horizon;
import com.jsf.showcase.mojarra.entity.EntryType;
import com.jsf.showcase.mojarra.entity.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatusOrderByPriorityDescTargetDateAsc(Status status);

    List<Task> findByStatusOrderByPositionAsc(Status status);

    List<Task> findByTargetDateOrderByPriorityDesc(LocalDate targetDate);

    List<Task> findByTargetDateBetweenOrderByPriorityDescTargetDateAsc(LocalDate start, LocalDate end);

    List<Task> findByAssigneeAndStatusNot(String assignee, Status status);

    List<Task> findByTaskListAndStatusNot(TaskList taskList, Status status);

    List<Task> findByTaskListOrderByPriorityDescTargetDateAsc(TaskList taskList);

    List<Task> findByTaskListIsNullOrderByPriorityDescTargetDateAsc();

    List<Task> findByTargetDateAndEntryTypeAndStatusNotOrderByPriorityDesc(LocalDate targetDate, EntryType entryType, Status status);

    List<Task> findByTargetDateAndEntryTypeAndStatusNotOrderByCreatedAtDesc(LocalDate targetDate, EntryType entryType, Status status);

    List<Task> findByTargetDateAndEntryTypeAndStatusNotOrderByStartDateAsc(LocalDate targetDate, EntryType entryType, Status status);

    List<Task> findByTargetDateAndStatusOrderByCreatedAtDesc(LocalDate targetDate, Status status);

    List<Task> findByTargetDateAndStatusInOrderByPriorityDesc(LocalDate targetDate, List<Status> statuses);

    List<Task> findByTargetDateIsNullAndStatusNotOrderByPriorityDescCreatedAtDesc(Status status);

    List<Task> findByTargetDateAfterOrderByTargetDateAsc(LocalDate targetDate);

    List<Task> findByPriorityAndStatusNotOrderByTargetDateAsc(Priority priority, Status status);

    List<Task> findByTargetDateAndStatusNotOrderByPriorityDescTargetDateAsc(LocalDate targetDate, Status status);

    List<Task> findByTargetDateBetweenAndStatusNotOrderByTargetDateAsc(LocalDate start, LocalDate end, Status status);

    List<Task> findByAssigneeAndStatusNotOrderByPriorityDescTargetDateAsc(String assignee, Status status);

    List<Task> findByStatusOrderByTargetDateAsc(Status status);

    List<Task> findByStatusOrderByUpdatedAtDesc(Status status);

    List<Task> findByStatusNotOrderByPriorityDescTargetDateAsc(Status status);

    @Query("SELECT t FROM Task t JOIN t.tags tag WHERE tag.id = :tagId")
    List<Task> findByTagId(@Param("tagId") Long tagId);

    @Query("SELECT t FROM Task t WHERE t.targetDate <= :today AND t.status != :doneStatus ORDER BY t.priority DESC, t.targetDate ASC")
    List<Task> findOverdueTasks(@Param("today") LocalDate today, @Param("doneStatus") Status doneStatus);

    @Query("SELECT t FROM Task t WHERE t.horizon = :horizon AND t.status != :doneStatus ORDER BY t.priority DESC, t.targetDate ASC")
    List<Task> findByHorizonAndNotDone(@Param("horizon") Horizon horizon, @Param("doneStatus") Status doneStatus);

    long countByStatus(Status status);

    long countByPriorityAndStatusNot(Priority priority, Status status);

    long countByTargetDateBetweenAndStatusNot(LocalDate start, LocalDate end, Status status);

    long countByAssigneeAndStatusNot(String assignee, Status status);

    long countByTargetDateIsNullAndStatusNot(Status status);
}