import model.*;
import state.*;
import search.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main{
    public static void main(String[] args){

        // Subjects:
        Subject search = new Subject("Search", 2, 2);

        // Cohorts:
        Cohort ai = new Cohort(4, Specialization.AI, 2);
        Cohort se = new Cohort(4, Specialization.SE, 1);
        ai.addSubject(search);
        se.addSubject(search);
        List<Cohort> cohorts = List.of(ai, se);

        // Teachers:
        Teacher doctor = new Teacher("Dr. Alex", SessionType.THEORETICAL, List.of(search));
        Teacher engineer = new Teacher("Eng. Jordan", SessionType.PRACTICAL, List.of(search));
        markTeacherFreeAllWeek(doctor);
        markTeacherFreeAllWeek(engineer);
        List<Teacher> teachers = List.of(doctor, engineer);

        // Rooms:
        Room hall = new Room("Hall 1", RoomType.HALL);
        Room lab = new Room("Lab 1", RoomType.LAB);
        markRoomFreeAllWeek(hall);
        markRoomFreeAllWeek(lab);
        List<Room> rooms = List.of(hall, lab);

        List<Session> sessions = generateSessions(cohorts);

        checkEverySessionHasATeacher(sessions, teachers);

        for (Session session : sessions) {
            System.out.println(session);
            System.out.println();
        }

        DFS dfs = new DFS(sessions, teachers, rooms);

        Schedule schedule = dfs.search();

        System.out.println(schedule);
        System.out.println("Number of generated schedules: " + dfs.num_of_generated_schedules);
        System.out.println("Execution time: " + (dfs.endTime - dfs.startTime)/1000000.0 + " ms");
        System.out.println("Maximum memory used: " + dfs.maxMemory / (1024 * 1024) + " MB");
    }


    private static List<Session> generateSessions(List<Cohort> cohorts) {
        Map<Subject, Session> theoreticalSessions = new LinkedHashMap<>();
        List<Session> practicalSessions = new ArrayList<>();

        // Theoretical Sessions:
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

        // Practical Sessions:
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

        return sessions;
    }

    private static void checkEverySessionHasATeacher(List<Session> sessions, List<Teacher> teachers) {
        for (Session session : sessions) {
            boolean hasTeacher = false;
            for (Teacher teacher : teachers) {
                if (teacher.canGiveThisSession(session)) {
                    hasTeacher = true;
                    break;
                }
            }
            if (!hasTeacher) {
                throw new RuntimeException("No teacher available for session: " + session);
            }
        }
    }

    private static void markTeacherFreeAllWeek(Teacher teacher) {
        for (int day = 0; day < 5; day++) {
            teacher.markAvailable(day, 0, 9);
        }
    }

    private static void markRoomFreeAllWeek(Room room) {
        for (int day = 0; day < 5; day++) {
            room.markAvailable(day, 0, 9);
        }
    }
}
