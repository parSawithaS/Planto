package com.planto.data.localDB.converter

import androidx.room.TypeConverter
import com.planto.util.date.simpleDate.SimpleDate
import com.planto.util.ext.isNotNull
import ir.androidir.todoapp.utils.ext.toDaysList

class SimpleDateConverter {

	@TypeConverter
	fun fromSimpleDate(date: SimpleDate?): String? =
		if (date.isNotNull()) "${date?.day}/${date?.month}/${date?.year}/${date?.min}/${date?.hour}/${date?.onRepeat}/${date?.repetitionRule}"
		else null

	@TypeConverter
	fun toSimpleDate(value: String?): SimpleDate? = if (value.isNotNull()) SimpleDate(
		value!!.split("/")[0].toInt(),
		value.split("/")[1].toInt(),
		value.split("/")[2].toInt(),
		value.split("/")[3].toInt(),
		value.split("/")[4].toInt(),
		value.split("/")[5].toBoolean(),
		value.split("/")[6].toDaysList()
	) else null
}

