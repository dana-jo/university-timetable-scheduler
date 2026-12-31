package search;

import java.util.List;

import model.*;
import state.*;

public class DFS {

    public int num_of_generated_schedules = 0;
    public long maxMemory = 0;
    public long startTime = 0;
    public long endTime = 0;

    List<Session> sessions;
    List<Teacher> teachers;
    List<Room> rooms;

    public DFS(List<Session> sessions, List<Teacher> teachers, List<Room> rooms) {
        this.sessions = sessions;
        this.teachers = teachers;
        this.rooms = rooms;
    }

    public Schedule search() {
        num_of_generated_schedules = 0; // Reset the counter
        maxMemory = 0;
        startTime = System.nanoTime();

        Schedule initialSchedule = new Schedule();
        Schedule result = search(initialSchedule);

        endTime = System.nanoTime();
        return result;
    }

    public Schedule search(Schedule currentSchedule) {
        if(currentSchedule.size() == sessions.size()) {
            return currentSchedule; // Found a valid schedule
        }

        Runtime runtime = Runtime.getRuntime();
        maxMemory = Math.max(maxMemory, runtime.totalMemory() - runtime.freeMemory());
        Session nextSession = sessions.get(currentSchedule.size());

        for(Teacher teacher : teachers) {
            for(Room room : rooms) {
                for(int day = 0; day < 5; day++){
                    for(int startSlot = 0; startSlot < 9; startSlot++){
                        Placement placement = new Placement(nextSession, day, startSlot, room, teacher);
                        if(currentSchedule.canAdd(placement)) {
                            num_of_generated_schedules++;
                            Schedule newSchedule = currentSchedule.withAdded(placement);
                            Schedule result = search(newSchedule);
                            if(result != null) {
                                return result; // Found a valid schedule
                            }
                        }
                    }
                }
            }
        }
        return null; // No valid schedule found
    }
}