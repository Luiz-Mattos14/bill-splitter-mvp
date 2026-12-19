package br.edu.utfpr.bill_splitter_mvp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests (run on the computer, no device): model classes. */
class ModelTest {

    @Test
    fun person_defaultIdIsZero() {
        val person = Person( name = "Maria da Silva" )

        assertEquals( 0L, person.id )
        assertEquals( "Maria da Silva", person.name )
    }

    @Test
    fun person_sameValuesAreEqual() {
        assertEquals( Person( 1, "Maria da Silva" ), Person( 1, "Maria da Silva" ) )
    }

    @Test
    fun expense_defaultsAreNewAndWithoutPayer() {
        val expense = Expense( amount = 45.0, shared = true )

        assertEquals( 0L, expense.id )
        assertNull( expense.payer )
        assertNull( expense.description )
        assertTrue( expense.shared )
    }

    @Test
    fun expense_individualKeepsThePayer() {
        val expense = Expense( amount = 10.0, shared = false, payer = "José Pereira" )

        assertFalse( expense.shared )
        assertEquals( "José Pereira", expense.payer )
    }

    @Test
    fun expense_copyChangesOnlyTheGivenField() {
        val original = Expense( 1, 10.0, false, "José Pereira" )
        val changed = original.copy( amount = 12.5 )

        assertEquals( 12.5, changed.amount, 0.0 )
        assertEquals( original.payer, changed.payer )
        assertEquals( original.id, changed.id )
    }
}
