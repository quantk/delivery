package microarch.delivery.adapters.in.jobs;

import microarch.delivery.core.application.commands.AssignOrderCommand;
import microarch.delivery.core.application.commands.AssignOrderCommandHandler;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@DisallowConcurrentExecution
public class AssignOrderJob implements Job {
    private static final Logger log = LoggerFactory.getLogger(AssignOrderJob.class);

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
