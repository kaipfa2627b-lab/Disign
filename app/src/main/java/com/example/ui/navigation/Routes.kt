package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object TrailerRoute

@Serializable
data object CrewRoute

@Serializable
data object IconsRoute

@Serializable
data object StudioRoute

@Serializable
data class CharacterDetailRoute(val characterId: String)
