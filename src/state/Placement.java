package state;
// import java.util.ArrayList;
// import java.util.List;

import model.*;

public class Placement {
    public Session session;
    public int day;
    public int startSlot;
    public Room room;
    public Teacher teacher;

    public Placement(Session session, int day, int startSlot, Room room, Teacher teacher) {
        this.session = session;
        this.day = day;
        this.startSlot = startSlot;
        this.room = room;
        this.teacher = teacher;
    }

    public boolean overlapsInTime(Placement other){
        if(this.day != other.day) return false;

        int st1 = this.startSlot, st2 = other.startSlot;
        int end1 = this.startSlot + this.session.duration, end2 = other.startSlot + other.session.duration;
        
        return st1 < end2 && st2 < end1;

        // List<Integer> slots = new ArrayList<>();
        // for(int i=0; i < this.session.duration; i++) slots.add(this.startSlot + i);

        // for(int i=0; i < other.session.duration; i++) {
        //     if(slots.contains(other.startSlot + i)) return true;
        // }

        // return false;
    }

    public boolean isValid(){
        if(!this.room.isSuitableFor(this.session)) return false;
        if(!this.room.isAvailableFor(this.day, this.startSlot, this.session.duration)) return false;
        if(!this.teacher.isAvailableFor(this.day, this.startSlot, this.session.duration)) return false;
        if(!this.teacher.canGiveThisSession(this.session)) return false;
        return true;
    }

    public boolean clashesWith(Placement other){
        if(this.overlapsInTime(other)){
            if(this.teacher == other.teacher) return true;
            if(this.room == other.room) return true;
            if(this.session.sharesStudentsWith(other.session))return true;
        }
        return false;
    }

    public String getDayName() {
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};
        if (day < 0 || day >= days.length) {
            return "Unknown";
        }
        return days[day];
    }

    public String getStartTime() {
        int totalMinutes = (8 * 60) + 30 + (startSlot * 60);
        int hour = totalMinutes / 60;
        int minute = totalMinutes % 60;
        return String.format("%02d:%02d", hour, minute);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder()
                .append(session.subject.name)
                .append(" | ").append(session.sessionType)
                .append(" | ").append(teacher.name);

        if (session.group != null) {
            result.append(" | Group: ").append(session.group);
        }
        if (session.cohorts != null && !session.cohorts.isEmpty()) {
            result.append(" | Cohorts: ").append(session.cohorts);
        }

        return result.append(" | ").append(getDayName())
                .append(" | Start slot: ").append(startSlot).append(" (").append(getStartTime()).append(')')
                .append(" | Room: ").append(room)
                .toString();
    }



}
