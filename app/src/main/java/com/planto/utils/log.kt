package com.planto.utils

import android.util.Log

fun errorLog(msg: Any?) = Log.e(ERROR_LOG_TAG, msg.toString())
fun debugLog(msg: Any?) = Log.d(DEBUG_LOG_TAG, msg.toString())
fun warningLog(msg: Any?) = Log.d(WARNING_LOG_TAG, msg.toString())