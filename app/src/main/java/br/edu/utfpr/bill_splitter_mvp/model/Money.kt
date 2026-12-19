package br.edu.utfpr.bill_splitter_mvp.model

import java.text.NumberFormat
import java.util.Locale

/** Amounts typed by the user and shown on screen (always in reais). */
object Money {

    private val BRAZIL = Locale.forLanguageTag( "pt-BR" )

    /**
     * Reads "10", "10.5", "10,50" or "1.234,56". Returns null when it is not a number.
     * The result is rounded to cents.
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

    /** 45.0 -> "R$ 45,00" */
    fun format(value: Double): String = NumberFormat.getCurrencyInstance( BRAZIL ).format( value )
}
