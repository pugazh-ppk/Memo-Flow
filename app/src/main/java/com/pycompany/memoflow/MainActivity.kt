package com.memoflow.notes

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private val vm: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val list = findViewById<RecyclerView>(R.id.notesList)
        val empty = findViewById<TextView>(R.id.empty)

        adapter = NoteAdapter { showEditor(it) }
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter

        vm.notes.observe(this) { notes ->
            adapter.submitList(notes)
            empty.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        }

        findViewById<Button>(R.id.add).setOnClickListener {
            showEditor(null)
        }

        val swipe = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(holder: RecyclerView.ViewHolder, direction: Int) {
                val pos = holder.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                val note = adapter.currentList[pos]

                fun restore() {
                    val index = adapter.currentList.indexOfFirst { it.id == note.id }
                    if (index >= 0) adapter.notifyItemChanged(index)
                }

                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Delete note?")
                    .setMessage("This will permanently delete the note.")
                    .setPositiveButton("Delete") { _, _ -> vm.delete(note) }
                    .setNegativeButton("Cancel") { _, _ -> restore() }
                    .setOnCancelListener { restore() }
                    .show()
            }
        }

        ItemTouchHelper(swipe).attachToRecyclerView(list)
    }

    private fun showEditor(note: Note?) {
        val view = layoutInflater.inflate(R.layout.dialog_note, null)
        val title = view.findViewById<EditText>(R.id.titleInput)
        val body = view.findViewById<EditText>(R.id.bodyInput)

        title.setText(note?.title ?: "")
        body.setText(note?.body ?: "")

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (note == null) "New note" else "Edit note")
            .setView(view)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val t = title.text.toString().trim()
                val b = body.text.toString().trim()

                if (t.isEmpty()) {
                    title.error = "Enter a title"
                } else {
                    vm.save(t, b, note)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}