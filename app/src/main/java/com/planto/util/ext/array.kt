package ir.androidir.todoapp.utils.ext

fun <T> List<T>.toArrayList(): ArrayList<T> = ArrayList(this)

fun <T> ArrayList<T>.toList(): List<T> = List(this.size) { this[it] }

inline fun <reified T> ArrayList<T>.toNormalArray(): Array<T> = Array(this.size) { this[it] }

inline fun <reified T> List<T>.toNormalArray(): Array<T> = Array(this.size) { this[it] }
