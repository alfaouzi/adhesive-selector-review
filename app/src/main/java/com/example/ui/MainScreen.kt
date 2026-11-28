package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AdhesiveGuideScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.MaterialSelectionScreen
import com.example.ui.screens.SearchScreen

enum class AppTab(
    val titleAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    SELECTION("اختيار المواد", Icons.Filled.Category, Icons.Outlined.Category, "tab_selection"),
    SEARCH("البحث", Icons.Filled.Search, Icons.Outlined.Search, "tab_search"),
    FAVORITES("المحفوظات", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "tab_favorites"),
    GUIDE("دليل الغراء", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "tab_guide")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AdhesiveViewModel) {
    var currentTab by remember { mutableStateOf(AppTab.SELECTION) }
    var selectedGuideFamilyId by remember { mutableStateOf<String?>(null) }

    val materialA by viewModel.materialA.collectAsStateWithLifecycle()
    val materialB by viewModel.materialB.collectAsStateWithLifecycle()
    val plasticSubtype by viewModel.plasticSubtype.collectAsStateWithLifecycle()
    val rubberSubtype by viewModel.rubberSubtype.collectAsStateWithLifecycle()
    val currentRecommendation by viewModel.currentRecommendation.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val favoriteRecords by viewModel.favoriteRecords.collectAsStateWithLifecycle()

    // BackHandler: If user is on a sub-tab, pressing back returns to Selection tab
    BackHandler(enabled = currentTab != AppTab.SELECTION) {
        currentTab = AppTab.SELECTION
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "الغراء المناسب",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.testTag("app_top_bar")
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("app_bottom_bar")
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.titleAr
                            )
                        },
                        label = { Text(tab.titleAr) },
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.SELECTION -> {
                    MaterialSelectionScreen(
                        materialA = materialA,
                        materialB = materialB,
                        plasticSubtype = plasticSubtype,
                        rubberSubtype = rubberSubtype,
                        currentRecommendation = currentRecommendation,
                        isFavorite = isFavorite,
                        onSelectMaterialA = { viewModel.selectMaterialA(it) },
                        onSelectMaterialB = { viewModel.selectMaterialB(it) },
                        onSwapMaterials = { viewModel.swapMaterials() },
                        onSelectPlasticSubtype = { viewModel.selectPlasticSubtype(it) },
                        onSelectRubberSubtype = { viewModel.selectRubberSubtype(it) },
                        onToggleFavorite = { viewModel.toggleFavorite() },
                        onOpenGuide = { familyId -> selectedGuideFamilyId = familyId; currentTab = AppTab.GUIDE }
                    )
                }

                AppTab.SEARCH -> {
                    SearchScreen(
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        onQueryChanged = { viewModel.onSearchQueryChanged(it) },
                        isFavorite = { key -> favoriteRecords.any { it.pairKey == key } },
                        onToggleFavorite = { key ->
                            // Temporarily set and toggle
                            val record = searchResults.firstOrNull { it.pairKey == key }
                            if (record != null) {
                                viewModel.selectMaterialA(record.materialA)
                                viewModel.selectMaterialB(record.materialB)
                                viewModel.toggleFavorite()
                            }
                        }
                    )
                }

                AppTab.FAVORITES -> {
                    FavoritesScreen(
                        favorites = favoriteRecords,
                        onToggleFavorite = { key ->
                            val record = favoriteRecords.firstOrNull { it.pairKey == key }
                            if (record != null) {
                                viewModel.selectMaterialA(record.materialA)
                                viewModel.selectMaterialB(record.materialB)
                                viewModel.toggleFavorite()
                            }
                        }
                    )
                }

                AppTab.GUIDE -> {
                    AdhesiveGuideScreen(selectedFamilyId = selectedGuideFamilyId)
                }
            }
        }
    }
}
