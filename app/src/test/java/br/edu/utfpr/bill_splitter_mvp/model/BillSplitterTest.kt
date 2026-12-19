package br.edu.utfpr.bill_splitter_mvp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests (run on the computer): the split rule of the assignment (Q4). */
class BillSplitterTest {

    private val people = listOf( Person( 1, "Maria da Silva" ), Person( 2, "José Pereira" ), Person( 3, "Pedro Lima" ) )

    private val dinner = Expense( amount = 45.0, shared = true )
    private val drinks = Expense( amount = 15.0, shared = true )

    private fun amounts(shares: List<Share>) = shares.map { it.amount }

    @Test
    fun sharedExpenses_areDividedEquallyAmongEveryone() {
        // example of the assignment: dinner 45 + shared drinks 15, 3 people -> 20 each
        val shares = BillSplitter.split( people, listOf( dinner, drinks ) )

        assertEquals( listOf( 20.0, 20.0, 20.0 ), amounts( shares ) )
        assertEquals( 60.0, BillSplitter.total( listOf( dinner, drinks ) ), 0.0 )
    }

    @Test
    fun individualExpense_isChargedOnlyToThePayer() {
        // example of the assignment: José pays 10 more -> 20, 30, 20 (total 70)
        val expenses = listOf( dinner, drinks, Expense( amount = 10.0, shared = false, payer = "José Pereira" ) )

        val shares = BillSplitter.split( people, expenses )

        assertEquals( listOf( 20.0, 30.0, 20.0 ), amounts( shares ) )
        assertEquals( 70.0, shares.sumOf { it.amount }, 0.0 )
        assertEquals( 70.0, BillSplitter.total( expenses ), 0.0 )
    }

    @Test
    fun result_keepsTheNamesInTheOrderOfTheParticipants() {
        val shares = BillSplitter.split( people, listOf( dinner ) )

        assertEquals( listOf( "Maria da Silva", "José Pereira", "Pedro Lima" ), shares.map { it.name } )
    }

    @Test
    fun leftoverCents_areGivenToTheFirstPeopleAndTheSumIsExact() {
        // 10.00 / 3 does not divide: 3.34 + 3.33 + 3.33
        val shares = BillSplitter.split( people, listOf( Expense( amount = 10.0, shared = true ) ) )

        assertEquals( listOf( 3.34, 3.33, 3.33 ), amounts( shares ) )
        assertEquals( 10.0, shares.sumOf { Math.round( it.amount * 100 ) } / 100.0, 0.0 )
    }

    @Test
    fun severalIndividualExpenses_ofTheSamePerson_areAdded() {
        val expenses = listOf(
            Expense( amount = 10.0, shared = false, payer = "Pedro Lima" ),
            Expense( amount = 5.5, shared = false, payer = "Pedro Lima" )
        )

        assertEquals( listOf( 0.0, 0.0, 15.5 ), amounts( BillSplitter.split( people, expenses ) ) )
    }

    @Test
    fun payerName_isMatchedIgnoringCaseAndSpaces() {
        val expenses = listOf( Expense( amount = 8.0, shared = false, payer = "  josé pereira " ) )

        assertEquals( listOf( 0.0, 8.0, 0.0 ), amounts( BillSplitter.split( people, expenses ) ) )
    }

    @Test
    fun payerOutsideTheParticipants_isAddedAtTheEnd() {
        val expenses = listOf( Expense( amount = 12.0, shared = false, payer = "Ana Souza" ) )

        val shares = BillSplitter.split( people, expenses )

        assertEquals( 4, shares.size )
        assertEquals( Share( "Ana Souza", 12.0, 12.0 ), shares.last() )
    }

    @Test
    fun share_tellsHowMuchComesFromTheOwnIndividualExpenses() {
        val expenses = listOf( dinner, Expense( amount = 10.0, shared = false, payer = "José Pereira" ) )

        val shares = BillSplitter.split( people, expenses )

        assertEquals( listOf( 0.0, 10.0, 0.0 ), shares.map { it.individual } )
        assertEquals( 25.0, shares[1].amount, 0.0 )   // 15 of the dinner + 10 own
    }

    @Test
    fun sharedTotal_addsOnlyTheSharedExpenses() {
        val expenses = listOf( dinner, drinks, Expense( amount = 10.0, shared = false, payer = "José Pereira" ) )

        assertEquals( 60.0, BillSplitter.sharedTotal( expenses ), 0.0 )
    }

    @Test
    fun withoutExpenses_everyoneOwesZero() {
        assertEquals( listOf( 0.0, 0.0, 0.0 ), amounts( BillSplitter.split( people, emptyList() ) ) )
        assertEquals( 0.0, BillSplitter.total( emptyList() ), 0.0 )
    }

    @Test
    fun withoutParticipants_theResultIsEmpty() {
        assertTrue( BillSplitter.split( emptyList(), listOf( dinner ) ).isEmpty() )
    }

    @Test
    fun onePerson_paysEverything() {
        val shares = BillSplitter.split( listOf( people.first() ), listOf( dinner, Expense( amount = 5.0, shared = false, payer = "Maria da Silva" ) ) )

        assertEquals( listOf( 50.0 ), amounts( shares ) )
    }
}
