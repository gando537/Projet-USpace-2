package uspace.application.cruise.planet.dtos;

public class ExcursionDto {
    public String name;
    public String description;
    public String startDateTime; // ISO
    public Integer duration;         // heures
    public Integer capacity;         // places

    public ExcursionDto() {}

    public ExcursionDto(String name, String description, String startDateTime, Integer duration, Integer capacity) {
        this.name = name;
        this.description = description;
        this.startDateTime = startDateTime;
        this.duration = duration;
        this.capacity = capacity;
    }
}
