package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import android.widget.AutoCompleteTextView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import org.hamcrest.Matchers.allOf
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented tests (run on the device): register person screen (Q2). */
@RunWith(AndroidJUnit4::class)
class RegisterPersonTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    // starts every test with an empty split (the name history is kept)
    @Before
    fun clearSplit() {
        DatabaseHandler.getInstance( context ).clearBill()
    }

    // a different name on every run, so old history never matches by accident
    private fun uniqueName(base: String) = base + ( System.nanoTime() % 100000 )

    // types the name, closes the suggestions (they cover the button) and taps Register
    private fun register(scenario: ActivityScenario<RegisterPersonActivity>, name: String) {
        onView( withId( R.id.acName ) ).perform( replaceText( name ), closeSoftKeyboard() )
        scenario.onActivity { it.findViewById<AutoCompleteTextView>( R.id.acName ).dismissDropDown() }
        onView( withId( R.id.btRegister ) ).perform( click() )
    }

    private fun counterText(count: Int) =
        if ( count == 0 ) context.getString( R.string.participants_count_zero )
        else context.resources.getQuantityString( R.plurals.participants_count, count, count )

    private fun inList(name: String) =
        allOf( withText( name ), isDescendantOfA( withId( R.id.lvParticipants ) ) )

    @Test
    fun register_addsThePersonToTheList() {
        val name = uniqueName( "Maria" )
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use { scenario ->
            register( scenario, name )

            onView( inList( name ) ).check( matches( isDisplayed() ) )
        }
    }

    @Test
    fun register_clearsTheNameField() {
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use { scenario ->
            register( scenario, uniqueName( "Jose" ) )

            onView( withId( R.id.acName ) ).check( matches( withText( "" ) ) )
        }
    }

    @Test
    fun register_emptyNameAddsNobody() {
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use { scenario ->
            register( scenario, "   " )

            onView( withId( R.id.tvParticipantsCount ) ).check( matches( withText( counterText( 0 ) ) ) )
        }
    }

    @Test
    fun register_repeatedNameIgnoringCaseIsNotAddedTwice() {
        val name = uniqueName( "Ana" )
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use { scenario ->
            register( scenario, name )
            register( scenario, name.uppercase() )

            onView( withId( R.id.tvParticipantsCount ) ).check( matches( withText( counterText( 1 ) ) ) )
        }
    }

    @Test
    fun register_counterFollowsThePeopleAdded() {
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use { scenario ->
            onView( withId( R.id.tvParticipantsCount ) ).check( matches( withText( counterText( 0 ) ) ) )

            register( scenario, uniqueName( "Carlos" ) )
            onView( withId( R.id.tvParticipantsCount ) ).check( matches( withText( counterText( 1 ) ) ) )

            register( scenario, uniqueName( "Beatriz" ) )
            onView( withId( R.id.tvParticipantsCount ) ).check( matches( withText( counterText( 2 ) ) ) )
        }
    }

    @Test
    fun register_oldNamesAppearAsSuggestions() {
        val name = uniqueName( "Zelia" )
        ActivityScenario.launch( RegisterPersonActivity::class.java ).use { scenario ->
            register( scenario, name )

            // the suggestions only open while the field has focus, so tap it first
            onView( withId( R.id.acName ) ).perform( click(), replaceText( "Zel" ) )

            onView( withText( name ) ).inRoot( isPlatformPopup() ).check( matches( isDisplayed() ) )
        }
    }
}
