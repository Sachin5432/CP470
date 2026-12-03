package com.example.androidassigments;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertFalse;

@RunWith(AndroidJUnit4.class)
public class WeatherForecastInstrumentedTest {

    @Rule
    public ActivityScenarioRule<WeatherForecast> activityRule =
            new ActivityScenarioRule<>(WeatherForecast.class);

    @Test
    public void testWeatherForecastUIElementsPresent() {
        onView(withId(R.id.citySpinner))
                .check(matches(isDisplayed()));

        onView(withId(R.id.weatherImageView))
                .check(matches(isDisplayed()));

        onView(withId(R.id.currentTempTextView))
                .check(matches(isDisplayed()));

        onView(withId(R.id.minTempTextView))
                .check(matches(isDisplayed()));

        onView(withId(R.id.maxTempTextView))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testFileExistanceMethod() {
        activityRule.getScenario().onActivity(activity -> {
            boolean result = activity.fileExistance("non_existent_file_test.png");
            assertFalse("Expected file to not exist", result);
        });
    }
}
