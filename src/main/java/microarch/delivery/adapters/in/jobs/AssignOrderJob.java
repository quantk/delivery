package microarch.delivery.adapters.in.jobs;

import lombok.extern.slf4j.Slf4j;
import microarch.delivery.core.application.commands.AssignOrderCommand;
import microarch.delivery.core.application.commands.AssignOrderCommandHandler;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

@Slf4j
@DisallowConcurrentExecution
public class AssignOrderJob implements Job {
    private final AssignOrderCommandHandler assignOrderCommandHandler;

    public AssignOrderJob(AssignOrderCommandHandler assignOrderCommandHandler) {
        this.assignOrderCommandHandler = assignOrderCommandHandler;
    }

    @Override
    public void execute(JobExecutionContext context) {
        var command = AssignOrderCommand.create().getValueOrThrow();
        assignOrderCommandHandler.handle(command)
                .onFailure(error -> log.info("Order is not assigned: {}", error.getMessage()));
    }
}
