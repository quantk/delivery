package microarch.delivery.adapters.in.jobs;

import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobsConfig {

    @Bean
    public JobDetail assignOrderJobDetail() {
        return JobBuilder.newJob(AssignOrderJob.class).withIdentity("assignOrderJob").storeDurably().build();
    }

    @Bean
    public Trigger assignOrderJobTrigger(JobDetail assignOrderJobDetail) {
        return TriggerBuilder.newTrigger().forJob(assignOrderJobDetail).withIdentity("assignOrderTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule().withIntervalInSeconds(1).repeatForever()
                        .withMisfireHandlingInstructionNextWithRemainingCount())
                .build();
    }
}
