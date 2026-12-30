import model.*;
import state.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main{
    public static void main(String[] args){

        List<Cohort> cohorts = new ArrayList<>();
        // List<Subject> subjects = new ArrayList<>();

        
        Cohort AICohort = new Cohort(4, Specialization.AI,4);
        Cohort SECohort = new Cohort(4, Specialization.SE, 5);

        Subject s1 = new Subject("Searching_Algorithms", 3 ,2);
        Subject s2 = new Subject("Neural_Networks", 2 ,2);
        Subject s3 = new Subject("Operating_Systems", 2 ,3);


        
        AICohort.addSubject(s1);
        AICohort.addSubject(s2);

        SECohort.addSubject(s1);
        SECohort.addSubject(s3);

        cohorts.add(SECohort);
        cohorts.add(AICohort);

        Teacher theoreticalTeacher = new Teacher(
                "Dr. Alex",
                SessionType.THEORETICAL,
                List.of(s1, s2, s3));
        Teacher practicalTeacher = new Teacher(
                "Eng. Jordan",
                SessionType.PRACTICAL,
                List.of(s1, s2, s3));

        Teacher practicalTeacher2 = new Teacher(
                "Eng. Adam",
                SessionType.PRACTICAL,
                List.of(s1, s2, s3));

        markTeacherFreeAllWeek(theoreticalTeacher);
        markTeacherFreeAllWeek(practicalTeacher);
        markTeacherFreeAllWeek(practicalTeacher2);


        List<Teacher> teachers = List.of(theoreticalTeacher, practicalTeacher, practicalTeacher2);

        Map<Subject, Session> theoreticalSessions = new HashMap<>();
        List<Session> practicalSessions = new ArrayList<>();

        for(Cohort c : cohorts){
            for(Subject s : c.subjects){
                if(!theoreticalSessions.containsKey(s)){
                    theoreticalSessions.put(s, new Session(s, SessionType.THEORETICAL, s.num_of_hours_theoretical));
                }

                // or we can use this function
                // theoreticalSessions.computeIfAbsent(s, k -> new Session(s, SessionType.THEORETICAL, s.num_of_hours_theoretical));

                theoreticalSessions.get(s).addCohortToTheoreticalSession(c);

            }
        }

        // for (Cohort c : cohorts) {
        //     System.out.println(c);
        // }

        for(Cohort c : cohorts){
            for(int i=1; i<=c.num_of_groups; i++){
                Group g = new Group(i, c);
                
                for(Subject s : c.subjects){
                    practicalSessions.add(new Session(s, SessionType.PRACTICAL, g, s.num_of_hours_practical));
                }
            }            
        }
        

        List<Session> sessions = new ArrayList<>();
        sessions.addAll(theoreticalSessions.values());
        sessions.addAll(practicalSessions);

        Map<Subject, Integer> teacherTurn = new LinkedHashMap<>();
        for (Session session : sessions) {
            List<Teacher> matches = new ArrayList<>();
            for (Teacher teacher : teachers) {
                if (teacher.canGiveThisSession(session)) {
                    matches.add(teacher);
                }
            }

            if (matches.isEmpty()) {
                throw new IllegalStateException(
                        "No teacher can give " + session.sessionType + " session for "
                                + session.subject.name);
            }

            int turn = teacherTurn.getOrDefault(session.subject, 0);
            session.teacher = matches.get(turn % matches.size());
            teacherTurn.put(session.subject, turn + 1);
        }

        for (Session session : sessions) {
            System.out.println(session);
            System.out.println();
        }

        // ////////////////////////////////////////////////////////

        Session searchingLecture =
                new Session(s1, SessionType.THEORETICAL, 1);
        searchingLecture.addCohortToTheoreticalSession(SECohort);
        searchingLecture.addCohortToTheoreticalSession(AICohort);

        Session neuralLecture =
                new Session(s2, SessionType.THEORETICAL, 1);
        neuralLecture.addCohortToTheoreticalSession(AICohort);

        Session osLecture =
                new Session(s3, SessionType.THEORETICAL, 1);
        osLecture.addCohortToTheoreticalSession(SECohort);

        Group aiGroup1 = new Group(1, AICohort);
        Group seGroup1 = new Group(1, SECohort);

        Session seGroup1Practical =
                new Session(s1, SessionType.PRACTICAL, seGroup1, 1);
        Session searchingAiGroup1Practical =
                new Session(s1, SessionType.PRACTICAL, aiGroup1, 1);
        Session neuralAiGroup1Practical =
                new Session(s2, SessionType.PRACTICAL, aiGroup1, 1);
        Session searchingSeGroup1Practical =
                new Session(s1, SessionType.PRACTICAL, seGroup1, 1);

        System.out.println(searchingAiGroup1Practical.sharesStudentsWith(searchingSeGroup1Practical));

        searchingLecture.teacher = theoreticalTeacher;
        Placement simplePlacement = new Placement(searchingLecture, 0, 0, new Room("Room 101", RoomType.HALL));
        System.out.println(simplePlacement);

        Schedule schedule1 = new Schedule();
        Schedule schedule2 = null;
        
        schedule2 = schedule1.withAdded(simplePlacement);
        
        System.out.println("Schedule size: " + schedule1.size());
        System.out.println("Schedule size: " + schedule2.size());
    }


    private static void markTeacherFreeAllWeek(Teacher teacher) {
        for (int day = 0; day < 5; day++) {
            teacher.markAvailable(day, 0, 9);
        }
    }
}
