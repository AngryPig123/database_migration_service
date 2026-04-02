package com.dms.domain.project.repository;

import com.dms.domain.project.entity.Project;
import java.util.List;

public interface ProjectRepositoryCustomMethods {
    List<Project> findByUseYnOrderByCreatedAtDesc(String useYn);
}
