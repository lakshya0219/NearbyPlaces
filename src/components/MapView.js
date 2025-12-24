import React, {forwardRef, useImperativeHandle} from 'react';
import {View, StyleSheet, TouchableOpacity, Text, Platform} from 'react-native';
import MapView, {Marker, Circle} from 'react-native-maps';
import PlaceMarker from './PlaceMarker';

const MapViewComponent = forwardRef((props, ref) => {
  const {location, places, onMarkerPress, onRefresh} = props;
  let mapRef = null;

  useImperativeHandle(ref, () => ({
    animateToRegion: region => {
      if (mapRef) {
        mapRef.animateToRegion(region, 1000);
      }
    },
  }));

  const getMarkerIcon = type => {
    const icons = {
      park: '🌳',
      cafe: '☕',
      library: '📚',
      mall: '🏬',
      restaurant: '🍴',
      gym: '💪',
      pharmacy: '💊',
      supermarket: '🛒',
    };
    return icons[type] || '📍';
  };

  const handleRefresh = () => {
    if (onRefresh) {
      onRefresh();
    }
  };

  return (
    <View style={styles.container}>
      <MapView
        provider="openstreetmap"
        ref={ref => (mapRef = ref)}
        style={styles.map}
        initialRegion={{
          latitude: 40.7829,
          longitude: -73.9654,
          latitudeDelta: 0.05,
          longitudeDelta: 0.05,
        }}
        showsUserLocation={true}
        showsMyLocationButton={true}
        showsCompass={true}
        zoomControlEnabled={true}
        zoomEnabled={true}
        rotateEnabled={true}>
        {location && (
          <Circle
            center={{
              latitude: location.latitude,
              longitude: location.longitude,
            }}
            radius={2000}
            strokeWidth={1}
            strokeColor="#1a73e8"
            fillColor="rgba(26, 115, 232, 0.1)"
          />
        )}

        {location && (
          <Marker
            coordinate={{
              latitude: location.latitude,
              longitude: location.longitude,
            }}
            title="Your Location"
            pinColor="#1a73e8"
          />
        )}

        {places.map(place => (
          <PlaceMarker
            key={place.id}
            place={place}
            onPress={() => onMarkerPress(place)}
            icon={getMarkerIcon(place.type)}
          />
        ))}
      </MapView>

      <TouchableOpacity style={styles.refreshButton} onPress={handleRefresh}>
        <Text style={styles.refreshText}>🔄 Refresh</Text>
      </TouchableOpacity>
    </View>
  );
});

const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
  map: {
    flex: 1,
  },
  refreshButton: {
    position: 'absolute',
    top: 16,
    right: 16,
    backgroundColor: '#fff',
    paddingHorizontal: 16,
    paddingVertical: 10,
    borderRadius: 20,
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.25,
    shadowRadius: 3.84,
    elevation: 5,
  },
  refreshText: {
    fontSize: 14,
    fontWeight: '600',
    color: '#333',
  },
});

export default MapViewComponent;
