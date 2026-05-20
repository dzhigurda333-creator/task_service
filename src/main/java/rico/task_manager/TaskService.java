package rico.task_manager;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityNotFoundException;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository repository;

    private final TaskMapper mapper;

    public TaskService(TaskRepository repository, TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Task getTaskById(
            Long id
    ) {
        TaskEntity taskEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found by id = " + id));
        return mapper.toDomain(taskEntity);
    }

    public List<Task> searchAllByFilter(
            TaskSearchFilter filter
    ) {

        int page_size = filter.page_size() != null
                ? filter.page_size()
                : 10;

        int page_number = filter.page_number() != null
                ? filter.page_number()
                : 0;

        var pageable = Pageable
                .ofSize(page_size)
                .withPage(page_number);

        List<TaskEntity> allEntities = repository.searchAllByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                filter.status(),
                filter.priority(),
                pageable
        );
        return allEntities.stream()
                .map(mapper::toDomain)
                .toList();
    }

    public Task createTask(Task taskToCreate) {
        if (taskToCreate.id() != null) {
            throw new IllegalArgumentException("id must be null");
        }
        if (taskToCreate.status() != null) {
            throw new IllegalArgumentException("status must be null");
        }

        var entityToSave = mapper.toEntity(taskToCreate);
        entityToSave.setStatus(TaskStatus.CREATED);

        var savedEntity = repository.save(entityToSave);

        return mapper.toDomain(savedEntity);
    }

    public Task updateTask(Long id, Task taskToUpdate) {

        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("id not found"));
        if (taskEntity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Task is done");
        }

        var taskToSave = mapper.toEntity(taskToUpdate);
        taskToSave.setId(taskEntity.getId());
        taskToSave.setStatus(TaskStatus.CREATED);

        var updatedReservation = repository.save(taskToSave);
        return mapper.toDomain(updatedReservation);
    }

    public void deleteTask(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("id is not found");
        }
        repository.deleteById(id);
    }

    public void startTask(Long id) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("id not found"));

        if (!isTaskAvailable(taskEntity.getAssignedUserId())) {
            throw new IllegalStateException("User has more than 4 tasks in progress");
        }
        if (taskEntity.getAssignedUserId() == null) {
            throw new IllegalStateException("AssignedUserId is null");
        }
        var taskToStart = new TaskEntity(
                taskEntity.getId(),
                taskEntity.getCreatorId(),
                taskEntity.getAssignedUserId(),
                TaskStatus.IN_PROGRESS,
                taskEntity.getCreateDateTime(),
                taskEntity.getDeadlineDate(),
                taskEntity.getDoneDateTime(),
                taskEntity.getPriority()
        );
        repository.save(taskToStart);
    }

    public void completeTask(Long id) {
        var taskEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("id not found"));

        if (taskEntity.getAssignedUserId() == null)  {
            throw new IllegalArgumentException("AssignedUserId is null");
        }
        if (taskEntity.getDeadlineDate() == null)  {
            throw new IllegalArgumentException("DeadlineDate is null");
        }
        var taskToStart = new TaskEntity(
                taskEntity.getId(),
                taskEntity.getCreatorId(),
                taskEntity.getAssignedUserId(),
                TaskStatus.DONE,
                taskEntity.getCreateDateTime(),
                taskEntity.getDeadlineDate(),
                LocalDateTime.now(),
                taskEntity.getPriority()
        );
        repository.save(taskToStart);
    }

    public boolean isTaskAvailable(
            Long assignedUserId
    ) {
        var tasksInProgress = repository.findConflictTaskId(assignedUserId);
        if (tasksInProgress < 5) {
            return true;
        }
        logger.info("User has more than 4 tasks in progress. assignedUserId = " + assignedUserId + "tasks in progress = " + tasksInProgress);
        return false;
    }
}
