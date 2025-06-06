package com.example.beetag_app_new

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.example.beetag_app_new.API.ApiTags

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val viewModel = BeeViewModel()

            TestContent(Modifier.padding(WindowInsets.systemBars.asPaddingValues()), viewModel)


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
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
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
fun Preview() {
    val viewModel = BeeViewModel()
    TestContent(Modifier.fillMaxSize(),viewModel)
}