package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import br.edu.utfpr.bill_splitter_mvp.model.Expense
import br.edu.utfpr.bill_splitter_mvp.model.Money
import org.hamcrest.Matchers.allOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented tests (run on the device): split the bill screen (Q4). */
@RunWith(AndroidJUnit4::class)
class SplitBillTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val database = DatabaseHandler.getInstance( context )

    @Before
    fun clearBill() {
        database.clearBill()
    }

    // example of the assignment: dinner 45 + shared drinks 15 (3 people) + 10 paid by José
    private fun fillExampleBill() {
        database.registerPerson( "Maria da Silva" )
        database.registerPerson( "José Pereira" )
        database.registerPerson( "Pedro Lima" )
        database.insertExpense( Expense( amount = 45.0, shared = true ) )
        database.insertExpense( Expense( amount = 15.0, shared = true ) )
        database.insertExpense( Expense( amount = 10.0, shared = false, payer = "José Pereira" ) )
    }

    private fun inList(text: String) = allOf( withText( text ), isDescendantOfA( withId( R.id.lvSplit ) ) )

    @Test
    fun menu_splitBillCardOpensTheScreen() {
        ActivityScenario.launch( MainActivity::class.java ).use {
            onView( withId( R.id.cvSplitBill ) ).perform( click() )

            onView( withId( R.id.tvEmpty ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun splitBill_showsEachPersonAndTheirAmount() {
        fillExampleBill()

        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( inList( "Maria da Silva" ) ).check( matches( isDisplayed() ) )
            onView( inList( "José Pereira" ) ).check( matches( isDisplayed() ) )
            onView( inList( "Pedro Lima" ) ).check( matches( isDisplayed() ) )

            // 20, 30 and 20: the two people who only share appear with the same amount
            onView( inList( Money.format( 30.0 ) ) ).check( matches( isDisplayed() ) )
            onView( inList( context.getString( R.string.split_includes, Money.format( 10.0 ) ) ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun splitBill_showsTheTotalAndTheSharedPart() {
        fillExampleBill()

        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( withId( R.id.tvTotal ) )
                .check( matches( withText( context.getString( R.string.split_total, Money.format( 70.0 ) ) ) ) )
            onView( withId( R.id.tvSharedInfo ) ).check( matches( withText(
                context.resources.getQuantityString( R.plurals.split_shared_info, 3, Money.format( 60.0 ), 3, Money.format( 20.0 ) )
            ) ) )
            onView( withId( R.id.tvPeopleCount ) ).check( matches( withText(
                context.resources.getQuantityString( R.plurals.participants_count, 3, 3 )
            ) ) )
        }
    }

    @Test
    fun splitBill_withoutPeople_showsOnlyTheHint() {
        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( withId( R.id.tvEmpty ) ).check( matches( withText( R.string.register_people_first ) ) )
            onView( withId( R.id.lvSplit ) ).check( matches( withEffectiveVisibility( Visibility.GONE ) ) )
            onView( withId( R.id.cvSummary ) ).check( matches( withEffectiveVisibility( Visibility.GONE ) ) )
        }
    }

    @Test
    fun splitBill_withPeopleButNoExpenses_showsOnlyTheHint() {
        database.registerPerson( "Maria da Silva" )

        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( withId( R.id.tvEmpty ) ).check( matches( withText( R.string.split_no_expenses ) ) )
            onView( withId( R.id.lvSplit ) ).check( matches( withEffectiveVisibility( Visibility.GONE ) ) )
        }
    }

    @Test
    fun newBill_buttonIsHiddenWhenThereIsNothingToClear() {
        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( withId( R.id.btNewBill ) ).check( matches( withEffectiveVisibility( Visibility.GONE ) ) )
        }
    }

    @Test
    fun newBill_cancelKeepsEverything() {
        fillExampleBill()

        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( withId( R.id.btNewBill ) ).perform( click() )
            onView( withText( R.string.cancel ) ).inRoot( isDialog() ).perform( click() )

            assertEquals( 3, database.getSplitParticipants().size )
            assertEquals( 3, database.getExpenses().size )
            onView( withId( R.id.tvTotal ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun newBill_confirmClearsTheBillButKeepsTheNameHistory() {
        fillExampleBill()

        ActivityScenario.launch( SplitBillActivity::class.java ).use {
            onView( withId( R.id.btNewBill ) ).perform( click() )
            onView( withText( R.string.new_bill ) ).inRoot( isDialog() ).perform( click() )

            assertTrue( database.getSplitParticipants().isEmpty() )
            assertTrue( database.getExpenses().isEmpty() )
            assertTrue( database.getAllPeople().any { it.name == "Maria da Silva" } )

            onView( withId( R.id.tvEmpty ) ).check( matches( withText( R.string.register_people_first ) ) )
            onView( withId( R.id.btNewBill ) ).check( matches( withEffectiveVisibility( Visibility.GONE ) ) )
        }
    }
}
