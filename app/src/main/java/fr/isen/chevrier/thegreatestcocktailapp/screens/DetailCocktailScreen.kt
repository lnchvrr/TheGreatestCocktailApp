package fr.isen.chevrier.thegreatestcocktailapp.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import fr.isen.chevrier.thegreatestcocktailapp.R
import fr.isen.chevrier.thegreatestcocktailapp.dataClasses.CocktailResponse
import fr.isen.chevrier.thegreatestcocktailapp.dataClasses.Drink
import fr.isen.chevrier.thegreatestcocktailapp.managers.FavoritesManager
import fr.isen.chevrier.thegreatestcocktailapp.models.AppBarState
import fr.isen.chevrier.thegreatestcocktailapp.models.Category
import fr.isen.chevrier.thegreatestcocktailapp.network.ApiClient
import retrofit2.Call
import retrofit2.Response

@Composable
fun RandomCocktailScreen(modifier: Modifier, onComposing: (AppBarState) -> Unit) {
    var drink = remember { mutableStateOf<Drink?>(null) }

    LaunchedEffect(Unit) {
        onComposing (
            AppBarState("Random Cocktail",
                actions = { DetailCocktailTopButton(drink.value) })
        )
        val call = ApiClient.retrofit.getRandomCocktail()
        call.enqueue(object : retrofit2.Callback<CocktailResponse> {
            override fun onResponse(
                call: Call<CocktailResponse?>?,
                response: Response<CocktailResponse?>?
            ) {
                drink.value = response?.body()?.drinks?.first()
            }
            override fun onFailure(
                call: Call<CocktailResponse?>?,
                t: Throwable?
            ) {
                Log.e("request", "getrandom failed ${t?.message}")
            }
        })
    }

    drink.value?.let { drink ->
        DetailCocktailScreen(modifier, drink)
    } ?: run {
        Text("Loading")
    }
}

@Composable
fun DetailCocktailScreen(drinkId: String,
                         onComposing: (AppBarState) -> Unit,
                         modifier: Modifier) {
    var drink = remember { mutableStateOf<Drink?>(null) }

    LaunchedEffect(Unit) {

        onComposing (
            AppBarState("Random Cocktail",
                actions = { DetailCocktailTopButton(drink.value) })
        )
        val call = ApiClient.retrofit.getDetailCocktail(drinkId)
        call.enqueue(object : retrofit2.Callback<CocktailResponse> {
            override fun onResponse(
                call: Call<CocktailResponse?>?,
                response: Response<CocktailResponse?>?
            ) {
                drink.value = response?.body()?.drinks?.first()
            }
            override fun onFailure(
                call: Call<CocktailResponse?>?,
                t: Throwable?
            ) {
                Log.e("request", "getrandom failed ${t?.message}")
            }
        })
    }

    drink.value?.let { drink ->
        DetailCocktailScreen(modifier, drink)
    } ?: run {
        Text("Loading")
    }
}
@Composable
fun DetailCocktailScreen(modifier: Modifier, drink: Drink) {
    Box(
        Modifier
            .background(colorResource(R.color.background))
            .fillMaxSize()
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            AsyncImage(
                model = drink.strDrinkThumb,
                contentDescription = "",
                modifier = Modifier
                    .width(140.dp)
                    .height(140.dp)
                    .clip(CircleShape)
                    .border(
                        1.dp,
                        colorResource(R.color.accent_pink),
                        CircleShape
                    )
            )

            Text(
                drink.strDrink ?: "",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.text_light),
                lineHeight = 40.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp)
            ) {
                val styleCategory = when (drink.strCategory) {
                    "Beer" -> Category.BEER
                    "Cocktail" -> Category.COCKTAIL
                    "Cocoa" -> Category.COCOA
                    "Coffee / Tea" -> Category.COFFE
                    "Homemade Liqueur" -> Category.LIQUOR
                    "Ordinary Drink" -> Category.DRINK
                    "Punch / Party Drink" -> Category.PUNCH
                    "Shake" -> Category.SHAKE
                    "Shot" -> Category.SHOT
                    "Soft Drink" -> Category.SOFT
                    else -> Category.OTHER
                }
                val alcoholCategory = when (drink.strAlcoholic) {
                    "Alcoholic" -> Category.ALCOHOLIC
                    "Non alcoholic", "Non Alcoholic" -> Category.NON_ALCOHOLIC
                    else -> Category.OTHER
                }
                CategoryBadge(
                    text = Category.toString(styleCategory),
                    accentColor = androidx.compose.ui.graphics.Color(0xFFE879F9)
                )
                CategoryBadge(
                    text = Category.toString(alcoholCategory),
                    accentColor = androidx.compose.ui.graphics.Color(0xFFFACC15)
                )
            }
            Text(
                drink.strGlass ?: "",
                color = colorResource(R.color.text_secondary),
                fontSize = 14.sp
            )

            val ingredients = drink.ingredientList()
            if (ingredients.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
                ) {
                    Column(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            stringResource(R.string.igrendient),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.text_dark)
                        )
                        ingredients.forEach { (ingredient, measure) ->
                            val line = if (measure.isNotBlank()) {
                                "$measure - $ingredient"
                            } else {
                                ingredient
                            }
                            Text(
                                "• $line",
                                color = colorResource(R.color.text_dark),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }

            val instructions = drink.strInstructionsFR
                ?: drink.strInstructions
                ?: ""
            if (instructions.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
                ) {
                    Column(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            stringResource(R.string.preparation),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.text_dark)
                        )
                        Text(
                            instructions,
                            color = colorResource(R.color.text_dark),
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailCocktailTopButton(drink: Drink?) {
    val context = LocalContext.current
    val favoritesManager = FavoritesManager()
    drink?.let { drink ->
        var isFavorites = remember {
            mutableStateOf<Boolean>(favoritesManager.isFavorite(drink, context))
        }

        IconButton({
            favoritesManager.toggleFavorite(drink, context)
            val nowFavorite = favoritesManager.isFavorite(drink, context)
            isFavorites.value = nowFavorite
            Toast
                .makeText(
                    context,
                    if (nowFavorite) "Added to favorites" else "Removed from favorites",
                    Toast.LENGTH_SHORT
                )
                .show()
        }) {
            Icon(
                imageVector = if (isFavorites.value) {
                    Icons.Filled.Favorite
                } else {
                    Icons.Filled.FavoriteBorder
                },
                contentDescription = "Localized description",
                tint = if (isFavorites.value) {
                    colorResource(R.color.accent_yellow)
                } else {
                    colorResource(R.color.text_secondary)
                }
            )
        }
    }
}

@Composable
fun CategoryBadge(text: String, accentColor: androidx.compose.ui.graphics.Color) {
    val background = accentColor.copy(alpha = 0.15f)
    Box(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(background)
    ) {
        Text(
            text = text,
            color = accentColor,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}