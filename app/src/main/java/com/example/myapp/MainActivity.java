package com.example.myapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.tabs.TabLayout;

import com.example.myapp.ui.Activity3;
import com.example.myapp.network.NetworkActivity;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private Button btnCheckIn, btnCheckOut, btnFilter, btnOpenActivity3, btnOpenNetworkActivity;
    private ImageButton btnSort, btnPrice;
    private Spinner spinnerGuests;
    private SearchView searchView;
    private TabLayout tabLayout;
    private Toolbar toolbar;
    private androidx.cardview.widget.CardView hotelCard1, hotelCard2, hotelCard3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Requirement 1: Initialize AppBar with Toolbar for navigation
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            // Title is now in custom layout, so don't set it here
        }

        // Enable hardware acceleration for better performance
        getWindow().setFlags(
                android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);

        // Initialize views
        btnCheckIn = findViewById(R.id.btnCheckIn);
        btnCheckOut = findViewById(R.id.btnCheckOut);
        btnSort = findViewById(R.id.btnSort);
        btnFilter = findViewById(R.id.btnFilter);
        btnPrice = findViewById(R.id.btnPrice);
        spinnerGuests = findViewById(R.id.spinnerGuests);
        searchView = findViewById(R.id.searchView);
        tabLayout = findViewById(R.id.tabLayout);
        hotelCard1 = findViewById(R.id.hotelCard1);
        hotelCard2 = findViewById(R.id.hotelCard2);
        hotelCard3 = findViewById(R.id.hotelCard3);

        // Setup Spinner for guests
        setupGuestsSpinner();

        // Setup DatePicker buttons
        setupDatePickers();

        // Setup SearchView
        setupSearchView();

        // Setup TabLayout
        setupTabLayout();

        // Setup bottom navigation buttons
        setupBottomButtons();

        // Requirement 2: Setup event wiring to invoke ListViewActivity
        // Multiple entry points: Button click OR hotel card clicks will navigate to ListViewActivity
        setupListViewActivityNavigation();

        // Setup Activity3 (Illness Management) navigation button
        setupActivity3Navigation();
    }

    private void setupGuestsSpinner() {
        String[] guests = {"1 Guest", "2 Guests", "3 Guests", "4 Guests", "5+ Guests"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, guests);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGuests.setAdapter(adapter);
        spinnerGuests.setSelection(1); // Default to 2 guests
    }

    private void setupDatePickers() {
        Calendar calendar = Calendar.getInstance();
        final int year = calendar.get(Calendar.YEAR);
        final int month = calendar.get(Calendar.MONTH);
        final int day = calendar.get(Calendar.DAY_OF_MONTH);

        btnCheckIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        MainActivity.this,
                        (view, selectedYear, selectedMonth, selectedDay) -> {
                            String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                            btnCheckIn.setText("Check-in: " + date);
                        },
                        year, month, day);
                datePickerDialog.show();
            }
        });

        btnCheckOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        MainActivity.this,
                        (view, selectedYear, selectedMonth, selectedDay) -> {
                            String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                            btnCheckOut.setText("Check-out: " + date);
                        },
                        year, month, day);
                datePickerDialog.show();
            }
        });
    }

    private void setupSearchView() {
        // Ensure SearchView has white background - remove any default backgrounds
        searchView.setBackgroundResource(R.drawable.searchview_input_background);
        searchView.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        
        // Make SearchView and placeholder visible
        int searchPlateId = searchView.getContext().getResources().getIdentifier("android:id/search_src_text", null, null);
        android.widget.EditText searchPlate = searchView.findViewById(searchPlateId);
        if (searchPlate != null) {
            // Center the placeholder text
            searchPlate.setGravity(android.view.Gravity.CENTER);
            // Set visible hint text color (light gray)
            searchPlate.setHintTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            // Set white background for input field - remove any default background
            searchPlate.setBackground(null);
            searchPlate.setBackgroundResource(R.drawable.searchview_input_background);
            searchPlate.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
            // Set text color to black for visibility
            searchPlate.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        }

        // Style the search plate container - ensure white background
        int searchPlateContainerId = searchView.getContext().getResources().getIdentifier("android:id/search_plate", null, null);
        View searchPlateContainer = searchView.findViewById(searchPlateContainerId);
        if (searchPlateContainer != null) {
            searchPlateContainer.setBackground(null);
            searchPlateContainer.setBackgroundResource(R.drawable.searchview_input_background);
            searchPlateContainer.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        }
        
        // Style the search icon area to ensure white background
        int searchIconId = searchView.getContext().getResources().getIdentifier("android:id/search_mag_icon", null, null);
        View searchIcon = searchView.findViewById(searchIconId);
        if (searchIcon != null) {
            searchIcon.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        }
        
        // Remove any default background from the SearchView itself
        searchView.setBackground(null);
        searchView.setBackgroundResource(R.drawable.searchview_input_background);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                Toast.makeText(MainActivity.this, "Searching for: " + query, Toast.LENGTH_SHORT).show();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Handle search text change
                return false;
            }
        });
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                if (position == 0) {
                    Toast.makeText(MainActivity.this, "List view selected", Toast.LENGTH_SHORT).show();
                } else if (position == 1) {
                    Toast.makeText(MainActivity.this, "Map view selected", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Handle tab unselected
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Handle tab reselected
            }
        });
    }

    /**
     * Requirement 2: CLEAR EVENT WIRING to invoke ListViewActivity
     * 
     * This method wires hotel card clicks to navigate to ListViewActivity.
     * 
     * Hotel card clicks will invoke the second Activity containing SimpleListView
     */
    private void setupListViewActivityNavigation() {
        // Create a reusable click listener that navigates to ListViewActivity
        View.OnClickListener navigateToListViewListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create Intent to navigate to ListViewActivity (second activity with SimpleListView)
                Intent intent = new Intent(MainActivity.this, ListViewActivity.class);
                startActivity(intent);
            }
        };
        
        // Wire hotel card clicks as entry points to navigate to ListViewActivity
        hotelCard1.setOnClickListener(navigateToListViewListener);
        hotelCard2.setOnClickListener(navigateToListViewListener);
        hotelCard3.setOnClickListener(navigateToListViewListener);
    }

    /**
     * Setup Activity3 (Illness Management) navigation button
     * This method wires the btnOpenActivity3 button to launch Activity3
     */
    private void setupActivity3Navigation() {
        btnOpenActivity3 = findViewById(R.id.btnOpenActivity3);
        btnOpenActivity3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, Activity3.class);
                startActivity(intent);
            }
        });
        
        // Setup NetworkActivity navigation button
        btnOpenNetworkActivity = findViewById(R.id.btnOpenNetworkActivity);
        if (btnOpenNetworkActivity != null) {
            btnOpenNetworkActivity.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, NetworkActivity.class);
                    startActivity(intent);
                }
            });
        }
    }

    private void setupBottomButtons() {
        btnSort.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Sort options", Toast.LENGTH_SHORT).show();
            }
        });

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Filter options", Toast.LENGTH_SHORT).show();
            }
        });

        btnPrice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Price filter", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
