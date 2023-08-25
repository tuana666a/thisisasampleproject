package vn.parkngo.cloud.backend.utils;

import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

public class GeoJsonUtils {
    public static GeoJsonPoint createPoint(double lat, double lng) {
        return new GeoJsonPoint(new Point(lng, lat));
    }

    public static double distance(double lat1, double lat2, double lng1, double lng2) {

        // The math module contains a function
        // named toRadians which converts from
        // degrees to radians.
        lng1 = Math.toRadians(lng1);
        lng2 = Math.toRadians(lng2);
        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        // Haversine formula
        double d_lng = lng2 - lng1;
        double d_lat = lat2 - lat1;
        double a = Math.pow(Math.sin(d_lat / 2), 2) + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(d_lng / 2), 2);
        double c = 2 * Math.asin(Math.sqrt(a));

        // Radius of earth in kilometers. Use 3956
        // for miles
        double r = 6371_000;

        // calculate the result
        return (c * r);
    }
}
