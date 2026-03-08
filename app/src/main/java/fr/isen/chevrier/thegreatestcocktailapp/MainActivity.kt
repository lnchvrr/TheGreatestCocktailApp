package fr.isen.chevrier.thegreatestcocktailapp

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fr.isen.chevrier.thegreatestcocktailapp.models.AppBarState
import fr.isen.chevrier.thegreatestcocktailapp.screens.BottomAppBar
import fr.isen.chevrier.thegreatestcocktailapp.screens.CategoriesScreen
import fr.isen.chevrier.thegreatestcocktailapp.screens.DetailCocktailScreen
import fr.isen.chevrier.thegreatestcocktailapp.screens.DrinksScreen
import fr.isen.chevrier.thegreatestcocktailapp.screens.FavoritesScreen
import fr.isen.chevrier.thegreatestcocktailapp.screens.RandomCocktailScreen
import fr.isen.chevrier.thegreatestcocktailapp.ui.theme.TheGreatestCocktailAppTheme

data class TabBarItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Log.d("LifeCycle", "MainActivity onCreate")
        setContent {
            val context = LocalContext.current
            val navController = rememberNavController()

            val appBarState = remember { mutableStateOf(AppBarState()) }

            val randomItem = TabBarItem(
                stringResource(R.string.tab_item_random),
                Icons.Filled.Home,
                Icons.Outlined.Home
            )
            val categoryItem = TabBarItem(
                stringResource(R.string.tab_item_category),
                Icons.Filled.Menu,
                Icons.Outlined.Menu
            )
            val favoriteItem = TabBarItem(
                stringResource(R.string.tab_item_favorite),
                Icons.Filled.Favorite,
                Icons.Outlined.Favorite
            )
            val tabItems = listOf(randomItem, categoryItem, favoriteItem)


            TheGreatestCocktailAppTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFF0F172A),
                    topBar = {
                        TopAppBar(
                            modifier = Modifier.shadow(2.dp),
                            title = {
                                Text(
                                    appBarState.value.title,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    color = Color(0xFFFACC15),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            },
                            actions = {
                                appBarState.value.actions?.invoke(this)
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF111827),
                                titleContentColor = Color(0xFFFACC15),
                                actionIconContentColor = Color(0xFFF9FAFB)
                            )
                        )
                    },
                    bottomBar = { BottomAppBar(tabItems, navController) }
                ) { innerPadding ->
                    NavHost(navController, startDestination = randomItem.title) {
                        composable(randomItem.title) {
                            RandomCocktailScreen(
                                Modifier.padding(innerPadding),
                                { topBar ->
                                    appBarState.value = topBar
                                })
                        }
                        composable(categoryItem.title) {
                            CategoriesScreen(
                                modifier = Modifier.padding(innerPadding),
                                onComposing = { topBar ->
                                    appBarState.value = topBar
                                },
                                onCategoryClick = { category ->
                                    val encoded = Uri.encode(category)
                                    navController.navigate("drinks/$encoded")
                                }
                            )
                        }
                        composable(favoriteItem.title) {
                            FavoritesScreen(
                                modifier = Modifier.padding(innerPadding),
                                onComposing = { topBar ->
                                    appBarState.value = topBar
                                },
                                onDrinkClick = { drinkId ->
                                    navController.navigate("detail/$drinkId")
                                }
                            )
                        }
                        composable("drinks/{category}") { backStackEntry ->
                            val encodedCategory = backStackEntry.arguments?.getString("category") ?: ""
                            val category = Uri.decode(encodedCategory)
                            DrinksScreen(
                                modifier = Modifier.padding(innerPadding),
                                category = category,
                                onComposing = { topBar ->
                                    appBarState.value = topBar
                                },
                                onDrinkClick = { drinkId ->
                                    navController.navigate("detail/$drinkId")
                                }
                            )
                        }
                        composable("detail/{drinkId}") { backStackEntry ->
                            val drinkId = backStackEntry.arguments?.getString("drinkId") ?: ""
                            DetailCocktailScreen(
                                drinkId = drinkId,
                                onComposing = { topBar ->
                                    appBarState.value = topBar
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onPause(){
        super.onPause()
        Log.d("LifeCycle", "MainActivity onPause")
    }

    override fun onResume(){
        super.onResume()
        Log.d("LifeCycle", "MainActivity onResume")
    }

    override fun onStop(){
        super.onStop()
        Log.d("LifeCycle", "MainActivity onStop")
    }

    override fun onStart(){
        super.onStart()
        Log.d("LifeCycle", "MainActivity onStart")
    }

    override fun onRestart(){
        super.onRestart()
        Log.d("LifeCycle", "MainActivity onRestart")
    }
}