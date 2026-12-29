package model;

public class Room {
    public String name;
    public RoomType roomType;
    public boolean[][] available = new boolean[5][9];

    public Room(String name, RoomType roomType) {
        this.name = name;
        this.roomType = roomType;
    }

    public boolean isAvailableFor(int day, int startTime, int duration){
        if(day < 0 || day >= available.length) return false;
        if(startTime + duration > available[day].length) return false;
        
        for(int i=startTime; i<startTime + duration; i++){
            if(!available[day][i]) return false;
        }

        return true;
    }

    public boolean isSuitableFor(Session session) {
        if(session.sessionType == SessionType.PRACTICAL) return this.roomType == RoomType.LAB;
        else return this.roomType == RoomType.HALL; 
    }

    public void markAvailable(int day, int startSlot, int endSlot) {
        if (day < 0 || day >= available.length) return;
        if(startSlot < 0 || endSlot > available[day].length || startSlot > endSlot) return;

        for (int slot = startSlot; slot < endSlot; slot++) {
            available[day][slot] = true;
        }
    }

    @Override
    public String toString() {
        return "Room{" +
                "name='" + name + '\'' +
                ", roomType=" + roomType +
                '}';
    }
}
