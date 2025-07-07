package com.example.beetag_app_new

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel = BeeViewModel()
        enableEdgeToEdge()
        setContent {
            if (!hasRequiredPermissions()) {
                ActivityCompat.requestPermissions(
                    this, CAMERAX_PERMISSIONS, 0
                )
            }
//            ContentNavigationDrawer(Modifier.padding(WindowInsets.navigationBars.asPaddingValues()))
            ContentNavigationBar(Modifier.padding(WindowInsets.systemBars.asPaddingValues()),viewModel)
            //TestContent(Modifier.padding(WindowInsets.systemBars.asPaddingValues()), viewModel)


        }
    }


    private fun hasRequiredPermissions(): Boolean {
        return CAMERAX_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(
                applicationContext,
                it
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    companion object {
        private val CAMERAX_PERMISSIONS = arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO,
        )
    }
}

@Composable
fun ContentNavigationBar(modifier: Modifier = Modifier,viewModel: BeeViewModel = BeeViewModel()){
    val navController = rememberNavController()
    val startDestination = Destination.PICTURES
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(windowInsets = WindowInsets.systemBars) {
                Destination.entries.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = {
                            navController.navigate(route = destination.route)
                            selectedDestination = index
                        },
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = null
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { contentPadding ->
        AppNavHost(navController, startDestination, modifier = Modifier.padding(contentPadding),viewModel)
    }
}

@Composable
fun ContentNavigationDrawer(modifier: Modifier = Modifier){
    val navController = rememberNavController()
    val startDestination = Destination.PICTURES
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(modifier = modifier.padding(WindowInsets.systemBars.asPaddingValues())) { contentPadding ->
        NavigationRail(modifier = Modifier.padding(contentPadding)) {
            Destination.entries.forEachIndexed { index, destination ->
                NavigationRailItem(
                    selected = selectedDestination == index,
                    onClick = {
                        navController.navigate(route = destination.route)
                        selectedDestination = index
                    },
                    icon = {
                        Icon(
                            destination.icon,
                            contentDescription = destination.label
                            )
                    },
                    label = {Text(destination.label)}
                )
            }
        }
//        AppNavHost(navController, startDestination, viewModel = viewModel)
    }
}








// Navigation relevant
enum class Destination(val route: Any,val icon: ImageVector,val label : String){

    SETTINGS(Settings,Icons.Rounded.Settings,"Settings"),
    CAMERA(Camera,Icons.Rounded.AddCircle,"Camera"),
    PICTURES(Pictures,Icons.Rounded.Menu,"Pictures"),
}


@Serializable
object Camera
@Serializable
object Pictures
@Serializable
object Settings
@Serializable
object ImageDetail


@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier,
    viewModel: BeeViewModel
) {
    NavHost(
        navController,
        startDestination = startDestination.route
    ) {
        composable<Camera>{

            CameraScreen(viewModel,navController = navController, onClickOnPicture = {beeBitmap ->
                viewModel.currentSelectedBitmap = beeBitmap
                navController.navigate(ImageDetail)}
            )
        }
        composable<Pictures>{
            PicturesScreen(viewModel)
        }
        composable<Settings>{
            SettingsScreen()
        }
        composable<ImageDetail>{
            ImageDetailScreen(viewModel)
        }
    }
}


@Composable
fun PicturesScreen(viewModel : BeeViewModel,modifier: Modifier = Modifier) {
    val beeBitmaps by viewModel.bitmaps.collectAsState()
    Log.e("PicturesScreen","beeBitmap has ${beeBitmaps.size} elements")

    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),//.padding(WindowInsets.systemBars.asPaddingValues()),
        columns = GridCells.Fixed(2)
    ){
        items(beeBitmaps){beeBitmap ->
            Image(
                bitmap = beeBitmap.bitmap.asImageBitmap(),
                contentDescription = null
            )
        }
    }
}


@Composable
fun SettingsScreen(){
    Column {
        Text(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            text = "This is where settings will be."
        )
    }
}

@Composable
fun ImageDetailScreen(viewModel: BeeViewModel = BeeViewModel()){
    if (viewModel.currentSelectedBitmap != null) Image(
        bitmap = viewModel.currentSelectedBitmap!!.bitmap.asImageBitmap(),
        contentDescription = null,
    )
    else{
        Log.e("ImageDetailScreen", "No CurrentSelected")
        rememberNavController().popBackStack()
    }
}


@SuppressLint("ViewModelConstructorInComposable")
@Composable
fun Preview() {
    val viewModel = BeeViewModel()
}
