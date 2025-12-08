package com.example.beetag_app_new

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import android.util.Size
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.Thread.sleep
import kotlin.time.Duration.Companion.milliseconds
import androidx.core.graphics.scale

//Size of the final picture
const val FINAL_WIDTH = 800
const val ASPECT_RATIO = 3f/4f
const val FINAL_HEIGHT = (FINAL_WIDTH.toFloat()/ ASPECT_RATIO).toInt()

@Composable
fun CameraScreen(modifier : Modifier = Modifier, viewModel: BeeViewModel , onPhotoTakenNavigate: () -> Unit){

    // Intervalscan will turn off when Composable gets out of focus
    DisposableEffect(Unit){
        onDispose{
            viewModel.setIntervalCheckedState(false)
            Log.d("CameraScreen/onDispose","onDispose Triggered intervalState = false")
        }
    }



    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(
                CameraController.IMAGE_CAPTURE //or
//                        CameraController.VIDEO_CAPTURE
            )
            imageCaptureTargetSize = CameraController.OutputSize(Size(FINAL_WIDTH, FINAL_HEIGHT))

        }
    }


    val showMessageState by viewModel.showMessageState.collectAsState()
    val intervalCheckedState by viewModel.intervalCheckedState.collectAsState()
    val beeBitmapInterval by viewModel.bitmapInterval.collectAsState()
    val overLaySize = 40


    LaunchedEffect(beeBitmapInterval) {
        if(intervalCheckedState) {
            takePhoto(
                controller = controller,
                onPhotoTaken = { bitmap -> viewModel.decodeBitmapSetBeeBitmapInterval(bitmap)},
                applicationContext = context
            )
        }
    }

    Box(
        modifier = modifier
    ) {
        Box(modifier = Modifier
            .wrapContentSize()
            .aspectRatio(ASPECT_RATIO)
            .fillMaxWidth()
        ) {
            BoxWithConstraints {
                val maxWith = this.maxWidth.value
                val maxHeight = this.maxHeight.value
                CameraPreview(
                    controller = controller,
                    modifier =
//                        Modifier.run {
//                            controller.imageCaptureTargetSize?.let {
//                                it.resolution?.let { res ->
//                                    val ratio = res.width.toFloat() / res.height.toFloat()
//                                    Log.d("CameraPreview ", "ratio is $ratio")
//                                    aspectRatio(ratio)
//                                }
//                            }
//                        } ?: Modifier.run {
//                            Log.d("CameraPreview ", "no ratio set")
//                            Modifier.fillMaxSize()
//                        }
                        Modifier.fillMaxSize()
                )
                Canvas(Modifier.align(Alignment.Center).fillMaxWidth(30f/ FINAL_WIDTH).fillMaxHeight()){
                    drawCircle(
                        color = Color.Green,
                        style = Stroke(2.5f),
                    )
                }
//                Canvas(Modifier.align(Alignment.Center).fillMaxWidth(80f/ FINAL_WIDTH).fillMaxHeight()){
//                    drawCircle(
//                        color = Color.Red,
//                        style = Stroke(2.5f),
//                    )
//                }

                beeBitmapInterval.tags.forEach { apiTag ->
                    val scaledX =
                        (apiTag.position.xPos.toFloat() / beeBitmapInterval.bitmap.width.toFloat()) * beeBitmapInterval.bitmap.width
                    val scaledY =
                        (apiTag.position.yPos.toFloat() / beeBitmapInterval.bitmap.height.toFloat()) * beeBitmapInterval.bitmap.height

                    Row(
                        modifier = Modifier
                            .wrapContentSize()
                            .offset(
                                x = ((apiTag.position.xPos.toFloat() / beeBitmapInterval.bitmap.width.toFloat()) * maxWith - overLaySize / 2).dp,
                                y = ((apiTag.position.yPos.toFloat() / beeBitmapInterval.bitmap.height.toFloat()) * maxHeight - overLaySize / 2).dp
                            )

                    ) {
                        Box(
                            modifier = Modifier
                                .size(overLaySize.dp)
                                .border(
                                    2.dp,
                                    Color.Cyan,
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

            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IconButton(
                modifier = Modifier,
                onClick = {viewModel.setShowMessageState(true)}
            ) {
                Icon(
                    modifier = Modifier.size(100.dp),
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Information"
                )
            }
            IconButton(
                onClick = {
                    takePhoto(
                        controller = controller,
                        onPhotoTaken = {bitmap ->
                            viewModel.setSelectedBitmap(viewModel.onTakePhoto(bitmap))
                            onPhotoTakenNavigate()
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
            Switch(
                checked = intervalCheckedState,
                onCheckedChange = {
                    viewModel.setIntervalCheckedState(it)
                    if(it) {
                            takePhoto(
                                controller = controller,
                                onPhotoTaken = { bitmap -> viewModel.decodeBitmapSetBeeBitmapInterval(bitmap)},
                                applicationContext = context
                            )
                    }else viewModel.setResetBitmapInterval()


                }
            )
        }


        if(showMessageState){
            InfoMessage() {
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
    onPhotoTaken: (Bitmap) -> Unit
) {
    controller.takePicture(
        ContextCompat.getMainExecutor(applicationContext),
        object : ImageCapture.OnImageCapturedCallback(){
            override fun onCaptureSuccess(image: ImageProxy) {
                super.onCaptureSuccess(image)

                val scaled = image.toBitmap().scale(FINAL_WIDTH, FINAL_HEIGHT)
                onPhotoTaken(scaled)
                image.close()
//
//
//                val matrix = Matrix().apply {
//                    postRotate(image.imageInfo.rotationDegrees.toFloat())
//                }
//
//
//                val rotatedBitmap = Bitmap.createBitmap(
//                    image.toBitmap(),
//                    0,
//                    0,
//                    image.width,
//                    image.height,
//                    matrix,
//                    true
//                )
//
//                onPhotoTaken(rotatedBitmap)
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

