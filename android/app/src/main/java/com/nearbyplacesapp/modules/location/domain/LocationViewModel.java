
package com.nearbyplacesapp.modules.location.domain;

import android.app.Activity;
import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.nearbyplacesapp.modules.location.data.Place;
import com.nearbyplacesapp.modules.location.data.PlacesRepository;
import com.nearbyplacesapp.modules.location.service.FusedLocationProvider;
import java.util.List;

public class LocationViewModel extends ViewModel {
    
    private MutableLiveData<String> locationData = new MutableLiveData<>();
    private MutableLiveData<String> placesData = new MutableLiveData<>();
    private MutableLiveData<String> errorData = new MutableLiveData<>();
    
    private FusedLocationProvider locationProvider;
    private PlacesRepository placesRepository;
    
    public void initialize(Context context, Activity activity) {
        locationProvider = new FusedLocationProvider(context, activity);
        placesRepository = PlacesRepository.getInstance();
    }
    
    public void fetchCurrentLocation() {
        if (locationProvider == null) {
            errorData.postValue("Location provider not initialized");
            return;
        }
        
        if (!locationProvider.checkLocationPermission()) {
            errorData.postValue("Location permission required");
            return;
        }
        
        locationProvider.getCurrentLocation(
            new FusedLocationProvider.LocationCallbackListener() {
                @Override
                public void onLocationReceived(double latitude, double longitude) {
                    String locationJson = String.format(
                        "{\"latitude\":%f,\"longitude\":%f}",
                        latitude, longitude
                    );
                    locationData.postValue(locationJson);
                    
                    // Fetch nearby places after getting location
                    fetchNearbyPlaces(latitude, longitude);
                }
                
                @Override
                public void onLocationError(String error) {
                    errorData.postValue("Location error: " + error);
                }
            }
        );
    }
    
    private void fetchNearbyPlaces(double latitude, double longitude) {
        placesRepository.getNearbyPlaces(latitude, longitude,
            new PlacesRepository.PlacesCallback() {
                @Override
                public void onSuccess(List<Place> places) {
                    StringBuilder jsonBuilder = new StringBuilder();
                    jsonBuilder.append("[");
                    
                    for (int i = 0; i < places.size(); i++) {
                        jsonBuilder.append(places.get(i).toJson());
                        if (i < places.size() - 1) {
                            jsonBuilder.append(",");
                        }
                    }
                    
                    jsonBuilder.append("]");
                    placesData.postValue(jsonBuilder.toString());
                }
                
                @Override
                public void onError(String error) {
                    errorData.postValue("Places error: " + error);
                }
            }
        );
    }
    
    public LiveData<String> getLocationData() {
        return locationData;
    }
    
    public LiveData<String> getPlacesData() {
        return placesData;
    }
    
    public LiveData<String> getErrorData() {
        return errorData;
    }
    
    public boolean checkLocationPermission() {
        return locationProvider != null && locationProvider.checkLocationPermission();
    }
    
    public void requestLocationPermission() {
        if (locationProvider != null) {
            locationProvider.requestLocationPermission();
        }
    }
}