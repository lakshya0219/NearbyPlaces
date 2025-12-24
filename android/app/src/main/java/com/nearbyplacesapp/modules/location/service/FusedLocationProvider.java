package com.nearbyplacesapp.modules.location.service;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

public class FusedLocationProvider {
    
    public interface LocationCallbackListener {
        void onLocationReceived(double latitude, double longitude);
        void onLocationError(String error);
    }
    
    private FusedLocationProviderClient fusedLocationClient;
    private Context context;
    private Activity activity;
    private LocationCallbackListener locationCallbackListener;
    private LocationCallback gmsLocationCallback;
    
    public FusedLocationProvider(Context context, Activity activity) {
        this.context = context;
        this.activity = activity;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }
    
    public void getCurrentLocation(LocationCallbackListener callback) {
        this.locationCallbackListener = callback;
        
        // Check permissions
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            if (locationCallbackListener != null) {
                locationCallbackListener.onLocationError("Location permission not granted");
            }
            return;
        }
        
        fusedLocationClient.getLastLocation()
            .addOnSuccessListener(activity, new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location location) {
                    if (location != null && locationCallbackListener != null) {
                        locationCallbackListener.onLocationReceived(
                            location.getLatitude(), 
                            location.getLongitude()
                        );
                    } else {
                        // If last location is null, request location updates
                        requestLocationUpdates();
                    }
                }
            })
            .addOnFailureListener(e -> {
                if (locationCallbackListener != null) {
                    locationCallbackListener.onLocationError("Failed to get location: " + e.getMessage());
                }
            });
    }
    
    private void requestLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create()
            .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
            .setInterval(10000)
            .setFastestInterval(5000);
        
        gmsLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null || locationCallbackListener == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    locationCallbackListener.onLocationReceived(
                        location.getLatitude(),
                        location.getLongitude()
                    );
                    stopLocationUpdates();
                    break;
                }
            }
        };
        
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(
                locationRequest, 
                gmsLocationCallback, 
                null
            );
        }
    }
    
    private void stopLocationUpdates() {
        if (gmsLocationCallback != null) {
            fusedLocationClient.removeLocationUpdates(gmsLocationCallback);
        }
    }
    
    public boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(
            context, 
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }
    
    public void requestLocationPermission() {
        ActivityCompat.requestPermissions(
            activity,
            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
            1001
        );
    }
}