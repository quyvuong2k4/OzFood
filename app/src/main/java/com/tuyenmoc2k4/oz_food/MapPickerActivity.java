package com.tuyenmoc2k4.oz_food;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapPickerActivity extends AppCompatActivity implements OnMapReadyCallback {
    public static final String EXTRA_LAT = "extra_lat";
    public static final String EXTRA_LNG = "extra_lng";
    public static final String EXTRA_ADDRESS = "extra_address";
    private static final int REQ_LOCATION = 4021;

    private GoogleMap mMap;
    private Marker currentMarker;
    private FusedLocationProviderClient fused;
    private TextView tvAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);

        tvAddress = findViewById(R.id.tvPickedAddress);
        MaterialButton btnConfirm = findViewById(R.id.btnConfirmLocation);
        ImageView ivMyLocation = findViewById(R.id.ivMyLocation);

        fused = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        btnConfirm.setOnClickListener(v -> {
            if (currentMarker == null) {
                Toast.makeText(this, "Vui lòng chọn vị trí trên bản đồ", Toast.LENGTH_SHORT).show();
                return;
            }
            LatLng pos = currentMarker.getPosition();
            String address = reverseGeocode(pos);
            Intent data = new Intent();
            data.putExtra(EXTRA_LAT, pos.latitude);
            data.putExtra(EXTRA_LNG, pos.longitude);
            data.putExtra(EXTRA_ADDRESS, address);
            setResult(RESULT_OK, data);
            finish();
        });

        ivMyLocation.setOnClickListener(v -> moveToMyLocation());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);

        mMap.setOnMapClickListener(latLng -> {
            setMarker(latLng);
        });

        moveToMyLocation();
    }

    private void moveToMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
            return;
        }
        mMap.setMyLocationEnabled(true);
        fused.getLastLocation().addOnSuccessListener(loc -> {
            LatLng target;
            if (loc != null) {
                target = new LatLng(loc.getLatitude(), loc.getLongitude());
            } else {
                target = new LatLng(21.0278, 105.8342); // Hà Nội fallback
            }
            setMarker(target);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 16f));
        }).addOnFailureListener(e -> {
            LatLng fallback = new LatLng(21.0278, 105.8342);
            setMarker(fallback);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(fallback, 14f));
        });
    }

    private void setMarker(LatLng latLng) {
        if (mMap == null) return;
        if (currentMarker != null) currentMarker.remove();
        currentMarker = mMap.addMarker(new MarkerOptions().position(latLng));
        String addr = reverseGeocode(latLng);
        tvAddress.setText(addr != null && !addr.isEmpty() ? addr : String.format(Locale.getDefault(), "%.5f, %.5f", latLng.latitude, latLng.longitude));
    }

    private String reverseGeocode(LatLng latLng) {
        try {
            Geocoder geocoder = new Geocoder(this, new Locale("vi", "VN"));
            List<Address> list = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (list != null && !list.isEmpty()) {
                Address a = list.get(0);
                StringBuilder sb = new StringBuilder();
                if (a.getFeatureName() != null) sb.append(a.getFeatureName()).append(", ");
                if (a.getSubLocality() != null) sb.append(a.getSubLocality()).append(", ");
                if (a.getLocality() != null) sb.append(a.getLocality()).append(", ");
                if (a.getAdminArea() != null) sb.append(a.getAdminArea()).append(", ");
                if (a.getCountryName() != null) sb.append(a.getCountryName());
                String res = sb.toString().replaceAll(", $", "");
                return res;
            }
        } catch (IOException ignored) {}
        return "";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                moveToMyLocation();
            } else {
                Toast.makeText(this, "Không có quyền vị trí, dùng vị trí mặc định Hà Nội", Toast.LENGTH_SHORT).show();
                if (mMap != null) {
                    LatLng fallback = new LatLng(21.0278, 105.8342);
                    setMarker(fallback);
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(fallback, 14f));
                }
            }
        }
    }
}
