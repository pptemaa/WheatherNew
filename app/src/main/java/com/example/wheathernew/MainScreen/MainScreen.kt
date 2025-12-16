package com.example.wheathernew.MainScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wheathernew.R
import com.example.wheathernew.data.WheatherModel
import com.example.wheathernew.ui.theme.BlueLight
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.pagerTabIndicatorOffset
import com.google.accompanist.pager.rememberPagerState
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainCard(currentDay: MutableState<WheatherModel>,onclickSync: () -> Unit,onclickSearch: () -> Unit) {
    var cityName by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.padding(5.dp)
    )
    {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp)
                .alpha(0.7f),
            shape = RoundedCornerShape(10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentDay.value.time,
                        fontSize = 20.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 15.dp, start = 5.dp)
                    )
                    AsyncImage(
                        model = "https:" + currentDay.value.icon,
                        contentDescription = "im2",
                        modifier = Modifier
                            .size(50.dp)
                            .padding(top = 5.dp, end = 5.dp)
                    )
                }
                Text(text = currentDay.value.city, style = TextStyle(fontSize = 20.sp))
                Text(
                    text = if (currentDay.value.currentTemp.isNotEmpty()) currentDay.value.currentTemp+"°C"
                    else "${currentDay.value.maxTemp}°C/${currentDay.value.minTemp}°C",
                    style = TextStyle(fontSize = 45.sp)
                )

                Text(text = currentDay.value.condition, style = TextStyle(fontSize = 16.sp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            onclickSearch.invoke()
                        }) {
                        Icon(
                            painter = painterResource(id = R.drawable.search),
                            contentDescription = "im3"
                        )
                    }
                    Text(
                        text = "${currentDay.value.maxTemp}°C/${currentDay.value.minTemp}°C",
                        style = TextStyle(fontSize = 16.sp),
                        modifier = Modifier.padding(top = 5.dp)
                    )
                    IconButton(
                        onClick = {
                            onclickSync.invoke()
                        }) {
                        Icon(
                            painter = painterResource(id = R.drawable.sync),
                            contentDescription = "im3"
                        )
                    }
                }
            }
        }
    }


}


@OptIn(ExperimentalPagerApi::class)
@Composable
fun TabLayout(
    daysList: MutableState<List<WheatherModel>>,
    currentDay: MutableState<WheatherModel>
) {
    val tabList = listOf("HOURS", "DAYS")
    val pagerState = rememberPagerState()
    val tabIndex = pagerState.currentPage
    val coroutineScope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .padding(start = 3.dp, end = 3.dp)
            .clip(RoundedCornerShape(10.dp))
    ) {
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            indicator = { pos ->
                TabRowDefaults.Indicator(
                    Modifier.pagerTabIndicatorOffset(pagerState, pos)
                )
            },
            modifier = Modifier.alpha(0.7f),
            backgroundColor = Color.White
        ) {
            tabList.forEachIndexed { index, text ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(text = text)
                    }
                )
            }
        }
        HorizontalPager(
            count = tabList.size,
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { index ->
            val list = when (index) {
                0 -> getWeatherByHours(currentDay.value.hours)
                1 -> daysList.value
                else -> daysList.value
            }
            MainList(list, currentDay)
        }
    }
}

private fun getWeatherByHours(hours: String): List<WheatherModel> {
    if (hours.isEmpty()) {
        return listOf()
    }
    val hoursArray = JSONArray(hours)
    val list = ArrayList<WheatherModel>()
    for (i in 0..hoursArray.length() - 1) {
        val item = hoursArray[i] as JSONObject
        list.add(
            WheatherModel(
                "",
                item.getString("time"),
                item.getString("temp_c").toFloat().toInt().toString() + "°C",
                item.getJSONObject("condition").getString("text"),
                item.getJSONObject("condition").getString("icon"),
                "",
                "",
                ""
            )
        )
    }
    return list
}
