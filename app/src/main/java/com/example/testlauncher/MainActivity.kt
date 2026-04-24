package com.example.testlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.testlauncher.ui.theme.TestLauncherTheme

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.widget.ImageView

import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

data class AppItem(
    val packageName: String,
    val label: String,
    val icon: Drawable
)

fun getInstalledApps(pm: PackageManager): List<AppItem> {

    val intent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    return pm.queryIntentActivities(intent, 0).map {
        AppItem(
            packageName = it.activityInfo.packageName,
            label = it.loadLabel(pm).toString(),
            icon = it.loadIcon(pm)
        )
    }
}

fun paginate(apps: List<AppItem>): List<List<AppItem>> {
    return apps.chunked(20)
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val apps = getInstalledApps(packageManager)

        val fakeApps = List(100) { index ->
            apps[index % apps.size].copy(
                label = apps[index % apps.size].label + " $index"
            )
        }

        setContent {
            LauncherScreen(fakeApps)
        }
    }
}

@Composable
fun PagerIndicator(
    pageCount: Int,
    currentPage: Int
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center
    ) {

        repeat(pageCount) { index ->

            val isSelected = index == currentPage

            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (isSelected) 10.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected)
                            Color(0xFF4980FF)
                        else
                            Color(0xFFB0B7C3)
                    )
            )
        }
    }
}

@Composable
fun LauncherScreen(allApps: List<AppItem>) {

    val pages = remember(allApps) {
        paginate(allApps)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // 🔹 PAGINAÇÃO
        val pagerState = rememberPagerState (
            pageCount = { pages.size }
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 24.dp
                )
            ) {

                items(pages[page]) { app ->
                    AppItemView(app)
                }
            }
        }

        // 🔹 INDICADOR
        PagerIndicator(
            pageCount = pages.size,
            currentPage = pagerState.currentPage
        )

        // 🔹 DOCK
        DockRow(allApps.take(4))
    }
}

@Composable
fun AppItemView(app: AppItem) {

    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(8.dp)
            .clickable {

                val intent = context.packageManager
                    .getLaunchIntentForPackage(app.packageName)

                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent?.let { context.startActivity(it) }
            }
    ) {

        AndroidView(
            factory = {
                ImageView(it).apply {
                    setImageDrawable(app.icon)
                }
            },
            modifier = Modifier.size(52.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = app.label,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
fun DockRow(apps: List<AppItem>) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
//            .background(Color(0xFFEDEFF3)),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        apps.forEach {
            AppItemView(it)
        }
    }
}