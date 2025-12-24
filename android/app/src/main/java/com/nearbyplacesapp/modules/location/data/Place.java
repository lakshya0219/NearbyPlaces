// android/app/src/main/java/com/nearbyplaces/modules/location/data/Place.java
package com.nearbyplacesapp.modules.location.data;

public class Place {
    private String id;
    private String name;
    private double latitude;
    private double longitude;
    private String type;
    private double distance;

    public Place(String id, String name, double latitude, double longitude, String type) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type;
        this.distance = 0.0;
    }

    // Getters and setters
    public String getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getType() { return type; }
    public double getDistance() { return distance; }
    
    public void setDistance(double distance) { this.distance = distance; }
    
    public String toJson() {
        return String.format(
            "{\"id\":\"%s\",\"name\":\"%s\",\"latitude\":%f,\"longitude\":%f,\"type\":\"%s\",\"distance\":%f}",
            id, name, latitude, longitude, type, distance
        );
    }
}