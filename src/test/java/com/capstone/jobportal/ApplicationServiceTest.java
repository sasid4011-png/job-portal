package com.capstone.jobportal;

import com.capstone.jobportal.domain.*;
import com.capstone.jobportal.dto.ApplyRequest;
import com.capstone.jobportal.exception.ApiException;
import com.capstone.jobportal.repository.*;
import com.capstone.jobportal.service.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ApplicationServiceTest {

    @Test
    void rejectsApplicationToClosedJob() {
        JobRepository jobs = mock(JobRepository.class);
        JobApplicationRepository applications = mock(JobApplicationRepository.class);
        ApplicationService service = new ApplicationService(applications, mock(UserRepository.class),
                new JobService(jobs, mock(CompanyRepository.class)));

        User owner = new User("Owner", "o@x.com", "hash", Role.EMPLOYER);
        Job job = new Job(new Company("Acme", owner), "Dev", "Desc", "Pune", 1);
        job.close();
        when(jobs.findById(1L)).thenReturn(Optional.of(job));

        assertThatThrownBy(() -> service.apply(2L, 1L, new ApplyRequest("Hi", "https://x.com/cv")))
                .isInstanceOf(ApiException.class)
                .hasMessage("This job is closed");
        verify(applications, never()).save(any());
    }
}
