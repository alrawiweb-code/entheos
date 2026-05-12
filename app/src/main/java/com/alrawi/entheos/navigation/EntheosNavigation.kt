package com.alrawi.entheos.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.alrawi.entheos.data.StudyProgressManager
import com.alrawi.entheos.data.ThemeManager
import com.alrawi.entheos.ui.screens.*
import com.alrawi.entheos.ui.theme.CROSSFADE_DURATION
import com.alrawi.entheos.ui.theme.EntheosCurve
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder

object Routes {
    const val MEDITATE = "meditate"
    const val LINEAGE = "lineage?traditionId={traditionId}"
    const val CONTRAST = "contrast"
    const val STUDY = "study"
    const val STUDY_COURSE = "study_course/{traditionId}"
    const val STUDY_LESSON = "study_lesson/{traditionId}/{moduleId}/{lessonId}"
    const val JOURNAL = "journal"
    const val YOU = "you"
    const val SESSION = "session/{traditionName}/{practiceId}/{duration}"
    const val TEACHER_DETAIL = "teacher/{teacherName}/{traditionId}"

    fun lineageContent(traditionId: String): String = "lineage?traditionId=$traditionId"

    fun studyCourse(traditionId: String): String = "study_course/$traditionId"
    
    fun studyLesson(traditionId: String, moduleId: String, lessonId: String): String =
        "study_lesson/$traditionId/$moduleId/$lessonId"

    fun session(traditionName: String, practiceId: String, duration: Int): String =
        "session/$traditionName/$practiceId/$duration"

    fun teacherDetail(teacherName: String, traditionId: String): String =
        "teacher/${URLEncoder.encode(teacherName, "UTF-8")}/$traditionId"
}

@Composable
fun EntheosNavHost(
    navController: NavHostController,
    studyProgressManager: StudyProgressManager,
    themeManager: ThemeManager,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.MEDITATE,
        enterTransition = {
            fadeIn(animationSpec = tween(CROSSFADE_DURATION, easing = EntheosCurve))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(CROSSFADE_DURATION, easing = EntheosCurve))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(CROSSFADE_DURATION, easing = EntheosCurve))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(CROSSFADE_DURATION, easing = EntheosCurve))
        },
    ) {
        composable(Routes.MEDITATE) {
            MeditateScreen(
                onPracticeSelected = { traditionName, practiceId, duration ->
                    navController.navigate(Routes.session(traditionName, practiceId, duration))
                }
            )
        }

        composable(
            route = Routes.LINEAGE,
            arguments = listOf(
                navArgument("traditionId") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val traditionId = backStackEntry.arguments?.getString("traditionId")
            LineageScreen(
                traditionId = traditionId,
                onTeacherSelected = { teacherName, tradId ->
                    navController.navigate(Routes.teacherDetail(teacherName, tradId))
                },
            )
        }

        composable(Routes.CONTRAST) {
            ContrastScreen()
        }

        composable(Routes.STUDY) {
            StudyScreen(
                onTraditionSelected = { traditionId ->
                    navController.navigate(Routes.studyCourse(traditionId))
                }
            )
        }

        composable(
            route = Routes.STUDY_COURSE,
            arguments = listOf(
                navArgument("traditionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val traditionId = backStackEntry.arguments?.getString("traditionId") ?: ""
            StudyCourseScreen(
                traditionId = traditionId,
                studyProgressManager = studyProgressManager,
                onBack = { navController.popBackStack() },
                onLessonSelected = { moduleId, lessonId ->
                    navController.navigate(Routes.studyLesson(traditionId, moduleId, lessonId))
                }
            )
        }

        composable(
            route = Routes.STUDY_LESSON,
            arguments = listOf(
                navArgument("traditionId") { type = NavType.StringType },
                navArgument("moduleId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType },
            )
        ) { backStackEntry ->
            val traditionId = backStackEntry.arguments?.getString("traditionId") ?: ""
            val moduleId = backStackEntry.arguments?.getString("moduleId") ?: ""
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            val scope = rememberCoroutineScope()
            StudyLessonScreen(
                traditionId = traditionId,
                moduleId = moduleId,
                lessonId = lessonId,
                onBack = { navController.popBackStack() },
                onComplete = { completedLessonId ->
                    scope.launch {
                        studyProgressManager.markLessonCompleted(completedLessonId)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.JOURNAL) {
            JournalScreen()
        }

        composable(Routes.YOU) {
            YouScreen(
                studyProgressManager = studyProgressManager,
                themeManager = themeManager,
                onTraditionSelected = { traditionId ->
                    navController.navigate(Routes.studyCourse(traditionId))
                },
            )
        }

        composable(
            route = Routes.SESSION,
            arguments = listOf(
                navArgument("traditionName") { type = NavType.StringType },
                navArgument("practiceId") { type = NavType.StringType },
                navArgument("duration") { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            SessionScreen(
                traditionName = backStackEntry.arguments?.getString("traditionName") ?: "",
                practiceId = backStackEntry.arguments?.getString("practiceId") ?: "",
                durationMinutes = backStackEntry.arguments?.getInt("duration") ?: 10,
                onReturn = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.TEACHER_DETAIL,
            arguments = listOf(
                navArgument("teacherName") { type = NavType.StringType },
                navArgument("traditionId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val teacherName = URLDecoder.decode(
                backStackEntry.arguments?.getString("teacherName") ?: "", "UTF-8"
            )
            val traditionId = backStackEntry.arguments?.getString("traditionId") ?: ""
            TeacherDetailScreen(
                teacherName = teacherName,
                traditionId = traditionId,
            )
        }
    }
}
