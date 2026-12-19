package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import br.edu.utfpr.bill_splitter_mvp.databinding.ListElementBinding
import br.edu.utfpr.bill_splitter_mvp.model.Person

/** Adapter of the participants list: one list_element.xml row per person. */
class PersonAdapter(context: Context, people: MutableList<Person>) :
    ArrayAdapter<Person>(context, 0, people) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // reuses the recycled row when there is one
        val binding = if (convertView != null) ListElementBinding.bind( convertView )
                      else ListElementBinding.inflate( LayoutInflater.from( context ), parent, false )

        val person = getItem( position )!!
        binding.tvNameListElement.text = person.name
        binding.tvInitialsListElement.text = initialsOf( person.name )

        return binding.root
    }
}
