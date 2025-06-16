package com.example.beetag_app_new

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.beetag_app_new.API.ApiTags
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
            ContentNavigationDrawer()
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
fun Content(modifier:  Modifier = Modifier, onClick : ()->Unit = {}, tags : List<ApiTags>){
    val context = LocalContext.current
}

@Composable
fun TestContent(modifier: Modifier = Modifier, viewModel: BeeViewModel = BeeViewModel()){
    val context = LocalContext.current
    val tags by viewModel.currentTags.collectAsState()
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.Top) {
        Button(modifier = Modifier.align(Alignment.CenterHorizontally), onClick = {viewModel.testApi(context)}) {
            Text(text = "Test Picture")
        }
        LazyColumn(Modifier.align(Alignment.Start)) {
            items(tags) { item ->
                Column {
                    Text(item.id)
                    Text(item.orientation)
                    Text("${item.position.xPos} ---  ${item.position.yPos}")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ContentNavigationDrawer(modifier: Modifier = Modifier){
    val navController = rememberNavController()
    val startDestination = Destination.PICTURES
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(modifier = modifier) { contentPadding ->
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
                            contentDescription = null
                            )
                    },
                    label = {Text(destination.toString())}
                )
            }
        }
        AppNavHost(navController, startDestination)
    }
}



enum class Destination(val route: Any,val icon: ImageVector){
    CAMERA(Camera,Icons.Rounded.AddCircle),
    PICTURES(Pictures,Icons.Rounded.Menu),
    SETTINGS(Settings,Icons.Rounded.Settings),
}

@Serializable
object Camera
@Serializable
object Pictures
@Serializable
object Settings


@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination.route
    ) {
        composable<Camera>{
            CameraScreen(BeeViewModel())
        }
        composable<Pictures>{
            PictureScreen()
        }
        composable<Settings>{
            SettingsScreen()
        }
    }
}


@Composable
fun PictureScreen(modifier: Modifier = Modifier) {
    Column {
        Text(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            text = "This is where the pictures taken will be."
        )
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


@SuppressLint("ViewModelConstructorInComposable")
@Composable
fun Preview() {
    val viewModel = BeeViewModel()
    TestContent(Modifier.fillMaxSize(),viewModel)
}
