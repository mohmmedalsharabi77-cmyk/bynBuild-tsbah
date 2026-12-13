package com.example.navigation

import kotlinx.serialization.Serializable

@Serializable
object SplashRoute

@Serializable
object DashboardRoute

@Serializable
object TasbihRoute

@Serializable
object AdhkarRoute

@Serializable
data class AdhkarCategoryRoute(val categoryId: String)

@Serializable
object SmartListsRoute

@Serializable
object StatsRoute

@Serializable
object SettingsRoute

@Serializable
object RemindersRoute

@Serializable
object AboutRoute
