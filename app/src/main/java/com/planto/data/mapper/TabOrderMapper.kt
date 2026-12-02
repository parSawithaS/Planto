package com.planto.data.mapper

object TabOrderMapper {
    fun fromString(strOrder: String): IntArray {
        if (strOrder.isEmpty()) return intArrayOf()
        val intOrder = arrayListOf<Int>()
        strOrder.split(",").apply { forEach { intOrder.add(it.toInt()) } }
        return IntArray(intOrder.size) { intOrder[it] }
    }

    fun IntArray.toStringOrder(): String {
        var str = ""
        this.forEach {
            str += if (it != this.last()) "$it," else it
        }

        return str
    }
}