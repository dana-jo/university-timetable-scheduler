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

    public Teacher teacher;
    public int duration;

    public Session() {
        this.cohorts = new ArrayList<>();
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

    public void addCohortToTheoreticalSession(Cohort cohort){
        if(this.cohorts==null) this.cohorts = new ArrayList<>();
        this.cohorts.add(cohort);
    }

    public boolean sharesStudentsWith(Session other){
        if(this.sessionType == other.sessionType){
            if(this.sessionType == SessionType.THEORETICAL){

                for(Cohort c : other.cohorts) {
                    if(this.cohorts.contains(c)) return true;
                }

                return false;
            }else{
                return this.group == other.group;
            }
        }else{
            if(this.sessionType == SessionType.THEORETICAL){
                return this.cohorts.contains(other.group.cohort);
            }else{
                return other.cohorts.contains(this.group.cohort);
            }
        }
    }


    @Override
    public String toString() {
        StringBuilder details = new StringBuilder(
                sessionType == SessionType.THEORETICAL
                        ? "Theoretical session\n"
                        : "Practical session\n");

        details.append("Subject: ")
               .append(subject.name.replace('_', ' '))
               .append('\n')
               .append("Teacher: ")
               .append(teacher == null ? "not assigned" : teacher.name)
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
