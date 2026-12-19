package br.edu.utfpr.bill_splitter_mvp.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.utfpr.bill_splitter_mvp.model.Expense
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests (run on the device): SQLite.
 * Each test uses its own temporary database, so the real app data is never touched.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseHandlerTest {

    private lateinit var context : Context
    private lateinit var banco : DatabaseHandler
    private val testDatabase = "test_db_" + System.nanoTime() + ".sqlite"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        banco = DatabaseHandler( context, testDatabase )
    }

    @After
    fun tearDown() {
        banco.close()
        context.deleteDatabase( testDatabase )
    }

    // ---------------------------------------------------------------- people

    @Test
    fun registerPerson_savesInBothTables() {
        assertTrue( banco.registerPerson( "Maria da Silva" ) )

        assertEquals( listOf( "Maria da Silva" ), banco.getAllPeople().map { it.name } )
        assertEquals( listOf( "Maria da Silva" ), banco.getSplitParticipants().map { it.name } )
    }

    @Test
    fun registerPerson_trimsTheName() {
        banco.registerPerson( "  Maria da Silva  " )

        assertEquals( "Maria da Silva", banco.getSplitParticipants().first().name )
    }

    @Test
    fun registerPerson_rejectsEmptyOrBlankName() {
        assertFalse( banco.registerPerson( "" ) )
        assertFalse( banco.registerPerson( "   " ) )

        assertTrue( banco.getAllPeople().isEmpty() )
        assertTrue( banco.getSplitParticipants().isEmpty() )
    }

    @Test
    fun registerPerson_rejectsDuplicateIgnoringCase() {
        assertTrue( banco.registerPerson( "Maria da Silva" ) )
        assertFalse( banco.registerPerson( "maria da silva" ) )

        assertEquals( 1, banco.getSplitParticipants().size )
        assertEquals( 1, banco.getAllPeople().size )
    }

    @Test
    fun registerPerson_afterClearBill_canBeAddedAgainWithoutDuplicatingTheHistory() {
        banco.registerPerson( "Maria da Silva" )
        banco.clearBill()

        assertTrue( banco.registerPerson( "Maria da Silva" ) )

        assertEquals( 1, banco.getAllPeople().size )
        assertEquals( 1, banco.getSplitParticipants().size )
    }

    @Test
    fun getAllPeople_isSortedByNameIgnoringCase() {
        banco.registerPerson( "pedro lima" )
        banco.registerPerson( "Ana Souza" )
        banco.registerPerson( "José Pereira" )

        assertEquals( listOf( "Ana Souza", "José Pereira", "pedro lima" ), banco.getAllPeople().map { it.name } )
    }

    // -------------------------------------------------------------- expenses

    @Test
    fun insertExpense_sharedIgnoresThePayer() {
        banco.insertExpense( Expense( amount = 45.0, shared = true, payer = "Maria da Silva" ) )

        val saved = banco.getExpenses().first()
        assertTrue( saved.shared )
        assertNull( saved.payer )
    }

    @Test
    fun insertExpense_individualKeepsThePayer() {
        banco.insertExpense( Expense( amount = 10.0, shared = false, payer = "José Pereira" ) )

        val saved = banco.getExpenses().first()
        assertFalse( saved.shared )
        assertEquals( "José Pereira", saved.payer )
        assertEquals( 10.0, saved.amount, 0.0 )
    }

    @Test
    fun getExpenses_returnsInInsertOrderWithGeneratedIds() {
        banco.insertExpense( Expense( amount = 45.0, shared = true ) )
        banco.insertExpense( Expense( amount = 15.0, shared = true ) )
        banco.insertExpense( Expense( amount = 10.0, shared = false, payer = "José Pereira" ) )

        val expenses = banco.getExpenses()
        assertEquals( listOf( 45.0, 15.0, 10.0 ), expenses.map { it.amount } )
        assertEquals( 3, expenses.map { it.id }.toSet().size )
    }

    // ------------------------------------------------------------ new bill

    @Test
    fun clearBill_removesExpensesAndParticipantsButKeepsTheHistory() {
        banco.registerPerson( "Maria da Silva" )
        banco.insertExpense( Expense( amount = 45.0, shared = true ) )

        banco.clearBill()

        assertTrue( banco.getExpenses().isEmpty() )
        assertTrue( banco.getSplitParticipants().isEmpty() )
        assertEquals( listOf( "Maria da Silva" ), banco.getAllPeople().map { it.name } )
    }
}
