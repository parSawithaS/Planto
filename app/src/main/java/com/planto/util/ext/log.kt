package com.planto.util.ext

import android.util.Log
import com.planto.util.constants.DEBUG_LOG_TAG
import com.planto.util.constants.ERROR_LOG_TAG

fun errorLog(msg: Any) = Log.e(ERROR_LOG_TAG, msg.toString())
fun debugLog(msg: Any) = Log.d(DEBUG_LOG_TAG, msg.toString())