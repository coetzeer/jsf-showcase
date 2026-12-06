package com.jsf.showcase.butterfaces.repository;

import com.jsf.showcase.butterfaces.entity.Task;
import com.jsf.showcase.butterfaces.entity.TaskList;
import com.jsf.showcase.butterfaces.entity.Status;
import com.jsf.showcase.butterfaces.entity.Horizon;
import com.jsf.showcase.butterfaces.entity.EntryType;
import com.jsf.showcase.butterfaces.entity.Priority;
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

    long countByTargetDateAndEntryTypeAndStatusNot(LocalDate targetDate, EntryType entryType, Status status);

    List<Task> findByTargetDateAndEntryTypeNotOrderByCreatedAtAsc(LocalDate targetDate, EntryType entryType);

    List<Task> findByTargetDateBetweenAndEntryTypeNotOrderByTargetDateAscCreatedAtAsc(LocalDate start, LocalDate end, EntryType entryType);

    List<Task> findByTargetDateAfterAndEntryTypeOrderByTargetDateAsc(LocalDate targetDate, EntryType entryType);

    @Query("SELECT t FROM Task t WHERE (:tagId IS NULL OR EXISTS (SELECT tag FROM Tag tag WHERE tag MEMBER OF t.tags AND tag.id = :tagId)) AND (:listId IS NULL OR t.taskList.id = :listId) AND (:status IS NULL OR t.status = :status) AND (:priority IS NULL OR t.priority = :priority) AND (:entryType IS NULL OR t.entryType = :entryType) AND (:dateFrom IS NULL OR t.targetDate >= :dateFrom) AND (:dateTo IS NULL OR t.targetDate <= :dateTo) ORDER BY t.priority DESC, t.targetDate ASC")
    List<Task> findAllFiltered(@Param("tagId") Long tagId, @Param("listId") Long listId,
                               @Param("status") Status status, @Param("priority") Priority priority, @Param("entryType") EntryType entryType,
                               @Param("dateFrom") LocalDate dateFrom, @Param("dateTo") LocalDate dateTo);
}