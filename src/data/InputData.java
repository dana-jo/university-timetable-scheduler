package data;

import java.util.ArrayList;
import java.util.List;

/** Input format shared by the UI and DataLoader. Field names match the JSON contract. */
public class InputData {
    public List<SubjectData> subjects = new ArrayList<>();
    public List<CohortData> cohorts = new ArrayList<>();
    public List<TeacherData> teachers = new ArrayList<>();
    public List<RoomData> rooms = new ArrayList<>();

    public static class SubjectData {
        public String name;
        public int theoryHours;
        public int practicalHours;
    }

    public static class CohortData {
        public String specialization;
        public int year;
        public int groups;
        public List<String> subjects = new ArrayList<>();
    }

    public static class TeacherData {
        public String name;
        public String type;
        public List<String> subjects = new ArrayList<>();
        public List<AvailabilityData> available = new ArrayList<>();
    }

    public static class RoomData {
        public String name;
        public String type;
        public List<AvailabilityData> available = new ArrayList<>();
    }

    public static class AvailabilityData {
        public String day;
        public String from;
        public String to;

        public AvailabilityData() {
        }

        public AvailabilityData(String day, String from, String to) {
            this.day = day;
            this.from = from;
            this.to = to;
        }
    }
}
