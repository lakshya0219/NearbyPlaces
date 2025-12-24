// android/app/src/main/java/com/nearbyplaces/modules/location/data/PlacesRepository.java
package com.nearbyplacesapp.modules.location.data;

import android.location.Location;
import java.util.ArrayList;
import java.util.List;

public class PlacesRepository {
    
    public interface PlacesCallback {
        void onSuccess(List<Place> places);
        void onError(String error);
    }
    
    private static PlacesRepository instance;
    private List<Place> mockPlaces;
    
    private PlacesRepository() {
        initializeMockPlaces();
    }
    
    public static synchronized PlacesRepository getInstance() {
        if (instance == null) {
            instance = new PlacesRepository();
        }
        return instance;
    }
    
    private void initializeMockPlaces() {
        mockPlaces = new ArrayList<>();
        // Add mock places around a central point
        mockPlaces.add(new Place("1", "Central Park", 40.785091, -73.968285, "park"));
        mockPlaces.add(new Place("2", "Coffee Shop", 40.781321, -73.966123, "cafe"));
        mockPlaces.add(new Place("3", "Public Library", 40.782941, -73.965363, "library"));
        mockPlaces.add(new Place("4", "Shopping Mall", 40.784512, -73.969874, "mall"));
        mockPlaces.add(new Place("5", "Restaurant", 40.780945, -73.967452, "restaurant"));
        mockPlaces.add(new Place("6", "Gym", 40.783234, -73.970123, "gym"));
        mockPlaces.add(new Place("7", "Pharmacy", 40.781876, -73.964567, "pharmacy"));
        mockPlaces.add(new Place("8", "Supermarket", 40.779832, -73.968912, "supermarket"));
    }
    
    public void getNearbyPlaces(double latitude, double longitude, PlacesCallback callback) {
        // Simulate network delay
        new Thread(() -> {
            try {
                Thread.sleep(1000); // Simulate API call delay
                
                List<Place> nearbyPlaces = new ArrayList<>();
                Location userLocation = new Location("user");
                userLocation.setLatitude(latitude);
                userLocation.setLongitude(longitude);
                
                for (Place place : mockPlaces) {
                    Location placeLocation = new Location("place");
                    placeLocation.setLatitude(place.getLatitude());
                    placeLocation.setLongitude(place.getLongitude());
                    
                    float distance = userLocation.distanceTo(placeLocation);
                    place.setDistance(distance);
                    
                    // Filter places within 2km radius
                    if (distance <= 2000) {
                        nearbyPlaces.add(place);
                    }
                }
                
                callback.onSuccess(nearbyPlaces);
                
            } catch (Exception e) {
                callback.onError("Failed to fetch places: " + e.getMessage());
            }
        }).start();
    }
}