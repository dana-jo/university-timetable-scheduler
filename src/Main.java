import model.*;

import java.util.ArrayList;
import java.util.HashMap;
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

        for (Session session : sessions) {
            System.out.println(session);
            System.out.println();
        }

    }
}