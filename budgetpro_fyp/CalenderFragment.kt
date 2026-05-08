package com.example.budgetpro_fyp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.applandeo.materialcalendarview.CalendarDay
import com.applandeo.materialcalendarview.CalendarView
import com.applandeo.materialcalendarview.listeners.OnCalendarDayClickListener
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class CalenderFragment : Fragment(R.layout.fragment_calender) {

    private lateinit var calendarView: CalendarView
    private lateinit var rvReminderList: RecyclerView
    private lateinit var btnAddReminder: Button
    private lateinit var reminderAdapter: ReminderAdapter
    private lateinit var reminderViewModel: ReminderViewModel

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private var allReminders: List<ReminderWithCategory> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        calendarView = view.findViewById(R.id.reminderCalendarView)
        rvReminderList = view.findViewById(R.id.rvReminderList)
        btnAddReminder = view.findViewById(R.id.btnAddReminder)

        val database = BudgetProDatabase.getDatabase(requireContext())
        val reminderRepository = ReminderRepository(
            database.reminderDao(),
            database.categoryDao()
        )

        reminderViewModel = ViewModelProvider(
            this,
            ReminderViewModelFactory(reminderRepository)
        ).get(ReminderViewModel::class.java)

        setupReminderList()
        setupCalendar()
        setupButtons()
        observeReminders()
    }

    private fun setupReminderList() {
        reminderAdapter = ReminderAdapter(
            reminders = emptyList(),
            onReminderClick = { reminder ->
                showEditReminderDialog(reminder)
            },
            onReminderLongClick = { reminder ->
                reminderViewModel.deleteReminderById(reminder.reminderId)
            }
        )

        rvReminderList.layoutManager = LinearLayoutManager(requireContext())
        rvReminderList.adapter = reminderAdapter
    }

    private fun setupCalendar() {
        calendarView.setDate(Calendar.getInstance())

        calendarView.setOnCalendarDayClickListener(object : OnCalendarDayClickListener {
            override fun onClick(calendarDay: CalendarDay) {
                val selectedDate = calendarDay.calendar
                val selectedDateText = dateFormat.format(selectedDate.time)

                loadRemindersByDate(selectedDateText)
            }
        })
    }

    private fun setupButtons() {
        btnAddReminder.setOnClickListener {
            showAddReminderDialog()
        }
    }

    private fun observeReminders() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                reminderViewModel.reminders.collect { reminders: List<ReminderWithCategory> ->
                    allReminders = reminders
                    loadThisMonthReminders()
                    loadReminderEvents()
                }
            }
        }
    }


    private fun loadRemindersByDate(selectedDate: String) {
        reminderAdapter.updateData(
            allReminders.filter { it.date == selectedDate }
        )
    }

    private fun loadThisMonthReminders() {
        val currentMonth = dateFormat.format(Calendar.getInstance().time).substring(0, 7)

        reminderAdapter.updateData(
            allReminders.filter { it.date.startsWith(currentMonth) }
        )
    }

    private fun loadReminderEvents() {
        val calendarDays = allReminders
            .map { it.date }
            .distinct()
            .mapNotNull { date ->
                parseDateToCalendar(date)?.let { calendar ->
                    CalendarDay(calendar).apply {
                        imageResource = R.drawable.calender_icon
                    }
                }
            }

        calendarView.setCalendarDays(calendarDays)
    }

    private fun parseDateToCalendar(date: String): Calendar? {
        return try {
            Calendar.getInstance().apply {
                time = dateFormat.parse(date)!!
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun showAddReminderDialog() {
        val reminder = Reminder(
            reminderId = System.currentTimeMillis().toString(),
            date = dateFormat.format(Calendar.getInstance().time),
            name = "New Reminder",
            categoryId = "CAT001"
        )

        reminderViewModel.addReminder(reminder)

        Toast.makeText(requireContext(), "Reminder added", Toast.LENGTH_SHORT).show()
    }

    private fun showEditReminderDialog(reminder: ReminderWithCategory) {
        val updatedReminder = Reminder(
            reminderId = reminder.reminderId,
            date = reminder.date,
            name = reminder.name + " Updated",
            categoryId = reminder.categoryId
        )

        reminderViewModel.updateReminder(updatedReminder)

        Toast.makeText(requireContext(), "Reminder updated", Toast.LENGTH_SHORT).show()
    }
}
