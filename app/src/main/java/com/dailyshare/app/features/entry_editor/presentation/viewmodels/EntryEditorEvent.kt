package com.dailyshare.app.features.entry_editor.presentation.viewmodels

sealed interface EntryEditorEvent {
    data object Saved : EntryEditorEvent
    data class Message(val text: String) : EntryEditorEvent
}
