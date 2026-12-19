package br.edu.utfpr.bill_splitter_mvp.ui

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.utfpr.bill_splitter_mvp.R
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented tests (run on the device): menu and register person screen. */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @Test
    fun menu_showsTheThreeCards() {
        ActivityScenario.launch( MainActivity::class.java ).use {
            onView( withId( R.id.cvRegisterPerson ) ).check( matches( isDisplayed() ) )
            onView( withId( R.id.cvAddExpense ) ).check( matches( isDisplayed() ) )
            onView( withId( R.id.cvSplitBill ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun menu_registerPersonCardOpensTheScreen() {
        ActivityScenario.launch( MainActivity::class.java ).use {
            onView( withId( R.id.cvRegisterPerson ) ).perform( click() )

            onView( withId( R.id.acName ) ).check( matches( isDisplayed() ) )
            onView( withId( R.id.btRegister ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun registerPerson_backArrowReturnsToTheMenu() {
        ActivityScenario.launch( MainActivity::class.java ).use { scenario ->
            onView( withId( R.id.cvRegisterPerson ) ).perform( click() )
            onView( withId( R.id.btBack ) ).perform( click() )

            // Wait for the menu to be resumed again before checking it
            val deadline = System.currentTimeMillis() + 5000
            while ( scenario.state != Lifecycle.State.RESUMED && System.currentTimeMillis() < deadline ) {
                Thread.sleep( 50 )
            }

            onView( withId( R.id.cvRegisterPerson ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun registerPerson_nameFieldAcceptsText() {
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use {
            onView( withId( R.id.acName ) ).perform( replaceText( "Maria" ), closeSoftKeyboard() )

            onView( withId( R.id.acName ) ).check( matches( withText( "Maria" ) ) )
        }
    }
}
