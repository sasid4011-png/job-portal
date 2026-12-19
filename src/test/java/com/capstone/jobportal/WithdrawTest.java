package com.capstone.jobportal;

import com.capstone.jobportal.domain.*;
import com.capstone.jobportal.exception.ApiException;
import com.capstone.jobportal.repository.*;
import com.capstone.jobportal.service.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class WithdrawTest {

    private final JobApplicationRepository applications = mock(JobApplicationRepository.class);
    private final ApplicationService service = new ApplicationService(applications,
            mock(UserRepository.class), new JobService(mock(JobRepository.class), mock(CompanyRepository.class)));

    private JobApplication application() {
        User owner = new User("Owner", "o@x.com", "hash", Role.EMPLOYER);
        User candidate = new User("Cand", "c@x.com", "hash", Role.CANDIDATE);
        ReflectionTestUtils.setField(candidate, "id", 7L);
        Job job = new Job(new Company("Acme", owner), "Dev", "Desc", "Pune", 1);
        JobApplication a = new JobApplication(job, candidate, "Hi", "https://x.com/cv");
        when(applications.findById(1L)).thenReturn(Optional.of(a));
        return a;
    }

    @Test
    void candidateCanWithdrawBeforeEmployerActs() {
        JobApplication a = application();
        service.withdraw(7L, 1L);
        verify(applications).delete(a);
    }

    @Test
    void cannotWithdrawAfterShortlisting() {
        application().changeStatus(ApplicationStatus.SHORTLISTED);
        assertThatThrownBy(() -> service.withdraw(7L, 1L)).isInstanceOf(ApiException.class);
        verify(applications, never()).delete(any());
    }

    @Test
    void cannotWithdrawSomeoneElsesApplication() {
        application();
        assertThatThrownBy(() -> service.withdraw(8L, 1L)).isInstanceOf(ApiException.class);
        verify(applications, never()).delete(any());
    }
}
