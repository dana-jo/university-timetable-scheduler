package state;

import java.util.ArrayList;
import java.util.List;

import model.*;

public class Schedule {

    List<Placement> placements;

    public Schedule(){
        this.placements = new ArrayList<>();
    }
    
    public boolean canAdd(Placement newPlacement){
        if(!newPlacement.isValid()) return false;

        for(Placement p : placements){
            if(p.clashesWith(newPlacement)) return false;
        }
        
        return true;
    }

    public Schedule withAdded(Placement newPlacement){
        Schedule newSchedule = new Schedule();
        newSchedule.placements.addAll(this.placements);
        newSchedule.placements.add(newPlacement);
        return newSchedule;
    }

    public int size(){
        return this.placements.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for(Placement p : placements){
            sb.append(p.session.subject.name)
              .append(" (")
              .append(p.session.sessionType)
              .append(") - ")
              .append(p.teacher.name)
              .append(" - ")
              .append(p.room.name)
              .append(" - ")
              .append(p.getDayName())
              .append(" - ")
              .append(p.startSlot)
              .append(" to ")
              .append(p.startSlot + p.session.duration)
              .append("\n");
        }
        return sb.toString();
    }
}
