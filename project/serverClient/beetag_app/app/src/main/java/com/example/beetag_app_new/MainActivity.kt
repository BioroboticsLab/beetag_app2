package com.example.beetag_app_new

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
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

            //This is loading the demopictures
            val context = LocalContext.current
            val images = remember {
                listOf(
                    (1..20).map { i ->
                        BitmapFactory.decodeStream(
                            context.assets.open("testset/$i.jpg")
                        )
                    },
                    (1..8).map { i ->
                        BitmapFactory.decodeStream(
                            context.assets.open("testset_bucket/$i.jpg")
                        )
                    }
                ).flatten()
            }

            viewModel.setDemoBitmaps(images)


            ContentNavigationBar(Modifier
                .padding(WindowInsets.systemBars.asPaddingValues()),
                viewModel)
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
    val startDestination = Destination.CAMERA
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(modifier= Modifier.wrapContentHeight(),windowInsets = WindowInsets.systemBars) {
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
        AppNavHost(Modifier
            .fillMaxSize()
            .padding(bottom = contentPadding.calculateBottomPadding()),navController, startDestination,viewModel)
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
    PICTURES(Images,Icons.Rounded.Menu,"Images"),
}


@Serializable
object Camera
@Serializable
object Images
@Serializable
object Settings
@Serializable
object ImageDetail


@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination,
    viewModel: BeeViewModel
) {
    NavHost(
        navController,
        startDestination = startDestination.route
    ) {
        composable<Camera>{
            CameraScreen(modifier, viewModel,
                {navController.navigate(ImageDetail)},
            )
        }
        composable<Images>{
            ImageScreen(modifier,viewModel,navController)
        }
        composable<Settings>{
            SettingsScreen(modifier,viewModel)
        }
        composable<ImageDetail>{
            ImageDetailScreen(modifier,viewModel) {navController.navigateUp()}
        }
    }
}


@Composable
fun ImageScreen(modifier: Modifier, viewModel : BeeViewModel, navController: NavHostController) {
    val beeBitmaps by viewModel.bitmaps.collectAsState()
    val demoBitmaps = viewModel.demoBitmaps
    val showDemoBitmaps by viewModel.showDemoBitmapsState.collectAsState()
    Log.d("ImageScreen","beeBitmapList has ${beeBitmaps.size} elements")
    val gridState = rememberLazyGridState(-1) // as elements are reversed, last is shown initially
    LazyVerticalGrid(
        state = gridState,
        modifier = modifier,
        columns = GridCells.Fixed(2),
//        reverseLayout = true,
        verticalArrangement = Arrangement.Top
    ){
        items(if(showDemoBitmaps) (demoBitmaps + beeBitmaps).reversed() else beeBitmaps.reversed()){beeBitmap ->
            Box{
                Image(
                    modifier = Modifier.clickable {
                        viewModel.setSelectedBitmap(beeBitmap)
                        navController.navigate(route = ImageDetail)
                    },
                    bitmap = beeBitmap.bitmap.asImageBitmap(),
                    contentDescription = null
                )
                if(beeBitmap.hasBeenScanned) {
                    val (color, icon) =
                        if (beeBitmap.tags.isEmpty())
                            Color.Red to Icons.Rounded.Clear
                        else
                            Color.Green to Icons.Rounded.Done
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(15.dp)
                            .border(
                                2.dp, color,
                                RectangleShape
                            )
                            .background(Color.LightGray),
                        tint = color
                    )
                }
            }
        }
    }
}


