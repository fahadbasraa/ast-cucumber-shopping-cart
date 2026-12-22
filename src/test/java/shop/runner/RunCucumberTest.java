package shop.runner;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * JUnit 5 Platform suite that launches Cucumber.
 *
 *  - @Suite + @IncludeEngines("cucumber") : run the Cucumber engine under JUnit 5
 *  - @SelectClasspathResource("features") : look for .feature files under src/test/resources/features
 *  - GLUE_PROPERTY_NAME                   : where the step-definition classes live
 *  - PLUGIN_PROPERTY_NAME                 : produce HTML + JSON reports (Task 2F)
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "shop.steps")
@ConfigurationParameter(
        key = PLUGIN_PROPERTY_NAME,
        value = "pretty, "
                + "html:target/cucumber-report/cucumber.html, "
                + "json:target/cucumber-report/cucumber.json")
public class RunCucumberTest {
}
