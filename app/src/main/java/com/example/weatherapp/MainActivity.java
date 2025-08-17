package com.example.weatherapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;


import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    TextView cityname, temperaturetext, humiditynumber, windnumber, decriptiontext,sunsetnumber,sunrisenumber,condition,pressure,datetext,day;
    Button buttonid;
    EditText edittextid;
    RelativeLayout rootlayout;
    ImageView symbol;

    private static final String API_KEY = "4fae19834fe94bc94c520867326118ce";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityname = findViewById(R.id.cityname);
        temperaturetext = findViewById(R.id.temperature);
        humiditynumber = findViewById(R.id.humiditynumber);
        windnumber = findViewById(R.id.windnumber);
        decriptiontext = findViewById(R.id.description);
        buttonid = findViewById(R.id.buttonid);
        edittextid = findViewById(R.id.edittextid);
        rootlayout=findViewById(R.id.rootlayout);
        sunrisenumber=findViewById(R.id.sunrisenumber);
        sunsetnumber=findViewById(R.id.sunsetnumber);
        condition=findViewById(R.id.condition);
        pressure=findViewById(R.id.pressure);
        symbol =findViewById(R.id.symbol);
        datetext=findViewById(R.id.datetext);
        day=findViewById(R.id.day);

        buttonid.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                String cityName = edittextid.getText().toString();
                if (!cityName.isEmpty()) {
                    FetchWeatherData(cityName);
                } else {
                    edittextid.setError("please enter cityname");
                }
            }
        });


        FetchWeatherData("Mumbai");

    }

    private void FetchWeatherData(String cityName) {

        String url = "https:api.openweathermap.org/data/2.5/weather?q=" + cityName + "&appid=" + API_KEY + "&units=metric";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() ->
                {
                    OkHttpClient client = new OkHttpClient();
                    Request request = new Request.Builder().url(url).build();
                    try {
                        Response response = client.newCall(request).execute();
                        String result = response.body().string();
                        runOnUiThread(() -> updateUI(result));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
        );
    }

    private void updateUI(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONObject main = jsonObject.getJSONObject("main");
                double temperature = main.getDouble("temp");
                double pressures=main.getDouble("pressure");
                double humidity = main.getDouble("humidity");
                double windSpeed = jsonObject.getJSONObject("wind").getDouble("speed");
                String description = jsonObject.getJSONArray("weather").getJSONObject(0).getString("main");
                Long sunsets = jsonObject.getJSONObject("sys").getLong("sunset");
                Long sunrises =jsonObject.getJSONObject("sys").getLong("sunrise");
                long timestamp = jsonObject.getLong("dt");
                String iconCode = jsonObject.getJSONArray("weather").getJSONObject(0).getString("icon");
                String resourceName = "ic_" + iconCode;
                String symbolresource="icon_" + iconCode;
                int resId = getResources().getIdentifier(resourceName, "drawable", getPackageName());
                int resIdsymbol = getResources().getIdentifier(symbolresource, "drawable", getPackageName());
                rootlayout.setBackgroundResource(resId);
                symbol.setImageResource(resIdsymbol);
                cityname.setText(jsonObject.getString("name"));
                temperaturetext.setText(String.format("%.0f°c", temperature));
                humiditynumber.setText(String.format("%.0f%%", humidity));
                windnumber.setText(String.format("%.0f km/h", windSpeed));
                decriptiontext.setText(description);

                Date date = new Date(sunsets * 1000L); // convert to milliseconds
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                String formattedTime = sdf.format(date);

                sunsetnumber.setText(formattedTime); // sets something like "06:45 PM"

                Date date1=new Date(sunrises * 1000L);
                String formattedrisetime=sdf.format(date1);
                sunrisenumber.setText(formattedrisetime);
                condition.setText(description);
                pressure.setText(String.format("%.0f",pressures));



                Date date2 = new Date(timestamp * 1000L);

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.getDefault());

                String formattedDates = dateFormat.format(date2);
                String daytext = dayFormat.format(date2);

                datetext.setText(formattedDates);
                day.setText(daytext);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
