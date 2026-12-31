package com.galyaminsky.zachetenot.ui.screens.home

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.ui.theme.*

internal data class DirectionPresentation(@param:DrawableRes val icon: Int, val surface: Color, val ink: Color)

internal fun Direction.presentation(): DirectionPresentation = when (this) {
    Direction.SOUNDS_AND_LETTERS -> DirectionPresentation(R.drawable.ic_lucide_audio_lines, SoundsSurface, SoundsInk)
    Direction.WORD -> DirectionPresentation(R.drawable.ic_book_open, Selected, Primary)
    Direction.SPELLING -> DirectionPresentation(R.drawable.ic_lucide_spell_check, SpellingSurface, WarmInk)
    Direction.PARTS_OF_SPEECH -> DirectionPresentation(R.drawable.ic_lucide_shapes, PartsOfSpeechSurface, Success)
    Direction.SENTENCE -> DirectionPresentation(R.drawable.ic_lucide_list_ordered, SentenceSurface, TextPrimary)
    Direction.TEXT -> DirectionPresentation(R.drawable.ic_lucide_file_text, Surface, Primary)
}
