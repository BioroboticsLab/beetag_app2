package com.example.beetag_app_new

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.scale
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import kotlin.math.round

//Size of the final picture
const val FINALWIDTH = 800f

@Composable
fun CameraScreen(modifier : Modifier = Modifier, viewModel: BeeViewModel ,navController: NavController){
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(
                CameraController.IMAGE_CAPTURE //or
//                        CameraController.VIDEO_CAPTURE
            )
        }
    }
    val imageShape by viewModel.photoShape.collectAsState()


    val showMessageState by viewModel.showMessageState.collectAsState()




    Box(
        modifier = modifier
    ) {
        CameraPreview(
            controller = controller,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IconButton(
                onClick = {
                    takePhoto(
                        controller = controller,
//                            onPhotoTaken = viewModel::onTakePhoto,
                        onPhotoTaken = {bitmap ->
                            viewModel.onTakePhoto(bitmap)
                        },
                        applicationContext = context
                    )
                }
            ) {
                Icon(
                    modifier = Modifier.size(100.dp),
                    imageVector = Icons.Rounded.AddCircle,
                    contentDescription = "Take photo",
                )
            }
        }
        IconButton(
            modifier = Modifier.align(Alignment.TopEnd),
            onClick = {viewModel.setShowMessageState(true)}
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Information"
                )
        }

        Canvas(Modifier.align(Alignment.Center).fillMaxWidth(30f/ FINALWIDTH).fillMaxHeight()){
            drawCircle(
                color = Color.Green,
                style = Stroke(2.5f),
                )
        }
        Canvas(Modifier.align(Alignment.Center).fillMaxWidth(120f/ FINALWIDTH).fillMaxHeight()){
            drawCircle(
                color = Color.Red,
                style = Stroke(2.5f),
            )
        }
        if(showMessageState){
            InfoMessage() {
                if(imageShape.first == 0 && imageShape.second == 0) {
                    takePhoto(context, controller) { bitmap -> viewModel.setPhotoShape(Pair(bitmap.width, bitmap.height))}
                }
                viewModel.setShowMessageState(false)
            }
        }
    }
}

@Composable
fun InfoMessage(modifier : Modifier = Modifier, onClick : () -> Unit){
    Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable{},
        contentAlignment = Alignment.Center
        ){
        Column(Modifier
            .background(Color.LightGray, shape = RoundedCornerShape(12.dp))
            .wrapContentHeight()
            .fillMaxWidth(0.9f)
            .padding(5.dp)
        ){
            Text(
                "Tips: \n" +
                        "The app is looking for circular shapes to predetermine the tags location and size.\n" +
                        "- Make sure the tag is in focus. \n" +
                        "- Try to reduce having circular shapes in the pictures taken. \n" +
                        "- Try to reduce noise or grainy patches in background. \n" +
                        "- Try to keep a strong contrast between tags and background. \n" +
                        "- Try to keep tag size within the small (green) and big (red) circle. \n" +
                        "  No need to keep the tag inside the circles. \n"



            )
            Button(
                modifier = Modifier.align(Alignment.End),
                onClick = onClick
            ){
                Text("OK")
            }

        }
    }


}

@Composable
fun CameraPreview(
    controller: LifecycleCameraController,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = {
            PreviewView(it).apply {
                this.controller = controller
                controller.bindToLifecycle(lifecycleOwner)
            }
        },
        modifier = modifier
    )
}

private fun takePhoto(
    applicationContext : Context,
    controller: LifecycleCameraController,
    onPhotoTaken: (Bitmap) -> Unit,

//    outputStream: OutputStream
) {
    controller.takePicture(
//        ImageCapture.OutputFileOptions.Builder(outputStream).build(),
        ContextCompat.getMainExecutor(applicationContext),
        object : ImageCapture.OnImageCapturedCallback(){
            override fun onCaptureSuccess(image: ImageProxy) {
                super.onCaptureSuccess(image)


                //TODO: Prescale image to abt. 800 px wide
                val width : Int
                var newShape : Pair<Int,Int>

                if(image.imageInfo.rotationDegrees in arrayOf(90,270)){
                    width = image.height
                }else{width = image.width}


                val scale = FINALWIDTH.div(width.toFloat())

                newShape = Pair(round(image.width.toFloat() * scale).toInt(),round(image.height.toFloat() * scale).toInt())

                val imageBm = image.toBitmap().scale(newShape.first,newShape.second)

                Log.d("takePhoto()","Scale: ${scale} \n oldShape: ${image.width} ${image.height} \n newShape ${newShape.first} ${newShape.second}")


                val matrix = Matrix().apply {
                    postRotate(image.imageInfo.rotationDegrees.toFloat())
                }
                val rotatedBitmap = Bitmap.createBitmap(
                    imageBm,
                    0,
                    0,
                    newShape.first,
                    newShape.second,
                    matrix,
                    true
                )
//                val rotatedBitmap = Bitmap.createBitmap(
//                    image.toBitmap(),
//                    0,
//                    0,
//                    image.width,
//                    image.height,
//                    matrix,
//                    true
//                )
                onPhotoTaken(rotatedBitmap)
            }

            override fun onError(exception: ImageCaptureException) {
                super.onError(exception)
                Log.e("Camera", "Couldn't take photo: ", exception)
            }
        },
//        object: ImageCapture.OnImageSavedCallback{
//            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
//                TODO("Not yet implemented")
//
//            }
//
//            override fun onError(exception: ImageCaptureException) {
//                Log.e(this.javaClass.name, "ImageCapture onError : ${exception.message}")
//            }
//
//        }
    )
}

