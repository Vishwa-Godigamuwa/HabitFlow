package com.example.habitflow

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {

    private lateinit var moodListView: ListView
    private lateinit var adapter: MoodAdapter
    private val moods = mutableListOf<MoodEntry>()
    private lateinit var prefs: android.content.SharedPreferences

    private val emojiList = listOf("😊", "😃", "😐", "😢", "😡", "😰", "🤗", "😴")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood, container, false)

        prefs = requireContext().getSharedPreferences("HabitFlow", Context.MODE_PRIVATE)

        moodListView = view.findViewById(R.id.mood_list)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add_mood)
        val btnShare = view.findViewById<Button>(R.id.btn_share_mood)

        loadMoods()
        adapter = MoodAdapter(requireContext(), moods)
        moodListView.adapter = adapter

        fabAdd.setOnClickListener {
            showAddMoodDialog()
        }

        btnShare.setOnClickListener {
            shareMoodSummary()
        }

        moodListView.setOnItemLongClickListener { _, _, position, _ ->
            showDeleteDialog(position)
            true
        }

        return view
    }

    private fun showAddMoodDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_mood, null)
        val emojiGrid = dialogView.findViewById<GridView>(R.id.emoji_grid)
        val noteEdit = dialogView.findViewById<EditText>(R.id.edit_mood_note)

        var selectedEmoji = emojiList[0]

        val emojiAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, emojiList)
        emojiGrid.adapter = emojiAdapter

        emojiGrid.setOnItemClickListener { _, _, position, _ ->
            selectedEmoji = emojiList[position]
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Log Your Mood")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val note = noteEdit.text.toString()
                val timestamp = System.currentTimeMillis()
                val mood = MoodEntry(selectedEmoji, note, timestamp)
                moods.add(0, mood)
                saveMoods()
                adapter.notifyDataSetChanged()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteDialog(position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                moods.removeAt(position)
                saveMoods()
                adapter.notifyDataSetChanged()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun shareMoodSummary() {
        val summary = buildString {
            append("My Mood Journal Summary\n\n")
            moods.take(10).forEach {
                val date = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                append("${it.emoji} - $date\n")
                if (it.note.isNotEmpty()) {
                    append("   ${it.note}\n")
                }
                append("\n")
            }
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My Mood Journal")
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Mood Summary"))
    }

    private fun loadMoods() {
        moods.clear()
        val moodsJson = prefs.getString("moods", "[]")
        val moodsArray = org.json.JSONArray(moodsJson)

        for (i in 0 until moodsArray.length()) {
            val obj = moodsArray.getJSONObject(i)
            val mood = MoodEntry(
                obj.getString("emoji"),
                obj.getString("note"),
                obj.getLong("timestamp")
            )
            moods.add(mood)
        }
    }

    private fun saveMoods() {
        val moodsArray = org.json.JSONArray()

        for (mood in moods) {
            val obj = org.json.JSONObject()
            obj.put("emoji", mood.emoji)
            obj.put("note", mood.note)
            obj.put("timestamp", mood.timestamp)
            moodsArray.put(obj)
        }

        prefs.edit().putString("moods", moodsArray.toString()).apply()
    }

    inner class MoodAdapter(context: Context, private val moods: List<MoodEntry>) :
        ArrayAdapter<MoodEntry>(context, 0, moods) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context)
                .inflate(R.layout.item_mood, parent, false)

            val mood = moods[position]
            val emojiText = view.findViewById<TextView>(R.id.mood_emoji)
            val dateText = view.findViewById<TextView>(R.id.mood_date)
            val noteText = view.findViewById<TextView>(R.id.mood_note)

            emojiText.text = mood.emoji

            val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            dateText.text = dateFormat.format(Date(mood.timestamp))

            if (mood.note.isNotEmpty()) {
                noteText.text = mood.note
                noteText.visibility = View.VISIBLE
            } else {
                noteText.visibility = View.GONE
            }

            return view
        }
    }
}