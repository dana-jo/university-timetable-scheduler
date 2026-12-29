package model;

import java.util.ArrayList;
import java.util.List;

public class Cohort {
    public int year;
    public Specialization specialization;
    public List<Subject> subjects = new ArrayList<>();
    public int num_of_groups;

    public Cohort(int year, Specialization specialization, int num_of_groups){
        this.year = year;
        this.specialization = specialization;
        this.num_of_groups = num_of_groups;
    }

    public void addSubject(Subject subject) {
        subjects.add(subject);
    }

    @Override
    public String toString() {
        StringBuilder details = new StringBuilder(
                "Year " + year + " " + specialization + " cohort (" +
                num_of_groups + " groups)\nSubjects:");

        if (subjects.isEmpty()) {
            return details.append(" none").toString();
        }

        for (Subject subject : subjects) {
            details.append("\n  - ").append(subject.name.replace('_', ' '));
        }

        return details.toString();
    }
}
