package com.dms.interfaceweb.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DbEnvironmentForm {

    private Long environmentId;

    @NotBlank
    private String envCode;

    @NotBlank
    private String envName;

    @NotBlank
    private String dbType;

    @NotBlank
    private String host;

    @NotNull
    private Integer port;

    @NotBlank
    private String dbName;

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    private String description;

    private boolean runConnectionTestOnSave;

    public Long getEnvironmentId() {
        return environmentId;
    }

    public void setEnvironmentId(Long environmentId) {
        this.environmentId = environmentId;
    }

    public String getEnvCode() {
        return envCode;
    }

    public void setEnvCode(String envCode) {
        this.envCode = envCode;
    }

    public String getEnvName() {
        return envName;
    }

    public void setEnvName(String envName) {
        this.envName = envName;
    }

    public String getDbType() {
        return dbType;
    }

    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDbName() {
        return dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isRunConnectionTestOnSave() {
        return runConnectionTestOnSave;
    }

    public void setRunConnectionTestOnSave(boolean runConnectionTestOnSave) {
        this.runConnectionTestOnSave = runConnectionTestOnSave;
    }
}
