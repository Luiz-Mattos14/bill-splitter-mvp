package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isChecked
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented tests (run on the device): add expense screen (Q3). */
@RunWith(AndroidJUnit4::class)
class AddExpenseTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val database = DatabaseHandler.getInstance( context )

    // starts every test with one person in the split and no expenses
    @Before
    fun prepare() {
        database.clearBill()
        database.registerPerson( "Maria da Silva" )
    }

    private fun addExpense(amount: String) {
        onView( withId( R.id.etAmount ) ).perform( replaceText( amount ), closeSoftKeyboard() )
        onView( withId( R.id.btAddExpense ) ).perform( click() )
    }

    private fun addExpense(amount: String, description: String) {
        onView( withId( R.id.etDescription ) ).perform( replaceText( description ), closeSoftKeyboard() )
        addExpense( amount )
    }

    private fun inList(text: String) = allOf( withText( text ), isDescendantOfA( withId( R.id.lvExpenses ) ) )

    private fun counterText(count: Int) =
        if ( count == 0 ) context.getString( R.string.expenses_count_zero )
        else context.resources.getQuantityString( R.plurals.expenses_count, count, count )

    @Test
    fun menu_addExpenseCardOpensTheScreen() {
        ActivityScenario.launch( MainActivity::class.java ).use {
            onView( withId( R.id.cvAddExpense ) ).perform( click() )

            onView( withId( R.id.etAmount ) ).check( matches( isDisplayed() ) )
            onView( withId( R.id.btAddExpense ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun sharedCheckbox_disablesAndEnablesThePayerSpinner() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            onView( withId( R.id.spPayer ) ).check( matches( isEnabled() ) )

            onView( withId( R.id.cbShared ) ).perform( click() )
            onView( withId( R.id.cbShared ) ).check( matches( isChecked() ) )
            onView( withId( R.id.spPayer ) ).check( matches( not( isEnabled() ) ) )

            onView( withId( R.id.cbShared ) ).perform( click() )
            onView( withId( R.id.spPayer ) ).check( matches( isEnabled() ) )
        }
    }

    @Test
    fun addExpense_individualIsSavedWithThePayer() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "10,50" )

            val saved = database.getExpenses().single()
            assertEquals( 10.5, saved.amount, 0.0 )
            assertEquals( false, saved.shared )
            assertEquals( "Maria da Silva", saved.payer )
        }
    }

    @Test
    fun addExpense_sharedIsSavedWithoutPayer() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            onView( withId( R.id.cbShared ) ).perform( click() )
            addExpense( "45" )

            val saved = database.getExpenses().single()
            assertEquals( 45.0, saved.amount, 0.0 )
            assertEquals( true, saved.shared )
            assertNull( saved.payer )
        }
    }

    @Test
    fun addExpense_clearsTheAmountAndUpdatesTheCounter() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            onView( withId( R.id.tvExpensesCount ) ).check( matches( withText( counterText( 0 ) ) ) )

            addExpense( "20" )

            onView( withId( R.id.etAmount ) ).check( matches( withText( "" ) ) )
            onView( withId( R.id.tvExpensesCount ) ).check( matches( withText( counterText( 1 ) ) ) )
        }
    }

    @Test
    fun addExpense_rejectsEmptyAndZeroAmounts() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "" )
            addExpense( "0" )
            addExpense( "0,00" )

            assertEquals( 0, database.getExpenses().size )
            onView( withId( R.id.tvExpensesCount ) ).check( matches( withText( counterText( 0 ) ) ) )
        }
    }

    @Test
    fun addExpense_withoutPeopleSavesNothing() {
        database.clearBill()   // no one in the split

        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "30" )

            assertEquals( 0, database.getExpenses().size )
        }
    }

    @Test
    fun addExpense_savesTheOptionalDescription() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "12", "Cerveja" )

            assertEquals( "Cerveja", database.getExpenses().single().description )
        }
    }

    @Test
    fun addExpense_withoutDescriptionStillWorks() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "12" )

            assertNull( database.getExpenses().single().description )
        }
    }

    @Test
    fun addExpense_clearsTheDescriptionAfterSaving() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "12", "Cerveja" )

            onView( withId( R.id.etDescription ) ).check( matches( withText( "" ) ) )
        }
    }

    @Test
    fun list_sharedExpenseShowsTheDescriptionAndSharedMark() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            onView( withId( R.id.cbShared ) ).perform( click() )
            addExpense( "45", "Jantar" )

            onView( inList( context.getString( R.string.expense_shared_with_description, "Jantar" ) ) )
                .check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun list_individualExpenseShowsTheDescriptionAndThePayer() {
        ActivityScenario.launch( AddExpenseActivity::class.java ).use {
            addExpense( "12", "Cerveja" )

            onView( inList( context.getString( R.string.expense_with_payer, "Cerveja", "Maria da Silva" ) ) )
                .check( matches( isDisplayed() ) )
        }
    }
}
