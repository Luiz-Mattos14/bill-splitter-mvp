package br.edu.utfpr.bill_splitter_mvp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Unit tests (run on the computer): amounts typed by the user and shown on screen. */
class MoneyTest {

    @Test
    fun parse_acceptsCommaAndDot() {
        assertEquals( 10.5, Money.parse( "10,50" )!!, 0.0 )
        assertEquals( 10.5, Money.parse( "10.50" )!!, 0.0 )
        assertEquals( 45.0, Money.parse( "45" )!!, 0.0 )
    }

    @Test
    fun parse_acceptsThousandSeparator() {
        assertEquals( 1234.56, Money.parse( "1.234,56" )!!, 0.0 )
    }

    @Test
    fun parse_ignoresSpacesAround() {
        assertEquals( 15.0, Money.parse( "  15,00 " )!!, 0.0 )
    }

    @Test
    fun parse_roundsToCents() {
        assertEquals( 10.01, Money.parse( "10,006" )!!, 0.0 )
    }

    @Test
    fun parse_rejectsEmptyAndNotNumbers() {
        assertNull( Money.parse( "" ) )
        assertNull( Money.parse( "   " ) )
        assertNull( Money.parse( "abc" ) )
        assertNull( Money.parse( "NaN" ) )
        assertNull( Money.parse( "Infinity" ) )
    }

    @Test
    fun format_showsReaisWithTwoDecimals() {
        // the currency formatter separates "R$" and the number with a no-break space
        assertEquals( "R$ 45,00", Money.format( 45.0 ).replace( '\u00A0', ' ' ) )
        assertEquals( "R$ 1.234,56", Money.format( 1234.56 ).replace( '\u00A0', ' ' ) )
    }
}
