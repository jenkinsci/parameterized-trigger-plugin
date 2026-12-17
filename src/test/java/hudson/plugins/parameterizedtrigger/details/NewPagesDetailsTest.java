package hudson.plugins.parameterizedtrigger.details;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;

import hudson.model.FreeStyleBuild;
import hudson.model.FreeStyleProject;
import hudson.model.User;
import hudson.plugins.parameterizedtrigger.BlockableBuildTriggerConfig;
import hudson.plugins.parameterizedtrigger.BlockingBehaviour;
import hudson.plugins.parameterizedtrigger.TriggerBuilder;
import java.util.List;
import java.util.Map;
import jenkins.model.details.RelatedItem;
import jenkins.model.experimentalflags.UserExperimentalFlagsProperty;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

/**
 * Subprojects and subproject builds show as details on the new job and build pages, and in the main panel of the
 * classic ones.
 */
@WithJenkins
class NewPagesDetailsTest {

    private JenkinsRule j;
    private FreeStyleProject parent;
    private FreeStyleBuild build;

    @BeforeEach
    void setUp(JenkinsRule rule) throws Exception {
        j = rule;
        j.jenkins.setSecurityRealm(j.createDummySecurityRealm());
        User.getById("alice", true);
        j.createFreeStyleProject("blocking-child");
        j.createFreeStyleProject("non-blocking-child");
        parent = j.createFreeStyleProject("parent");
        TriggerBuilder trigger = new TriggerBuilder(new BlockableBuildTriggerConfig(
                "blocking-child", new BlockingBehaviour("never", "never", "never"), null));
        trigger.getConfigs().add(new BlockableBuildTriggerConfig("non-blocking-child", null, null));
        parent.getBuildersList().add(trigger);
        build = j.buildAndAssertSuccess(parent);
        j.waitUntilNoActivity();
    }

    @Test
    void newJobPageShowsSubprojectsAsDetails() throws Exception {
        pages(true);
        HtmlPage page = page(parent.getUrl());

        assertThat(legacyCards(page), empty());
        assertThat(detailsText(page), containsString("2 subprojects"));
        assertThat(
                new SubProjectsDetail(parent)
                        .getItems().stream()
                                .map(item -> item.getDisplayName() + " (" + item.getDescription() + ")")
                                .toList(),
                contains("blocking-child (Blocking)", "non-blocking-child (Non-blocking)"));
    }

    @Test
    void newBuildPageShowsSubprojectBuildsAsDetails() throws Exception {
        pages(true);
        HtmlPage page = page(build.getUrl());

        assertThat(legacyCards(page), empty());
        assertThat(detailsText(page), containsString("1 subproject build"));
        assertThat(detailsText(page), containsString("1 subproject triggered but not blocked for"));
        assertThat(
                new SubProjectBuildsDetail(build)
                        .getItems().stream().map(RelatedItem::getUrl).toList(),
                contains("job/blocking-child/1/"));
        assertThat(
                new NonBlockingSubProjectsDetail(build)
                        .getItems().stream().map(RelatedItem::getUrl).toList(),
                contains("job/non-blocking-child/"));
    }

    @Test
    void classicPagesAreUnchanged() throws Exception {
        pages(false);

        String job = page(parent.getUrl()).getWebResponse().getContentAsString();
        assertThat(job, containsString("Subprojects"));
        assertThat(job, not(containsString("2 subprojects")));

        String run = page(build.getUrl()).getWebResponse().getContentAsString();
        assertThat(run, containsString("Subproject Builds"));
        assertThat(run, containsString("Subprojects triggered but not blocked for"));
    }

    private static void pages(boolean newPages) throws Exception {
        User.getById("alice", false)
                .addProperty(new UserExperimentalFlagsProperty(Map.of(
                        "new-job-page.flag", String.valueOf(newPages),
                        "new-build-page.flag", String.valueOf(newPages))));
    }

    private HtmlPage page(String url) throws Exception {
        // JenkinsRule closes the web client after the test
        return j.createWebClient().withJavaScriptEnabled(false).login("alice").goTo(url);
    }

    private static String detailsText(HtmlPage page) {
        return page.querySelectorAll(".jenkins-details").stream()
                .map(DomNode::getTextContent)
                .reduce("", String::concat)
                .replaceAll("\\s+", " ");
    }

    private static List<DomNode> legacyCards(HtmlPage page) {
        return page.querySelectorAll(".jenkins-card").stream()
                .filter(card -> card.querySelector(".jenkins-card__title")
                        .getTextContent()
                        .strip()
                        .equals("Legacy"))
                .toList();
    }
}
