package rico.task_manager;

public record TaskSearchFilter(
        Long creatorId,
        Long assignedUserId,
        TaskStatus status,
        TaskPriority priority,
        Integer page_size,
        Integer page_number
) {
}
