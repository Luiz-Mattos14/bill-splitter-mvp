package br.edu.utfpr.bill_splitter_mvp.model

import java.text.NumberFormat
import java.util.Locale

/** Amounts typed by the user and shown on screen (always in reais). */
object Money {

    private val BRAZIL = Locale.forLanguageTag( "pt-BR" )

    /**
     * Reads "10", "10.5", "10,50" or "1.234,56" and rounds the result to cents.
     *
     * @param text amount as typed by the user
     * @return the amount, or null when it is not a number
     */
    fun parse(text: String): Double? {
        val clean = text.trim().replace( " ", "" )
        if ( clean.isEmpty() ) return null

        // with a comma, the dots are thousand separators
        val normalized = if ( clean.contains( ',' ) ) clean.replace( ".", "" ).replace( ',', '.' ) else clean

        val value = normalized.toDoubleOrNull() ?: return null
        if ( !value.isFinite() ) return null
        return Math.round( value * 100 ) / 100.0
    }

    /**
     * Formats an amount in reais, for example 45.0 -> "R$ 45,00".
     *
     * @param value amount in reais
     * @return text ready to show on screen
     */
    fun format(value: Double): String = NumberFormat.getCurrencyInstance( BRAZIL ).format( value )
}
