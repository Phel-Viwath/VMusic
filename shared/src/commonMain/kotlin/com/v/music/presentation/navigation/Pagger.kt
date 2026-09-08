package com.v.music.presentation.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.v.music.domain.model.Music
import com.v.music.presentation.music_list_page.MusicListScreenRoot
import com.v.music.presentation.ui.component.MainTopBar
import com.v.music.presentation.ui.component.TabBar
import kotlinx.coroutines.launch

@Composable
fun AppPager() {
    val pagerState = rememberPagerState(pageCount = { 3 }, initialPage = 0)
    val scope = rememberCoroutineScope()
    val selectedTab = pagerState.currentPage

    var selectedMusicForMenu by remember { mutableStateOf<Music?>(null) }
    val isShowSortMenu = selectedTab == 0


    Scaffold(
        modifier = Modifier,
        topBar = {
            MainTopBar(
                isShowSortMenu = isShowSortMenu,
                selectedOption = selectedOrder,
                onSearchIconClick = {
                    navController.navigate(
                        Routes.SearchScreen.route,
                    )
                },
                currentOrderOption = { order ->
                    coroutinesScope.launch {
                        viewModel.onEvent(MusicEvent.Order(order))
                        delay(500)
                        viewModel.onEvent(MusicEvent.GetOrder)
                        delay(500)
                        viewModel.onEvent(MusicEvent.OnLoadMusic)
                    }
                }
            )
        },
        bottomBar = {

        },
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()){
            TabBar(
                selectedTabIndex = selectedTab,
                onTabSelected = {
                    scope.launch {
                        pagerState.animateScrollToPage(it)
                    }
                }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxHeight()
            ){ page ->
                when(page) {
                    0 -> MusicListScreenRoot()
                    1 -> {}
                    2 -> {}
                }
            }

        }
    }
}