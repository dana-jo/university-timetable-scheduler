package model;

public class Group {
    public int num;
    public Cohort cohort;

    public Group(int num, Cohort cohort) {
        this.num = num;
        this.cohort = cohort;
    }

    @Override
    public String toString() {
        if (cohort == null) {
            return "Group " + num;
        }

        return "Year " + cohort.year + " " + cohort.specialization +
               ", Group " + num;
    }
}
