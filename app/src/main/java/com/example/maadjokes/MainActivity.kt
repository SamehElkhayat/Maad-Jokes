package com.example.maadjokes

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.example.maadjokes.ui.theme.MaadJokesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel()
        setContent {
            MaadJokesTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NotificationButton(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    fun createNotificationChannel() {
        val channel = NotificationChannel(
            "joke",
            "Joke",
            NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "joke"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

    }
}
@SuppressLint("MissingPermission")
fun showNotification(context: Context){
    val jokes = arrayOf(
        "An Android Developer had a new child called him Kotlin with \"Koty\" as a nickname (Koty Koty Koo!)",
        "Developers found a Java Developer who was trying to \"drink\" the language.",
        "A hungry Android Developer was trying to make an order from a restaurant, so he ordered a large \"compose\" burger.",
        "An iOS developer wanted to make a \"Swift\" career."
    )
    val joke = jokes.random()
    val link  = "https://play.google.com/store/apps/details?id=com.elkhayat.momenpro"
    val intent = Intent(Intent.ACTION_VIEW, link.toUri())

    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat
        .Builder(context, "joke")
        .setSmallIcon(R.drawable.ic_haha)
        .setContentTitle("Jokes")
        .setContentText(joke)
        .setLargeIcon(Icon.createWithResource(context, R.drawable.ic_haha))
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setStyle(NotificationCompat.BigTextStyle().bigText(joke))
        .setContentIntent(pendingIntent)
        .build()

    NotificationManagerCompat.from(context).notify(1, notification)

}
@Composable
fun NotificationButton( modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isDialogShown by remember { mutableStateOf(false) }

    if (isDialogShown)
        PermissionDeniedDialog {
            isDialogShown = false
        }

    val handler = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted){
            //show notification
            showNotification(context)
        } else {
            //show dialog to user to grant permission has allowed and deny
            isDialogShown = true

        }
    }


    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center

    ) {
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    handler.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                else{
                    //Show notification
                    showNotification(context)

                }

            },
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(text = "Haha Me")
        }

    }

}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificationButtonPreview() {
    MaadJokesTheme {
        NotificationButton()
    }
}
@Composable
fun PermissionDeniedDialog(modifier: Modifier = Modifier, onClick:() -> Unit){
    val context = LocalContext.current
    AlertDialog(
        modifier = modifier,
        onDismissRequest = { /*TODO*/ }, // isCancelable
        confirmButton = {
            TextButton(
                onClick = {
                    //intent to open settings
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    context.startActivity(intent)

                    //Dismisses the dialog
                    onClick()



                },

            ) {
                Text(
                    text = "Allow",
                )
            }
        }, // setPositiveButton
        dismissButton = {
            TextButton(
                onClick = {
                    //Dismisses the dialog
                    onClick()

                },

                ) {
                Text(
                    text = "Cancel",
                )
            }
        }, // setNegativeButton
        icon = {
            Icon(
                 Icons.Outlined.Notifications,
                contentDescription = "Notification icon"
            )
        },
        title = {
            Text("Feature unavailable")
        },
        text = {
            Text("Without notification permission, you won’t receive jokes from this app. To stay happy, please enable notifications in Settings.")
        }
    )


}
@Preview
@Composable
fun PermissionDeniedDialogPreview() {
    MaadJokesTheme {
        PermissionDeniedDialog {}
    }
}
