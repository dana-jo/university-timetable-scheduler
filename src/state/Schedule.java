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
}
