package model;

public class Subject {
    public String name;
    public int num_of_hours_theoretical;
    public int num_of_hours_practical;

    public Subject() {
    }

    public Subject(String name, int num_of_hours_theoretical, int num_of_hours_practical) {
        this.name = name;
        this.num_of_hours_theoretical = num_of_hours_theoretical;
        this.num_of_hours_practical = num_of_hours_practical;
    }

    public String getName() {
        return name;
    }

    // public void setName(String name) {
    //     this.name = name;
    // }

    public int getNum_of_hours_theoretical() {
        return num_of_hours_theoretical;
    }

    // public void setNum_of_hours_theoretical(int num_of_hours_theoretical) {
    //     this.num_of_hours_theoretical = num_of_hours_theoretical;
    // }

    public int getNum_of_hours_practical() {
        return num_of_hours_practical;
    }

    // public void setNum_of_hours_practical(int num_of_hours_practical) {
    //     this.num_of_hours_practical = num_of_hours_practical;
    // }


    @Override
    public String toString() {
        return name.replace('_', ' ') +
               " (" + num_of_hours_theoretical + " theoretical, " +
               num_of_hours_practical + " practical hours)";
    }
}