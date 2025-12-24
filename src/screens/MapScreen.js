import React, {useState, useEffect, useRef} from 'react';
import {
  View,
  Text,
  StyleSheet,
  Alert,
  PermissionsAndroid,
  Platform,
} from 'react-native';
import {NativeModules, NativeEventEmitter} from 'react-native';
import MapViewComponent from '../components/MapView';

const {LocationModule} = NativeModules;
const locationEventEmitter = new NativeEventEmitter(LocationModule);

const MapScreen = () => {
  const [location, setLocation] = useState(null);
  const [places, setPlaces] = useState([]);
  const [selectedPlace, setSelectedPlace] = useState(null);
  const [error, setError] = useState(null);
  const mapRef = useRef(null);

  useEffect(() => {
    checkAndRequestPermissions();
    const locationSubscription = locationEventEmitter.addListener(
      'onLocationUpdate',
      handleLocationUpdate,
    );

    const placesSubscription = locationEventEmitter.addListener(
      'onPlacesUpdate',
      handlePlacesUpdate,
    );

    const errorSubscription = locationEventEmitter.addListener(
      'onLocationError',
      handleLocationError,
    );

    return () => {
      locationSubscription.remove();
      placesSubscription.remove();
      errorSubscription.remove();
    };
  }, []);

  const checkAndRequestPermissions = async () => {
    try {
      if (Platform.OS === 'android') {
        const hasPermission = await LocationModule.checkLocationPermission();

        if (!hasPermission) {
          const granted = await PermissionsAndroid.request(
            PermissionsAndroid.PERMISSIONS.ACCESS_FINE_LOCATION,
            {
              title: 'Location Permission',
              message: 'This app needs access to your location',
              buttonNeutral: 'Ask Me Later',
              buttonNegative: 'Cancel',
              buttonPositive: 'OK',
            },
          );

          if (granted === PermissionsAndroid.RESULTS.GRANTED) {
            startLocationUpdates();
          } else {
            setError('Location permission denied');
          }
        } else {
          startLocationUpdates();
        }
      } else {
        startLocationUpdates();
      }
    } catch (err) {
      console.error('Permission error:', err);
      setError('Failed to get location permission');
    }
  };

  const startLocationUpdates = () => {
    LocationModule.startLocationUpdates();
  };

  const handleLocationUpdate = locationJson => {
    try {
      const locationData = JSON.parse(locationJson);
      setLocation(locationData);
      setError(null);

      if (mapRef.current && locationData) {
        mapRef.current.animateToRegion({
          latitude: locationData.latitude,
          longitude: locationData.longitude,
          latitudeDelta: 0.01,
          longitudeDelta: 0.01,
        });
      }
    } catch (err) {
      console.error('Error parsing location:', err);
    }
  };

  const handlePlacesUpdate = placesJson => {
    try {
      const placesData = JSON.parse(placesJson);
      setPlaces(placesData);
    } catch (err) {
      console.error('Error parsing places:', err);
    }
  };

  const handleLocationError = errorMessage => {
    setError(errorMessage);
    Alert.alert('Location Error', errorMessage);
  };

  const handleMarkerPress = place => {
    setSelectedPlace(place);

    if (mapRef.current) {
      mapRef.current.animateToRegion({
        latitude: place.latitude,
        longitude: place.longitude,
        latitudeDelta: 0.002,
        longitudeDelta: 0.002,
      });
    }
  };

  const handleRefresh = () => {
    setError(null);
    LocationModule.getCurrentLocation()
      .then(() => {
        console.log('Location refresh started');
      })
      .catch(err => {
        setError(err.message);
      });
  };

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.title}>Nearby Places</Text>
        {selectedPlace && (
          <View style={styles.placeInfo}>
            <Text style={styles.placeName}>{selectedPlace.name}</Text>
            <Text style={styles.placeDistance}>
              {selectedPlace.distance.toFixed(0)} meters away
            </Text>
          </View>
        )}
      </View>

      {error && (
        <View style={styles.errorContainer}>
          <Text style={styles.errorText}>{error}</Text>
        </View>
      )}

      <MapViewComponent
        ref={mapRef}
        location={location}
        places={places}
        onMarkerPress={handleMarkerPress}
        onRefresh={handleRefresh}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
  header: {
    padding: 16,
    backgroundColor: '#fff',
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
  },
  placeInfo: {
    marginTop: 8,
    padding: 12,
    backgroundColor: '#f8f9fa',
    borderRadius: 8,
  },
  placeName: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
  },
  placeDistance: {
    fontSize: 14,
    color: '#666',
    marginTop: 4,
  },
  errorContainer: {
    backgroundColor: '#ffebee',
    padding: 12,
    marginHorizontal: 16,
    marginTop: 8,
    borderRadius: 8,
  },
  errorText: {
    color: '#d32f2f',
    fontSize: 14,
  },
});

export default MapScreen;
