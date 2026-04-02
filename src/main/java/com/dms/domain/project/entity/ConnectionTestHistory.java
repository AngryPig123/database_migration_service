package com.dms.domain.project.entity;

import com.dms.common.jpa.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "connection_test_histories")
public class ConnectionTestHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id")
    private ProjectEnvironment environment;

    @Column(nullable = false, length = 50)
    private String dbType;

    @Column(nullable = false, length = 255)
    private String host;

    @Column(nullable = false)
    private Integer port;

    @Column(nullable = false, length = 255)
    private String dbName;

    @Column(nullable = false)
    private boolean success;

    @Column(nullable = false, length = 255)
    private String exposedMessage;

    @Column(columnDefinition = "text")
    private String internalMessage;

    @Column(nullable = false)
    private long elapsedMs;

    @Column(nullable = false)
    private Instant testedAt;

    protected ConnectionTestHistory() {
    }

    public ConnectionTestHistory(ProjectEnvironment environment, String dbType, String host, Integer port, String dbName,
                                 boolean success, String exposedMessage, String internalMessage, long elapsedMs,
                                 Instant testedAt) {
        this.environment = environment;
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.dbName = dbName;
        this.success = success;
        this.exposedMessage = exposedMessage;
        this.internalMessage = internalMessage;
        this.elapsedMs = elapsedMs;
        this.testedAt = testedAt;
    }
}
