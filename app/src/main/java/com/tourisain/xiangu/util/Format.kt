package com.tourisain.xiangu.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatArchiveDate(epochMillis: Long): String =
    SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(Date(epochMillis))
