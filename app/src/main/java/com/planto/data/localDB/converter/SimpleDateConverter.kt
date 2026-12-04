package com.planto.data.localDB.converter

import androidx.room.TypeConverter
import com.planto.utils.date.SimpleDate
import com.planto.utils.isNotNull
import com.planto.utils.date.Days
import com.planto.utils.date.SimpleDateType

class SimpleDateConverter {

	@TypeConverter
	fun fromSimpleDate(date: SimpleDate?): String? =
		if (date.isNotNull()) "${date?.day}/${date?.month}/${date?.year}/${date?.min}/${date?.hour}/${date?.type}"
		else null

	@TypeConverter
	fun toSimpleDate(value: String?): SimpleDate? = if (value.isNotNull()) SimpleDate(
		value!!.split("/")[0].toInt(),
		value.split("/")[1].toInt(),
		value.split("/")[2].toInt(),
		value.split("/")[3].toInt(),
		value.split("/")[4].toInt(),
		SimpleDateType.fromString(value.split("/")[5])
	) else null
}

