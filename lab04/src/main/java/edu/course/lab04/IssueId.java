package edu.course.lab04;

import java.util.Objects;

public final class IssueId {

    private final String projectCode;
    private final int number;

    public IssueId(String projectCode, int number) {
        this.projectCode = projectCode;
        this.number = number;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof IssueId other)) {
            return false;
        }

        return number == other.number
                && Objects.equals(projectCode, other.projectCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectCode, number);
    }
}