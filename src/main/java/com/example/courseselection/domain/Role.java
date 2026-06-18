package com.example.courseselection.domain;

public enum Role {
    STUDENT("学生", "/student"),
    TEACHER("教师", "/teacher"),
    ADMIN("管理员", "/admin");

    private final String label;
    private final String homePath;

    Role(String label, String homePath) {
        this.label = label;
        this.homePath = homePath;
    }

    public String getLabel() {
        return label;
    }

    public String getHomePath() {
        return homePath;
    }
}
