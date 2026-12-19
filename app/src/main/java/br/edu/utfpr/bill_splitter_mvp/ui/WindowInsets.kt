package br.edu.utfpr.bill_splitter_mvp.ui

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Keeps the content out of the status and navigation bars (edge-to-edge screens).
 *
 * @param includeKeyboard when true the content also stays above the keyboard
 */
fun View.applySystemBarsPadding(includeKeyboard: Boolean = false) {
    ViewCompat.setOnApplyWindowInsetsListener( this ) { v, insets ->
        val systemBars = insets.getInsets( WindowInsetsCompat.Type.systemBars() )
        val keyboard = insets.getInsets( WindowInsetsCompat.Type.ime() )
        val bottom = if ( includeKeyboard ) maxOf( systemBars.bottom, keyboard.bottom ) else systemBars.bottom
        v.setPadding( systemBars.left, systemBars.top, systemBars.right, bottom )
        insets
    }
}
