package com.namazpadho.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// days: 1=Ravi(Sun) ... 7=Shani(Sat). Khali list = sirf ek baar
// skipAt: jis din ka alarm skip karna hai uska waqt (0 = koi skip nahi)
data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val task: String,
    val days: List<Int>,
    val enabled: Boolean,
    val vibrate: Boolean = true,
    val snoozeMin: Int = 3,
    val snoozeTimes: Int = 3,
    val name: String = "",
    val skipAt: Long = 0L
)

object AlarmStore {
    private const val PREF = "alarms"
    private const val KEY = "list"

    fun load(ctx: Context): List<AlarmItem> {
        val sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val s = sp.getString(KEY, null)
        if (s == null) {
            val every = (1..7).toList()
            val d = listOf(
                AlarmItem(1, 5, 0, "Namaz", every, true),
                AlarmItem(2, 13, 30, "Dawai khana", every, true)
            )
            write(ctx, d)
            return d
        }
        val out = ArrayList<AlarmItem>()
        try {
            val arr = JSONArray(s)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val da = o.getJSONArray("days")
                val days = ArrayList<Int>()
                for (j in 0 until da.length()) days.add(da.getInt(j))
                out.add(
                    AlarmItem(
                        o.getInt("id"),
                        o.getInt("h"),
                        o.getInt("m"),
                        o.getString("task"),
                        days,
                        o.getBoolean("on"),
                        o.optBoolean("vib", true),
                        o.optInt("sMin", 3),
                        o.optInt("sTimes", 3),
                        o.optString("name", ""),
                        o.optLong("skip", 0L)
                    )
                )
            }
        } catch (e: Exception) {
        }
        return out
    }

    // Sirf phone mein likhta hai
    private fun write(ctx: Context, list: List<AlarmItem>) {
        val arr = JSONArray()
        list.forEach { a ->
            val o = JSONObject()
            o.put("id", a.id)
            o.put("h", a.hour)
            o.put("m", a.minute)
            o.put("task", a.task)
            o.put("days", JSONArray(a.days))
            o.put("on", a.enabled)
            o.put("vib", a.vibrate)
            o.put("sMin", a.snoozeMin)
            o.put("sTimes", a.snoozeTimes)
            o.put("name", a.name)
            o.put("skip", a.skipAt)
            arr.put(o)
        }
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }

    // Likhta hai aur saare alarm waqt par lagata hai
    fun save(ctx: Context, list: List<AlarmItem>) {
        write(ctx, list)
        AlarmPlanner.rescheduleAll(ctx)
    }

    fun nextId(list: List<AlarmItem>): Int = (list.maxOfOrNull { it.id } ?: 0) + 1

    // Naya alarm jodna ya purana badalna
    fun upsert(ctx: Context, item: AlarmItem) {
        val l = load(ctx).toMutableList()
        val i = l.indexOfFirst { it.id == item.id }
        if (i >= 0) l[i] = item else l.add(item)
        save(ctx, l)
    }

    fun delete(ctx: Context, id: Int) {
        AlarmPlanner.cancelAll(ctx, id)
        save(ctx, load(ctx).filter { it.id != id })
    }

    // ON/OFF karne par purana skip hamesha hat jata hai
        fun toggle(ctx: Context, id: Int, on: Boolean, cancelCalls: Boolean = true) {
        if (!on && cancelCalls) AlarmPlanner.cancelSnooze(ctx, id)
        save(
            ctx,
            load(ctx).map { if (it.id == id) it.copy(enabled = on, skipAt = 0L) else it }
        )
    }

    // Skip today (tomorrow = false) ya Skip tomorrow (tomorrow = true)
    fun skip(ctx: Context, id: Int, tomorrow: Boolean) {
        val a = load(ctx).firstOrNull { it.id == id } ?: return
        val base = a.copy(skipAt = 0L)
        val at = AlarmPlanner.dayTime(base, if (tomorrow) 1 else 0)
            ?: AlarmPlanner.nextTime(base)
        save(ctx, load(ctx).map { if (it.id == id) it.copy(skipAt = at) else it })
    }
}
