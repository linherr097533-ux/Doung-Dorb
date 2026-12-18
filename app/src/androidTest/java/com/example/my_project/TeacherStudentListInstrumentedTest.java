package com.example.my_project;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import retrofit2.Response;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class TeacherStudentListInstrumentedTest {

    private Context context;

    @Before
    public void setUp() throws Exception {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        RetrofitClient.init(context);
        RetrofitClient.clearSession(context);

        Response<TeacherLoginResponse> res = RetrofitClient.getApi()
                .teacherLogin("teacher_demo", "TeacherPassword123!")
                .execute();
        assertTrue("Teacher demo login must succeed", res.isSuccessful() && res.body() != null && res.body().success);
        TeacherLoginResponse t = res.body();
        context.getSharedPreferences("user", Context.MODE_PRIVATE).edit()
                .clear()
                .putInt("id", t.id)
                .putString("teacher_id", t.teacherId)
                .putString("name", t.fullName != null ? t.fullName : "")
                .putString("role", "teacher")
                .putString("token", t.token)
                .commit();
    }

    @After
    public void tearDown() {
        try {
            RetrofitClient.getApi().logout().execute();
        } catch (Exception ignored) {
        }
        RetrofitClient.clearSession(context);
    }

    @Test
    public void classListShowsBackButtonAndAssignedClass() throws Exception {
        try (ActivityScenario<ClassListActivity> scenario = ActivityScenario.launch(
                new Intent(context, ClassListActivity.class))) {
            onView(withId(R.id.btnBack)).check(matches(isDisplayed()));

            long deadline = System.currentTimeMillis() + 8000;
            AtomicInteger count = new AtomicInteger(0);
            while (System.currentTimeMillis() < deadline) {
                scenario.onActivity(activity -> {
                    ListView lv = activity.findViewById(R.id.lvClasses);
                    if (lv.getAdapter() != null) {
                        count.set(lv.getAdapter().getCount());
                    }
                });
                if (count.get() > 0) break;
                Thread.sleep(200);
            }
            assertTrue("ClassListActivity should load at least 1 assigned class", count.get() >= 1);

            onView(withId(R.id.btnBack)).perform(click());
            Thread.sleep(300);
            scenario.onActivity(activity -> assertTrue("Back button should finish ClassListActivity", activity.isFinishing()));
        }
    }

    @Test
    public void attendanceActivityDisplaysEnrolledStudentsDetailsAndBackNavigation() throws Exception {
        Intent intent = new Intent(context, AttendanceActivity.class);
        intent.putExtra("class_id", 23);
        intent.putExtra("class_name", "IT Demo Class");
        intent.putExtra("subject_name", "Software Engineering");

        try (ActivityScenario<AttendanceActivity> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.btnBack)).check(matches(isDisplayed()));
            onView(withId(R.id.tvHeaderTitle)).check(matches(withText("IT Demo Class · Software Engineering")));

            long deadline = System.currentTimeMillis() + 8000;
            AtomicInteger itemCount = new AtomicInteger(0);
            while (System.currentTimeMillis() < deadline) {
                scenario.onActivity(activity -> {
                    RecyclerView rv = activity.findViewById(R.id.rvStudents);
                    if (rv.getAdapter() != null) {
                        itemCount.set(rv.getAdapter().getItemCount());
                    }
                });
                if (itemCount.get() == 3) break;
                Thread.sleep(200);
            }
            assertEquals("IT Demo Class must display all 3 enrolled students", 3, itemCount.get());

            // Tap first student row to open student details dialog
            scenario.onActivity(activity -> {
                RecyclerView rv = activity.findViewById(R.id.rvStudents);
                RecyclerView.ViewHolder vh = rv.findViewHolderForAdapterPosition(0);
                assertNotNull(vh);
                vh.itemView.performClick();
            });
            Thread.sleep(400);
            onView(withText(containsString("Student ID:"))).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withText("Close")).inRoot(isDialog()).perform(click());
            Thread.sleep(300);

            // Press Back button and verify Activity finishes
            onView(withId(R.id.btnBack)).perform(click());
            Thread.sleep(300);
            scenario.onActivity(activity -> assertTrue("Back button should finish AttendanceActivity", activity.isFinishing()));
        }
    }

    @Test
    public void attendanceActivityShowsErrorAndRetryOnInvalidClassAndSupportsSystemBack() throws Exception {
        Intent intent = new Intent(context, AttendanceActivity.class);
        intent.putExtra("class_id", 999999);
        intent.putExtra("class_name", "Nonexistent Class");

        try (ActivityScenario<AttendanceActivity> scenario = ActivityScenario.launch(intent)) {
            long deadline = System.currentTimeMillis() + 8000;
            AtomicReference<Integer> stateVisibility = new AtomicReference<>(View.GONE);
            AtomicReference<Integer> retryVisibility = new AtomicReference<>(View.GONE);
            while (System.currentTimeMillis() < deadline) {
                scenario.onActivity(activity -> {
                    stateVisibility.set(activity.findViewById(R.id.layoutState).getVisibility());
                    retryVisibility.set(activity.findViewById(R.id.btnRetry).getVisibility());
                });
                if (stateVisibility.get() == View.VISIBLE) break;
                Thread.sleep(200);
            }
            assertEquals(Integer.valueOf(View.VISIBLE), stateVisibility.get());
            assertEquals(Integer.valueOf(View.VISIBLE), retryVisibility.get());
            onView(withId(R.id.tvStateMessage)).check(matches(withText(containsString("Class not found"))));

            // Verify system back closes the screen cleanly
            Espresso.pressBackUnconditionally();
            Thread.sleep(500);
            assertEquals("System back should destroy root AttendanceActivity",
                    Lifecycle.State.DESTROYED, scenario.getState());
        }
    }
}
