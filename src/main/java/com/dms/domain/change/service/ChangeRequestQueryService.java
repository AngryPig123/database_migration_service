package com.dms.domain.change.service;

import com.dms.domain.change.entity.ChangeRequest;
import com.dms.domain.change.repository.ChangeRequestRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ChangeRequestQueryService {

    private final ChangeRequestRepository changeRequestRepository;

    public ChangeRequestQueryService(ChangeRequestRepository changeRequestRepository) {
        this.changeRequestRepository = changeRequestRepository;
    }

    public List<ChangeRequest> findRecent() {
        return changeRequestRepository.findTop10ByOrderByUpdatedAtDesc();
    }

    public List<ChangeRequest> findAll() {
        return changeRequestRepository.findByUseYnOrderByUpdatedAtDesc("Y");
    }

    public ChangeRequest findById(Long id) {
        return changeRequestRepository.findByIdAndUseYn(id, "Y").orElseThrow();
    }
}
