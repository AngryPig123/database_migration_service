package com.dms.domain.project.entity;

import com.dms.common.jpa.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "project_environments")
public class ProjectEnvironment extends BaseEntity {

    protected ProjectEnvironment() {
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String dbType;

    @Column(nullable = false, length = 255)
    private String host;

    @Column(nullable = false)
    private Integer port;

    @Column(nullable = false, length = 255)
    private String dbName;

    @Column(nullable = false, length = 255)
    private String username;

    @Column(nullable = false, length = 500)
    private String passwordEnc;

    @Column(length = 1000)
    private String description;

    @Column(length = 150)
    private String dbIdentifier;

    @Column(nullable = false)
    private Integer sequenceNo = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnvironmentStatus status = EnvironmentStatus.ACTIVE;

    public ProjectEnvironment(Project project, String code, String name, String dbType, String host, Integer port,
                              String dbName, String username, String passwordEnc, String description) {
        this.project = project;
        this.code = code;
        this.name = name;
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.dbName = dbName;
        this.username = username;
        this.passwordEnc = passwordEnc;
        this.description = description;
        this.dbIdentifier = host + ":" + port + "/" + dbName;
    }

    public Long getId() {
        return super.getId();
    }

    public Project getProject() {
        return project;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDbType() {
        return dbType;
    }

    public String getHost() {
        return host;
    }

    public Integer getPort() {
        return port;
    }

    public String getDbName() {
        return dbName;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordEnc() {
        return passwordEnc;
    }

    public String getDescription() {
        return description;
    }

    public EnvironmentStatus getStatus() {
        return status;
    }

    public void update(String name, String dbType, String host, Integer port, String dbName, String username,
                       String passwordEnc, String description) {
        this.name = name;
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.dbName = dbName;
        this.username = username;
        this.passwordEnc = passwordEnc;
        this.description = description;
        this.dbIdentifier = host + ":" + port + "/" + dbName;
    }
}
