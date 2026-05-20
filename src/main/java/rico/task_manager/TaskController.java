package rico.task_manager;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);


    public final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks(
            @RequestParam(name = "creatorId", required = false) Long creatorId,
            @RequestParam(name = "assignedUserId", required = false) Long assignedUserId,
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) TaskPriority priority,
            @RequestParam(name = "page_size", required = false) Integer page_size,
            @RequestParam(name = "page_number", required = false) Integer page_number
    ){
        logger.info("Method getAllTasks is called");

        var filter = new TaskSearchFilter(
                creatorId,
                assignedUserId,
                status,
                priority,
                page_size,
                page_number
        );

        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.searchAllByFilter(filter));
    }

    @GetMapping("{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable("id") Long id
    ) {
        logger.info("Method getTaskById is called. Id = "+ id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(taskService.getTaskById(id));

    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody @Valid Task taskToCreate){
        logger.info("Method createTask is called");

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(taskService.createTask(taskToCreate));

    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id,
            @RequestBody @Valid Task taskToUpdate
    ) {
        logger.info("Method updateTask is called. id = " + id);

            return ResponseEntity.status(HttpStatus.OK)
                    .body(taskService.updateTask(id, taskToUpdate));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("id") Long id
    ) {
        logger.info("Method deleteTask is called. id = " + id);

            taskService.deleteTask(id);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .build();

        }

    @PostMapping("{id}/start")
    public ResponseEntity<Void> startTask(
            @PathVariable("id") Long id
    ){
        logger.info("Method startTask is called");

            taskService.startTask(id);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .build();

    }

    @PostMapping("{id}/complete")
    public ResponseEntity<Void> completeTask(
            @PathVariable("id") Long id
    ){
        logger.info("Method completeTask is called");

        taskService.completeTask(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }

}
