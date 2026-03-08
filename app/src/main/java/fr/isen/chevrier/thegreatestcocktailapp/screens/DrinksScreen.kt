package fr.isen.chevrier.thegreatestcocktailapp.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import fr.isen.chevrier.thegreatestcocktailapp.dataClasses.DrinkFilterResponse
import fr.isen.chevrier.thegreatestcocktailapp.dataClasses.DrinkPreview
import fr.isen.chevrier.thegreatestcocktailapp.models.AppBarState
import fr.isen.chevrier.thegreatestcocktailapp.network.ApiClient
import retrofit2.Call
import retrofit2.Response

@Composable
fun DrinksScreen(
    modifier: Modifier,
    category: String,
    onComposing: (AppBarState) -> Unit = {},
    onDrinkClick: (String) -> Unit = {}
) {

    var drinks = remember { mutableStateOf<List<DrinkPreview>?>(null) }

    LaunchedEffect(Unit) {
        onComposing(
            AppBarState(category)
        )
        val call = ApiClient.retrofit.getDrinksPreview(category)
        call.enqueue(object : retrofit2.Callback<DrinkFilterResponse> {
            override fun onResponse(
                call: Call<DrinkFilterResponse?>?,
                response: Response<DrinkFilterResponse?>?
            ) {
                drinks.value = response?.body()?.drinks
            }

            override fun onFailure(
                call: Call<DrinkFilterResponse?>?,
                t: Throwable?
            ) {
                Log.e("request", "getDrinksPreview failed ${t?.message}")
            }
        })
    }

    drinks.value?.let { drinks ->
        LazyColumn(
            modifier = modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(drinks) { drink ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            onDrinkClick(drink.idDrink ?: "")
                        },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = drink.strDrinkThumb,
                            contentDescription = drink.strDrink ?: "",
                            modifier = Modifier
                                .width(56.dp)
                                .height(56.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = drink.strDrink ?: "",
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .fillMaxWidth(),
                            lineHeight = 20.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}