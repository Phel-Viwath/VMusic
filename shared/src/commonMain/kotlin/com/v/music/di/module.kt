package com.v.music.di

import com.v.music.data.local.getFavoriteDao
import com.v.music.data.local.getMusicDatabase
import com.v.music.data.local.getPlaylistDao
import com.v.music.data.repository.MusicRepositoryImp
import com.v.music.domain.repository.MusicRepository
import com.v.music.domain.use_case.album_use_case.AlbumUseCase
import com.v.music.domain.use_case.album_use_case.GetAlbumMusicUseCase
import com.v.music.domain.use_case.album_use_case.GetAlbumsUseCase
import com.v.music.domain.use_case.favorite_use_case.AddFavorUseCase
import com.v.music.domain.use_case.favorite_use_case.FavoriteUseCase
import com.v.music.domain.use_case.favorite_use_case.GetFavorByIdUseCase
import com.v.music.domain.use_case.favorite_use_case.GetFavorsUseCase
import com.v.music.domain.use_case.favorite_use_case.RemoveFavorUseCase
import com.v.music.domain.use_case.music_use_case.DeleteMusicsUseCase
import com.v.music.domain.use_case.music_use_case.GetMusicsUseCase
import com.v.music.domain.use_case.music_use_case.MusicUseCase
import com.v.music.presentation.bottom_sheet_menu.BottomSheetMenuViewModel
import com.v.music.presentation.music_list_page.MusicViewModel
import com.v.music.presentation.permission.PermissionsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.viewModel
import kotlin.coroutines.EmptyCoroutineContext.get

expect fun platformModule() : Module

val sharedModule = module {
    singleOf(::MusicRepositoryImp).bind<MusicRepository>()
    single { getMusicDatabase(get()) }
    single { getFavoriteDao(get()) }
    single { getPlaylistDao(get()) }

    //
    factory { GetMusicsUseCase(get()) }
    factory { DeleteMusicsUseCase(get()) }
    factory {
        MusicUseCase(get(), get())
    }

    factory { GetAlbumsUseCase(get()) }
    factory { GetAlbumMusicUseCase(get()) }
    factory {
        AlbumUseCase(get(), get())
    }

    factory { AddFavorUseCase(get()) }
    factory { GetFavorByIdUseCase(get()) }
    factory { GetFavorsUseCase(get()) }
    factory { RemoveFavorUseCase(get()) }
    factory {
        FavoriteUseCase(
            addFavorUseCase = get(),
            getFavorByIdUseCase = get(),
            getFavorsUseCase = get(),
            removeFavorUseCase = get()
        )
    }

    viewModelOf(::MusicViewModel)
    viewModelOf(::BottomSheetMenuViewModel)
    viewModel { param ->
        PermissionsViewModel(param.get())
    }
}
