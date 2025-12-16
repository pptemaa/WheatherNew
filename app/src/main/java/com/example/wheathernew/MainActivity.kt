package com.example.wheathernew

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.wheathernew.MainScreen.ListItem
import com.example.wheathernew.MainScreen.MainCard
import com.example.wheathernew.MainScreen.TabLayout
import com.example.wheathernew.ui.theme.WheatherNewTheme
import com.android.volley.Request
import com.example.wheathernew.MainScreen.DialogSearch
import com.example.wheathernew.data.WheatherModel
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.rememberPagerState
import okhttp3.Response
import org.json.JSONObject


const val API_KEY = "2f52b392e0b44f8ba82233446252411"

class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WheatherNewTheme {
                val daysList = remember {
                    mutableStateOf(listOf<WheatherModel>())
                }
                val dialogState = remember {
                    mutableStateOf(false)
                }
                val currentDay = remember {
                    mutableStateOf(
                        WheatherModel(
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            ""
                        )
                    )
                }
                if (dialogState.value) {
                    DialogSearch(dialogState, onSubmit = {
                        getData(it, this@MainActivity, daysList, currentDay)
                    })
                }
                getData("London", this@MainActivity, daysList, currentDay)
                Image(
                    painter = painterResource(id = R.drawable.img), contentDescription = "Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                Column() {
                    MainCard(currentDay, onclickSync = {
                        getData("London", this@MainActivity, daysList, currentDay)
                    }, onclickSearch = {
                        dialogState.value = true
                    })
                    TabLayout(daysList, currentDay)
                }

            }
        }
    }

    private fun getData(
        name: String,
        context: Context,
        daysList: MutableState<List<WheatherModel>>,
        currentDay: MutableState<WheatherModel>
    ) {
        val url =
            "https://api.weatherapi.com/v1/forecast.json?key=${API_KEY}&q=${name}&days=3&aqi=no"
        val queue = Volley.newRequestQueue(this)
        val stringRequest = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                val list = getWeatherByDays(response)
                currentDay.value = list[0]
                daysList.value = list
            },
            { error ->
                Log.d("MyLog", "Volley error: $error")
            }
        )
        queue.add(stringRequest)
    }

    private fun getWeatherByDays(response: String): List<WheatherModel> {
        if (response.isEmpty()) {
            return listOf()
        }
        val mainObject = JSONObject(response)
        val list = ArrayList<WheatherModel>()
        val city = mainObject.getJSONObject("location").getString("name")
        val days = mainObject.getJSONObject("forecast").getJSONArray("forecastday")
        for (i in 0..days.length() - 1) {
            val item = days[i] as JSONObject
            list.add(
                WheatherModel(
                    city,
                    item.getString("date"),
                    "",
                    item.getJSONObject("day").getJSONObject("condition").getString("text"),
                    item.getJSONObject("day").getJSONObject("condition").getString("icon"),
                    item.getJSONObject("day").getString("maxtemp_c"),
                    item.getJSONObject("day").getString("mintemp_c"),
                    item.getJSONArray("hour").toString()
                )
            )
        }
        list[0] = list[0].copy(
            time = mainObject.getJSONObject("current").getString("last_updated"),
            currentTemp = mainObject.getJSONObject("current").getString("temp_c"),
        )
        return list
    }
}