@Composable
fun SettingsScreen(modifier: Modifier, viewModel: BeeViewModel) {
    var newUrl by remember { mutableStateOf("http://:8000") }
    val currentUrl by viewModel.urlState.collectAsState()
    val showDemoBitmaps by viewModel.showDemoBitmapsState.collectAsState()
    Column {
        Text(
            text = "Current URL: $currentUrl",
            fontSize = 20.sp
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(newUrl, { text -> newUrl = text })
            Button(
                modifier = Modifier.padding(5.dp),
                onClick = { viewModel.setUrl(newUrl) }
            ) {
                Text("Set new URL")
            }
        }
        HorizontalDivider(Modifier.padding(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically){
            Text(
                "Show Demo Images",
                fontSize = 25.sp
                )
            Spacer(Modifier.weight(1f))
            Switch(
                modifier = Modifier.padding(5.dp),
                checked = showDemoBitmaps,
                onCheckedChange = {viewModel.setShowDemoBitmaps(it)}
            )
        }


    }
}


@Composable
fun ImageDetailScreen(modifier: Modifier, viewModel: BeeViewModel = BeeViewModel(), onNavigateUp: ()->Unit){
    if (viewModel.currentSelectedBitmap != null) {
        val beeBitmap = viewModel.currentSelectedBitmap
        val tags = beeBitmap!!.tags
        val overLaySize = 40
        var selectedTagIndex by remember{ mutableIntStateOf(0) }
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()
        Log.d("ImageDetailScreen","Has ${beeBitmap.tags.size} tags \n HasBeenScanned ? ${beeBitmap.hasBeenScanned}")
        Column(modifier){

                Box(modifier = Modifier
                    .wrapContentSize()
                    .aspectRatio(beeBitmap.bitmap.width.toFloat() / beeBitmap.bitmap.height.toFloat())) {
                    BoxWithConstraints{
                        val maxWith = this.maxWidth.value
                        val maxHeight = this.maxHeight.value
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            bitmap = beeBitmap.bitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds
                        )


                        //Paint overlay
                        beeBitmap.tags.forEachIndexed { index, apiTag ->



                            //TODO: check these two lines for purpose...
                            val scaledX = apiTag.position.xPos.toFloat()
//                                (apiTag.position.xPos.toFloat() / beeBitmap.bitmap.width.toFloat()) * beeBitmap.bitmap.width
                            val scaledY = apiTag.position.yPos.toFloat()
//                                (apiTag.position.yPos.toFloat() / beeBitmap.bitmap.height.toFloat()) * beeBitmap.bitmap.height

                            Row(modifier = Modifier
                                .wrapContentSize()
                                .offset(
                                    x = (scaledX / beeBitmap.bitmap.width * maxWith - overLaySize / 2).dp,
                                    y = (scaledY / beeBitmap.bitmap.height * maxHeight - overLaySize / 2).dp
                                )
                                .clickable {
                                    selectedTagIndex = index
                                    scope.launch { listState.animateScrollToItem(selectedTagIndex) }
                                    Log.d("Detailview - Overlay", "Clicking detected index $index")
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(overLaySize.dp)
                                        .border(
                                            2.dp,
                                            if (selectedTagIndex == index) Color.Cyan else Color.Red,
                                            CircleShape
                                        )
                                ) {
                                }
                                Text(
                                    modifier = Modifier.align(Alignment.Bottom),
                                    text = apiTag.id.toString(),
                                    color = Color.Cyan

                                )
                            }
                        }

                        Column(Modifier
                            .align(Alignment.TopEnd)
                            .padding(15.dp)) {
                            IconButton(
                                onClick = { viewModel.decodeBeeBitmap(beeBitmap) }
                            ) {
                                Icon(Icons.Rounded.Refresh, "Scan Image")
                            }
                            IconButton(
                                onClick = {
                                    if(!viewModel.demoBitmaps.contains(beeBitmap)) {
                                        viewModel.deleteBeeBitmap(beeBitmap)
                                    }
                                    onNavigateUp()

                                }
                            ) {
                                Icon(Icons.Rounded.Delete, "Remove Image")
                            }
                        }
                    }
                }

            if(beeBitmap.hasBeenScanned) {
                if (beeBitmap.tags.isEmpty()) {
                    Text(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        text = "Has been scanned and no tags have been discovered",
                        fontSize = 15.sp,
                        color = Color.Red
                    )
                }
                val dummy = LaunchedEffect(Unit){ listState.scrollToItem(selectedTagIndex) }
                LazyColumn(state = listState){
                    itemsIndexed(tags) { index, it ->
                        Row(
                            modifier =
                                Modifier
                                    .clickable { selectedTagIndex = index }
                                    .fillMaxWidth()
                                    .background(
                                        color = if (selectedTagIndex == index) Color.Green else Color.White
                                    )
                        ) {
                            Column {
                                Text("Tag nr. $index")
                                Text("ID: ${it.id}")
                            }
                            Column {
                                Text("xPos: ${it.position.xPos}")
                                Text("yPos: ${it.position.yPos}")
                            }
                        }
                    }
                }
            }

        }
    }
    else{
        Log.e("ImageDetailScreen", "No CurrentSelected")
        onNavigateUp()
    }
}


@SuppressLint("ViewModelConstructorInComposable")
@Preview
@Composable
fun Preview() {
    val viewModel = BeeViewModel()
    SettingsScreen(Modifier.fillMaxSize(), viewModel)
}
