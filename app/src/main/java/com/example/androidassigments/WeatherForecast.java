package com.example.androidassigments;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class WeatherForecast extends AppCompatActivity {

    protected static final String TAG = "WeatherForecast";
    private static final String API_KEY = "79cecf493cb6e52d25bb7b7050ff723c";

    private ImageView weatherImageView;
    private TextView currentTempTextView;
    private TextView minTempTextView;
    private TextView maxTempTextView;
    private ProgressBar weatherProgressBar;
    private Spinner citySpinner;

    private static final String[] CITIES = {
            "Ottawa", "Toronto", "Montreal", "Vancouver", "Calgary",
            "Edmonton", "Quebec", "Winnipeg", "Halifax", "Victoria",
            "St. John's", "Regina", "Saskatoon", "Charlottetown", "Fredericton",
            "Saint John", "Moncton", "Kelowna", "Barrie", "Sherbrooke",
            "Kingston", "Sudbury", "Thunder Bay", "Windsor", "Niagara Falls",
            "Yellowknife", "Whitehorse", "Iqaluit"
    };

    private ForecastQuery activeTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_forecast);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        weatherImageView = findViewById(R.id.weatherImageView);
        currentTempTextView = findViewById(R.id.currentTempTextView);
        minTempTextView = findViewById(R.id.minTempTextView);
        maxTempTextView = findViewById(R.id.maxTempTextView);
        weatherProgressBar = findViewById(R.id.weatherProgressBar);
        citySpinner = findViewById(R.id.citySpinner);

        // Show progress bar on create
        weatherProgressBar.setVisibility(View.VISIBLE);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CITIES
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        citySpinner.setAdapter(adapter);

        citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCity = CITIES[position];
                fetchWeatherForCity(selectedCity);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void fetchWeatherForCity(String cityName) {
        if (activeTask != null && activeTask.getStatus() != AsyncTask.Status.FINISHED) {
            activeTask.cancel(true);
        }
        weatherProgressBar.setVisibility(View.VISIBLE);
        weatherProgressBar.setProgress(0);
        activeTask = new ForecastQuery();
        activeTask.execute(cityName);
    }

    public boolean fileExistance(String fname) {
        File file = getBaseContext().getFileStreamPath(fname);
        return file.exists();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (activeTask != null && activeTask.getStatus() != AsyncTask.Status.FINISHED) {
            activeTask.cancel(true);
        }
    }

    public class ForecastQuery extends AsyncTask<String, Integer, String> {

        protected String currentTemp;
        protected String minTemp;
        protected String maxTemp;
        protected Bitmap weatherBitmap;

        @Override
        protected String doInBackground(String... args) {
            String city = (args != null && args.length > 0 && args[0] != null) ? args[0] : "ottawa";
            String iconName = null;

            try {
                String encodedCity = URLEncoder.encode(city, "UTF-8");
                String urlString = "https://api.openweathermap.org/data/2.5/weather?q="
                        + encodedCity + ",ca&APPID=" + API_KEY + "&mode=xml&units=metric";
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(10000);
                conn.setConnectTimeout(15000);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
                conn.connect();

                InputStream inputStream = conn.getInputStream();

                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                factory.setNamespaceAware(false);
                XmlPullParser parser = factory.newPullParser();
                parser.setInput(inputStream, null);

                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG) {
                        String tagName = parser.getName();
                        if ("temperature".equalsIgnoreCase(tagName)) {
                            currentTemp = parser.getAttributeValue(null, "value");
                            publishProgress(25);
                            minTemp = parser.getAttributeValue(null, "min");
                            publishProgress(50);
                            maxTemp = parser.getAttributeValue(null, "max");
                            publishProgress(75);
                        } else if ("weather".equalsIgnoreCase(tagName)) {
                            iconName = parser.getAttributeValue(null, "icon");
                        }
                    }
                    eventType = parser.next();
                }
                inputStream.close();
                conn.disconnect();

                if (iconName != null) {
                    String imageFileName = iconName + ".png";
                    if (fileExistance(imageFileName)) {
                        Log.i(TAG, "Image " + imageFileName + " found locally on disk.");
                        FileInputStream fis = null;
                        try {
                            fis = openFileInput(imageFileName);
                            weatherBitmap = BitmapFactory.decodeStream(fis);
                        } catch (FileNotFoundException e) {
                            Log.e(TAG, "File not found locally despite check", e);
                        } finally {
                            if (fis != null) {
                                fis.close();
                            }
                        }
                    } else {
                        Log.i(TAG, "Image " + imageFileName + " not found locally. Downloading from web...");
                        String imageUrlStr = "https://openweathermap.org/img/w/" + imageFileName;
                        URL imageUrl = new URL(imageUrlStr);
                        HttpURLConnection imgConn = (HttpURLConnection) imageUrl.openConnection();
                        imgConn.connect();
                        InputStream imgStream = imgConn.getInputStream();
                        weatherBitmap = BitmapFactory.decodeStream(imgStream);
                        imgStream.close();
                        imgConn.disconnect();

                        if (weatherBitmap != null) {
                            FileOutputStream outputStream = openFileOutput(imageFileName, Context.MODE_PRIVATE);
                            weatherBitmap.compress(Bitmap.CompressFormat.PNG, 80, outputStream);
                            outputStream.flush();
                            outputStream.close();
                        }
                    }
                    publishProgress(100);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error downloading forecast", e);
            }

            return "Finished";
        }

        @Override
        protected void onProgressUpdate(Integer... value) {
            weatherProgressBar.setVisibility(View.VISIBLE);
            if (value != null && value.length > 0) {
                weatherProgressBar.setProgress(value[0]);
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (currentTemp != null) {
                currentTempTextView.setText(getString(R.string.current_temp, currentTemp));
            }
            if (minTemp != null) {
                minTempTextView.setText(getString(R.string.min_temp, minTemp));
            }
            if (maxTemp != null) {
                maxTempTextView.setText(getString(R.string.max_temp, maxTemp));
            }
            if (weatherBitmap != null) {
                weatherImageView.setImageBitmap(weatherBitmap);
            }
            weatherProgressBar.setVisibility(View.INVISIBLE);
        }
    }
}
