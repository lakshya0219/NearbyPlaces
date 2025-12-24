import React from 'react';
import {Marker} from 'react-native-maps';
import {View, Text, StyleSheet} from 'react-native';

const PlaceMarker = ({place, onPress, icon}) => {
  const coordinate = {
    latitude: place.latitude,
    longitude: place.longitude,
  };

  const markerStyles = getMarkerStyles(place.type);

  return (
    <Marker
      coordinate={coordinate}
      title={place.name}
      description={`${place.distance.toFixed(0)} meters away`}
      onPress={onPress}>
      <View style={[styles.markerContainer, markerStyles.container]}>
        <Text style={[styles.markerIcon, markerStyles.icon]}>{icon}</Text>
        <View style={styles.tooltip}>
          <Text style={styles.tooltipText}>{place.name}</Text>
        </View>
      </View>
    </Marker>
  );
};

const getMarkerStyles = type => {
  const styles = {
    park: {
      container: {backgroundColor: '#4caf50'},
      icon: {color: '#fff'},
    },
    cafe: {
      container: {backgroundColor: '#795548'},
      icon: {color: '#fff'},
    },
    library: {
      container: {backgroundColor: '#2196f3'},
      icon: {color: '#fff'},
    },
    mall: {
      container: {backgroundColor: '#ff9800'},
      icon: {color: '#fff'},
    },
    restaurant: {
      container: {backgroundColor: '#f44336'},
      icon: {color: '#fff'},
    },
    gym: {
      container: {backgroundColor: '#9c27b0'},
      icon: {color: '#fff'},
    },
    pharmacy: {
      container: {backgroundColor: '#00bcd4'},
      icon: {color: '#fff'},
    },
    supermarket: {
      container: {backgroundColor: '#ffc107'},
      icon: {color: '#333'},
    },
  };

  return (
    styles[type] || {
      container: {backgroundColor: '#607d8b'},
      icon: {color: '#fff'},
    }
  );
};

const styles = StyleSheet.create({
  markerContainer: {
    width: 44,
    height: 44,
    borderRadius: 22,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 2,
    borderColor: '#fff',
    shadowColor: '#000',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.25,
    shadowRadius: 3.84,
    elevation: 5,
  },
  markerIcon: {
    fontSize: 24,
  },
  tooltip: {
    position: 'absolute',
    top: -30,
    backgroundColor: 'rgba(0, 0, 0, 0.8)',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 4,
    minWidth: 100,
  },
  tooltipText: {
    color: '#fff',
    fontSize: 12,
    fontWeight: '500',
    textAlign: 'center',
  },
});

export default PlaceMarker;
