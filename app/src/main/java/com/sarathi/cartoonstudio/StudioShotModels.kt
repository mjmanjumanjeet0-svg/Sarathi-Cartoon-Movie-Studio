package com.sarathi.cartoonstudio

data class StudioShot(
    val id: String,
    val sceneId: String,
    val order: Int,
    val durationSeconds: Int,
    val shotSize: String,
    val cameraAngle: String,
    val cameraMovement: String,
    val characterIds: List<String> = emptyList(),
    val clothingByCharacter: Map<String, String> = emptyMap(),
    val locationId: String? = null,
    val propIds: List<String> = emptyList(),
    val timeOfDay: String? = null,
    val dialogueCue: String? = null,
    val lighting: String? = null,
    val transition: String? = null
)

data class StudioScene(
    val id: String,
    val title: String,
    val shots: List<StudioShot>
)

data class StudioMovieProject(
    val id: String,
    val title: String,
    val mode: String,
    val language: String,
    val scenes: List<StudioScene>
)
