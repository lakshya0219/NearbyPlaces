// android/app/src/main/java/com/nearbyplaces/modules/location/LocationModule.java
package com.nearbyplacesapp.modules.location;

import android.app.Activity;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.Observer;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;
import com.facebook.react.bridge.Promise;
import com.facebook.react.modules.core.DeviceEventManagerModule;
import com.nearbyplacesapp.modules.location.domain.LocationViewModel;

public class LocationModule extends ReactContextBaseJavaModule {
    
    private static final String MODULE_NAME = "LocationModule";
    private LocationViewModel locationViewModel;
    private ReactApplicationContext reactContext;
    
    public LocationModule(ReactApplicationContext reactContext) {
        super(reactContext);
        this.reactContext = reactContext;
        initializeViewModel();
    }
    
    @NonNull
    @Override
    public String getName() {
        return MODULE_NAME;
    }
    
    private void initializeViewModel() {
        locationViewModel = new LocationViewModel();
        Activity currentActivity = getCurrentActivity();
        
        if (currentActivity != null) {
            locationViewModel.initialize(reactContext, currentActivity);
            
            // Observe location data
            locationViewModel.getLocationData().observeForever(new Observer<String>() {
                @Override
                public void onChanged(String locationJson) {
                    sendEvent("onLocationUpdate", locationJson);
                }
            });
            
            // Observe places data
            locationViewModel.getPlacesData().observeForever(new Observer<String>() {
                @Override
                public void onChanged(String placesJson) {
                    sendEvent("onPlacesUpdate", placesJson);
                }
            });
            
            // Observe error data
            locationViewModel.getErrorData().observeForever(new Observer<String>() {
                @Override
                public void onChanged(String error) {
                    sendEvent("onLocationError", error);
                }
            });
        }
    }
    
    private void sendEvent(String eventName, String data) {
        reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter.class)
            .emit(eventName, data);
    }
    
    @ReactMethod
    public void getCurrentLocation(Promise promise) {
        try {
            if (locationViewModel.checkLocationPermission()) {
                locationViewModel.fetchCurrentLocation();
                promise.resolve(true);
            } else {
                promise.reject("PERMISSION_DENIED", "Location permission not granted");
            }
        } catch (Exception e) {
            promise.reject("LOCATION_ERROR", e.getMessage());
        }
    }
    
    @ReactMethod
    public void checkLocationPermission(Promise promise) {
        try {
            boolean hasPermission = locationViewModel.checkLocationPermission();
            promise.resolve(hasPermission);
        } catch (Exception e) {
            promise.reject("PERMISSION_ERROR", e.getMessage());
        }
    }
    
    @ReactMethod
    public void requestLocationPermission(Promise promise) {
        try {
            locationViewModel.requestLocationPermission();
            promise.resolve(true);
        } catch (Exception e) {
            promise.reject("PERMISSION_ERROR", e.getMessage());
        }
    }
    
    @ReactMethod
    public void startLocationUpdates() {
        if (locationViewModel.checkLocationPermission()) {
            locationViewModel.fetchCurrentLocation();
        }
    }
}