package com.example.habitflow

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {

    private lateinit var habitListView: ListView
    private lateinit var adapter: HabitAdapter
    private val habits = mutableListOf<Habit>()
    private lateinit var prefs: android.content.SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)

        prefs = requireContext().getSharedPreferences("HabitFlow", Context.MODE_PRIVATE)

        habitListView = view.findViewById(R.id.habit_list)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add_habit)

        loadHabits()
        adapter = HabitAdapter(requireContext(), habits)
        habitListView.adapter = adapter

        fabAdd.setOnClickListener {
            showAddHabitDialog()
        }

        habitListView.setOnItemLongClickListener { parent, view, position, id ->
            showEditDeleteDialog(position)
            true
        }

        return view
    }

    private fun showAddHabitDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        val editText = dialogView.findViewById<EditText>(R.id.edit_habit_name)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val habitName = editText.text.toString()
                if (habitName.isNotEmpty()) {
                    val habit = Habit(UUID.randomUUID().toString(), habitName)
                    habits.add(habit)
                    saveHabits()
                    adapter.notifyDataSetChanged()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditDeleteDialog(position: Int) {
        val habit = habits[position]

        AlertDialog.Builder(requireContext())
            .setTitle(habit.name)
            .setItems(arrayOf("Edit", "Delete")) { _, which ->
                when (which) {
                    0 -> showEditDialog(position)
                    1 -> {
                        habits.removeAt(position)
                        saveHabits()
                        adapter.notifyDataSetChanged()
                    }
                }
            }
            .show()
    }

    private fun showEditDialog(position: Int) {
        val habit = habits[position]
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        val editText = dialogView.findViewById<EditText>(R.id.edit_habit_name)
        editText.setText(habit.name)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newName = editText.text.toString()
                if (newName.isNotEmpty()) {
                    habit.name = newName
                    saveHabits()
                    adapter.notifyDataSetChanged()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadHabits() {
        habits.clear()
        val habitsJson = prefs.getString("habits", "[]")
        val habitsArray = org.json.JSONArray(habitsJson)

        for (i in 0 until habitsArray.length()) {
            val obj = habitsArray.getJSONObject(i)
            val habit = Habit(
                obj.getString("id"),
                obj.getString("name")
            )

            // Load completion data
            val completionsJson = obj.optJSONArray("completions")
            if (completionsJson != null) {
                for (j in 0 until completionsJson.length()) {
                    habit.completions.add(completionsJson.getString(j))
                }
            }

            habits.add(habit)
        }
    }

    private fun saveHabits() {
        val habitsArray = org.json.JSONArray()

        for (habit in habits) {
            val obj = org.json.JSONObject()
            obj.put("id", habit.id)
            obj.put("name", habit.name)

            val completionsArray = org.json.JSONArray()
            for (date in habit.completions) {
                completionsArray.put(date)
            }
            obj.put("completions", completionsArray)

            habitsArray.put(obj)
        }

        prefs.edit().putString("habits", habitsArray.toString()).apply()
    }

    inner class HabitAdapter(context: Context, private val habits: List<Habit>) :
        ArrayAdapter<Habit>(context, 0, habits) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context)
                .inflate(R.layout.item_habit, parent, false)

            val habit = habits[position]
            val nameText = view.findViewById<TextView>(R.id.habit_name)
            val progressText = view.findViewById<TextView>(R.id.habit_progress)
            val checkBox = view.findViewById<CheckBox>(R.id.habit_checkbox)

            nameText.text = habit.name

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val isCompletedToday = habit.completions.contains(today)

            checkBox.isChecked = isCompletedToday
            progressText.text = "${habit.completions.size} days completed"

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked && !isCompletedToday) {
                    habit.completions.add(today)
                } else if (!isChecked && isCompletedToday) {
                    habit.completions.remove(today)
                }
                saveHabits()
                notifyDataSetChanged()
            }

            // Add long click listener to the entire view
            view.setOnLongClickListener {
                showEditDeleteDialog(position)
                true
            }

            return view
        }
    }
}