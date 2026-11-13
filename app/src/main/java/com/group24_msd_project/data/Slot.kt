package com.group24_msd_project.data

// One hourly slot shown on Venue Detail. hour 19 means 19:00 to 20:00.
data class Slot(val hour: Int, val free: Boolean)