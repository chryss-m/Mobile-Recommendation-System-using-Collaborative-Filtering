package com.chrysoula.front_thesis;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

//class for retrieving the user's last location
public class LocationHelper {
    public interface Callback {
        void onResult(double lat, double lon);
    }

    public static final int REQ_LOCATION = 1011;

    public static void getLastKnown(Activity a, Callback cb) {

        //check location permissions
        boolean fine = ActivityCompat.checkSelfPermission(a, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ActivityCompat.checkSelfPermission(a, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!fine && !coarse) {

            //if no location permission->request
            ActivityCompat.requestPermissions(a,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQ_LOCATION);

            //default location -> athens center
            cb.onResult(37.98, 23.73);
            return;
        }

        //now we have location permission -> try to get the last known location
        FusedLocationProviderClient fused = LocationServices.getFusedLocationProviderClient(a);
        fused.getLastLocation().addOnSuccessListener(loc -> {

            if (loc != null) {
                cb.onResult(loc.getLatitude(), loc.getLongitude());
            }
            else {
                cb.onResult(37.98, 23.73);
            }
        }).addOnFailureListener(e -> cb.onResult(37.98, 23.73));
    }
}
