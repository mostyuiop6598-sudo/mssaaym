package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.CatalogUiState
import com.example.ui.MainViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SubjectScreen
import com.example.ui.theme.DarkStudyColors
import com.example.ui.theme.HomeStudyColors
import com.example.ui.theme.IbnEstTheme
import com.example.ui.theme.LightStudyColors

private const val ROUTE_HOME = "home"
private const val ROUTE_SUBJECT = "subject/{slug}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            IbnEstApp(
                onUpdateSystemBars = { useDarkIcons ->
                    val style = if (useDarkIcons) {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    } else {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                },
            )
        }
    }
}

@Composable
private fun IbnEstApp(
    onUpdateSystemBars: (useDarkIcons: Boolean) -> Unit,
    vm: MainViewModel = viewModel(),
) {
    val uiState by vm.uiState.collectAsState()
    val savedDark by vm.savedDarkMode.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val isInnerDark = savedDark ?: systemDark

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: ROUTE_HOME
    val isHome = currentRoute == ROUTE_HOME

    val activePalette = when {
        isHome -> HomeStudyColors
        isInnerDark -> DarkStudyColors
        else -> LightStudyColors
    }

    SideEffect {
        onUpdateSystemBars(!activePalette.isDark)
    }

    IbnEstTheme(palette = activePalette) {
        when (val state = uiState) {
            is CatalogUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(activePalette.bg),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = activePalette.amber)
                }
            }

            is CatalogUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(activePalette.bg)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = activePalette.ink,
                        )
                        Button(onClick = { vm.load() }) {
                            Text("حاول مرة أخرى")
                        }
                    }
                }
            }

            is CatalogUiState.Ready -> {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            catalog = state.catalog,
                            onSubjectClick = { slug ->
                                navController.navigate("subject/$slug") {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }

                    composable(
                        route = ROUTE_SUBJECT,
                        arguments = listOf(navArgument("slug") { type = NavType.StringType }),
                    ) { entry ->
                        val slug = entry.arguments?.getString("slug").orEmpty()
                        val subject = state.catalog.subjects.find { it.slug == slug }
                        if (subject != null) {
                            SubjectScreen(
                                subject = subject,
                                isDarkMode = isInnerDark,
                                onToggleTheme = { vm.toggleDarkMode(isInnerDark) },
                                onBackHome = {
                                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                                },
                                loadPdfFile = { assetPath -> vm.getCachedPdf(assetPath) },
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(activePalette.bg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "المادة غير موجودة",
                                    color = activePalette.ink,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
