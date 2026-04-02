package com.dms.domain.change.service;

import com.dms.common.error.ResourceNotFoundException;
import com.dms.domain.change.dto.ChangeRequestCreateRequest;
import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.entity.ChangeRequestRevision;
import com.dms.domain.change.policy.ChangeRequestPolicyValidator;
import com.dms.domain.change.repository.ChangeRequestRepository;
import com.dms.domain.change.repository.ChangeRequestRevisionRepository;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.repository.ProjectEnvironmentRepository;
import com.dms.domain.project.repository.ProjectRepository;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class ChangeRequestCommandService {

    private static final DateTimeFormatter REQUEST_NO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

    private final ChangeRequestRepository changeRequestRepository;
    private final ChangeRequestRevisionRepository revisionRepository;
    private final ProjectRepository projectRepository;
    private final ProjectEnvironmentRepository environmentRepository;
    private final UserRepository userRepository;
    private final ChangeRequestPolicyValidator policyValidator;

    public ChangeRequestCommandService(ChangeRequestRepository changeRequestRepository,
                                       ChangeRequestRevisionRepository revisionRepository,
                                       ProjectRepository projectRepository,
                                       ProjectEnvironmentRepository environmentRepository,
                                       UserRepository userRepository,
                                       ChangeRequestPolicyValidator policyValidator) {
        this.changeRequestRepository = changeRequestRepository;
        this.revisionRepository = revisionRepository;
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
        this.userRepository = userRepository;
        this.policyValidator = policyValidator;
    }

    public void validate(ChangeRequestCreateRequest request) {
        ProjectEnvironment environment = environmentRepository.findByIdAndUseYn(request.environmentId(), "Y")
                .orElseThrow(() -> new ResourceNotFoundException("DB environment not found."));
        policyValidator.validate(request, environment);
    }

    @Transactional
    public ChangeRequest create(String username, ChangeRequestCreateRequest request) {
        Project project = projectRepository.findByIdAndUseYn(request.projectId(), "Y")
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        ProjectEnvironment environment = environmentRepository.findByIdAndUseYn(request.environmentId(), "Y")
                .orElseThrow(() -> new ResourceNotFoundException("DB environment not found."));
        User requester = userRepository.findByUsername(username)
                .filter(User::isUseYn)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        policyValidator.validate(request, environment);
        String sqlHash = policyValidator.hash(request.sqlContent());
        ChangeRequest changeRequest = changeRequestRepository.save(new ChangeRequest(
                nextRequestNo(),
                project,
                environment,
                requester,
                request.title(),
                request.description(),
                request.changeType(),
                request.sqlContent(),
                sqlHash,
                request.rollbackPlan(),
                request.impactSummary(),
                request.ticketRef()
        ));
        if (request.submit()) {
            changeRequest.submit();
        }
        revisionRepository.save(new ChangeRequestRevision(
                changeRequest,
                1,
                request.sqlContent(),
                sqlHash,
                request.title(),
                request.submit() ? "VALIDATED_AND_SUBMITTED" : "VALIDATED_AND_SAVED_AS_DRAFT"
        ));
        return changeRequest;
    }

    private String nextRequestNo() {
        return "CR-" + REQUEST_NO_FORMATTER.format(Instant.now());
    }
}
