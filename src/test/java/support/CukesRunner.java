package support;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"steps","support"},
    tags = "@focus and (@B or @C)",   // roda só os cenários B e C marcados com @B e @C
    plugin = {"pretty","summary"},
    monochrome = true
)
public class CukesRunner {}
