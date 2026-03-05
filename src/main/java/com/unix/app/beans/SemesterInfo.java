package com.unix.app.beans;

import java.util.List;

public class SemesterInfo {

    private List<String> semesters;

    public SemesterInfo() {}

    public SemesterInfo(List<String> semesters) {
        this.semesters = semesters;
    }

    public List<String> getSemesters() {
        return semesters;
    }

    public void setSemesters(List<String> semesters) {
        this.semesters = semesters;
    }
}