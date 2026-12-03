package com.goldencrust.app.di

import com.goldencrust.app.data.auth.AuthApi
import com.goldencrust.app.data.auth.AuthRepositoryImpl
import com.goldencrust.app.data.auth.KSafeTokenStorage
import com.goldencrust.app.data.favorites.FavoriteRepositoryImpl
import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.local.dao.FavoriteCategoryDao
import com.goldencrust.app.data.local.dao.FavoriteDetailDao
import com.goldencrust.app.data.local.dao.FavoriteImageDao
import com.goldencrust.app.data.local.dao.FavoriteMenuItemDao
import com.goldencrust.app.data.network.API_CLIENT
import com.goldencrust.app.data.network.AUTH_CLIENT
import com.goldencrust.app.data.network.createApiHttpClient
import com.goldencrust.app.data.network.createAuthHttpClient
import com.goldencrust.app.data.onboarding.OnboardingRepositoryImpl
import com.goldencrust.app.domain.auth.AuthRepository
import com.goldencrust.app.domain.auth.SessionEvents
import com.goldencrust.app.domain.auth.TokenStorage
import com.goldencrust.app.domain.auth.login.LoginUseCase
import com.goldencrust.app.domain.auth.logout.LogoutUseCase
import com.goldencrust.app.domain.auth.session.IsLoggedInUseCase
import com.goldencrust.app.domain.auth.validate.ValidatePasswordUseCase
import com.goldencrust.app.domain.auth.validate.ValidateUsernameUseCase
import com.goldencrust.app.domain.onboarding.OnboardingRepository
import com.goldencrust.app.domain.onboarding.edit.SetOnboardingCompletedUseCase
import com.goldencrust.app.domain.onboarding.obtain.IsOnboardingCompletedUseCase
import com.goldencrust.app.presentation.login.LoginViewModel
import com.goldencrust.app.presentation.main.MainViewModel
import com.goldencrust.app.presentation.home.HomeViewModel
import com.goldencrust.app.presentation.onboarding.OnboardingViewModel
import com.goldencrust.app.data.menu.MenuApi
import com.goldencrust.app.data.menu.MenuRepositoryImpl
import com.goldencrust.app.domain.favorites.FavoriteRepository
import com.goldencrust.app.domain.favorites.ObserveFavoriteIdsUseCase
import com.goldencrust.app.domain.favorites.ObserveFavoritesUseCase
import com.goldencrust.app.domain.favorites.ToggleFavoriteUseCase
import com.goldencrust.app.domain.menu.GetMenuItemUseCase
import com.goldencrust.app.domain.menu.GetMenuPageUseCase
import com.goldencrust.app.domain.menu.MenuRepository
import com.goldencrust.app.presentation.favorites.FavoritesViewModel
import com.goldencrust.app.presentation.menu.MenuViewModel
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<Settings> { Settings() }
    single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }

    single<TokenStorage> { KSafeTokenStorage(get()) }
    single { SessionEvents() }
    single(AUTH_CLIENT) { createAuthHttpClient() }
    single { AuthApi(get(AUTH_CLIENT)) }
    single(API_CLIENT) { createApiHttpClient(get(), get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get(API_CLIENT)) }
    single { MenuApi(get(API_CLIENT)) }
    single<MenuRepository> { MenuRepositoryImpl(get()) }
    single<FavoriteMenuItemDao> { get<GoldenCrustDatabase>().favoriteMenuItemDao() }
    single<FavoriteDetailDao> { get<GoldenCrustDatabase>().favoriteDetailDao() }
    single<FavoriteImageDao> { get<GoldenCrustDatabase>().favoriteImageDao() }
    single<FavoriteCategoryDao> { get<GoldenCrustDatabase>().favoriteCategoryDao() }
    single<FavoriteRepository> { FavoriteRepositoryImpl(get(), get(), get(), get(), get(), get()) }

    factory { IsOnboardingCompletedUseCase(get()) }
    factory { SetOnboardingCompletedUseCase(get()) }
    factory { ValidateUsernameUseCase() }
    factory { ValidatePasswordUseCase() }
    factory { LoginUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { IsLoggedInUseCase(get()) }
    factory { GetMenuPageUseCase(get()) }
    factory { GetMenuItemUseCase(get()) }
    factory { ObserveFavoritesUseCase(get()) }
    factory { ObserveFavoriteIdsUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }

    viewModel { OnboardingViewModel(get()) }
    viewModel { MainViewModel(get(), get()) }
    viewModel { HomeViewModel(get()) }
    viewModel { LoginViewModel(get(), get(), get()) }
    viewModel { MenuViewModel(get(), get(), get(), get()) }
    viewModel { FavoritesViewModel(get()) }
}