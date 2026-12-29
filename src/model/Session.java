package model;


import java.util.ArrayList;
import java.util.List;

public class Session {
    public Subject subject;
    public SessionType sessionType;

    // Theoretical : 
    public List<Cohort> cohorts;

    // Practical :
    public Group group; // or we can remove the group and say the practical session is one cohort and the number of the group

    // Professor professor;
    public int duration;

    public Session() {
        this.cohorts = new ArrayList<>();
    }

    public Session(Subject subject, SessionType sessionType, List<Cohort> cohorts,
                   int duration) {
        this.subject = subject;
        this.sessionType = sessionType;
        this.cohorts = cohorts != null ? cohorts : new ArrayList<>();
        this.duration = duration;
    }

    public Session(Subject subject, SessionType sessionType, int duration) {
        this.subject = subject;
        this.sessionType = sessionType;
        this.duration = duration;
    }

    public Session(Subject subject, SessionType sessionType,
                   Group group, int duration) {
        this.subject = subject;
        this.sessionType = sessionType;
        this.group = group;
        this.duration = duration;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public SessionType getSessionType() {
        return sessionType;
    }

    public void setSessionType(SessionType sessionType) {
        this.sessionType = sessionType;
    }

    public List<Cohort> getCohorts() {
        return cohorts;
    }

    public void setCohorts(List<Cohort> cohorts) {
        this.cohorts = cohorts != null ? cohorts : new ArrayList<>();
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void addCohortToTheoreticalSession(Cohort cohort){
        if(this.cohorts==null) this.cohorts = new ArrayList<>();
        this.cohorts.add(cohort);
    }

    // public void printSession() {
    //     System.out.println("Subject: " + subject);
    //     System.out.println("Session type: " + sessionType);

    //     if (sessionType == SessionType.THEORETICAL) {
    //         System.out.println("Cohorts: " + cohorts);
    //     } else if (sessionType == SessionType.PRACTICAL) {
    //         System.out.println("Group: " + group);
    //     }

    //     System.out.println("Duration: " + duration);
    // }

    @Override
    public String toString() {
        StringBuilder details = new StringBuilder(
                sessionType == SessionType.THEORETICAL
                        ? "Theoretical session\n"
                        : "Practical session\n");

        details.append("Subject: ")
               .append(subject.name.replace('_', ' '))
               .append('\n')
               .append("Duration: ").append(duration).append(" hour")
               .append(duration == 1 ? "" : "s");

        if (sessionType == SessionType.THEORETICAL) {
            details.append("\nCohorts:");
            if (cohorts == null || cohorts.isEmpty()) {
                details.append(" none");
            } else {
                for (Cohort cohort : cohorts) {
                    details.append("\n  - Year ").append(cohort.year)
                           .append(' ').append(cohort.specialization)
                           .append(" (").append(cohort.num_of_groups)
                           .append(" groups)");
                }
            }
        } else if (sessionType == SessionType.PRACTICAL) {
            if (group == null) {
                details.append("\nGroup: not assigned");
            } else {
                details.append("\nCohort: Year ").append(group.cohort.year)
                       .append(' ').append(group.cohort.specialization)
                       .append(" (").append(group.cohort.num_of_groups)
                       .append(" groups)")
                       .append("\nGroup: ").append(group.num);
            }
        }

        return details.toString();
    }

}
