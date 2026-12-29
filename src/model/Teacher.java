package model;

import java.util.List;

public class Teacher {
    public String name;
    public SessionType sessionType;
    public List<Subject> subjects;
    public boolean[][] available = new boolean[5][9];


    public boolean isAvailableFor(int day, int startTime, int duration){

        if(startTime + duration > 9) return false;
        
        for(int i=startTime; i<startTime + duration; i++){
            if(!available[day][i]) return false;
        }

        return true;
    }

    public boolean canGiveThisSession(Session session){
        return session.sessionType == sessionType && subjects.contains(session.subject);
    }

    public Teacher(String name, SessionType sessionType, List<Subject> subjects, boolean[][] available){
        this.name = name;
        this.sessionType = sessionType;
        this.subjects = subjects;
        this.available = available;
    }

    public void markAvailable(int day, int startSlot, int endSlot) {
        if (day < 0 || day >= available.length) return;
        if(startSlot < 0 || endSlot > available[day].length || startSlot > endSlot) return;

        for (int slot = startSlot; slot < endSlot; slot++) {
            available[day][slot] = true;
        }
    }

    
}
