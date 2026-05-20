package rico.task_manager;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    @Query("""
            select t from TaskEntity t
            where (:creatorId IS NULL OR t.creatorId = :creatorId)
            and (:assignedUserId IS NULL OR t.assignedUserId = :assignedUserId)
            and (:status IS NULL OR t.status = :status)
            and (:priority IS NULL OR t.priority = :priority)
            """)
    List<TaskEntity> searchAllByFilter(
            @Param("creatorId") Long creatorId,
            @Param("assignedUserId") Long assignedUserId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            Pageable pageable
    );

    @Query("""
            select count(t) from TaskEntity t
            where t.assignedUserId = :assignedUserId
            and (t.status = IN_PROGRESS)
            """)
    Integer findConflictTaskId(
            @Param("assignedUserId") Long assignedUserId
    );

}
