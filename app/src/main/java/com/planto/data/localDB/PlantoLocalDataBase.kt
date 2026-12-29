package com.planto.data.localDB

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.planto.data.localDB.converter.ColorConverter
import com.planto.data.localDB.converter.ImageVectorConverter
import com.planto.data.localDB.converter.RepetitionRuleConverter
import com.planto.data.localDB.converter.SimpleDateConverter
import com.planto.data.localDB.dao.CategoryDao
import com.planto.data.localDB.dao.TaskDao
import com.planto.data.localDB.dao.TaskSeriesDao
import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.localDB.entity.TaskSeriesEntity
import com.planto.utils.DATABASE_TAG
import com.planto.utils.isNull

@Database(
	version = 1, entities = [TaskEntity::class, CategoryEntity::class, TaskSeriesEntity::class]
)
@TypeConverters(
	SimpleDateConverter::class,
	ImageVectorConverter::class,
	ColorConverter::class,
	RepetitionRuleConverter::class
)
abstract class PlantoLocalDataBase : RoomDatabase() {

	abstract val taskDao: TaskDao
	abstract val categoryDao: CategoryDao
	abstract val taskSeriesDao: TaskSeriesDao

	companion object {
		private var mDataBase: PlantoLocalDataBase? = null

		fun getPlantoDataBase(context: Context): PlantoLocalDataBase {
			if (mDataBase.isNull()) {
				mDataBase = Room.databaseBuilder(
					context, PlantoLocalDataBase::class.java, DATABASE_TAG
				).fallbackToDestructiveMigration(true).build()
			}
			return mDataBase!!
		}
	}
}
